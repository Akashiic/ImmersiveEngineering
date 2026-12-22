package blusunrize.immersiveengineering.client;

import net.minecraft.client.audio.MovingSound;
import net.minecraft.util.ResourceLocation;
import blusunrize.immersiveengineering.common.entities.EntitySkylineHook;

/** The faster, the louder and higher */
public class SkyhookSound extends MovingSound
{
	private final EntitySkylineHook hook;

	public SkyhookSound(EntitySkylineHook hook)
	{
		super(new ResourceLocation("immersiveengineering", "skyhook"));
		this.hook = hook;
		repeat = true;
		field_147665_h = 0;
		update();
	}
	@Override
	public void update()
	{
		if(hook.isDead)
		{
			donePlaying = true;
			return;
		}
		float speed = Math.max(.01f, (float)hook.getSpeed());
		xPosF = (float)hook.posX;
		yPosF = (float)hook.posY;
		zPosF = (float)hook.posZ;
		volume = Math.min(speed, .75f);
		field_147663_c = Math.min(.5f*speed, .75f);
	}
}
