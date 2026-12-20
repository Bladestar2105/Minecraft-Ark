"""Read-only review of the generated dinosaur and placed-egg sources."""
from collections import defaultdict
from fractions import Fraction
import json
from pathlib import Path

from build_models import FACES, enclosed_faces

ROOT = Path(__file__).resolve().parent


def linear_candidates(keys):
    """Count exact interior points on individual source curves, preserving endpoints."""
    channels = defaultdict(list)
    for key in keys:
        channels[key['channel']].append(key)
    count = 0
    for frames in channels.values():
        frames.sort(key=lambda k: k['time'])
        for triple in zip(frames, frames[1:], frames[2:]):
            if any(k['interpolation'] != 'linear' or len(k['data_points']) != 1 for k in triple):
                continue
            start, mid, end = [Fraction(str(k['time'])) for k in triple]
            if not start < mid < end:
                continue
            for axis in 'xyz':
                a, b, c = [Fraction(str(k['data_points'][0][axis])) for k in triple]
                if (b - a) * (end - start) != (c - a) * (mid - start):
                    break
            else:
                count += 1
    return count


def uv_area(tiles):
    return len({(x, y) for u, v, s, t in tiles
                for x in range(min(u, s), max(u, s)) for y in range(min(v, t), max(v, t))})


def shelf_height(tiles, width):
    """Simulate shelves sorted by height, retaining each tile and one guard pixel per edge."""
    remaining = []
    height = 0
    sizes = [(abs(t - v) + 2, abs(s - u) + 2) for u, v, s, t in tiles]
    for h, w in sorted(sizes, reverse=True):
        if w > width:
            raise ValueError('Tile exceeds texture width')
        for i, space in enumerate(remaining):
            if w <= space:
                remaining[i] -= w
                break
        else:
            height += h
            remaining.append(width - w)
    return height


def egg_trial(cube, side, uv):
    # Only the inward face of each inclined shell panel gets fewer samples.
    # Leave the central vanilla mesh cover and crown intact.
    if side != 'north' or not cube['name'].startswith('shell_'):
        return uv
    u, v, s, t = uv
    return (0, 0, max(2, round((abs(s-u)-1)/2)+1), max(2, round((abs(t-v)-1)/2)+1))


def measure(path):
    model = json.loads(path.read_text(encoding='utf-8'))
    cubes = [c for c in model['elements'] if c['type'] == 'cube']
    hidden = enclosed_faces(cubes, model['outliner'])
    tiles = {(c['uuid'], side): face['uv'] for c in cubes for side, face in c['faces'].items() if face['texture'] is not None}
    tracks = [t['keyframes'] for a in model['animations'] for t in a['animators'].values()]
    w, h = model['resolution']['width'], model['resolution']['height']
    result = dict(cubes=len(cubes), bones=len(model['groups']), faces=len(tiles),
                  disabled_faces=sum(len(c['faces']) for c in cubes) - len(tiles),
                  enclosed_faces=len(hidden.intersection(tiles)), fully_enclosed_cubes=sum(
                      all((c['uuid'], side) in hidden for side in FACES) for c in cubes),
                  uv_texels=uv_area(tiles.values()), texture_texels=w*h,
                  keys=sum(map(len, tracks)), linear_candidates=sum(map(linear_candidates, tracks)))
    if path.stem.startswith('ark_egg_'):
        result['sorted_height_at_256'] = shelf_height(tiles.values(), 256)
        trial = [egg_trial(c, side, face['uv']) for c in cubes for side, face in c['faces'].items()]
        result['trial_height_at_256'] = shelf_height(trial, 256)
    return result


if __name__ == '__main__':
    sources = [p for folder in (ROOT, ROOT.parent / 'dino-items')
               for p in sorted(folder.glob('models/*/*.bbmodel'))]
    print(json.dumps({p.stem: measure(p) for p in sources}, indent=2))
