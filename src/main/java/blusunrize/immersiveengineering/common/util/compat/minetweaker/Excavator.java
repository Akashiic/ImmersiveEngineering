package blusunrize.immersiveengineering.common.util.compat.minetweaker;

import minetweaker.IUndoableAction;
import minetweaker.MineTweakerAPI;
import stanhebben.zenscript.annotations.Optional;
import stanhebben.zenscript.annotations.ZenClass;
import stanhebben.zenscript.annotations.ZenGetter;
import stanhebben.zenscript.annotations.ZenMethod;
import stanhebben.zenscript.annotations.ZenSetter;
import org.apache.commons.lang3.ArrayUtils;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import blusunrize.immersiveengineering.api.ApiUtils;
import blusunrize.immersiveengineering.api.IEApi;
import blusunrize.immersiveengineering.api.crafting.StackWithChance;
import blusunrize.immersiveengineering.api.excavator.MineralMix;
import blusunrize.immersiveengineering.common.util.Utils;

@ZenClass("mods.immersiveengineering.Excavator")
public class Excavator
{
	private static final String PREFIX = "minetweaker:mineral/";

	/** @param dimensions where the mineral can be found, or where it can not with blacklist; everywhere if there are none */
	@ZenMethod
	public static void addMineral(String name, int mineralWeight, double failChance, String[] ores, double[] chances, @Optional int[] dimensions, @Optional boolean blacklist)
	{
		List<StackWithChance> outputs = new ArrayList<StackWithChance>();
		for(int i = 0; i<ores.length; i++)
			addOre(outputs, ores[i], chances[i]);
		if(outputs.isEmpty())
		{
			MineTweakerAPI.logWarning("No ore of the mineral "+name+" exists");
			return;
		}
		List<StackWithChance> spoils = Collections.singletonList(new StackWithChance(new ItemStack(Blocks.cobblestone), 1));
		MineralMix mix = new MineralMix(PREFIX+name, outputs, spoils, mineralWeight, (float)failChance, biome -> true, new ItemStack(Blocks.stone));
		if(dimensions!=null && dimensions.length>0)
			mix.dimensions = dimension -> ArrayUtils.contains(dimensions, dimension)!=blacklist;
		MineTweakerAPI.apply(new Change(mix, true));
	}
	private static void addOre(List<StackWithChance> outputs, String ore, double chance)
	{
		ItemStack stack = ApiUtils.isExistingOreName(ore)?IEApi.getPreferredOreStack(ore): null;
		if(stack!=null)
			outputs.add(new StackWithChance(stack, (float)chance));
	}
	/** @param name of a script or of the mod, like galena */
	@ZenMethod
	public static void removeMineral(String name)
	{
		MineralMix mix = MineralMix.find(name);
		if(mix==null)
			MineTweakerAPI.logWarning("There is no mineral "+name);
		else
			MineTweakerAPI.apply(new Change(mix, false));
	}
	@ZenMethod
	public static MTMineralMix getMineral(String name)
	{
		MineralMix mix = MineralMix.find(name);
		return mix==null?null: new MTMineralMix(mix);
	}

	private static class Change implements IUndoableAction
	{
		private final MineralMix mix;
		private final boolean add;

		private Change(MineralMix mix, boolean add)
		{
			this.mix = mix;
			this.add = add;
		}
		private void set(boolean present)
		{
			if(present)
				MineralMix.register(mix);
			else
				MineralMix.remove(mix.id);
		}
		@Override
		public void apply()
		{
			set(add);
		}
		@Override
		public boolean canUndo()
		{
			return true;
		}
		@Override
		public void undo()
		{
			set(!add);
		}
		@Override
		public String describe()
		{
			return (add?"Adding": "Removing")+" MineralMix: "+mix.id;
		}
		@Override
		public String describeUndo()
		{
			return (add?"Removing": "Re-Adding")+" MineralMix: "+mix.id;
		}
		@Override
		public Object getOverrideKey()
		{
			return null;
		}
	}

	@ZenClass("mods.immersiveengineering.MineralMix")
	public static class MTMineralMix
	{
		private final MineralMix mix;

		public MTMineralMix(MineralMix mix)
		{
			this.mix = mix;
		}
		@ZenGetter("failChance")
		public double getFailChance()
		{
			return mix.failChance;
		}
		@ZenSetter("failChance")
		public void setFailChance(double chance)
		{
			mix.failChance = (float)chance;
		}
		/** The chances of all ores are scaled to add up to 1 */
		@ZenMethod
		public void addOre(String ore, double chance)
		{
			List<StackWithChance> outputs = new ArrayList<StackWithChance>(mix.outputs);
			Excavator.addOre(outputs, ore, chance);
			mix.outputs = MineralMix.normalize(outputs);
		}
		@ZenMethod
		public void removeOre(String ore)
		{
			List<StackWithChance> outputs = new ArrayList<StackWithChance>(mix.outputs);
			outputs.removeIf(output -> Utils.compareToOreName(output.stack, ore));
			mix.outputs = MineralMix.normalize(outputs);
		}
	}
}
