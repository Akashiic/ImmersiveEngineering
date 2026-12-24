"""Copies the entries of the canonical manual and turns the canonical changelog into the file that the manual reads.

usage: python3 tools/parity/gen_manual.py <canonical checkout>
"""
import json
import os
import re
import shutil
import sys

ASSETS = 'src/main/resources/assets/immersiveengineering'


def main(canon):
    source = f'{canon}/{ASSETS}/manual'
    target = f'{ASSETS}/manual'
    shutil.rmtree(target, ignore_errors=True)
    # this game has no entry for a text without title
    shutil.copytree(source, target, ignore=lambda folder, files: [f for f in files if os.path.isfile(f'{folder}/{f}') and not os.path.getsize(f'{folder}/{f}')])
    changes = {}
    game_version = None
    with open(f'{canon}/changelog.md', encoding='utf-8') as file:
        for line in file.read().splitlines():
            title = re.match(r'##### Version (\S+?)-(\S+)', line)
            if title:
                game_version = game_version or title.group(1)
                if title.group(1) != game_version:
                    break
                changes[title.group(1) + '-' + title.group(2)] = text = []
            elif changes and line.strip():
                text.append(line)
    with open(f'{ASSETS}/changelog.json', 'w', encoding='utf-8') as file:
        json.dump({version: '\n'.join(text) for version, text in changes.items()}, file, indent='\t', ensure_ascii=False)
        file.write('\n')


if __name__ == '__main__':
    main(sys.argv[1])
