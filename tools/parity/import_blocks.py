#!/usr/bin/env python3
"""Copies textures, names and recipe ids of canonical blocks into the 1.7.10 assets.

Usage: tools/parity/import_blocks.py <canonical checkout>
Needs Pillow. Safe to run again: existing lang keys are left alone.
"""
import glob
import json
import os
import re
import sys

from PIL import Image

import import_items
import textures

BLOCKS = {}  # canonical id -> (our block, metadata, lang key)
TEXTURES = set()  # canonical textures below textures/block, with * for the numbers of variants
REPLACED = {'metalDeco2_sheetMetalLead': 'metal/sheetmetal_lead'}  # old file name in textures/blocks -> canonical texture that it now shows


def camel(name):
    return re.sub(r'_(.)', lambda x: x[1].upper(), name)


def add(block, subs, texture=None, key='{}'):
    """subs: canonical id for each metadata; the lang key is ours and follows from the id"""
    for meta, sub in enumerate(subs):
        if sub:
            cid, name = sub if isinstance(sub, tuple) else (sub, camel(sub))
            BLOCKS[cid] = (block, meta, f'tile.ImmersiveEngineering.{block}.{key.format(name)}.name')
            if texture:
                TEXTURES.add(texture.format(cid))


METALS = ['copper', 'aluminum', 'lead', 'silver', 'nickel', 'constantan', 'electrum', 'steel', 'uranium']
ORES = ['aluminum', 'lead', 'silver', 'nickel', 'uranium']
SINGLES = {}  # canonical id -> our block, for those with a block of their own
DYES = ['white', 'orange', 'magenta', 'light_blue', 'yellow', 'lime', 'pink', 'gray', 'light_gray', 'cyan', 'purple', 'blue', 'brown', 'green', 'red', 'black']
OUR_DYES = ['white', 'orange', 'magenta', 'lightBlue', 'yellow', 'lime', 'pink', 'gray', 'silver', 'cyan', 'purple', 'blue', 'brown', 'green', 'red', 'black']
SHEETS = ['copper', 'constantan', 'electrum', 'gold', 'nickel', 'silver', 'uranium']

add('ore', [None] + [(f'ore_{m}', m.capitalize()) for m in ORES], 'metal/{}')
add('deepslateOre', [(f'deepslate_ore_{m}', m.capitalize()) for m in ORES], 'metal/{}')
add('rawStorage', [(f'raw_block_{m}', m.capitalize()) for m in ORES])
TEXTURES.update(f'metal/raw_{m}' for m in ORES)
add('storage', [None] + [(f'storage_{m}', m.capitalize()) for m in METALS[1:]])
add('storageSlab', [None] + [(f'slab_storage_{m}', m.capitalize()) for m in METALS[1:]])
TEXTURES.update(['metal/storage_uranium_top', 'metal/storage_uranium_side'])

BRICKS = ['slag_brick', 'clinker_brick', 'hempcrete_brick', 'hempcrete_brick_cracked', 'hempcrete_chiseled', 'concrete_brick',
          'concrete_brick_cracked', 'concrete_chiseled', 'concrete_leaded', 'concrete_reinforced', 'concrete_reinforced_tile']
add('stoneBricks', BRICKS)
for b in BRICKS:
    if b in ('slag_brick', 'clinker_brick', 'hempcrete_brick', 'concrete_brick'):
        TEXTURES.add(f'stone_decoration/{b}/{b}*')
    else:
        TEXTURES.add(f'stone_decoration/{b}')
for b in ('slag_brick', 'clinker_brick'):
    TEXTURES.update([f'stone_decoration/{b}/{b}_top*', f'stone_decoration/{b}/{b}_wall*'])
TEXTURES.add('stone_decoration/concrete_leaded_wall_top')
TEXTURES.update(f'stone_decoration/{b}/{b}*' for b in ('hempcrete', 'concrete', 'concrete_tile', 'slag_gravel', 'grit_sand'))
TEXTURES.update(f'stone_decoration/clinker_brick/clinker_brick_sill_side_{d}' for d in ('up', 'down'))
add('stonePillars', ['hempcrete_pillar', 'concrete_pillar'], 'stone_decoration/{}')
add('clinkerBrick', [('clinker_brick_sill', 'sill'), None, ('clinker_brick_quoin', 'quoin')])
add('falling', ['slag_gravel', 'grit_sand'])
add('stoneGlass', ['slag_glass', 'duroplast'], 'stone_decoration/{}')
add('sheetmetal', [(f'sheetmetal_{m}', m.capitalize()) for m in SHEETS], 'metal/{}')
add('sheetmetalColored', [(f'sheetmetal_colored_{d}', o) for d, o in zip(DYES, OUR_DYES)])
TEXTURES.update(f'metal/sheetmetal_{d}' for d in DYES)
add('scaffolding', [('steel_scaffolding_grate_top', 'steelGrate'), ('alu_scaffolding_grate_top', 'aluminumGrate')])
for m in ('steel', 'aluminum'):
    TEXTURES.update([f'metal_decoration/{m}_scaffolding', f'metal_decoration/{m}_scaffolding_top_grate_top'])
