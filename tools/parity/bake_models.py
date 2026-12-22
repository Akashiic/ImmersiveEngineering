#!/usr/bin/env python3
"""Turns canonical block models (JSON elements or OBJ) into the quads that CanonModel draws on 1.7.10.

Usage: tools/parity/bake_models.py <canonical checkout> <assets directory of the vanilla 1.21.1 client, for the shapes that models inherit>
Writes assets/immersiveengineering/canon/{states,models}/*.json and copies the textures they show.

A state is {"item": model or null, "gui": its display settings, "parts": [{"when": [{property: "a|b"}], "models": [{"name", "x", "y", "uvlock"}]}]}.
All parts with a matching condition are drawn; of the models of a part, one is chosen by position.

A model is {"textures": [names], "parts": {name: [quad]}}; in a model of several blocks, the names end in "@x,y,z". A quad is [texture index, tint index or -1,
side that hides it or -1, shade by its direction (0 or 1), then x, y, z, u, v of four corners]. Lengths are in blocks.
"""
import glob
import json
import math
import os
import shutil
import sys

from PIL import Image

import import_items
import textures

# canonical blocks whose looks are baked, with every model their states show
BLOCKS = ['reinforced_window', 'metal_ladder_none', 'metal_ladder_alu', 'metal_ladder_steel', 'cagelamp', 'concrete_sprayed', 'strip_curtain',
          'lantern', 'razor_wire', 'balloon', 'treated_door', 'treated_door_framed', 'steel_door', 'treated_trapdoor', 'treated_trapdoor_framed',
          'steel_trapdoor', 'treated_fence_gate', 'steel_fence_gate', 'alu_fence_gate', 'potted_hemp', 'sawdust', 'cushion', 'gunpowder_barrel',
          'concrete_sheet', 'concrete_quarter', 'concrete_three_quarter']
for metal in ('alu', 'steel', 'treated'):
    BLOCKS += [f'{metal}_{shape}' for shape in ('catwalk', 'catwalk_stairs', 'post', 'window', 'wallmount')]

# vanilla textures that 1.7.10 lacks -> (canonical texture to start from, its new average colour)
STAND_INS = {'minecraft:block/netherite_block': ('metal/storage_steel', (66, 61, 63))}

# vanilla textures that 1.7.10 has -> their names there
VANILLA = {'minecraft:block/flower_pot': 'flower_pot', 'minecraft:block/dirt': 'dirt'}

SIDES = ['down', 'up', 'north', 'south', 'west', 'east']


class Canon:
    def __init__(self, root, vanilla):
        self.roots = [f'{root}/src/{r}/resources/assets' for r in ('generated', 'main')]
        self.vanilla = vanilla

    def path(self, name, ending=''):
        domain, path = name.split(':') if ':' in name else ('minecraft', name)
        for root in self.roots + [self.vanilla]:
            if os.path.exists(f'{root}/{domain}/{path}{ending}'):
                return f'{root}/{domain}/{path}{ending}'

    def model(self, name):
        """The model with everything it inherits"""
        domain, _, path = name.rpartition(':')
        found = self.path(f'{domain or "minecraft"}:models/{path}', '.json')
        if not found:
            return {}
        with open(found) as f:
            child = json.load(f)
        if 'inner_model' in child:
            child = {**child, **child['inner_model'], 'textures': {**child.get('textures', {}), **child['inner_model'].get('textures', {})}}
        parent = self.model(child['parent']) if 'parent' in child else {}
        return {**parent, **child, 'textures': {**parent.get('textures', {}), **child.get('textures', {})}}


def texture(model, name):
    for _ in range(9):
        if not name.startswith('#'):
            break
        name = model['textures'].get(name[1:], 'minecraft:missingno')
    return name if ':' in name else 'minecraft:' + name


def corners(side, a, b):
    """From the top left corner of the texture on, counterclockwise as seen from outside"""
    (x, y, z), (X, Y, Z) = a, b
    return {
        'down': [(x, y, Z), (x, y, z), (X, y, z), (X, y, Z)],
        'up': [(x, Y, z), (x, Y, Z), (X, Y, Z), (X, Y, z)],
        'north': [(X, Y, z), (X, y, z), (x, y, z), (x, Y, z)],
        'south': [(x, Y, Z), (x, y, Z), (X, y, Z), (X, Y, Z)],
        'west': [(x, Y, z), (x, y, z), (x, y, Z), (x, Y, Z)],
        'east': [(X, Y, Z), (X, y, Z), (X, y, z), (X, Y, z)],
    }[side]


def default_uv(side, a, b):
    (x, y, z), (X, Y, Z) = a, b
    return {
        'down': [x, 16 - Z, X, 16 - z], 'up': [x, z, X, Z], 'north': [16 - X, 16 - Y, 16 - x, 16 - y],
        'south': [x, 16 - Y, X, 16 - y], 'west': [z, 16 - Y, Z, 16 - y], 'east': [16 - Z, 16 - Y, 16 - z, 16 - y],
    }[side]


