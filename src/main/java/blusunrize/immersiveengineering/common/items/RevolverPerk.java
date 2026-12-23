package blusunrize.immersiveengineering.common.items;

import blusunrize.immersiveengineering.common.util.ItemNBTHelper;
import blusunrize.immersiveengineering.common.util.Lib;
import blusunrize.immersiveengineering.common.util.Utils;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;

import java.text.DecimalFormat;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

/** What makes one gun part better or worse than another. A revolver takes over the perks of the parts it is made of */
public enum RevolverPerk
{
	COOLDOWN(1, -.75, -.05)
	{
		@Override
		boolean isBad(double value)
		{
			return value > 1;
		}
		@Override
		double getShown(double value)
		{
			return (1-value)*100;
		}
		@Override
		public double concat(double left, double right)
		{
			return left*right;
		}
	},
	NOISE(1, -.9, -.1)
	{
		@Override
		boolean isBad(double value)
		{
			return value > 1;
		}
		@Override
		double getShown(double value)
		{
			return (value-1)*100;
		}
		@Override
		public double concat(double left, double right)
		{
			return left*right;
		}
	},
	LUCK(0, 3, .5)
	{
		@Override
		boolean isBad(double value)
		{
			return value < 0;
		}
		@Override
		double getShown(double value)
		{
			return value*100;
		}
		@Override
		public double concat(double left, double right)
		{
			return left+right;
		}
	};

	private static final String NBT_KEY = "perks";
	private static final String LANG_KEY = Lib.CANON_DESC+"info.revolver.perk.";
	/** The value of a part without this perk */
	public final double median;
	private final double deviation;
	private final double luckScale;

	RevolverPerk(double median, double deviation, double luckScale)
	{
		this.median = median;
		this.deviation = deviation;
		this.luckScale = luckScale;
	}

	abstract boolean isBad(double value);
	abstract double getShown(double value);
	/** @return the value of two parts together */
	public abstract double concat(double left, double right);

	private String getKey()
	{
		return name().toLowerCase(Locale.US);
	}
	private double getTier(double value)
	{
		return (value-median)/deviation*3;
	}

	public String getDisplayString(double value)
	{
		DecimalFormat format = new DecimalFormat("+#.##;-#.##");
		return (isBad(value)?EnumChatFormatting.RED: EnumChatFormatting.BLUE)
				+StatCollector.translateToLocalFormatted(LANG_KEY+getKey(), format.format(getShown(value)));
	}

	public double generateValue(Random rand, boolean isBad, float luck)
	{
		return (int)(Utils.generateLuckInfluencedDouble(median, deviation, luck, rand, isBad, luckScale)*100)/100d;
	}

	/** @return something good, and bad luck to go with it */
	public static Map<RevolverPerk, Double> generatePerkSet(Random rand, float luck)
	{
		RevolverPerk good = values()[rand.nextInt(values().length)];
		double value = good.generateValue(rand, false, luck);
		Map<RevolverPerk, Double> perks = new EnumMap<RevolverPerk, Double>(RevolverPerk.class);
		if(good==LUCK)
			value = (value+LUCK.generateValue(rand, true, luck))/2;
		else
			perks.put(LUCK, LUCK.generateValue(rand, true, luck));
		perks.put(good, value);
		return perks;
	}

	/** @return from 0 to 5, how good the perks are together */
	public static int calculateTier(Map<RevolverPerk, Double> perks)
	{
		double total = 0;
		for(Map.Entry<RevolverPerk, Double> perk : perks.entrySet())
			total += perk.getKey().getTier(perk.getValue());
		return (int)Math.ceil(MathHelper.clamp_double(total+3, 0, 6)/6*5);
	}

	public static String getFormattedName(String name, Map<RevolverPerk, Double> perks)
	{
		for(Map.Entry<RevolverPerk, Double> perk : perks.entrySet())
		{
			double exact = perk.getKey().getTier(perk.getValue());
			int tier = MathHelper.clamp_int((int)(exact < 0?Math.floor(exact): Math.ceil(exact)), -3, 3);
			name = StatCollector.translateToLocalFormatted(LANG_KEY+perk.getKey().getKey()+".tier"+(tier==0?1: tier), name);
		}
		EnumChatFormatting[] rarities = {EnumChatFormatting.WHITE, EnumChatFormatting.WHITE, EnumChatFormatting.YELLOW,
				EnumChatFormatting.AQUA, EnumChatFormatting.LIGHT_PURPLE, EnumChatFormatting.GOLD};
		return rarities[calculateTier(perks)]+name;
	}

	public static Map<RevolverPerk, Double> read(ItemStack stack)
	{
		Map<RevolverPerk, Double> perks = new EnumMap<RevolverPerk, Double>(RevolverPerk.class);
		if(ItemNBTHelper.hasKey(stack, NBT_KEY))
		{
			NBTTagCompound nbt = ItemNBTHelper.getTagCompound(stack, NBT_KEY);
			for(RevolverPerk perk : values())
				if(nbt.hasKey(perk.getKey()))
					perks.put(perk, nbt.getDouble(perk.getKey()));
		}
		return perks;
	}
	public static void write(ItemStack stack, Map<RevolverPerk, Double> perks)
	{
		NBTTagCompound nbt = new NBTTagCompound();
		for(Map.Entry<RevolverPerk, Double> perk : perks.entrySet())
			nbt.setDouble(perk.getKey().getKey(), perk.getValue());
		if(perks.isEmpty())
			ItemNBTHelper.remove(stack, NBT_KEY);
		else
			ItemNBTHelper.setTagCompound(stack, NBT_KEY, nbt);
	}
	static double getValue(ItemStack stack, RevolverPerk perk)
	{
		Double value = read(stack).get(perk);
		return value==null?perk.median: value;
	}
	static void addTooltip(ItemStack stack, List<String> list)
	{
		for(Map.Entry<RevolverPerk, Double> perk : read(stack).entrySet())
			list.add("  "+perk.getKey().getDisplayString(perk.getValue()));
	}
}
