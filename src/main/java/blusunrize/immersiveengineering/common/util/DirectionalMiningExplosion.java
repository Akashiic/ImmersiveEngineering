package blusunrize.immersiveengineering.common.util;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.enchantment.EnchantmentProtection;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.play.server.S27PacketExplosion;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;
import net.minecraftforge.event.ForgeEventFactory;

/**
 * The explosion of the gunpowder barrel. Its size is fixed. It looks at the blocks around it for a weak direction, and then is one of three:
 * buried, it blasts a tunnel towards the open side; near the surface, it is a crater; in the open, it hardly breaks anything.
 */
public class DirectionalMiningExplosion extends Explosion
{
	private static final int SIZE = 8;
	private static final int SCAN = SIZE-1;
	private static final float BLASTING_LENGTH = 80;
	private static final float SUBSURFACE_LENGTH = 175;
	private static final int THIRD_VOLUME = (int)((1.0/3)*(4.0/3)*Math.PI*SIZE*SIZE*SIZE);
	private static final float MAX_SHOCKWAVE_RESISTANCE = .4f;
	private static final float MAX_SURFACE_RESISTANCE = 1.75f;
	private static final float MAX_SUBSURFACE_RESISTANCE = 6;
	private static final float MAX_BLASTING_RESISTANCE = 25;
	private static final float BLASTING_SHAPING_RESISTANCE = 10000;
	private static final int BASE_DAMAGE = (int)(.375f*SIZE*SIZE*SIZE);

	private final World world;
	private final Set<ChunkPosition> blocks = new LinkedHashSet<ChunkPosition>();

	public DirectionalMiningExplosion(World world, Entity igniter, double x, double y, double z)
	{
		super(world, igniter, x, y, z, SIZE);
		this.world = world;
		this.isSmoking = true;
	}

	/** Breaks the blocks, lets everything that is close by feel it, and shows it to the players */
	public void detonate()
	{
		if(ForgeEventFactory.onExplosionStart(world, this))
			return;
		doExplosionA();
		//Every block drops itself; vanilla would only let one of eight do so
		this.explosionSize = 1;
		doExplosionB(false);
		for(Object o : world.playerEntities)
		{
			EntityPlayer player = (EntityPlayer)o;
			if(player instanceof EntityPlayerMP && player.getDistanceSq(explosionX, explosionY, explosionZ)<4096)
				((EntityPlayerMP)player).playerNetServerHandler.sendPacket(new S27PacketExplosion(explosionX, explosionY, explosionZ, 5, affectedBlockPositions, (Vec3)func_77277_b().get(player)));
		}
	}

	private float getResistance(Block block, int x, int y, int z)
	{
		return block.getExplosionResistance(exploder, world, x, y, z, explosionX, explosionY, explosionZ);
	}

	@Override
	public void doExplosionA()
	{
		int cx = MathHelper.floor_double(explosionX), cy = MathHelper.floor_double(explosionY), cz = MathHelper.floor_double(explosionZ);
		int totalBlocks = 0;
		float totalResistance = 0;
		Vec3 weakness = Vec3.createVectorHelper(0, 0, 0);
		Vec3 blastWeakness = Vec3.createVectorHelper(0, 0, 0);
		for(int x=-SCAN; x<=SCAN; x++)
			for(int y=-SCAN; y<=SCAN; y++)
				for(int z=-SCAN; z<=SCAN; z++)
				{
					double length = Math.sqrt(x*x+y*y+z*z);
					if(length>SCAN)
						continue;
					Block block = world.getBlock(cx+x, cy+y, cz+z);
					if(!block.isAir(world, cx+x, cy+y, cz+z))
					{
						totalResistance += getResistance(block, cx+x, cy+y, cz+z);
						totalBlocks++;
					}
					if(block.isReplaceable(world, cx+x, cy+y, cz+z) && !block.getMaterial().isLiquid())
					{
						double wx = x==0?0: 1.0/x, wy = y==0?0: 1.0/y, wz = z==0?0: 1.0/z;
						weakness = weakness.addVector(wx, wy, wz);
						if(length<SCAN-2)
							blastWeakness = blastWeakness.addVector(wx, wy, wz);
					}
				}
		double open = weakness.lengthVector();
		if(open<BLASTING_LENGTH && totalBlocks>=THIRD_VOLUME && totalResistance<=BLASTING_SHAPING_RESISTANCE)
		{
			double blast = blastWeakness.lengthVector();
			double step = blast==0?0: (.5*SIZE+1-Math.sqrt(blast/SIZE))/blast;
			breakBlocks(cx, cy, cz, .4f*SIZE, .4f*SIZE, MAX_BLASTING_RESISTANCE);
			int sx = (int)(blastWeakness.xCoord*step), sy = (int)(blastWeakness.yCoord*step), sz = (int)(blastWeakness.zCoord*step);
			breakSphere(cx+sx, cy+sy, cz+sz, (int)(.4f*SIZE*1.25f), MAX_BLASTING_RESISTANCE);
			breakSphere(cx+sx*2, cy+sy*2, cz+sz*2, (int)(.4f*SIZE*1.5f), MAX_BLASTING_RESISTANCE);
		}
		else if(open<SUBSURFACE_LENGTH && totalBlocks>=THIRD_VOLUME)
			breakBlocks(cx, cy, cz, 3, SIZE*1.375f, MAX_SUBSURFACE_RESISTANCE);
		else
			breakBlocks(cx, cy, cz, 2, SIZE*2, MAX_SURFACE_RESISTANCE);
		affectedBlockPositions.addAll(blocks);
	}

