package blusunrize.immersiveengineering.common.util.compat.waila;

import blusunrize.immersiveengineering.common.blocks.wooden.TileEntityWoodenBarrel;
import java.util.ArrayList;
import java.util.List;

import blusunrize.immersiveengineering.common.blocks.devices.ISideConfig;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityMixer;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntitySheetmetalTank;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntitySilo;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityTeslaCoil;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.BlockMachine;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.SlotInventory;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.TileEntityMachine;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.process.ProcessContext;
import blusunrize.immersiveengineering.common.blocks.plant.BlockIECrop;
import blusunrize.immersiveengineering.common.blocks.stone.TileEntityCokeOven;
import blusunrize.immersiveengineering.common.blocks.stone.TileEntityStoneFurnace;
import blusunrize.immersiveengineering.common.util.Lib;
import mcp.mobius.waila.api.IWailaConfigHandler;
import mcp.mobius.waila.api.IWailaDataAccessor;
import mcp.mobius.waila.api.IWailaDataProvider;
import mcp.mobius.waila.api.IWailaRegistrar;
import mcp.mobius.waila.api.SpecialChars;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;

/** Machines tell what is in them, and devices how they are set */
public class IEWailaDataProvider implements IWailaDataProvider
{
	private static final String TANKS = "immersiveengineeringTanks";
	private static final String ITEMS = "immersiveengineeringItems";
	private static final String INVERTED = "immersiveengineeringInverted";
	private static final String LOW_POWER = "immersiveengineeringLowPower";
	private static final int ITEMS_PER_LINE = 9;

	public static void callbackRegister(IWailaRegistrar registrar)
	{
		IEWailaDataProvider provider = new IEWailaDataProvider();
		registrar.registerBodyProvider(provider, BlockIECrop.class);
		registrar.registerStackProvider(provider, BlockMachine.class);
		registrar.registerBodyProvider(provider, TileEntityMachine.class);
		registrar.registerNBTProvider(provider, TileEntityMachine.class);
		registrar.registerNBTProvider(provider, TileEntityWoodenBarrel.class);
		registrar.registerBodyProvider(provider, ISideConfig.class);
		registrar.registerBodyProvider(provider, TileEntityTeslaCoil.class);
		registrar.registerNBTProvider(provider, TileEntityTeslaCoil.class);
	}

	/* On the server */

	@Override
	public NBTTagCompound getNBTData(EntityPlayerMP player, TileEntity tile, NBTTagCompound tag, World world, int x, int y, int z)
	{
		if(tile instanceof TileEntityMachine)
		{
			TileEntityMachine machine = ((TileEntityMachine)tile).master();
			if(machine!=null)
			{
				tag.setTag(TANKS, writeTanks(machine));
				tag.setTag(ITEMS, writeItems(machine));
			}
		}
		if(tile instanceof TileEntityWoodenBarrel)
		{
			FluidTank tank = ((TileEntityWoodenBarrel)tile).tank;
			NBTTagList tanks = new NBTTagList();
			tanks.appendTag(writeFluid(tank.getFluid(), tank.getCapacity()));
			tag.setTag(TANKS, tanks);
		}
		if(tile instanceof TileEntityTeslaCoil)
		{
			TileEntityTeslaCoil coil = ((TileEntityTeslaCoil)tile).getMain();
			if(coil!=null)
			{
				tag.setBoolean(INVERTED, coil.redstoneInverted);
				tag.setBoolean(LOW_POWER, coil.lowPower);
			}
		}
		return tag;
	}
	private static NBTTagList writeTanks(TileEntityMachine machine)
	{
		NBTTagList list = new NBTTagList();
		if(machine instanceof TileEntityMixer)
		{
			TileEntityMixer mixer = (TileEntityMixer)machine;
			for(FluidStack fluid : mixer.tank.getFluids())
				list.appendTag(writeFluid(fluid, mixer.tank.getCapacity()));
		}
		else if(machine instanceof ProcessContext)
			for(FluidTank tank : ((ProcessContext<?>)machine).getInternalTanks())
				list.appendTag(writeFluid(tank.getFluid(), tank.getCapacity()));
		else if(machine instanceof TileEntitySheetmetalTank)
			list.appendTag(writeFluid(((TileEntitySheetmetalTank)machine).tank.getFluid(), ((TileEntitySheetmetalTank)machine).tank.getCapacity()));
		else if(machine instanceof TileEntityCokeOven)
			list.appendTag(writeFluid(((TileEntityCokeOven)machine).tank.getFluid(), ((TileEntityCokeOven)machine).tank.getCapacity()));
		return list;
	}
	private static NBTTagCompound writeFluid(FluidStack fluid, int capacity)
	{
		NBTTagCompound nbt = new NBTTagCompound();
		if(fluid!=null)
			nbt.setTag("fluid", fluid.writeToNBT(new NBTTagCompound()));
		nbt.setInteger("capacity", capacity);
		return nbt;
	}
	private static NBTTagList writeItems(TileEntityMachine machine)
	{
		NBTTagList list = new NBTTagList();
		if(machine instanceof TileEntitySilo)
		{
			TileEntitySilo silo = (TileEntitySilo)machine;
			if(silo.identStack!=null)
				list.appendTag(writeItem(silo.identStack, silo.storageAmount));
			return list;
		}
		SlotInventory inventory = machine instanceof ProcessContext?((ProcessContext<?>)machine).getInventory():
				machine instanceof TileEntityStoneFurnace?((TileEntityStoneFurnace<?>)machine).inventory:
				machine instanceof TileEntityCokeOven?((TileEntityCokeOven)machine).inventory: null;
		if(inventory!=null)
			for(ItemStack stack : inventory.stacks)
				if(stack!=null)
					list.appendTag(writeItem(stack, stack.stackSize));
		return list;
	}
	private static NBTTagCompound writeItem(ItemStack stack, int amount)
	{
		NBTTagCompound nbt = new NBTTagCompound();
		nbt.setString("name", Item.itemRegistry.getNameForObject(stack.getItem()));
		nbt.setInteger("damage", stack.getItemDamage());
		nbt.setInteger("amount", amount);
		return nbt;
	}