add('coilBlock', [('coil_lv', 'lv'), ('coil_mv', 'mv'), ('coil_hv', 'hv')])
TEXTURES.update(f'metal_decoration/coil_{v}_{s}' for v in ('lv', 'mv', 'hv') for s in ('top', 'side'))
add('metalEngineering', ['resonanz_engineering'], 'metal_decoration/{}')
add('woodenEngineering', ['basic_engineering', 'fiberboard'], 'wooden_decoration/{}')

add('stoneSlab', [('slab_' + c, o) for c, o in (
    ('hempcrete', 'hempcrete'), ('concrete', 'concrete'), ('concrete_tile', 'concreteTile'), ('slag_brick', 'slagBrick'),
    ('clinker_brick', 'clinkerBrick'), ('hempcrete_brick', 'hempcreteBrick'), ('concrete_brick', 'concreteBrick'),
    ('concrete_leaded', 'concreteLeaded'), ('concrete_reinforced', 'concreteReinforced'), ('concrete_reinforced_tile', 'concreteReinforcedTile'),
    ('cokebrick', 'cokeBrick'), ('blastbrick', 'blastBrick'), ('blastbrick_reinforced', 'blastBrickReinforced'), ('coke', 'coalCoke'),
    ('alloybrick', 'alloyBrick'))])
add('glassSlab', [('slab_insulating_glass', 'insulatingGlass')])
add('sheetmetalSlab', [(f'slab_sheetmetal_{m}', m.capitalize()) for m in SHEETS + ['iron', 'aluminum', 'lead', 'steel']])
add('sheetmetalColoredSlab', [(f'slab_sheetmetal_colored_{d}', o) for d, o in zip(DYES, OUR_DYES)])
add('treatedWoodSlab', [('slab_treated_wood_horizontal', '0'), ('slab_treated_wood_vertical', '1'), ('slab_treated_wood_packaged', '2')])
SCAFFOLDS = ['steel_scaffolding_standard', 'steel_scaffolding_wooden_top', 'steel_scaffolding_grate_top',
             'alu_scaffolding_standard', 'alu_scaffolding_wooden_top', 'alu_scaffolding_grate_top']
OUR_SCAFFOLDS = ['steel', 'steelWooden', 'steelGrate', 'aluminum', 'aluminumWooden', 'aluminumGrate']
add('scaffoldingSlab', [('slab_' + c, o) for c, o in zip(SCAFFOLDS, OUR_SCAFFOLDS)])
STAIRS = dict(zip(SCAFFOLDS, ('scaffoldingStairs_' + o for o in OUR_SCAFFOLDS)))
STAIRS.update((b, camel(b) + 'Stairs') for b in ('slag_brick', 'clinker_brick', 'hempcrete', 'hempcrete_brick', 'concrete_brick', 'concrete_leaded'))
for c, o in STAIRS.items():
    BLOCKS['stairs_' + c] = (o, 0, f'tile.ImmersiveEngineering.{o}.name')
add('wall', [(f'wall_{b}', camel(b)) for b in ('slag_brick', 'clinker_brick', 'hempcrete', 'hempcrete_brick', 'concrete', 'concrete_brick', 'concrete_tile', 'concrete_leaded')])

for ours, theirs in (('treated', 'treated'), ('steel', 'steel'), ('aluminum', 'alu')):
    for shape in ('post', 'wallmount', 'catwalk', 'catwalk_stairs', 'window', 'fence_gate'):
        SINGLES[f'{theirs}_{shape}'] = f'{ours}{camel("_" + shape)}'
for b in ('reinforced_window', 'treated_door', 'treated_door_framed', 'steel_door', 'treated_trapdoor', 'treated_trapdoor_framed', 'steel_trapdoor',
          'lantern', 'cagelamp', 'concrete_sprayed', 'concrete_sheet', 'concrete_quarter', 'concrete_three_quarter', 'sawdust', 'cushion',
          'strip_curtain', 'gunpowder_barrel', 'potted_hemp', 'razor_wire'):
    SINGLES[b] = camel(b)
SINGLES.update(metal_ladder_none='metalLadder', metal_ladder_steel='metalLadderSteel', metal_ladder_alu='metalLadderAluminum')
for c, o in SINGLES.items():
    BLOCKS[c] = (o, 0, f'tile.ImmersiveEngineering.{o}.{c}.name')
BLOCKS['strip_curtain'] = ('stripCurtain', 0, 'tile.ImmersiveEngineering.stripCurtain.stripCurtain.name')
SIGN_ICONS = ['attention', 'magnet', 'cold', 'electric', 'hot', 'fire', 'falling', 'sound', 'ear_defenders', 'cat', 'villager',
              'turret', 'creeper', 'shrieker', 'warden', 'arrow_up', 'arrow_down', 'arrow_left', 'arrow_right',
              'arrow_double_up', 'arrow_double_down', 'arrow_double_left', 'arrow_double_right']
