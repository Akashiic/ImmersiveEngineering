package blusunrize.immersiveengineering.client.manual;

import blusunrize.immersiveengineering.api.ApiUtils;
import blusunrize.immersiveengineering.api.crafting.MixerRecipe;
import blusunrize.immersiveengineering.common.util.Utils;
import blusunrize.lib.manual.ManualInstance;
import blusunrize.lib.manual.ManualUtils;
import blusunrize.lib.manual.PositionedItemStack;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.Fluid;

import java.util.ArrayList;
import java.util.List;

/** How the mixer makes a fluid */
public class ManualElementMixer extends ManualElementIECrafting
{
	private final List<Fluid> fluids;

	public ManualElementMixer(ManualInstance manual, List<Fluid> fluids)
	{
		super(manual);
		this.fluids = fluids;
		recalculateCraftingRecipes();
	}

	@Override
	protected void findRecipes()
	{
		for(MixerRecipe recipe : MixerRecipe.recipeList)
			if(fluids.contains(recipe.fluidOutput.getFluid()))
			{
				int rows = (recipe.itemInputs.length+1)/2;
				int middle = rows*9;
				List<PositionedItemStack> stacks = new ArrayList<PositionedItemStack>();
				stacks.add(new PositionedItemStack(Utils.getBucketOf(recipe.fluidInput), 8, middle-9, ApiUtils.getBucketFraction(recipe.fluidInput.amount)));
				for(int i = 0; i<recipe.itemInputs.length; i++)
					stacks.add(new PositionedItemStack(ManualUtils.getDisplayStacks(recipe.itemInputs[i].getSizedStackList()), 32+i%2*18, i/2*18));
				ItemStack bucket = Utils.getBucketOf(recipe.fluidOutput);
				stacks.add(new PositionedItemStack(bucket, 86, middle-9, ApiUtils.getBucketFraction(recipe.fluidOutput.amount)));
				addRecipe(stacks, 69, middle-5, rows*18);
				addProvidedItem(bucket);
			}
	}
}