	/* On the client */

	@Override
	public ItemStack getWailaStack(IWailaDataAccessor accessor, IWailaConfigHandler config)
	{
		//Otherwise it would be the block that was there before
		return accessor.getBlock() instanceof BlockMachine?new ItemStack(accessor.getBlock(), 1, accessor.getMetadata()): null;
	}
	@Override
	public List<String> getWailaHead(ItemStack itemStack, List<String> tooltip, IWailaDataAccessor accessor, IWailaConfigHandler config)
	{
		return tooltip;
	}
	@Override
	public List<String> getWailaBody(ItemStack itemStack, List<String> tooltip, IWailaDataAccessor accessor, IWailaConfigHandler config)
	{
		Block block = accessor.getBlock();
		TileEntity tile = accessor.getTileEntity();
		NBTTagCompound data = accessor.getNBTData();
		if(block instanceof BlockIECrop)
			tooltip.add(describeGrowth((BlockIECrop)block, accessor.getMetadata()));
		if(data!=null&&data.hasKey(TANKS))
		{
			addTanks(tooltip, data.getTagList(TANKS, 10));
			addItems(tooltip, data.getTagList(ITEMS, 10));
		}
		if(tile instanceof ISideConfig&&accessor.getSide()!=null)
		{
			boolean opposite = accessor.getPlayer().isSneaking();
			int side = accessor.getSide().ordinal()^(opposite?1: 0);
			if(side<6)
				tooltip.add(translate(Lib.CANON_DESC+"info.blockSide."+(opposite?"opposite": "facing"))+": "
						+translate(Lib.CANON_DESC+"info.blockSide.io."+ISideConfig.getKey(((ISideConfig)tile).getSideConfig(side))));
		}
		if(data!=null&&data.hasKey(INVERTED))
		{
			tooltip.add(translate(Lib.CANON_CHAT_INFO+"rsControl."+(data.getBoolean(INVERTED)?"invertedOn": "invertedOff")));
			tooltip.add(translate(Lib.CANON_CHAT_INFO+"tesla."+(data.getBoolean(LOW_POWER)?"lowPower": "highPower")));
		}
		return tooltip;
	}
	private static String describeGrowth(BlockIECrop crop, int meta)
	{
		int min = crop.getMinMeta(meta);
		int max = crop.getMaxMeta(meta);
		float growth = min==max?100: (meta-min)/(float)(max-min)*100;
		return translate("hud.msg.growth")+" : "+(growth<100?String.format("%.0f %%", growth): translate("hud.msg.mature"));
	}
	private static void addTanks(List<String> tooltip, NBTTagList tanks)
	{
		for(int i = 0; i < tanks.tagCount(); i++)
		{
			NBTTagCompound tank = tanks.getCompoundTagAt(i);
			FluidStack fluid = FluidStack.loadFluidStackFromNBT(tank.getCompoundTag("fluid"));
			tooltip.add(fluid==null?translate("hud.msg.empty"): fluid.getLocalizedName()+": "+fluid.amount+" / "+tank.getInteger("capacity")+" mB");
		}
	}
	private static void addItems(List<String> tooltip, NBTTagList items)
	{
		List<String> icons = new ArrayList<String>();
		for(int i = 0; i < items.tagCount(); i++)
		{
			NBTTagCompound item = items.getCompoundTagAt(i);
			icons.add(SpecialChars.getRenderString("waila.stack", "1", item.getString("name"), String.valueOf(item.getInteger("amount")), String.valueOf(item.getInteger("damage"))));
		}
		for(int i = 0; i < icons.size(); i += ITEMS_PER_LINE)
			tooltip.add(String.join("", icons.subList(i, Math.min(icons.size(), i+ITEMS_PER_LINE))));
	}
	private static String translate(String key)
	{
		return StatCollector.translateToLocal(key);
	}

	@Override
	public List<String> getWailaTail(ItemStack itemStack, List<String> tooltip, IWailaDataAccessor accessor, IWailaConfigHandler config)
	{
		return tooltip;
	}
}