def rotate(point, rotation):
    if not rotation or not rotation['angle']:
        return point
    angle, origin = math.radians(rotation['angle']), rotation['origin']
    p = [point[i] - origin[i] for i in range(3)]
    axis = 'xyz'.index(rotation['axis'])
    i, j = [(1, 2), (2, 0), (0, 1)][axis]
    scale = 1 / math.cos(angle) if rotation.get('rescale') else 1
    p[i], p[j] = (p[i] * math.cos(angle) - p[j] * math.sin(angle)) * scale, (p[i] * math.sin(angle) + p[j] * math.cos(angle)) * scale
    return tuple(p[i] + origin[i] for i in range(3))


def elements(model, use):
    quads = []
    for element in model['elements']:
        a, b = element['from'], element['to']
        for side, face in element['faces'].items():
            u, v, U, V = face.get('uv') or default_uv(side, a, b)
            uvs = [(u, v), (u, V), (U, V), (U, v)]
            turn = face.get('rotation', 0) // 90
            uvs = [uvs[(i + turn) % 4] for i in range(4)]
            quad = [use(texture(model, face['texture'])), face.get('tintindex', -1),
                    SIDES.index(face['cullface']) if 'cullface' in face else -1, 1 if element.get('shade', True) else 0]
            for point, uv in zip(corners(side, a, b), uvs):
                quad += [c / 16 for c in rotate(tuple(point), element.get('rotation'))] + [uv[0] / 16, uv[1] / 16]
            quads.append(quad)
    return {'': quads}


def obj(canon, model, use):
    path = canon.path(model['model'])
    vertices, uvs, parts, part, material, materials = [], [], {}, '', None, {}
    with open(path) as f:
        for line in f:
            word, _, rest = line.strip().partition(' ')
            rest = rest.split()
            if word == 'mtllib':
                name = None
                with open(os.path.join(os.path.dirname(path), rest[0])) as mtl:
                    for entry in mtl.read().split('\n'):
                        entry = entry.split()
                        if entry and entry[0] == 'newmtl':
                            name = entry[1]
                        elif entry and entry[0] == 'map_Kd':
                            materials[name] = entry[1]
            elif word == 'v':
                vertices.append(tuple(map(float, rest[:3])))
            elif word == 'vt':
                uvs.append(tuple(map(float, rest[:2])))
            elif word in ('o', 'g'):
                part = rest[0] if rest else ''
            elif word == 'usemtl':
                material = rest[0]
            elif word == 'f':
                points = [[int(i) if i else 0 for i in p.split('/')] for p in rest]
                assert len(points) in (3, 4), (path, len(points))
                points += points[-1:] * (4 - len(points))
                quad = [use(texture(model, materials[material])), -1, -1, 1]
                for p in points:
                    uv = uvs[p[1] - 1 if p[1] > 0 else p[1]] if len(p) > 1 and p[1] else (0, 0)
                    quad += list(vertices[p[0] - 1 if p[0] > 0 else p[0]]) + [uv[0], 1 - uv[1]]
                parts.setdefault(part, []).append(quad)
    return parts


def number(n):
    n = round(n, 5)
    return int(n) if n == int(n) else n


def bake(canon, name):
    model = canon.model(name)
    used = []

    def use(tex):
        if tex not in used:
            used.append(tex)
        return used.index(tex)

    parts = obj(canon, model, use) if 'obj' in model.get('loader', '') else elements(model, use)
    if 'split_parts' in model:
        parts = split(parts, [tuple(cell) for cell in model['split_parts']])
    return {'textures': used, 'parts': {k: [[number(n) for n in q] for q in v] for k, v in parts.items()}}


def cut(polygon, axis, at, sign):
    """The part of a polygon on one side of a plane"""
    out = []
    for i, p in enumerate(polygon):
        q = polygon[(i + 1) % len(polygon)]
        a, b = (p[axis] - at) * sign, (q[axis] - at) * sign
        if a >= -1e-6:
            out.append(p)
        if a > 1e-6 and b < -1e-6 or a < -1e-6 and b > 1e-6:
            out.append([p[k] + (q[k] - p[k]) * a / (a - b) for k in range(5)])
    return out


def split(parts, cells):
    """Cuts the quads along the blocks and names the parts "part@x,y,z" by the block they belong to; what lies outside goes to the nearest block"""
    out = {}
    for name, quads in parts.items():
        for quad in quads:
            polygons = [([quad[4 + 5 * i:9 + 5 * i] for i in range(4)], [])]
            for axis in range(3):
                pieces = []
                for polygon, cell in polygons:
                    low, high = min(p[axis] for p in polygon), max(p[axis] for p in polygon)
                    first = math.floor(low + 1e-4)
                    last = max(first, math.ceil(high - 1e-4) - 1)
                    if high - low < 1e-4 and abs(low - round(low)) < 1e-4:
                        # On the border between two blocks: it belongs to the one that it is the outside of
                        first = last = round(low) - (1 if normal(quad)[axis] > 0 else 0)
                    for c in range(first, last + 1):
                        piece = cut(cut(polygon, axis, c, 1), axis, c + 1, -1) if first != last else polygon
                        if len(piece) > 2:
                            pieces.append((piece, cell + [c]))
                polygons = pieces
            for polygon, cell in polygons:
                nearest = min(cells, key=lambda c: sum((a - b) ** 2 for a, b in zip(c, cell)))
                key = f'{name}@{",".join(map(str, nearest))}'
                for i in range(1, len(polygon) - 1, 2):
                    points = [polygon[0], polygon[i], polygon[i + 1], polygon[min(i + 2, len(polygon) - 1)]]
                    out.setdefault(key, []).append(quad[:4] + [c for p in points for c in p])
    return out


