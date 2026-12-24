package blusunrize.immersiveengineering.client.render;

import org.lwjgl.opengl.GL11;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityChargingStation;

/** Shows the item that is charged */
public class TileRenderChargingStation extends DeviceRenderer<TileEntityChargingStation>
{
	@Override
	protected void render(TileEntityChargingStation charger, float partialTicks)
	{
		if(charger.getItem()==null)
			return;
		GL11.glTranslatef(.5f, .3125f, .5f);
		GL11.glRotatef(180, 0, 1, 0);
		GL11.glScalef(.75f*.625f, .75f*.625f, .75f);
		MachineItems.draw(charger.getItem());
	}
}
