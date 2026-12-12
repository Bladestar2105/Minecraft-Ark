"""Source-level candidates must preserve rig boundaries and UV padding."""
import unittest

import model_budget as budget


def box(uid, radius, rotation=0):
    return dict(uuid=uid, origin=[0, 0, 0], rotation=[0, rotation, 0],
                **{'from': [-radius] * 3, 'to': [radius] * 3})


class ModelBudgetTest(unittest.TestCase):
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
