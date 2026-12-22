#!/usr/bin/env python3
"""Takes over the canonical sounds, with the entries of sounds.json in the form that 1.7.10 reads.

Usage: tools/parity/import_sounds.py <canonical checkout>
"""
import glob
import json
import os
import shutil
import sys

import import_items

# names that addons know from before -> canonical names
ALIASES = {'dieselGenerator': 'diesel_generator'}


def main(root):
    source = f'{root}/src/main/resources/assets/immersiveengineering'
    with open(f'{source}/sounds.json') as f:
        theirs = json.load(f)
    for old in glob.glob(f'{import_items.OURS}/sounds/*.ogg'):
        os.remove(old)
    theirs.update({alias: theirs[name] for alias, name in ALIASES.items()})
    entries = []
    for name, entry in theirs.items():
        sounds = []
        for sound in entry['sounds']:
            options = sound if isinstance(sound, dict) else {'name': sound}
            domain, _, path = options['name'].rpartition(':')
            if domain != 'immersiveengineering':
                sys.exit(f'{name}: {options["name"]} is not a sound of this mod')
            shutil.copy(f'{source}/sounds/{path}.ogg', f'{import_items.OURS}/sounds/{path}.ogg')
            sounds.append({**options, 'name': path} if len(options) > 1 else path)
        entries.append(f'\t"{name}": ' + json.dumps({'category': entry.get('category', 'neutral'), 'sounds': sounds}))
    with open(f'{import_items.OURS}/sounds.json', 'w') as f:
        f.write('{\n' + ',\n'.join(entries) + '\n}\n')


if __name__ == '__main__':
    main(*sys.argv[1:])
