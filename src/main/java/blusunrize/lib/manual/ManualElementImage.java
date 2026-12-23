package blusunrize.lib.manual;

import blusunrize.lib.manual.gui.ManualScreen;
import net.minecraft.util.ResourceLocation;

/** Parts of 256 by 256 textures in a frame */
public class ManualElementImage extends SpecialManualElements
{
	private final ManualImage[] images;

	public ManualElementImage(ManualInstance manual, ManualImage... images)
	{
		super(manual);
		this.images = images;
	}

	@Override
	public void render(ManualScreen gui, int x, int y, int mouseX, int mouseY)
	{
		for(ManualImage image : images)
		{
			int xx = x+60-image.uSize/2;
			gui.drawGradient(xx-2, y-2, image.uSize+4, image.vSize+4, 0xffeaa74c, 0xfff6b059);
			gui.drawGradient(xx-1, y-1, image.uSize+2, image.vSize+2, 0xffc68e46, 0xffbe8844);
			ManualUtils.drawTexturedRect(image.resource, xx, y, image.uSize, image.vSize,
					image.uMin/256., (image.uMin+image.uSize)/256., image.vMin/256., (image.vMin+image.vSize)/256.);
			y += image.vSize+5;
		}
	}

	@Override
	public int getPixelsTaken()
	{
		int size = 0;
		for(ManualImage image : images)
			size += image.vSize+5;
		return size;
	}

	public static class ManualImage
	{
		private final ResourceLocation resource;
		private final int uMin;
		private final int uSize;
		private final int vMin;
		private final int vSize;

		public ManualImage(ResourceLocation resource, int uMin, int uSize, int vMin, int vSize)
		{
			this.resource = resource;
			this.uMin = uMin;
			this.uSize = uSize;
			this.vMin = vMin;
			this.vSize = vSize;
		}
	}
}
