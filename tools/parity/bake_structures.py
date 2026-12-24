#!/usr/bin/env python3
"""Turns the canonical structure files of the multiblocks into what MultiblockTemplate reads on 1.7.10.

Usage: tools/parity/bake_structures.py <canonical checkout>
Writes assets/immersiveengineering/canon/structures/<name>.json: {"size": [x, y, z], "palette": [{"block": canonical name, "tag": the tag whose
blocks may be used instead, "facing"/"half"/"axis"/"sides": which way it lies}], "layers": [[row]]}. A row has one character for each block from west to
east, a space for air or the index in the palette as a letter; rows go from north to south and layers from bottom to top.
"""
import glob
import gzip
import json
import os
import re
import struct
import sys

import import_items

LETTERS = 'abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ'


class Nbt:
    """Reads the named binary tags of a file"""
    NUMBERS = {1: '>b', 2: '>h', 3: '>i', 4: '>q', 5: '>f', 6: '>d'}
    ARRAYS = {7: 1, 11: 3, 12: 4}

    def __init__(self, path):
        with gzip.open(path) as f:
            self.data = f.read()
        self.at = 0

    def root(self):
        self.number('>b')
        self.text()
        return self.value(10)

    def number(self, form):
        value, = struct.unpack_from(form, self.data, self.at)
        self.at += struct.calcsize(form)
        return value

    def text(self):
        length = self.number('>H')
        self.at += length
        return self.data[self.at - length:self.at].decode()

    def value(self, kind):
        if kind in self.NUMBERS:
            return self.number(self.NUMBERS[kind])
        if kind == 8:
            return self.text()
        if kind in self.ARRAYS or kind == 9:
            kind = self.ARRAYS.get(kind) or self.number('>b')
            return [self.value(kind) for _ in range(self.number('>i'))]
        values = {}
        while (kind := self.number('>b')) != 0:
            name = self.text()
            values[name] = self.value(kind)
        return values


def tag(name):
    """The tags that IEMultiblocks lets stand for each other"""
    path = name.partition(':')[2]
    if match := re.fullmatch(r'storage_(\w+)', path):
        return f'c:storage_blocks/{match[1]}'
    if match := re.fullmatch(r'sheetmetal_(\w+)', path):
        return f'c:sheetmetals/{match[1]}'
    if match := re.fullmatch(r'(alu|steel)_scaffolding_\w+', path):
        return f'immersiveengineering:scaffoldings/{"aluminum" if match[1] == "alu" else match[1]}'
    if match := re.fullmatch(r'(alu|steel)_fence', path):
        return f'c:fences/{"aluminum" if match[1] == "alu" else match[1]}'
    if path.startswith('slab_treated_wood'):
        return 'immersiveengineering:treated_wood_slab'
    if path.startswith('treated_wood'):
        return 'immersiveengineering:treated_wood'


def expected(state):
    name, properties = state['Name'], state.get('Properties', {})
    entry = {'block': name}
    if tag(name):
        entry['tag'] = tag(name)
    # Hoppers and sensors may face anywhere; fences may have more connections, and ours always have those to their neighbours
    if 'facing' in properties and name not in ('minecraft:hopper', 'minecraft:calibrated_sculk_sensor'):
        entry['facing'] = properties['facing']
    if 'type' in properties:
        entry['half'] = properties['type']
    if 'axis' in properties:
        entry['axis'] = properties['axis']
    if name.endswith('_catwalk'):
        entry['sides'] = [side for side in ('north', 'east', 'south', 'west') if properties[side] == 'true']
    if properties.get('multiblockslave') == 'true':
        entry['slave'] = True
    return entry


def bake(path):
    structure = Nbt(path).root()
    width, height, length = structure['size']
    palette, letters = [], {}
    layers = [[[' '] * width for _ in range(length)] for _ in range(height)]
    for block in structure['blocks']:
        state = structure['palette'][block['state']]
        if state['Name'] == 'minecraft:air':
            continue
        entry = expected(state)
        if entry not in palette:
            palette.append(entry)
        x, y, z = block['pos']
        layers[y][z][x] = LETTERS[palette.index(entry)]
    return {'size': structure['size'], 'palette': palette, 'layers': [[''.join(row) for row in layer] for layer in layers]}


def main(root):
    out = f'{import_items.OURS}/canon/structures'
    os.makedirs(out, exist_ok=True)
    for path in sorted(glob.glob(f'{root}/src/main/resources/data/immersiveengineering/structure/multiblocks/*.nbt')):
        with open(f'{out}/{os.path.basename(path)[:-4]}.json', 'w') as f:
            f.write(json.dumps(bake(path), indent='\t') + '\n')


if __name__ == '__main__':
    main(*sys.argv[1:])
