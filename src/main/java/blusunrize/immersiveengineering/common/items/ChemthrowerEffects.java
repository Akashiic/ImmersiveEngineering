package blusunrize.immersiveengineering.common.items;

import java.util.List;

import blusunrize.immersiveengineering.api.tool.ChemthrowerHandler;
import blusunrize.immersiveengineering.api.tool.ChemthrowerHandler.ChemthrowerEffect;
import blusunrize.immersiveengineering.api.tool.ChemthrowerHandler.ChemthrowerEffect_Extinguish;
import blusunrize.immersiveengineering.api.tool.ChemthrowerHandler.ChemthrowerEffect_Potion;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.entities.EntityChemthrowerShot;
import blusunrize.immersiveengineering.common.fluids.FluidPotion;
import blusunrize.immersiveengineering.common.util.IEPotions;
import blusunrize.immersiveengineering.common.util.compat.EtFuturumHelper;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBush;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;

/** What the fluids of this mod do when they come out of a chemical thrower */
public class ChemthrowerEffects
{
	public static void register()
	{
		ChemthrowerHandler.registerEffect(FluidRegistry.WATER, new ChemthrowerEffect_Extinguish());
		ChemthrowerHandler.registerEffect(IEContent.fluidPotion, new FluidPotion.ChemthrowerEffect());
		ChemthrowerHandler.registerEffect(IEContent.fluidConcrete, new Concrete());
		ChemthrowerHandler.registerEffect(IEContent.fluidHerbicide, new Herbicide());

		ChemthrowerHandler.registerEffect(IEContent.fluidCreosote, new ChemthrowerEffect_Potion(null, 0, IEPotions.flammable, 140, 0));
		ChemthrowerHandler.registerFlammable(IEContent.fluidCreosote);
		ChemthrowerHandler.registerEffect(IEContent.fluidBiodiesel, new ChemthrowerEffect_Potion(null, 0, IEPotions.flammable, 140, 1));
		ChemthrowerHandler.registerFlammable(IEContent.fluidBiodiesel);
		ChemthrowerHandler.registerEffect(IEContent.fluidHighPowerBiodiesel, new ChemthrowerEffect_Potion(null, 0, IEPotions.flammable, 140, 1));
		ChemthrowerHandler.registerFlammable(IEContent.fluidHighPowerBiodiesel);
		ChemthrowerHandler.registerFlammable(IEContent.fluidEthanol);
		ChemthrowerHandler.registerFlammable(IEContent.fluidAcetaldehyde);
		ChemthrowerHandler.registerEffect(IEContent.fluidPhenolicResin, new ChemthrowerEffect_Potion(null, 0, IEPotions.sticky, 140, 1));
		ChemthrowerHandler.registerEffect(IEContent.fluidRedstoneAcid, new RedstoneAcid());
	}

	private static List<?> getShots(World world, int x, int y, int z, double around)
	{
		return world.getEntitiesWithinAABB(EntityChemthrowerShot.class, AxisAlignedBB.getBoundingBox(x, y, z, x+1, y+1, z+1).expand(around, around, around));
	}
	private static void removeShots(World world, int x, int y, int z, double around)
	{
		for(Object shot : getShots(world, x, y, z, around))
			((Entity)shot).setDead();
	}

	private static class Concrete extends ChemthrowerEffect
	{
		@Override
		public void applyToEntity(EntityLivingBase target, EntityPlayer shooter, ItemStack thrower, Fluid fluid)
		{
			set(target.worldObj, MathHelper.floor_double(target.posX), MathHelper.floor_double(target.boundingBox.minY), MathHelper.floor_double(target.posZ));
		}
		@Override
		public void applyToBlock(World world, MovingObjectPosition mop, EntityPlayer shooter, ItemStack thrower, Fluid fluid)
		{
			if(world.getBlock(mop.blockX, mop.blockY, mop.blockZ)==IEContent.blockConcreteSprayed)
				return;
			ForgeDirection side = ForgeDirection.getOrientation(mop.sideHit);
			int x = mop.blockX+side.offsetX, y = mop.blockY+side.offsetY, z = mop.blockZ+side.offsetZ;
			if(world.isAirBlock(x, y, z)&&getShots(world, x, y, z, 0).size() >= 8)
				set(world, x, y, z);
		}
		private void set(World world, int x, int y, int z)
		{
			removeShots(world, x, y, z, 0);
			world.setBlock(x, y, z, IEContent.blockConcreteSprayed);
			IEPotions.applyConcreteFeet(world, x, y, z);
		}
	}

	private static class Herbicide extends ChemthrowerEffect
	{
		@Override
		public void applyToEntity(EntityLivingBase target, EntityPlayer shooter, ItemStack thrower, Fluid fluid)
		{
		}
		@Override
		public void applyToBlock(World world, MovingObjectPosition mop, EntityPlayer shooter, ItemStack thrower, Fluid fluid)
		{
			int x = mop.blockX, y = mop.blockY, z = mop.blockZ;
			Block block = world.getBlock(x, y, z);
			if(block.isLeaves(world, x, y, z))
				world.setBlockToAir(x, y, z);
			else if(block==Blocks.grass||block==Blocks.mycelium||block==Blocks.farmland||block==Blocks.dirt&&world.getBlockMetadata(x, y, z)==2)
			{
				world.setBlock(x, y, z, Blocks.dirt);
				if(world.getBlock(x, y+1, z) instanceof BlockBush)
					world.setBlockToAir(x, y+1, z);
			}
			removeShots(world, x, y, z, .25);
		}
	}

	private static class RedstoneAcid extends ChemthrowerEffect_Potion
	{
		RedstoneAcid()
		{
			super(null, 0, IEPotions.conductive, 140, 1);
		}
		@Override
		public void applyToBlock(World world, MovingObjectPosition mop, EntityPlayer shooter, ItemStack thrower, Fluid fluid)
		{
			EtFuturumHelper.weatherCopper(world, mop.blockX, mop.blockY, mop.blockZ);
		}
	}
}
