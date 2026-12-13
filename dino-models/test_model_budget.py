"""Rendered geometry must preserve the rig, exterior faces and UVs."""
import base64
import json
import unittest

import build_models
import model_budget as budget
from render_previews import model_svg


def box(uid, radius, rotation=0):
    return dict(uuid=uid, origin=[0, 0, 0], rotation=[0, rotation, 0],
                **{'from': [-radius] * 3, 'to': [radius] * 3})


class ModelBudgetTest(unittest.TestCase):
    def assertModelValuesEqual(self, actual, expected):
        # libm can differ in the last bits of generated angles, pivots and
        # animation coordinates. Blockbench stores the latter as strings.
        if isinstance(expected, dict):
            self.assertEqual(actual.keys(), expected.keys())
            for key, value in expected.items():
                if key in ('x', 'y', 'z') and isinstance(value, str):
                    self.assertAlmostEqual(float(actual[key]), float(value), delta=1e-12)
                else:
                    self.assertModelValuesEqual(actual[key], value)
        elif isinstance(expected, list):
            self.assertEqual(len(actual), len(expected))
            for a, b in zip(actual, expected):
                self.assertModelValuesEqual(a, b)
        elif isinstance(expected, float):
            self.assertAlmostEqual(actual, expected, delta=1e-12)
        else:
            self.assertEqual(actual, expected)

    def test_every_species_culls_only_rigid_interior_faces(self):
        paths = sorted((build_models.ROOT/'models').glob('ark_*/*.bbmodel'))
        self.assertEqual(len(paths), 9)
        for path in paths:
            with self.subTest(model=path.stem):
                original = getattr(build_models, path.stem.removeprefix('ark_'))()
                exported = json.loads(path.read_text())
                parts = {c['uuid']: c for c in exported['elements'] if c['type'] == 'cube'}
                hidden = budget.enclosed_faces(original.elements, [original.nodes['body']])
                expected = {c['uuid'] for c in original.elements
                            if any((c['uuid'], side) not in hidden for side in build_models.SIDES)}
                self.assertEqual(set(parts), expected)
                self.assertEqual([c for c in exported['elements'] if c['type'] != 'cube'], original.colliders)
                png = base64.b64decode(exported['textures'][0]['source'].split(',', 1)[1])
                self.assertEqual(png, build_models.png_texture(original.colors, original.name))
                removed = set()
                for cube in original.elements:
                    uid = cube['uuid']
                    kept = parts.get(uid)
                    if kept:
                        self.assertModelValuesEqual(dict(kept, faces=cube['faces']), cube)
                    for side, face in cube['faces'].items():
                        if kept is None or kept['faces'][side]['texture'] is None:
                            removed.add((uid, side))
                        else:
                            self.assertEqual(kept['faces'][side], face)
                self.assertTrue(removed)
                self.assertEqual(removed, hidden)
                self.assertModelValuesEqual(exported['animations'], original.animations)
                self.assertModelValuesEqual(exported['groups'], list(original.groups.values()))
                # Render both meshes with the exact same saved coordinates.
                full = [dict(parts[c['uuid']], faces=c['faces']) if c['uuid'] in parts else c
                        for c in original.elements]
                source = dict(exported, elements=full, outliner=[original.nodes['body']])
                for view in ('front', 'side', 'perspective'):
                    box = (0, 0, 192, 144)
                    self.assertTrue(model_svg(source, {}, box, view=view) ==
                                    model_svg(exported, {}, box, view=view), view)

    def test_strict_enclosure_under_rotation_only_within_one_bone(self):
        outer = box('a', 2, 45)
        inner = box('b', 1)
        shared = [{'children': ['a', 'b']}]
        separate = [{'children': ['a', {'children': ['b']}]}]
        self.assertEqual(len(budget.enclosed_faces([outer, inner], shared)), 6)
        self.assertFalse(budget.enclosed_faces([outer, inner], separate))
        self.assertFalse(budget.enclosed_faces([outer, box('b', 2, 45)], shared))
        # Corners of this box fit the world's bounding box but pierce the rotated sides.
        self.assertFalse(budget.enclosed_faces([outer, box('b', 1.8)], shared))

    def test_only_exact_linear_interior_keys(self):
        def key(t, x):
            return dict(channel='position', time=t, interpolation='linear',
                        data_points=[dict(x=x, y=0, z=0)])
        keys = [key(0, 0), key(.1, '.1'), key(.3, '.3')]
        self.assertEqual(budget.linear_candidates(keys), 1)
        keys[1]['channel'] = 'rotation'
        self.assertEqual(budget.linear_candidates(keys), 0)
        keys[1] = key(.1, '.10000000000001')
        self.assertEqual(budget.linear_candidates(keys), 0)
        keys[1] = key(.1, '.1')
        keys[1]['interpolation'] = 'bezier'
        self.assertEqual(budget.linear_candidates(keys), 0)

    def test_shared_flipped_uvs_and_one_pixel_guards(self):
        tiles = [(1, 1, 4, 3), (4, 3, 1, 1)]
        self.assertEqual(budget.uv_area(tiles), 6)
        self.assertEqual(budget.shelf_height(tiles, 10), 4)
        self.assertEqual(budget.shelf_height(tiles, 9), 8)
        with self.assertRaises(ValueError):
            budget.shelf_height(tiles, 4)

    def test_trial_only_resamples_inward_shell_panels(self):
        tile = (5, 1, 16, 8)
        self.assertEqual(budget.egg_trial({'name': 'shell_1_2'}, 'north', tile), (0, 0, 6, 4))
        for name, side in [('shell_1_2', 'south'), ('crown', 'north'), ('species_shell', 'north')]:
            self.assertEqual(budget.egg_trial({'name': name}, side, tile), tile)
