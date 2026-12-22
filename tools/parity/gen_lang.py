"""Writes the canonical texts, with their canonical keys, to the end of our language files.

usage: python3 tools/parity/gen_lang.py <canonical checkout>
"""
import glob
import json
import os
import sys

TARGET = 'src/main/resources/assets/immersiveengineering/lang'
BEGIN = '# Canonical texts, written by tools/parity/gen_lang.py'
END = '# End of the canonical texts'


def main(canon):
    sources = glob.glob(canon + '/src/main/resources/assets/immersiveengineering/lang/*.json')
    sources += glob.glob(canon + '/src/generated/resources/assets/immersiveengineering/lang/*.json')
    for source in sorted(sources):
        language, country = os.path.basename(source)[:-5].split('_')
        with open(source, encoding='utf-8') as file:
            texts = json.load(file)
        path = f'{TARGET}/{language}_{country.upper()}.lang'
        old = ''
        if os.path.exists(path):
            with open(path, encoding='utf-8', newline='') as file:
                old = file.read()
        line_end = '\r\n' if '\r\n' in old else '\n'
        if BEGIN in old:
            old = old[:old.index(BEGIN)]
        lines = [BEGIN]
        lines += [key + '=' + str(texts[key]).replace('\n', '\\n') for key in sorted(texts)]
        lines += [END, '']
        old = old.rstrip()
        with open(path, 'w', encoding='utf-8', newline='') as file:
            file.write((old + line_end * 2 if old else '') + line_end.join(lines))


if __name__ == '__main__':
    main(sys.argv[1])
