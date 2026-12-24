package blusunrize.immersiveengineering.client.render;

import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import org.lwjgl.opengl.GL11;
import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.common.blocks.devices.BlockDevice;
import blusunrize.immersiveengineering.common.blocks.devices.TileEntityDevice;

/** Draws what moves in a device, or what is in it */
public abstract class DeviceRenderer<T extends TileEntityDevice> extends TileEntitySpecialRenderer
{
	/** Is called with the corner of the first block as origin, turned so that the front is in the north */
	protected abstract void render(T device, float partialTicks);

	@Override
	@SuppressWarnings("unchecked")
	public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks)
	{
		TileEntityDevice device = (TileEntityDevice)tile;
		if(device.dummy!=0 || device.getWorldObj()==null || !(device.getBlockType() instanceof BlockDevice))
			return;
		GL11.glPushMatrix();
		GL11.glTranslated(x+.5, y, z+.5);
		int facing = device.getFacing();
		GL11.glRotatef(facing==3?180: facing==4?90: facing==5?-90: 0, 0, 1, 0);
		GL11.glTranslatef(-.5f, 0, -.5f);
		ClientUtils.bindAtlas(0);
		GL11.glColor3f(1, 1, 1);
		render((T)device, partialTicks);
		GL11.glPopMatrix();
	}
}
