package blusunrize.immersiveengineering.client.manual;

import blusunrize.immersiveengineering.api.ApiUtils;
import blusunrize.immersiveengineering.api.crafting.BottlingMachineRecipe;
import blusunrize.immersiveengineering.common.crafting.canon.CanonRecipes;
import blusunrize.immersiveengineering.common.util.Utils;
import blusunrize.lib.manual.ManualInstance;
import blusunrize.lib.manual.ManualRecipeRef;
import blusunrize.lib.manual.ManualUtils;
import blusunrize.lib.manual.PositionedItemStack;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/** What the bottling machine fills */
public class ManualElementBottling extends ManualElementIECrafting
{
	private final ManualRecipeRef[] refs;

	public ManualElementBottling(ManualInstance manual, ManualRecipeRef... refs)
	{
		super(manual);
		this.refs = refs;
		recalculateCraftingRecipes();
	}

	@Override
	protected void findRecipes()
	{
		for(ManualRecipeRef ref : refs)
			for(BottlingMachineRecipe recipe : find(ref))
			{
				int rows = (recipe.outputs.size()+1)/2;
				int middle = rows*9;
				List<PositionedItemStack> stacks = new ArrayList<PositionedItemStack>();
				for(int i = 0; i<recipe.inputs.size(); i++)
					stacks.add(new PositionedItemStack(ManualUtils.getDisplayStacks(recipe.inputs.get(i).getSizedStackList()), 26-i%2*18, 8+i/2*18));
				stacks.add(new PositionedItemStack(Utils.getBucketOf(recipe.fluidInput), 48, middle-8, ApiUtils.getBucketFraction(recipe.fluidInput.amount)));
				for(int i = 0; i<recipe.outputs.size(); i++)
				{
					stacks.add(new PositionedItemStack(recipe.outputs.get(i), 70+i%2*18, 8+i/2*18));
					addProvidedItem(recipe.outputs.get(i));
				}
				addRecipe(stacks, 48, rows*18+1, rows*18+14);
			}
	}
	private static List<BottlingMachineRecipe> find(ManualRecipeRef ref)
	{
		if(ref.isRecipeName())
			return CanonRecipes.getRecipes(ref.getRecipeName(), BottlingMachineRecipe.class);
		List<BottlingMachineRecipe> found = new ArrayList<BottlingMachineRecipe>();
		if(ref.isResult())
			for(BottlingMachineRecipe recipe : BottlingMachineRecipe.recipeList)
				for(ItemStack output : recipe.outputs)
					if(output.isItemEqual(ref.getResult())&&ItemStack.areItemStackTagsEqual(output, ref.getResult()))
					{
						found.add(recipe);
						break;
					}
		return found;
	}
}
