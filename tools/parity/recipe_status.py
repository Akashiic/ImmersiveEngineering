#!/usr/bin/env python3
"""Updates the recipe rows of the ledger from what the game loaded.

Usage: python3 tools/parity/recipe_status.py run/obfuscated/logs/fml-client-latest.log
Run it on the log of a client with Et Futurum Requiem, which stands in for the newer vanilla items.
"""
import json
import pathlib
import re
import sys

ROOT = pathlib.Path(__file__).resolve().parents[2]
LEDGER = ROOT / 'docs/parity/ledger/data.tsv'
RECIPES = ROOT / 'src/main/resources/assets/immersiveengineering/canon/recipes'
# the folders that CanonRecipes reads
FOLDERS = ('crafting smelting alloysmelter arcfurnace blastfurnace blueprint bottling cokeoven crusher fermenter '
           'generator_fuel metalpress mineral mixer refinery sawmill squeezer cloche fertilizer thermoelectric windmill').split()


def listed(log, message):
    names = re.search(re.escape(message) + r': \[(.*)\]', log).group(1)
    return set(names.split(', ')) if names else set()


def main(log_file):
    log = pathlib.Path(log_file).read_text(encoding='utf-8', errors='replace')
    unavailable = listed(log, 'Canonical recipes without their content')
    skipped = listed(log, 'Canonical recipes that are not read from the files')
    loaded = set()
    for folder in FOLDERS:
        loaded |= set(json.loads((RECIPES / f'{folder}.json').read_text(encoding='utf-8')))
    loaded -= unavailable | skipped

    rows = []
    for line in LEDGER.read_text(encoding='utf-8').split('\n'):
        cells = line.split('\t')
        if len(cells) > 5 and cells[0] == 'recipe':
            if cells[1] in loaded and cells[2] == 'PRESENT':
                pass
            elif cells[1] in loaded:
                partial = cells[1].startswith('arcfurnace/raw_')
                cells[2] = 'PARTIAL' if partial else 'PRESENT'
                cells[3] = 'canon/recipes'
                cells[5] = 'loaded from the canonical file' + ('; chance output still missing' if partial else '')
            elif cells[2] in ('PRESENT', 'PARTIAL') and cells[1] in unavailable:
                cells[2] = 'PARTIAL'
        rows.append('\t'.join(cells))
    LEDGER.write_text('\n'.join(rows), encoding='utf-8')
    print(f'{len(loaded)} recipes loaded, {len(unavailable)} without their content')


main(sys.argv[1])
