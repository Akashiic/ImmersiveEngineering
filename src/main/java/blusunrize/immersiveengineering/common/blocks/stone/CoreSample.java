package blusunrize.immersiveengineering.common.blocks.stone;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraft.world.WorldProvider;
import net.minecraftforge.common.DimensionManager;
import blusunrize.immersiveengineering.api.excavator.ExcavatorHandler;
import blusunrize.immersiveengineering.api.excavator.MineralMix;
import blusunrize.immersiveengineering.api.excavator.MineralVein;
import blusunrize.immersiveengineering.api.excavator.MineralWorldInfo;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.util.Lib;
import blusunrize.immersiveengineering.common.util.Utils;

/** What a core sample tells about the ground: where it is from and which veins are there */
public class CoreSample
{
	public final int dimension;
	public final int x;
	public final int z;
	public final long timestamp;
	public final List<Vein> veins;

	public CoreSample(int dimension, int x, int z, long timestamp, List<Vein> veins)
	{
		this.dimension = dimension;
		this.x = x;
		this.z = z;
		this.timestamp = timestamp;
		this.veins = veins;
	}
	public static CoreSample take(World world, int x, int z)
	{
		List<Vein> veins = new ArrayList<Vein>();
		MineralWorldInfo info = ExcavatorHandler.getMineralWorldInfo(world, x, z);
		if(info!=null)
			for(int i = 0; i<info.veins.size(); i++)
			{
				MineralVein vein = info.veins.get(i);
				veins.add(new Vein(vein.mineral, vein.getDepletion(), 1-vein.getFailChance(x, z), info.weights[i]/(double)info.totalWeight));
			}
		return new CoreSample(world.provider.dimensionId, x, z, world.getTotalWorldTime(), veins);
	}

	/** One of the veins in a sample */
	public static class Vein
	{
		public final String mineral;
		public final int depletion;
		public final double saturation;
		/** The part of the whole sample */
		public final double share;

		public Vein(String mineral, int depletion, double saturation, double share)
		{
			this.mineral = mineral;
			this.depletion = depletion;
			this.saturation = saturation;
			this.share = share;
		}
	}

	/** @param nbt may be null */
	public static CoreSample read(NBTTagCompound nbt)
	{
		if(nbt==null)
			nbt = new NBTTagCompound();
		List<Vein> veins = new ArrayList<Vein>();
		NBTTagList list = nbt.getTagList("veins", 10);
		for(int i = 0; i<list.tagCount(); i++)
		{
			NBTTagCompound vein = list.getCompoundTagAt(i);
			veins.add(new Vein(vein.getString("mineral"), vein.getInteger("depletion"), vein.getDouble("saturation"), vein.getDouble("percentage")));
		}
		return new CoreSample(nbt.getInteger("dimension"), nbt.getInteger("x"), nbt.getInteger("z"), nbt.getLong("timestamp"), veins);
	}
	public NBTTagCompound write()
	{
		NBTTagCompound nbt = new NBTTagCompound();
		nbt.setInteger("dimension", dimension);
		nbt.setInteger("x", x);
		nbt.setInteger("z", z);
		nbt.setLong("timestamp", timestamp);
		NBTTagList list = new NBTTagList();
		for(Vein vein : veins)
		{
			NBTTagCompound tag = new NBTTagCompound();
			tag.setString("mineral", vein.mineral);
			tag.setInteger("depletion", vein.depletion);
			tag.setDouble("saturation", vein.saturation);
			tag.setDouble("percentage", vein.share);
			list.appendTag(tag);
		}
		nbt.setTag("veins", list);
		return nbt;
	}
	public static CoreSample get(ItemStack stack)
	{
		return read(stack.hasTagCompound()?stack.getTagCompound().getCompoundTag("coresample"): null);
	}
	public ItemStack toStack()
	{
		ItemStack stack = new ItemStack(IEContent.blockCoresample);
		stack.setTagInfo("coresample", write());
		return stack;
	}

	public void addInfo(List<String> list, EnumChatFormatting colour, World world, boolean showYield, boolean showTimestamp)
	{
		String info = Lib.CANON_DESC+"info.coresample.";
		for(Vein vein : veins)
		{
			list.add(colour+Utils.formatDouble(vein.share*100, "0.00")+"% "+MineralMix.getLocalizedName(vein.mineral));
			if(!showYield)
				continue;
			list.add(EnumChatFormatting.DARK_GRAY+"  "+StatCollector.translateToLocalFormatted(info+"saturation", Utils.formatDouble(vein.saturation*100, "0.00")));
			MineralMix mix = MineralMix.get(vein.mineral);
			int yield = (int)((ExcavatorHandler.mineralVeinYield-vein.depletion)*(1-(mix==null?0: mix.failChance)));
			list.add(EnumChatFormatting.DARK_GRAY+"  "+(ExcavatorHandler.mineralVeinYield<=0?StatCollector.translateToLocal(info+"infinite"):
					StatCollector.translateToLocalFormatted(info+"yield", yield)));
		}
		if(veins.isEmpty())
			list.add(colour+StatCollector.translateToLocal(info+"noMineral"));
		String name = DimensionManager.isDimensionRegistered(dimension)?WorldProvider.getProviderForDimension(dimension).getDimensionName(): String.valueOf(dimension);
		list.add(colour+name);
		list.add(colour+StatCollector.translateToLocalFormatted(info+"pos", x, z));
		if(!showTimestamp)
			return;
		long age = world.getTotalWorldTime()-timestamp;
		if(age<0)
			list.add(EnumChatFormatting.RED+"Somehow this sample is dated in the future...are you a time traveller?!");
		else
			list.add(colour+StatCollector.translateToLocalFormatted(info+"timestamp", formatAge(age)));
	}
	/** In days, hours and minutes of the real world */
	private static String formatAge(long ticks)
	{
		String s = "";
		long[] lengths = {1728000, 72000, 1200};
		String[] units = {"day", "hour", "minute"};
		for(int i = 0; i<lengths.length; i++)
			if(ticks>=lengths[i])
			{
				s += StatCollector.translateToLocalFormatted(Lib.CANON_DESC+"info."+units[i], ticks/lengths[i]);
				ticks %= lengths[i];
			}
		return s.isEmpty()?StatCollector.translateToLocalFormatted(Lib.CANON_DESC+"info.minute", 0): s;
	}
}