def normal(quad):
    a, b, c = (quad[4 + 5 * i:7 + 5 * i] for i in range(3))
    u, v = [b[i] - a[i] for i in range(3)], [c[i] - b[i] for i in range(3)]
    return [u[1] * v[2] - u[2] * v[1], u[2] * v[0] - u[0] * v[2], u[0] * v[1] - u[1] * v[0]]


def short(name):
    return name.partition(':')[2].removeprefix('block/').replace('/', '_')


def state(canon, block, models):
    """The conditions and models of a block; adds the canonical names of its models to models"""
    with open(canon.path(f'immersiveengineering:blockstates/{block}', '.json')) as f:
        data = json.load(f)

    def applied(value):
        found = []
        for m in value if isinstance(value, list) else [value]:
            models[short(m['model'])] = m['model']
            found.append({'name': short(m['model']), **{k: m[k] for k in ('x', 'y', 'uvlock') if m.get(k)}})
        return found

    parts = []
    for when, value in data.get('variants', {}).items():
        parts.append({'when': [dict(pair.split('=') for pair in when.split(',') if pair)], 'models': applied(value)})
    for part in data.get('multipart', []):
        when = part.get('when', {})
        parts.append({'when': when['OR'] if 'OR' in when else [when], 'models': applied(part['apply'])})
    out = {'item': None, 'parts': parts}
    item = canon.model(f'immersiveengineering:item/{block}')
    if 'elements' in item or 'obj' in item.get('loader', ''):
        with open(canon.path(f'immersiveengineering:models/item/{block}', '.json')) as f:
            own = json.load(f)
        name = own['parent'] if set(own) <= {'parent', 'display'} and 'parent' in own else f'immersiveengineering:item/{block}'
        out['item'] = short(name)
        models[short(name)] = name
        if 'gui' in item.get('display', {}):
            out['gui'] = item['display']['gui']
    return out


def stand_in(canon, tex):
    base, colour = STAND_INS[tex]
    name = os.path.basename(tex)
    image = Image.open(canon.path(f'immersiveengineering:textures/block/{base}.png')).convert('RGB')
    average = image.resize((1, 1), Image.BOX).getpixel((0, 0))
    bands = [band.point(lambda c, f=new / old: round(c * f)) for band, new, old in zip(image.split(), colour, average)]
    Image.merge('RGB', bands).save(f'{import_items.OURS}/textures/blocks/{name}.png')
    return f'immersiveengineering:{name}'


def main(root, vanilla):
    canon = Canon(root, vanilla)
    out = f'{import_items.OURS}/canon'
    for kind in ('models', 'states'):
        shutil.rmtree(f'{out}/{kind}', ignore_errors=True)
        os.makedirs(f'{out}/{kind}')
    signs = [os.path.basename(p)[:-5] for r in canon.roots for p in sorted(glob.glob(f'{r}/immersiveengineering/blockstates/warning_sign_*.json'))]
    models = {}
    blocks = sorted(BLOCKS + signs)
    for block in blocks:
        write(f'{out}/states/{block}.json', state(canon, block, models))
    for name, theirs in sorted(models.items()):
        baked = bake(canon, theirs)
        names = []
        for tex in baked['textures']:
            domain, _, path = tex.partition(':')
            if tex in STAND_INS:
                names.append(stand_in(canon, tex))
                continue
            if tex in VANILLA:
                names.append('minecraft:' + VANILLA[tex])
                continue
            if domain != 'immersiveengineering':
                sys.exit(f'{name}: {tex} is not a texture of this mod')
            path = path.removeprefix('block/')
            source = canon.path(f'immersiveengineering:textures/block/{path}.png')
            target = f'{import_items.OURS}/textures/blocks/{path}.png'
            os.makedirs(os.path.dirname(target), exist_ok=True)
            textures.copy(source, target)
            names.append('immersiveengineering:' + path)
        baked['textures'] = names
        write(f'{out}/models/{name}.json', baked)
    write(f'{out}/index.json', {'states': blocks, 'models': sorted(models)})


def write(path, data):
    with open(path, 'w') as f:
        f.write(json.dumps(data, separators=(',', ':')) + '\n')


if __name__ == '__main__':
    main(*sys.argv[1:])
