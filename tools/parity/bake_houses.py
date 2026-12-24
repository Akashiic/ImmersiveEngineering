#!/usr/bin/env python3
"""Turns the canonical houses of the villages into what VillageHouse builds on 1.7.10.

Usage: tools/parity/bake_houses.py <canonical checkout>
Writes assets/immersiveengineering/canon/structures/houses/<biome>_<profession>.json: {"size": [x, y, z], "entrance": the block in front of the door, "front": the
side it is on, "palette": [{"blocks": [name in this game, else what to use without Et Futurum], "kind": how its metadata is found, "facing"/"axis"/...: which
way it lies}], "layers": [[row]]}. A row has one character for each block from west to east, a space for air; rows go from north to south and layers from
bottom to top.
"""
import glob
import json
import os
import re
import sys

import import_items
from bake_structures import Nbt

LETTERS = 'abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789!#$%&()*+,-./:;<=>?@'
COLOURS = 'white orange magenta light_blue yellow lime pink gray light_gray cyan purple blue brown green red black'.split()
WOODS = 'oak spruce birch jungle acacia dark_oak'.split()
# The names in this game of what names.json does not have, as these have no item or no metadata there
OWN = {
    'cut_sandstone': ['minecraft:sandstone:2'],
    'chiseled_sandstone': ['minecraft:sandstone:1'],
    'smooth_sandstone': ['etfuturum:smooth_sandstone', 'minecraft:sandstone:2'],
    'smooth_sandstone_stairs': ['etfuturum:smooth_sandstone_stairs', 'minecraft:sandstone_stairs'],
    'smooth_sandstone_slab': ['etfuturum:smooth_sandstone_slab', 'minecraft:stone_slab:1'],
    'brick_stairs': ['minecraft:brick_stairs'],
    'brick_slab': ['minecraft:stone_slab:4'],
    'brick_wall': ['etfuturum:stone_wall:3', 'minecraft:cobblestone_wall'],
    'cobblestone_stairs': ['minecraft:stone_stairs'],
    'cobblestone_wall': ['minecraft:cobblestone_wall'],
    'mossy_cobblestone': ['minecraft:mossy_cobblestone'],
    'ladder': ['minecraft:ladder'],
    'snow': ['minecraft:snow_layer'],
    'potted_cactus': ['minecraft:flower_pot'],
    'dirt_path': ['etfuturum:grass_path', 'minecraft:gravel'],
    # There is no campfire
    'campfire': ['minecraft:coal_block'],
    'oak_door': ['minecraft:wooden_door'],
}


def candidates(name):
    space, _, path = name.partition(':')
    if space == 'minecraft':
        if path in OWN:
            return OWN[path]
        if match := re.fullmatch(r'(\w+)_wool', path):
            return [f'minecraft:wool:{COLOURS.index(match[1])}']
        if match := re.fullmatch(r'(\w+)_terracotta', path):
            return [f'minecraft:stained_hardened_clay:{COLOURS.index(match[1])}']
        if match := re.fullmatch(r'(\w+)_bed', path):
            return [f'etfuturum:{path}', 'minecraft:bed']
        if match := re.fullmatch(r'(\w+)_door', path):
            return [f'etfuturum:door_{match[1]}', 'minecraft:wooden_door']
        if match := re.fullmatch(r'(\w+)_trapdoor', path):
            return [f'etfuturum:trapdoor_{match[1]}', 'minecraft:trapdoor']
        if match := re.fullmatch(r'(\w+)_button', path):
            return [f'etfuturum:button_{match[1]}', 'minecraft:wooden_button']
        if match := re.fullmatch(r'(\w+)_fence', path):
            return [f'etfuturum:fence_{match[1]}', 'minecraft:fence']
        if match := re.fullmatch(r'stripped_(\w+)_(?:log|wood)', path):
            return [NAMES[name], f'minecraft:planks:{WOODS.index(match[1])}']
    if path == 'shader_banner':
        return ['ImmersiveEngineering:shaderBanner']
    return [NAMES[name]]


def kind(path):
    for end in ('stairs', 'trapdoor', 'door', 'button', 'bed', 'ladder', 'lantern'):
        if path.endswith(end) or path.startswith(end + '_'):
            return end
    if path.startswith('slab_') or path.endswith('_slab'):
        return 'slab'
    if path.endswith('_log') or path.endswith('_wood') and path.startswith('stripped'):
        return 'log'
    if path in ('craftingtable', 'circuit_table', 'workbench', 'turntable'):
        return 'device'
    return {'crate': 'crate', 'shader_banner': 'banner', 'potted_cactus': 'cactus'}.get(path)


def entry(state):
    properties = state.get('Properties', {})
    result = {'blocks': candidates(state['Name'])}
    if found := kind(state['Name'].partition(':')[2]):
        result['kind'] = found
        for key in ('facing', 'axis', 'half', 'type', 'part', 'rotation'):
            if key in properties:
                result[key] = properties[key]
        for key in ('open', 'multiblockslave'):
            if properties.get(key) == 'true':
                result[key] = True
        if properties.get('hinge') == 'right':
            result['right'] = True
    return result


def parse(text):
    """A state written as minecraft:stairs[facing=east,half=bottom]"""
    name, _, properties = text.rstrip(']').partition('[')
    return {'Name': name, 'Properties': dict(p.split('=') for p in properties.split(',') if p)}


def bake(path):
    structure = Nbt(path).root()
    width, height, length = structure['size']
    palette = []
    layers = [[[' '] * width for _ in range(length)] for _ in range(height)]
    for block in structure['blocks']:
        x, y, z = block['pos']
        state = structure['palette'][block['state']]
        if state['Name'] == 'minecraft:jigsaw':
            entrance, front = [x, y, z], state['Properties']['orientation'].partition('_')[0]
            state = parse(block['nbt']['final_state'])
        if state['Name'] in ('minecraft:air', 'minecraft:structure_void'):
            continue
        found = entry(state)
        if found not in palette:
            palette.append(found)
        layers[y][z][x] = LETTERS[palette.index(found)]
    return {'size': structure['size'], 'entrance': entrance, 'front': front, 'palette': palette,
            'layers': [[''.join(row) for row in layer] for layer in layers]}


def main(root):
    out = f'{import_items.OURS}/canon/structures/houses'
    os.makedirs(out, exist_ok=True)
    for path in sorted(glob.glob(f'{root}/src/main/resources/data/immersiveengineering/structure/village/houses/*.nbt')):
        with open(f'{out}/{os.path.basename(path)[:-4]}.json', 'w') as f:
            f.write(json.dumps(bake(path), indent='\t') + '\n')


if __name__ == '__main__':
    with open(f'{import_items.OURS}/canon/names.json') as names:
        NAMES = json.load(names)['items']
    main(*sys.argv[1:])
