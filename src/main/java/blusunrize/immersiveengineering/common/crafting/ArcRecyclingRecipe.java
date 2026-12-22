package blusunrize.immersiveengineering.common.crafting;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.item.ItemStack;
import blusunrize.immersiveengineering.api.ApiUtils;
import blusunrize.immersiveengineering.api.IEApi;
import blusunrize.immersiveengineering.api.crafting.ArcFurnaceRecipe;
import blusunrize.immersiveengineering.common.util.Utils;

/** Gives back the metal that something was made of; worn out things give less */
public class ArcRecyclingRecipe extends ArcFurnaceRecipe
{
	/** One ingot of each metal */
	private final List<ItemStack> ingots;
	private final List<Double> amounts;

	public ArcRecyclingRecipe(List<ItemStack> ingots, List<Double> amounts, ItemStack input, int time, int energyPerTick)
	{
		super(getOutputs(ingots, amounts, 1).get(0), input, null, time, energyPerTick);
		this.ingots = ingots;
		this.amounts = amounts;
		setSpecialRecipeType(RECYCLING);
	}

	public static List<ItemStack> getOutputs(List<ItemStack> ingots, List<Double> amounts, double factor)
	{
		List<ItemStack> outputs = new ArrayList<ItemStack>();
		for(int i=0; i<ingots.size(); i++)
		{
			double amount = amounts.get(i)*factor;
			if(amount>=1)
				outputs.add(Utils.copyStackWithAmount(ingots.get(i), (int)amount));
			int nuggets = (int)((amount-(int)amount)*9+1e-6);
			if(nuggets<=0)
				continue;
			String[] type = ApiUtils.getMetalComponentTypeAndMetal(ingots.get(i), "ingot");
			ItemStack nugget = type==null?null: IEApi.getPreferredOreStack("nugget"+type[1]);
			if(nugget!=null)
				outputs.add(Utils.copyStackWithAmount(nugget, nuggets));
		}
		return outputs;
	}

	@Override
	public List<ItemStack> getItemOutputs()
	{
		return getOutputs(ingots, amounts, 1);
	}
	@Override
	public List<ItemStack> generateActualOutput(ItemStack input, ItemStack[] additives, long seed)
	{
		if(input==null)
			return new ArrayList<ItemStack>();
		double left = input.isItemStackDamageable()?(input.getMaxDamage()-input.getItemDamage())/(double)input.getMaxDamage(): 1;
		return getOutputs(ingots, amounts, left);
	}
}
