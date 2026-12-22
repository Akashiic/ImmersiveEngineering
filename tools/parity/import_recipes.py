#!/usr/bin/env python3
"""Bundles the canonical recipe files into one JSON file per folder.

Usage: tools/parity/import_recipes.py <canonical checkout>
The game reads them through common/crafting/canon; names.json next to the output maps canonical names to 1.7.10 items.
"""
import json
import os
import sys

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..')
OUT = os.path.join(ROOT, 'src/main/resources/assets/immersiveengineering/canon/recipes')


def main(canon):
    base = f'{canon}/src/generated/resources/data/immersiveengineering/recipe'
    folders = {}
    for path, _, files in os.walk(base):
        rel = os.path.relpath(path, base)
        folder = 'misc' if rel == '.' else rel.split(os.sep)[0]
        for name in files:
            with open(os.path.join(path, name), encoding='utf-8') as f:
                key = os.path.relpath(os.path.join(path, name[:-5]), base).replace(os.sep, '/')
                folders.setdefault(folder, {})[key] = json.load(f)
    os.makedirs(OUT, exist_ok=True)
    for folder, recipes in sorted(folders.items()):
        with open(f'{OUT}/{folder}.json', 'w', encoding='utf-8') as f:
            lines = [f'{json.dumps(k)}: {json.dumps(recipes[k], separators=(",", ":"))}' for k in sorted(recipes)]
            f.write('{\n' + ',\n'.join(lines) + '\n}\n')
        print(folder, len(recipes))


if __name__ == '__main__':
    main(sys.argv[1])
