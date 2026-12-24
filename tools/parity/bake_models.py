#!/usr/bin/env python3
"""Turns canonical block models (JSON elements or OBJ) into the quads that CanonModel draws on 1.7.10.

Usage: tools/parity/bake_models.py <canonical checkout> <assets directory of the vanilla 1.21.1 client, for the shapes that models inherit>
Writes assets/immersiveengineering/canon/{states,models}/*.json and copies the textures they show.

A state is {"item": model or null, "display": how the item is shown in a slot and how big elsewhere, "parts": [{"when": [{property: "a|b"}], "models": [{"name", "x", "y", "uvlock"}]}]}.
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
BLOCKS += ['alloy_smelter', 'coke_oven', 'blast_furnace', 'advanced_blast_furnace', 'arc_furnace', 'assembler', 'auto_workbench', 'bottling_machine',
           'bucket_wheel', 'chunk_loader', 'crusher', 'diesel_generator', 'excavator', 'fermenter', 'lightning_rod', 'metal_press', 'mixer',
           'radio_tower', 'refinery', 'sawmill', 'shelf', 'silo', 'squeezer', 'tank']
BLOCKS += ['connector_lv', 'connector_lv_relay', 'connector_mv', 'connector_mv_relay', 'connector_hv', 'connector_hv_relay', 'connector_structural',
           'connector_redstone', 'connector_probe', 'connector_bundled', 'redstone_state_cell', 'redstone_timer', 'redstone_switchboard', 'siren',
           'breaker_switch', 'redstone_breaker', 'current_transformer', 'transformer', 'transformer_hv', 'post_transformer', 'electric_lantern',
           'floodlight']
BLOCKS += ['capacitor_lv', 'capacitor_mv', 'capacitor_hv', 'capacitor_creative', 'dynamo', 'thermoelectric_generator', 'furnace_heater',
           'blastfurnace_preheater', 'charging_station', 'wooden_barrel', 'metal_barrel', 'fluid_pump', 'fluid_placer', 'pipe_valve', 'turntable',
           'crate', 'reinforced_crate', 'workbench', 'craftingtable', 'circuit_table', 'blueprint_shelf', 'toolbox_block', 'hatch', 'sorter',
           'fluid_sorter', 'item_batcher', 'logic_unit', 'machine_interface', 'chute_iron', 'chute_steel', 'chute_aluminum', 'chute_copper',
           'electromagnet', 'tesla_coil', 'turret_gun', 'turret_chem', 'cloche', 'sample_drill', 'coresample', 'fluid_pipe', 'windmill',
           'watermill']
BLOCKS += [f'chute_colored_{colour}' for colour in ('black', 'blue', 'brown', 'cyan', 'gray', 'green', 'light_blue',
           'light_gray', 'lime', 'magenta', 'orange', 'pink', 'purple', 'red', 'white', 'yellow')]

# moving parts, which are drawn by the renderers of their blocks
DYNAMIC = ['sawblade_entity', 'arc_furnace_electrodes', 'auto_workbench_animated', 'blastfurnace_preheater_fan', 'bottling_machine_dynamic', 'bucket_wheel', 'conveyor_redstone_panel',
           'crusher_barrel_left', 'crusher_barrel_right', 'diesel_gen_fan', 'metal_press_piston', 'mixer_agitator', 'sawmill_blade', 'squeezer_piston',
           'turret_chem', 'turret_gun', 'windmill', 'watermill', 'sample_drill']

# items with a model of their own, which their renderers show in the way the model says for each place
TOOLS = ['revolver', 'drill', 'buzzsaw', 'chemthrower', 'railgun', 'shield', 'powerpack', 'fluorescent_tube', 'voltmeter']

# vanilla textures that 1.7.10 lacks -> (canonical texture to start from, its new average colour)
STAND_INS = {'minecraft:block/netherite_block': ('metal/storage_steel', (66, 61, 63)),
             'minecraft:block/calibrated_sculk_sensor_amethyst': ('metal/storage_silver', (165, 124, 214))}

# vanilla textures that 1.7.10 has -> their names there
VANILLA = {'minecraft:block/flower_pot': 'flower_pot', 'minecraft:block/dirt': 'dirt'}

# materials that name no texture, as the canonical code always replaces it
NAMED_BY_CODE = {'immersiveengineering:revolvers/revolver': 'immersiveengineering:item/revolvers/revolver'}

SIDES = ['down', 'up', 'north', 'south', 'west', 'east']


class Canon:
    def __init__(self, root, vanilla):
        self.roots = [f'{root}/src/{r}/resources/assets' for r in ('generated', 'main')]
        self.vanilla = vanilla
        self.made = {}

    def path(self, name, ending=''):
        domain, path = name.split(':') if ':' in name else ('minecraft', name)
        for root in self.roots + [self.vanilla]:
            if os.path.exists(f'{root}/{domain}/{path}{ending}'):
                return f'{root}/{domain}/{path}{ending}'

    def model(self, name):
        """The model with everything it inherits"""
        if name in self.made:
            return self.made[name]
        domain, _, path = name.rpartition(':')
        found = self.path(f'{domain or "minecraft"}:models/{path}', '.json')
        if not found:
            return {}
        with open(found) as f:
            return self.complete(json.load(f))

    def complete(self, child):
        while 'inner_model' in child:
            inner = child.pop('inner_model')
            mirrored = child.get('mirrored', False) != (child['loader'] == 'immersiveengineering:mirror')
            child = {**child, **inner, 'mirrored': mirrored, 'textures': {**child.get('textures', {}), **inner.get('textures', {})}}
        parent = self.model(child['parent']) if 'parent' in child else {}
        return {**parent, **child, 'textures': {**parent.get('textures', {}), **child.get('textures', {})}}


def texture(model, name):
    for _ in range(9):
        if not name.startswith('#'):
            break
        name = model['textures'].get(name[1:], 'minecraft:missingno')
    name = name if ':' in name else 'minecraft:' + name
    return NAMED_BY_CODE.get(name, name)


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
                # faces with more corners fall apart into several ones
                for i in range(1, len(points) - 1, 2):
                    quad = points[:1] + points[i:i + 3]
                    quad += quad[-1:] * (4 - len(quad))
                    # the soil of the cloche takes the texture of what is in it
                    parts.setdefault('farmland' if material == 'farmland' else part, []).append((use(texture(model, materials[material])), quad))
    # Only now, as a face may come before its vertices
    for faces in parts.values():
        for i, (icon, points) in enumerate(faces):
            faces[i] = [icon, -1, -1, 1]
            for p in points:
                uv = uvs[p[1] - 1 if p[1] > 0 else p[1]] if len(p) > 1 and p[1] else (0, 0)
                faces[i] += list(vertices[p[0] - 1 if p[0] > 0 else p[0]]) + [uv[0], 1 - uv[1]]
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

    if 'children' in model:
        # What is see-through goes to the part "glass"
        parts = {}
        for child, inner in model['children'].items():
            inner = canon.complete(inner)
            quads_of = obj(canon, inner, use) if 'obj' in inner.get('loader', '') else elements(inner, use)
            for part, quads in quads_of.items():
                parts.setdefault('glass' if child == 'translucent' else part, []).extend(quads)
        return {'textures': used, 'parts': {k: [[number(n) for n in q] for q in v] for k, v in parts.items()}}
    parts = obj(canon, model, use) if 'obj' in model.get('loader', '') else elements(model, use)
    if model.get('mirrored'):
        parts = {part: [mirror(quad) for quad in quads] for part, quads in parts.items()}
    if 'split_parts' in model:
        parts = split(parts, [tuple(cell) for cell in model['split_parts']])
    return {'textures': used, 'parts': {k: [[number(n) for n in q] for q in v] for k, v in parts.items()}}


def mirror(quad):
    """From left to right, with the corners in reverse order to keep the outside"""
    points = [quad[4 + 5 * i:9 + 5 * i] for i in range(4)]
    return quad[:4] + [c for x, y, z, u, v in reversed(points) for c in (1 - x, y, z, u, v)]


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


def side_texture(model, side, config):
    vertical, kind = side in ('down', 'up'), model['type']
    if kind == 'vertical' and not vertical:
        return f"{model['base_name']}_side"
    name = 'side' if kind == 'all_same_texture' or not vertical else side if kind == 'side_top_bottom' else 'up'
    return f"{model['base_name']}_{name}_{config}"


def side_model(canon, name, model, sides):
    """A whole block with the textures of the given sides, or a part of it"""
    canon.made[name] = {**model, 'textures': {side: side_texture(model, side, config) for side, config in sides.items()},
                        'elements': [{'from': [0, 0, 0], 'to': [16, 16, 16], 'faces': {side: {'texture': f'#{side}', 'cullface': side} for side in sides}}]}
    return name


def side_parts(canon, name, model, when, models):
    """The sides of a block that can be set to none, in or out, each of them a part with a model of its own"""
    parts = []
    for side in SIDES:
        for config in ('none', 'in', 'out'):
            own = f'{short(name)}_{side}_{config}'
            models[own] = side_model(canon, own, model, {side: config})
            parts.append({'when': [{**when, side: config}], 'models': [{'name': own}]})
    return parts


def state(canon, block, models):
    """The conditions and models of a block; adds the canonical names of its models to models"""
    with open(canon.path(f'immersiveengineering:blockstates/{block}', '.json')) as f:
        data = json.load(f)

    def applied(value):
        found = []
        for m in value if isinstance(value, list) else [value]:
            models[short(m['model'])] = m['model']
            # the loader of OBJ models does not know uvlock
            keys = ('x', 'y') if 'obj' in canon.model(m['model']).get('loader', '') else ('x', 'y', 'uvlock')
            found.append({'name': short(m['model']), **{k: m[k] for k in keys if m.get(k)}})
        return found

    parts = []
    for when, value in data.get('variants', {}).items():
        when = dict(pair.split('=') for pair in when.split(',') if pair)
        model = canon.model(value['model']) if isinstance(value, dict) else {}
        if model.get('loader') == 'immersiveengineering:conf_sides':
            parts += side_parts(canon, value['model'], model, when, models)
        else:
            parts.append({'when': [when], 'models': applied(value)})
    for part in data.get('multipart', []):
        when = part.get('when', {})
        parts.append({'when': when['OR'] if 'OR' in when else [when], 'models': applied(part['apply'])})
    out = {'item': None, 'parts': parts}
    item = canon.model(f'immersiveengineering:item/{block.removesuffix("_block")}')
    if item.get('loader') == 'immersiveengineering:conf_sides':
        name = f'{block}_item'
        out['item'], models[name] = name, side_model(canon, name, item, {side: 'none' for side in SIDES})
        out['display'] = {'gui': {'translation': [0] * 3, 'rotation': [30, 225, 0], 'scale': [.625] * 3}, 'ground': .25, 'third_person': .375, 'first_person': .4}
    elif 'elements' in item or 'obj' in item.get('loader', '') or 'children' in item:
        block = block.removesuffix('_block')
        with open(canon.path(f'immersiveengineering:models/item/{block}', '.json')) as f:
            own = json.load(f)
        name = own['parent'] if set(own) <= {'parent', 'display'} and 'parent' in own else f'immersiveengineering:item/{block}'
        out['item'] = short(name)
        models[short(name)] = name
        display = item.get('display', {})
        size = lambda place: round(display.get(place, {}).get('scale', [1])[0], 4)
        gui = display.get('gui', {})
        numbers = lambda key, default: [round(number, 4) + 0. for number in gui.get(key, default)]
        out['display'] = {'gui': {'translation': numbers('translation', [0] * 3), 'rotation': numbers('rotation', [0] * 3), 'scale': numbers('scale', [1] * 3)},
                          'ground': size('ground'), 'third_person': size('thirdperson_righthand'), 'first_person': size('firstperson_righthand')}
    return out


# the connector of each kind of feedthrough insulator, and where its texture shows the end of the hole through the wall
FEEDTHROUGHS = {'lv': (0, 4, 8, 12), 'mv': (0, 4, 8, 12), 'hv': (0, 4, 8, 12), 'redstone': (3, 8, 11, 16)}


def feedthrough_state(canon, models):
    """The two connectors of a feedthrough insulator, which the canonical mod makes in its code"""
    parts = []
    for kind in FEEDTHROUGHS:
        for part in state(canon, f'connector_{kind}', models)['parts']:
            parts.append({'when': [{'wire': kind, **when} for when in part['when']],
                          'models': [{**model, 'name': f'feedthrough_{kind}'} for model in part['models']]})
    return {'item': None, 'parts': parts}


def feedthrough_model(connector, kind):
    u0, v0, u1, v1 = (number(n / 16) for n in FEEDTHROUGHS[kind])
    corners = ((.75, .75, u0, v0), (.75, .25, u0, v1), (.25, .25, u1, v1), (.25, .75, u1, v0))
    parts = {name: quads for name, quads in connector['parts'].items() if name != 'io_out'}
    parts['hole'] = [[0, -1, -1, 1] + [c for x, z, u, v in corners for c in (x, .001, z, u, v)]]
    return {'textures': connector['textures'], 'parts': parts}


def display(places):
    """How an item is moved, turned and scaled where it is shown. There is no left hand."""
    return {place: {key: [round(n, 4) + 0. for n in values] for key, values in how.items() if key != 'right_rotation' or any(map(bool, values))}
            for place, how in places.items() if 'left' not in place}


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
    write(f'{out}/states/feedthrough.json', feedthrough_state(canon, models))
    models.update({f'dynamic_{name}': f'immersiveengineering:dynamic/{name}' for name in DYNAMIC})
    models.update({f'tool_{name}': f'immersiveengineering:item/{name}' for name in TOOLS})
    for name, theirs in sorted(models.items()):
        baked = bake(canon, theirs)
        if name.startswith('tool_'):
            # The banners on the powerpack have textures that only the game knows
            of_game = [i for i, tex in enumerate(baked['textures']) if tex.startswith('minecraft:entity/')]
            baked['parts'] = {part: [[q[0] - sum(i < q[0] for i in of_game)] + q[1:] for q in quads if q[0] not in of_game]
                              for part, quads in baked['parts'].items()}
            baked['textures'] = [tex for i, tex in enumerate(baked['textures']) if i not in of_game]
            baked['display'] = display(canon.model(theirs)['display'])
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
            source = canon.path(f'{domain}:textures/{tex.partition(":")[2]}.png')
            target = f'{import_items.OURS}/textures/blocks/{path}.png'
            os.makedirs(os.path.dirname(target), exist_ok=True)
            if not source:
                sys.exit(f'{name}: {tex} is missing')
            textures.copy(source, target)
            height = textures.make_square(target)
            if height < 1:
                for quad in (q for part in baked['parts'].values() for q in part if q[0] == len(names)):
                    quad[8::5] = [number(v * height) for v in quad[8::5]]
            names.append('immersiveengineering:' + path)
        baked['textures'] = names
        write(f'{out}/models/{name}.json', baked)
        for kind in FEEDTHROUGHS:
            if name == f'connector_connector_{kind}':
                write(f'{out}/models/feedthrough_{kind}.json', feedthrough_model(baked, kind))
    write(f'{out}/index.json', {'states': sorted(blocks + ['feedthrough']), 'models': sorted([*models, *(f'feedthrough_{kind}' for kind in FEEDTHROUGHS)])})


def write(path, data):
    with open(path, 'w') as f:
        f.write(json.dumps(data, separators=(',', ':')) + '\n')


if __name__ == '__main__':
    main(*sys.argv[1:])
