package blusunrize.immersiveengineering.client.render;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IIcon;
import org.lwjgl.opengl.GL11;
import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityArcFurnace;

public class TileRenderArcFurnace extends MachineRenderer<TileEntityArcFurnace>
{
	private static final int POURING_TIME = 40;
	private static final float POURING_SPEED = 5;
	/** From the spout to the ground */
	private static final float DROP = 27/16f;

	public static IIcon hotMetal_flow;
	public static IIcon hotMetal_still;

	@Override
	protected void render(TileEntityArcFurnace furnace, float partialTicks)
	{
		if(furnace.electrodes==0)
			return;
		List<String> parts = new ArrayList<String>();
		for(int i=0; i<3; i++)
			if((furnace.electrodes>>i&1)!=0)
				parts.add("electrode"+(i+1));
		if(furnace.active)
			parts.add("active");
		draw("dynamic_arc_furnace_electrodes", parts.toArray(new String[parts.size()]));
		if(furnace.pouringMetal>0)
			drawPouringMetal(POURING_TIME-furnace.pouringMetal);
	}
	private static void drawPouringMetal(float time)
	{
		boolean ending = time>POURING_TIME-POURING_SPEED;
		float length = Math.min(1, ending?(POURING_TIME-time)/POURING_SPEED: time/POURING_SPEED)*DROP;
		GL11.glTranslatef(0, 1.0625f, 2);
		GL11.glDisable(GL11.GL_LIGHTING);
		Tessellator tes = Tessellator.instance;
		tes.startDrawingQuads();
		tes.setBrightness(0xf000f0);
		float top = ending?length-DROP: 0;
		//The texture is one block high
		tes.addTranslation(0, top-length, 0);
		ClientUtils.tessellateBox(.375, 0, .375, .625, Math.min(1, length), .625, hotMetal_flow);
		if(length>1)
		{
			tes.addTranslation(0, 1, 0);
			ClientUtils.tessellateBox(.375, 0, .375, .625, length-1, .625, hotMetal_flow);
		}
		tes.setTranslation(0, 0, 0);
		if(time>POURING_SPEED)
		{
			tes.addTranslation(0, -DROP, 0);
			ClientUtils.tessellateBox(.125, 0, .125, .875, ending?.625: time/(POURING_TIME-POURING_SPEED)*.625, .875, hotMetal_still);
			tes.setTranslation(0, 0, 0);
		}
		tes.draw();
		GL11.glEnable(GL11.GL_LIGHTING);
	}
}
