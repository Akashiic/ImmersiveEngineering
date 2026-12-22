package blusunrize.immersiveengineering.api.wires.localhandlers;

import blusunrize.immersiveengineering.api.wires.WireCollisionData.CollisionInfo;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ChunkCoordinates;

public interface ICollisionHandler
{
	void onCollided(EntityLivingBase entity, ChunkCoordinates pos, CollisionInfo info);
}
