package blusunrize.immersiveengineering.client.render;

import org.lwjgl.opengl.GL11;

import blusunrize.immersiveengineering.common.blocks.metal.TileEntityTurret;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityTurretGun;

public class TileRenderTurret extends DeviceRenderer<TileEntityTurret>
{
	@Override
	protected void render(TileEntityTurret turret, float partialTicks)
	{
		boolean gun = turret instanceof TileEntityTurretGun;
		String model = gun?"dynamic_turret_gun": "dynamic_turret_chem";
		GL11.glTranslatef(.5f, .5f, .5f);
		GL11.glRotatef(turret.gunYaw, 0, 1, 0);
		GL11.glRotatef(-turret.gunPitch, 1, 0, 0);
		GL11.glTranslatef(-.5f, 0, -.5f);
		MachineRenderer.draw(model, "gun");
		if(!gun)
			return;
		//Back in two ticks and forth again in three
		int cycle = ((TileEntityTurretGun)turret).cycle;
		GL11.glTranslatef(0, 0, .3125f*(cycle>3?(5-cycle)/2f: cycle/3f));
		MachineRenderer.draw(model, "action");
	}
}
