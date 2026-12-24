package blusunrize.immersiveengineering.client.render;

import net.minecraft.client.model.ModelWolf;
import net.minecraft.client.renderer.entity.RenderWolf;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.util.ResourceLocation;

public class EntityRenderRobotWolf extends RenderWolf
{
	private static final ResourceLocation WILD = getTexture("robot");
	private static final ResourceLocation TAME = getTexture("robot_tame");
	private static final ResourceLocation ANGRY = getTexture("robot_angry");

	public EntityRenderRobotWolf()
	{
		super(new ModelWolf(), new ModelWolf(), .5f);
	}
	private static ResourceLocation getTexture(String name)
	{
		return new ResourceLocation("immersiveengineering", "textures/entity/wolf/"+name+".png");
	}

	@Override
	protected ResourceLocation getEntityTexture(EntityWolf wolf)
	{
		return wolf.isTamed()?TAME: wolf.isAngry()?ANGRY: WILD;
	}
}
