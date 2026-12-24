#!/usr/bin/env python3
"""Copies textures and names of simple canonical items into the 1.7.10 assets.

Usage: tools/parity/import_items.py <canonical checkout>
Needs Pillow. Safe to run again: existing lang keys are left alone.
"""
import json
import os
import re
import shutil
import sys

from PIL import Image

import textures

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..')
OURS = os.path.join(ROOT, 'src/main/resources/assets/immersiveengineering')
LANGS = ['de_DE', 'en_US', 'es_ES', 'fr_FR', 'ja_JP', 'ru_RU', 'zh_CN']

# canonical id -> (our item, our sub name, canonical texture)
ITEMS = {}
for m in ('uranium',):
    for kind in ('ingot', 'dust', 'nugget', 'plate'):
        ITEMS[f'{kind}_{m}'] = ('metal', kind + m.capitalize(), f'metal_{kind}_{m}')
for m in ('aluminum', 'lead', 'silver', 'nickel', 'uranium'):
    ITEMS[f'raw_{m}'] = ('metal', 'raw' + m.capitalize(), f'metal_raw_{m}')
ITEMS['dust_steel'] = ('metal', 'dustSteel', 'metal_dust_steel')
ITEMS['plate_gold'] = ('metal', 'plateGold', 'metal_plate_gold')
ITEMS['plate_hop_graphite'] = ('metal', 'plateHOPGraphite', 'material_plate_hop_graphite')
for i in ('circuit_board', 'component_electronic', 'component_electronic_adv', 'dust_saltpeter', 'dust_sulfur', 'dust_wood',
          'electron_tube', 'ersatz_leather', 'light_bulb', 'plate_duroplast',
          'wire_copper', 'wire_electrum', 'wire_aluminum', 'wire_steel', 'wire_lead'):
    ITEMS[i] = ('material', re.sub(r'_(.)', lambda x: x[1].upper(), i), 'material_' + i)
for i in ('bullet_casing', 'packing_4', 'packing_9', 'unpacking', 'wire'):
    ITEMS['mold_' + i] = ('mold', re.sub(r'_(.)', lambda x: x[1].upper(), i), 'mold_' + i)
ITEMS['nugget_netherite'] = ('metal', 'nuggetNetherite', 'metal_nugget_netherite')
ITEMS['stick_netherite'] = ('material', 'stickNetherite', 'material_stick_netherite')
ITEMS['fertilizer'] = ('fertilizer', None, 'fertilizer')

# canonical fluid -> (sub name, texture)
FLUIDS = {
    'concrete': ('Concrete', 'concrete'),
    'herbicide': ('Herbicide', 'herbicide'),
    'redstone_acid': ('RedstoneAcid', 'redstone_acid'),
    'acetaldehyde': ('Acetaldehyde', 'acetaldehyde'),
    'phenolic_resin': ('PhenolicResin', 'resin'),
    'high_power_biodiesel': ('HighPowerBiodiesel', 'biodiesel'),
}


def bucket_icon(tex, fluid):
    """The canonical buckets are drawn at runtime from a mask; here the mask is where two canonical buckets differ."""
    a, b = (Image.open(f'{tex}/item/fluid_containers_bucket_{n}.png').convert('RGBA') for n in ('creosote', 'ethanol'))
    still = Image.open(f'{tex}/block/fluid/{fluid}_still.png').convert('RGBA')
    out = a.copy()
    for x in range(a.width):
        for y in range(a.height):
            if a.getpixel((x, y)) != b.getpixel((x, y)):
                r, g, bl, _ = still.getpixel((x, y))
                out.putpixel((x, y), (r, g, bl, 255))
    return out


def main(canon):
    res = f'{canon}/src/main/resources/assets/immersiveengineering'
    tex = f'{res}/textures'
    items, blocks = f'{OURS}/textures/items', f'{OURS}/textures/blocks/fluid'
    for item, sub, texture in ITEMS.values():
        textures.copy(f'{tex}/item/{texture}.png', f'{items}/{item}_{sub}.png' if sub else f'{items}/{item}.png')
    for sub, texture in FLUIDS.values():
        bucket_icon(tex, texture).save(f'{items}/fluidContainers_bucket{sub}.png')
        for state in ('still', 'flow'):
            for ext in ('.png', '.png.mcmeta'):
                target = f'{blocks}/{texture}_{state}{ext}'
                if not os.path.exists(target):
                    copy = textures.copy if ext == '.png' else shutil.copyfile
                    copy(f'{tex}/block/fluid/{texture}_{state}{ext}', target)
    add_names(canon, res, list(lang_keys()))


def add_names(canon, res, keys):
    """Adds the (our key, canonical key) pairs that a language file lacks, in English where canon has no translation"""
    english = names(canon, res, 'en_US')
    for lang in LANGS:
        path = f'{OURS}/lang/{lang}.lang'
        with open(path, encoding='utf-8', newline='') as f:
            text = f.read()
        nl = '\r\n' if '\r\n' in text else '\n'
        known = {line.split('=')[0] for line in text.splitlines()}
        local = names(canon, res, lang)
        add = [f'{k}={local.get(c) or english[c]}' for k, c in keys if k not in known]
        if add:
            with open(path, 'w', encoding='utf-8', newline='') as f:
                f.write(text.rstrip('\r\n') + nl + nl + nl.join(add) + nl)


def lang_keys():
    for cid, (item, sub, _) in ITEMS.items():
        yield 'item.ImmersiveEngineering.' + item + (f'.{sub}' if sub else '') + '.name', f'item.immersiveengineering.{cid}'
    for cid, (sub, _) in FLUIDS.items():
        yield f'item.ImmersiveEngineering.fluidContainers.bucket{sub}.name', f'item.immersiveengineering.{cid}_bucket'
        yield f'fluid.{cid}', f'fluid.immersiveengineering.{cid}'


def names(canon, res, lang):
    for path in (f'{res}/lang/{lang.lower()}.json', f'{canon}/src/generated/resources/assets/immersiveengineering/lang/{lang.lower()}.json'):
        if os.path.exists(path):
            with open(path, encoding='utf-8') as f:
                # the English file names fluids by type, the translations by fluid
                return {k.replace('fluid_type.', 'fluid.'): v for k, v in json.load(f).items()}
    sys.exit(f'no canonical language {lang}')


if __name__ == '__main__':
    main(sys.argv[1])
