package blusunrize.immersiveengineering.common.items;

import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.fluids.BlockIEFluidLegacy;
import cpw.mods.fml.common.eventhandler.Event;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.event.entity.player.FillBucketEvent;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidContainerRegistry;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

/** Bottles (even metas below 8) and buckets (all others) of the mod's fluids. Buckets place and pick up fluid blocks. */
public class ItemFluidContainers extends ItemIEBase
{
	private static final int FIRST_BUCKET_ONLY = 8;

	public ItemFluidContainers()
	{
		super("fluidContainers", 64,
				"bottleCreosote","bucketCreosote", "bottlePlantoil","bucketPlantoil", "bottleEthanol","bucketEthanol", "bottleBiodiesel","bucketBiodiesel",
				"bucketConcrete","bucketHerbicide","bucketRedstoneAcid","bucketAcetaldehyde","bucketPhenolicResin","bucketHighPowerBiodiesel");
		MinecraftForge.EVENT_BUS.register(this);
	}

	private static Fluid[] fluids()
	{
		return new Fluid[]{IEContent.fluidCreosote, IEContent.fluidPlantoil, IEContent.fluidEthanol, IEContent.fluidBiodiesel,
				IEContent.fluidConcrete, IEContent.fluidHerbicide, IEContent.fluidRedstoneAcid, IEContent.fluidAcetaldehyde,
				IEContent.fluidPhenolicResin, IEContent.fluidHighPowerBiodiesel};
	}

	public static void registerContainers()
	{
		for(int meta=0; meta<IEContent.itemFluidContainers.getSubNames().length; meta++)
			FluidContainerRegistry.registerFluidContainer(getFluid(meta), new ItemStack(IEContent.itemFluidContainers,1,meta), new ItemStack(emptyContainer(meta)));
	}

	public static boolean isBottle(int meta)
	{
		return meta<FIRST_BUCKET_ONLY&&meta%2==0;
	}

	public static Fluid getFluid(int meta)
	{
		return fluids()[meta<FIRST_BUCKET_ONLY?meta/2: 4+meta-FIRST_BUCKET_ONLY];
	}

	private static Item emptyContainer(int meta)
	{
		return isBottle(meta)?Items.glass_bottle: Items.bucket;
	}

	@Override
	public boolean hasContainerItem(ItemStack stack)
	{
		return true;
	}

	@Override
	public boolean hasContainerItem()
	{
		return true;
	}

	@Override
	public ItemStack getContainerItem(ItemStack stack)
	{
		return new ItemStack(emptyContainer(stack.getItemDamage()));
	}

	@Override
	public int getItemStackLimit(ItemStack stack)
	{
		return isBottle(stack.getItemDamage())?16: 1;
	}

	@Override
	public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player)
	{
		int meta = stack.getItemDamage();
		if(meta<0||meta>=getSubNames().length||isBottle(meta)||!getFluid(meta).canBePlacedInWorld())
			return stack;
		MovingObjectPosition mop = this.getMovingObjectPositionFromPlayer(world, player, false);
		if(mop==null||mop.typeOfHit!=MovingObjectPosition.MovingObjectType.BLOCK)
			return stack;
		if(!world.canMineBlock(player, mop.blockX, mop.blockY, mop.blockZ))
			return stack;
		ForgeDirection side = ForgeDirection.getOrientation(mop.sideHit);
		int x = mop.blockX, y = mop.blockY, z = mop.blockZ;
		if(!world.getBlock(x, y, z).isReplaceable(world, x, y, z))
		{
			x += side.offsetX;
			y += side.offsetY;
			z += side.offsetZ;
		}
		if(!player.canPlayerEdit(x, y, z, mop.sideHit, stack)||!placeFluid(getFluid(meta), world, x, y, z))
			return stack;
		return player.capabilities.isCreativeMode?stack: new ItemStack(Items.bucket);
	}

	/** @return whether a source block of the fluid was placed at the position */
	public static boolean placeFluid(Fluid fluid, World world, int x, int y, int z)
	{
		boolean solid = world.getBlock(x, y, z).getMaterial().isSolid();
		if(!world.isAirBlock(x, y, z)&&(solid||world.getBlock(x, y, z).getMaterial().isLiquid()&&world.getBlockMetadata(x, y, z)==0))
			return false;
		if(!world.isRemote)
		{
			if(!world.isAirBlock(x, y, z)&&!world.getBlock(x, y, z).getMaterial().isLiquid())
				world.func_147480_a(x, y, z, true);
			world.setBlock(x, y, z, fluid.getBlock(), 0, 3);
		}
		return true;
	}

	@SubscribeEvent
	public void onFillBucket(FillBucketEvent event)
	{
		if(event.current==null||event.current.getItem()!=Items.bucket||event.target==null
				||event.target.typeOfHit!=MovingObjectPosition.MovingObjectType.BLOCK)
			return;
		int x = event.target.blockX, y = event.target.blockY, z = event.target.blockZ;
		if(!(event.world.getBlock(x, y, z) instanceof BlockIEFluidLegacy)||event.world.getBlockMetadata(x, y, z)!=0)
			return;
		if(!event.world.canMineBlock(event.entityPlayer, x, y, z)||!event.entityPlayer.canPlayerEdit(x, y, z, event.target.sideHit, event.current))
			return;
		Fluid fluid = FluidRegistry.lookupFluidForBlock(event.world.getBlock(x, y, z));
		ItemStack filled = fluid==null?null: FluidContainerRegistry.fillFluidContainer(new FluidStack(fluid, FluidContainerRegistry.BUCKET_VOLUME), new ItemStack(Items.bucket));
		if(filled==null)
			return;
		if(!event.world.isRemote)
			event.world.setBlockToAir(x, y, z);
		event.result = filled;
		event.setResult(Event.Result.ALLOW);
	}
}
