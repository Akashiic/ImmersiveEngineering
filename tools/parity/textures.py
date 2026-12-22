"""Copies canonical textures in a form that Java 8 reads correctly."""
import os
import shutil

from PIL import Image


def copy(source, target):
    """Java 8 drops the transparency of grayscale PNGs and brightens them, so those become RGBA."""
    with Image.open(source) as image:
        if image.mode in ('L', 'LA', '1', 'I', 'I;16'):
            image.convert('RGBA').save(target)
        else:
            shutil.copyfile(source, target)
    if os.path.exists(source + '.mcmeta'):
        shutil.copyfile(source + '.mcmeta', target + '.mcmeta')


def make_square(path):
    """1.7.10 only takes square textures for blocks. Fills up a wide one from below.
    Returns how much of the new height the old one has."""
    with Image.open(path) as image:
        width, height = image.size
        if height >= width:
            return 1
        square = Image.new('RGBA', (width, width))
        square.paste(image, (0, 0))
    square.save(path)
    return height / width
