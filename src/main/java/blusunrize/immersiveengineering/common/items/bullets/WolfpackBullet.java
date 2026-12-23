package blusunrize.immersiveengineering.common.items.bullets;

import blusunrize.immersiveengineering.api.tool.BulletHandler.DamagingBullet;
import blusunrize.immersiveengineering.common.entities.EntityRevolvershot;
import blusunrize.immersiveengineering.common.entities.EntityWolfpackShot;
import blusunrize.immersiveengineering.common.util.IEDamageSources;
import blusunrize.immersiveengineering.common.util.Utils;
import blusunrize.immersiveengineering.common.util.chickenbones.Matrix4;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.List;

/** Breaks into six parts that go for what was hit, and drives on the wolves of the shooter */
public class WolfpackBullet extends DamagingBullet
{
	private static final int PARTS = 6;

	public WolfpackBullet()
	{
		super((shot, shooter, hit) -> IEDamageSources.causeWolfpackDamage(shot, shooter), IEBullets.damage("Wolfpack"), IEBullets.SHELL);
	}

	@Override
	public void onHitTarget(World world, MovingObjectPosition target, Entity shooter, Entity projectile, boolean headshot, ItemStack cartridge)
	{
		super.onHitTarget(world, target, shooter, projectile, headshot, cartridge);
		EntityLivingBase hit = target.entityHit instanceof EntityLivingBase?(EntityLivingBase)target.entityHit: null;
		Vec3 pos = target.hitVec!=null?target.hitVec: Vec3.createVectorHelper(projectile.posX, projectile.posY, projectile.posZ);
		for(int i = 0; i < PARTS; i++)
		{
			Vec3 direction = Vec3.createVectorHelper(0, 1, 0);
			new Matrix4().rotate(i*(360f/PARTS), -projectile.motionX, -projectile.motionY, -projectile.motionZ).apply(direction);
			EntityWolfpackShot part = new EntityWolfpackShot(world);
			part.replace((EntityRevolvershot)projectile);
			part.setBullet(IEBullets.WOLFPACK_PART, null);
			part.targetOverride = hit;
			part.setPosition(pos.xCoord+direction.xCoord, pos.yCoord+direction.yCoord, pos.zCoord+direction.zCoord);
			part.motionX = direction.xCoord*.375;
			part.motionY = direction.yCoord*.375;
			part.motionZ = direction.zCoord*.375;
			world.spawnEntityInWorld(part);
		}
		if(shooter instanceof EntityPlayer)
			empowerWolves(world, pos, (EntityPlayer)shooter, hit);
	}

	@SuppressWarnings("unchecked")
	public static void empowerWolves(World world, Vec3 pos, EntityPlayer player, EntityLivingBase hit)
	{
		EntityLivingBase target = hit!=null?hit: player.getLastAttacker();
		AxisAlignedBB area = AxisAlignedBB.getBoundingBox(pos.xCoord, pos.yCoord, pos.zCoord, pos.xCoord, pos.yCoord, pos.zCoord).expand(32, 32, 32);
		for(EntityWolf wolf : (List<EntityWolf>)world.getEntitiesWithinAABB(EntityWolf.class, area))
		{
			if(!Utils.isAllied(player, wolf))
				continue;
			if(player.equals(wolf.getOwner())&&target!=null&&wolf.getAttackTarget()==null&&!Utils.isAllied(player, target))
			{
				wolf.setAttackTarget(target);
				wolf.setAngry(true);
			}
			wolf.addPotionEffect(new PotionEffect(Potion.moveSpeed.id, 200));
			wolf.addPotionEffect(new PotionEffect(Potion.damageBoost.id, 200, 1));
		}
	}
}
