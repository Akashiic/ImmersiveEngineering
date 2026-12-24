package blusunrize.immersiveengineering.client.render;

import org.lwjgl.opengl.GL11;

import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.common.blocks.wooden.TileEntityWatermill;
import blusunrize.immersiveengineering.common.blocks.wooden.TileEntityWindmill;

/** Draws windmills and watermills, which have nothing that stands still */
public class TileRenderMill extends TileEntitySpecialRenderer
{
	private static final String[][] SAILS = new String[9][];
	static
	{
		for(int sails=0; sails<SAILS.length; sails++)
		{
			SAILS[sails] = new String[sails+1];
			SAILS[sails][0] = "base";
			for(int i=1; i<=sails; i++)
				SAILS[sails][i] = "sail_"+i;
		}
	}

	@Override
	public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks)
	{
		if(tile.getWorldObj()==null || tile instanceof TileEntityWatermill && ((TileEntityWatermill)tile).dummy!=0)
			return;
		GL11.glPushMatrix();
		GL11.glTranslated(x+.5, y+.5, z+.5);
		ClientUtils.bindAtlas(0);
		GL11.glColor3f(1, 1, 1);
		if(tile instanceof TileEntityWindmill)
		{
			TileEntityWindmill mill = (TileEntityWindmill)tile;
			int facing = mill.getFacing();
			GL11.glRotated(360*(mill.rotation+partialTicks*mill.getActualTurnSpeed()), facing>=4?1: 0, 0, facing>=4?0: 1);
			GL11.glRotatef(facing==2?180: facing==5?90: facing==4?-90: 0, 0, 1, 0);
			GL11.glTranslatef(-.5f, -.5f, -.5f);
			MachineRenderer.draw("dynamic_windmill", SAILS[Math.max(0, Math.min(8, mill.sails))]);
		}
		else
		{
			TileEntityWatermill mill = (TileEntityWatermill)tile;
			if(mill.getFacing()>=4)
				GL11.glRotatef(90, 0, 1, 0);
			GL11.glRotated(360*mill.getRotation(partialTicks), 0, 0, 1);
			GL11.glTranslatef(-.5f, -.5f, -.5f);
			MachineRenderer.draw("dynamic_watermill");
		}
		GL11.glPopMatrix();
	}
}