	/** The crater, and the shockwave, which only takes weak blocks along but hurts everything */
	private void breakBlocks(int cx, int cy, int cz, float crater, float shockwave, float resistance)
	{
		int shock = (int)shockwave;
		for(int x=-shock; x<=shock; x++)
			for(int y=-shock; y<=shock; y++)
				for(int z=-shock; z<=shock; z++)
				{
					double length = Math.sqrt(x*x+y*y+z*z);
					if(length<crater-.9f)
						breakBlock(cx+x, cy+y, cz+z, resistance, 0);
					else if(length<crater)
						breakBlock(cx+x, cy+y, cz+z, resistance, .1f);
					else if(length<shock)
						breakBlock(cx+x, cy+y, cz+z, MAX_SHOCKWAVE_RESISTANCE, 0);
				}
		List<Entity> entities = new ArrayList<Entity>();
		for(Object o : world.getEntitiesWithinAABBExcludingEntity(exploder, AxisAlignedBB.getBoundingBox(cx-shock, cy-shock, cz-shock, cx+shock, cy+shock, cz+shock)))
			entities.add((Entity)o);
		ForgeEventFactory.onExplosionDetonate(world, this, entities, SIZE*2);
		hurtEntities(entities, shockwave/SIZE);
	}
	private void breakSphere(int cx, int cy, int cz, int radius, float resistance)
	{
		for(int x=-radius; x<=radius; x++)
			for(int y=-radius; y<=radius; y++)
				for(int z=-radius; z<=radius; z++)
				{
					int length = (int)Math.sqrt(x*x+y*y+z*z);
					if(length<radius)
						breakBlock(cx+x, cy+y, cz+z, resistance, length<radius-.9f?0: .1f);
				}
	}
	private void breakBlock(int x, int y, int z, float resistance, float chanceToStay)
	{
		Block block = world.getBlock(x, y, z);
		if(!block.isAir(world, x, y, z) && getResistance(block, x, y, z)<=resistance && world.rand.nextFloat()>chanceToStay)
			blocks.add(new ChunkPosition(x, y, z));
	}

	private void hurtEntities(List<Entity> entities, float intensity)
	{
		for(Entity entity : entities)
		{
			if(entity instanceof EntityItem)
				continue;
			double x = entity.posX-explosionX;
			double y = entity.boundingBox.minY+entity.height/2-explosionY;
			double z = entity.posZ-explosionZ;
			double length = Math.sqrt(x*x+y*y+z*z);
			if(length>=intensity*SIZE || length==0)
				continue;
			float damage = (float)(intensity*intensity*intensity/(length*length)*BASE_DAMAGE);
			double knockback = entity instanceof EntityLivingBase?Math.sqrt(EnchantmentProtection.func_92092_a(entity, damage)): damage;
			entity.attackEntityFrom(DamageSource.setExplosionSource(this), damage);
			double mx = limit(x/length*knockback), my = limit(y/length*knockback), mz = limit(z/length*knockback);
			entity.motionX += mx;
			entity.motionY += my;
			entity.motionZ += mz;
			if(entity instanceof EntityPlayer)
				func_77277_b().put(entity, Vec3.createVectorHelper(mx, my, mz));
		}
	}
	private static double limit(double motion)
	{
		return MathHelper.clamp_double(motion, -5, 5);
	}
}
