package blusunrize.immersiveengineering.client.nei;

import java.util.ArrayList;
import java.util.List;

import blusunrize.immersiveengineering.api.crafting.BottlingMachineRecipe;
import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.blocks.multiblocks.IEMultiblocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;
import net.minecraftforge.fluids.FluidContainerRegistry;
import net.minecraftforge.fluids.FluidContainerRegistry.FluidContainerData;

public class NEIBottlingMachineHandler extends NEIMachineHandler<BottlingMachineRecipe>
{
	private final String suffix;

	public NEIBottlingMachineHandler()
	{
		this("ieBottlingMachine", null);
	}
	private NEIBottlingMachineHandler(String identifier, String suffix)
	{
		super("block.immersiveengineering.bottling_machine", identifier, 120, 56);
		this.suffix = suffix;
	}

	/** Potions have so many recipes that they get pages of their own */
	public static class Potions extends NEIBottlingMachineHandler
	{
		public Potions()
		{
			super("ieBottlingPotions", "potions");
		}
		@Override
		protected Iterable<BottlingMachineRecipe> getRecipes()
		{
			return getRecipes(true);
		}
	}
	/** The machine fills them without recipes */
	public static class Buckets extends NEIBottlingMachineHandler
	{
		public Buckets()
		{
			super("ieBottlingBuckets", "buckets");
		}
		@Override
		protected Iterable<BottlingMachineRecipe> getRecipes()
		{
			List<BottlingMachineRecipe> recipes = new ArrayList<BottlingMachineRecipe>();
			for(FluidContainerData data : FluidContainerRegistry.getRegisteredFluidContainerData())
				if(data.emptyContainer!=null&&data.emptyContainer.getItem()==Items.bucket)
					recipes.add(new BottlingMachineRecipe(data.filledContainer.copy(), new ItemStack(Items.bucket), data.fluid.copy()));
			return recipes;
		}
	}

	@Override
	public String getRecipeName()
	{
		return super.getRecipeName()+(suffix==null?"": StatCollector.translateToLocal("desc.immersiveengineering.jei.category."+suffix));
	}
	@Override
	protected Iterable<BottlingMachineRecipe> getRecipes()
	{
		return getRecipes(false);
	}
	protected static List<BottlingMachineRecipe> getRecipes(boolean potions)
	{
		List<BottlingMachineRecipe> recipes = new ArrayList<BottlingMachineRecipe>();
		for(BottlingMachineRecipe recipe : BottlingMachineRecipe.recipeList)
			if((recipe.fluidInput.getFluid()==IEContent.fluidPotion)==potions)
				recipes.add(recipe);
		return recipes;
	}
	@Override
	protected void addSlots(BottlingMachineRecipe recipe, Layout layout)
	{
		int y = 29-Math.min(recipe.inputs.size(), 3)*9;
		for(int i=0; i<recipe.inputs.size(); i++)
			layout.frame(layout.input(recipe.inputs.get(i), 1, y+i*18));
		y = 29-Math.min(recipe.outputs.size(), 3)*9;
		for(int i=0; i<recipe.outputs.size(); i++)
			layout.frame(layout.output(recipe.outputs.get(i), 101, y+i*18));
		layout.inputTank(recipe.fluidInput, Math.max(1000, recipe.fluidInput.amount), 24, 2, 16, 52);
	}
	@Override
	protected void drawPicture()
	{
		ClientUtils.drawSlot(24, 20, 16, 52);
	}
	@Override
	protected void draw(BottlingMachineRecipe recipe)
	{
		drawMachine(IEMultiblocks.BOTTLING_MACHINE, 42, 0, 3);
	}
}
