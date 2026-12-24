package blusunrize.immersiveengineering.common.blocks.shaped;

import blusunrize.immersiveengineering.common.entities.EntityGunpowderBarrel;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.Explosion;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class BlockGunpowderBarrel extends BlockPlainShape
{
	public BlockGunpowderBarrel()
	{
		super("gunpowderBarrel", "gunpowder_barrel", Material.wood, soundTypeWood, 2, 0, 1);
	}

	private EntityGunpowderBarrel ignite(World world, int x, int y, int z, EntityLivingBase igniter)
	{
		EntityGunpowderBarrel barrel = new EntityGunpowderBarrel(world, x+.5, y+.5, z+.5, igniter);
		world.spawnEntityInWorld(barrel);
		return barrel;
	}
	private void catchFire(World world, int x, int y, int z, EntityLivingBase igniter)
	{
		if(world.isRemote)
			return;
		world.playSoundAtEntity(ignite(world, x, y, z, igniter), "game.tnt.primed", 1, 1);
		world.setBlockToAir(x, y, z);
	}

	@Override
	public void onBlockAdded(World world, int x, int y, int z)
	{
		super.onBlockAdded(world, x, y, z);
		if(world.isBlockIndirectlyGettingPowered(x, y, z))
			catchFire(world, x, y, z, null);
	}
	@Override
	public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor)
	{
		if(world.isBlockIndirectlyGettingPowered(x, y, z))
			catchFire(world, x, y, z, null);
	}
	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ)
	{
		ItemStack stack = player.getCurrentEquippedItem();
		if(stack==null || stack.getItem()!=Items.flint_and_steel && stack.getItem()!=Items.fire_charge)
			return false;
		catchFire(world, x, y, z, player);
		if(stack.getItem()==Items.flint_and_steel)
			stack.damageItem(1, player);
		else if(!player.capabilities.isCreativeMode)
			stack.stackSize--;
		return true;
	}
	@Override
	public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity)
	{
		if(entity instanceof EntityArrow && entity.isBurning())
		{
			Entity shooter = ((EntityArrow)entity).shootingEntity;
			catchFire(world, x, y, z, shooter instanceof EntityLivingBase?(EntityLivingBase)shooter: null);
		}
	}
	/** Arrows only touch blocks that are smaller than a whole one */
	@Override
	public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z)
	{
		return AxisAlignedBB.getBoundingBox(x, y, z, x+1, y+1, z+1);
	}

	/** Fire that burns the block away sets it off */
	@Override
	public void onBlockDestroyedByPlayer(World world, int x, int y, int z, int meta)
	{
		if(meta==1)
			catchFire(world, x, y, z, null);
	}
	@Override
	public void onBlockExploded(World world, int x, int y, int z, Explosion explosion)
	{
		super.onBlockExploded(world, x, y, z, explosion);
		if(!world.isRemote)
		{
			EntityGunpowderBarrel barrel = ignite(world, x, y, z, explosion.getExplosivePlacedBy());
			barrel.setFuse(world.rand.nextInt(20)+10);
		}
	}
	@Override
	public boolean canDropFromExplosion(Explosion explosion)
	{
		return false;
	}
	@Override
	public boolean isFlammable(IBlockAccess world, int x, int y, int z, ForgeDirection face)
	{
		return true;
	}
	@Override
	public int getFlammability(IBlockAccess world, int x, int y, int z, ForgeDirection face)
	{
		return 100;
	}
}
