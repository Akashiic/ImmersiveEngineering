"""Copies canonical textures in a form that Java 8 reads correctly."""
import shutil

from PIL import Image


def copy(source, target):
    """Java 8 drops the transparency of grayscale PNGs and brightens them, so those become RGBA."""
    with Image.open(source) as image:
        if image.mode in ('L', 'LA', '1', 'I', 'I;16'):
            image.convert('RGBA').save(target)
        else:
            shutil.copyfile(source, target)