add('warningSign', [(f'warning_sign_{i}', i) for i in SIGN_ICONS])
# signs are items of their own: canonical name of the material -> ours
for theirs, ours in (('treated_wood', 'treated'), ('steel', 'steel'), ('aluminum', 'aluminum')):
    BLOCKS[f'{theirs}_sign'] = (f'{ours}Sign', 0, f'item.ImmersiveEngineering.{ours}Sign.name')
    BLOCKS[f'{theirs}_hanging_sign'] = (f'{ours}HangingSign', 0, f'item.ImmersiveEngineering.{ours}HangingSign.name')
ITEM_ICONS = [f'door_{d}' for d in ('treated', 'treated_framed', 'steel')] + [f'sign_{m}{h}' for m in ('treated', 'steel', 'aluminum') for h in ('', '_hanging')]


def quoins(source, target):
    """The canonical quoin is two layers; one texture per facing and side saves the second one here."""
    brick = Image.open(f'{source}/clinker_brick0.png').convert('RGBA')
    sides = ['down', 'up', 'north', 'south', 'west', 'east']
    for facing in ('north', 'south', 'west', 'east'):
        with open(f'{source}/../../../../models/block/clinker_brick_quoin_{facing}.json') as f:
            layers = json.load(f)['textures']
        for i, side in enumerate(sides):
            image = brick.copy()
            overlay = Image.open(f'{source}/{os.path.basename(layers[side + "_overlay"])}.png').convert('RGBA')
            image.alpha_composite(overlay)
            image.save(f'{target}/quoin_{facing}_{i}.png')


def main(canon):
    res = f'{canon}/src/main/resources/assets/immersiveengineering'
    source, target = f'{res}/textures/block', f'{import_items.OURS}/textures/blocks'
    for texture in sorted(TEXTURES):
        files = glob.glob(f'{source}/{texture.replace("*", "[0-9]")}.png')
        assert files, texture
        for path in files:
            out = f'{target}/{os.path.relpath(path, source)}'
            os.makedirs(os.path.dirname(out), exist_ok=True)
            textures.copy(path, out)
            if os.path.exists(path + '.mcmeta'):
                textures.shutil.copyfile(path + '.mcmeta', out + '.mcmeta')
    for old, texture in REPLACED.items():
        textures.copy(f'{source}/{texture}.png', f'{target}/{old}.png')
    for icon in ITEM_ICONS + ['tool_screwdriver']:
        textures.copy(f'{res}/textures/item/{icon}.png', f'{import_items.OURS}/textures/items/{icon}.png')
    for folder in ('signs', 'signs/hanging'):
        os.makedirs(f'{import_items.OURS}/textures/entity/{folder}', exist_ok=True)
        for path in glob.glob(f'{res}/textures/entity/{folder}/*.png'):
            textures.copy(path, f'{import_items.OURS}/textures/entity/{folder}/{os.path.basename(path)}')
    quoins(f'{source}/stone_decoration/clinker_brick', f'{target}/stone_decoration/clinker_brick')

    path = f'{import_items.OURS}/canon/names.json'
    with open(path, encoding='utf-8') as f:
        ids = json.load(f)
    for cid, (block, meta, _) in BLOCKS.items():
        ids['items'][f'immersiveengineering:{cid}'] = f'ImmersiveEngineering:{block}:{meta}'
    ids['items']['immersiveengineering:screwdriver'] = 'ImmersiveEngineering:tool:4'
    ids['items'] = dict(sorted(ids['items'].items()))
    with open(path, 'w', encoding='utf-8') as f:
        f.write(json.dumps(ids, indent='\t', ensure_ascii=False) + '\n')

    import_items.add_names(canon, res, [(key, f'block.immersiveengineering.{cid}') for cid, (_, _, key) in BLOCKS.items() if cid != 'potted_hemp']
                           + [('item.ImmersiveEngineering.tool.screwdriver.name', 'item.immersiveengineering.screwdriver'),
                              ('desc.ImmersiveEngineering.info.colour', 'desc.immersiveengineering.info.colour'),
                              ('chat.ImmersiveEngineering.info.rsControl.strongSignal.true', 'chat.immersiveengineering.info.rsControl.strongSignal.true'),
                              ('chat.ImmersiveEngineering.info.rsControl.strongSignal.false', 'chat.immersiveengineering.info.rsControl.strongSignal.false'),
                              ('chat.ImmersiveEngineering.info.light_level', 'chat.immersiveengineering.info.light_level'), ('death.attack.ieRazorWire', 'death.attack.ieRazorWire'), ('death.attack.ieRazorShock', 'death.attack.ieRazorShock')])


if __name__ == '__main__':
    main(sys.argv[1])
