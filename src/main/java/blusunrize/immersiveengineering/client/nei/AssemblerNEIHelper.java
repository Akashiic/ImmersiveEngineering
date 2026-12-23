package blusunrize.immersiveengineering.client.nei;

import java.util.HashMap;
import java.util.Map;

import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.client.gui.GuiAssembler;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityAssembler;
import blusunrize.immersiveengineering.common.util.network.MessageGhostSlots;
import codechicken.nei.PositionedStack;
import codechicken.nei.api.IOverlayHandler;
import codechicken.nei.recipe.IRecipeHandler;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.ItemStack;

/** Puts crafting recipes into the first free pattern of the assembler */
public class AssemblerNEIHelper implements IOverlayHandler
{
	private static final int GRID = 9;
	/** Where the grid is on the pages of crafting recipes */
	private static final int GRID_X = 25;
	private static final int GRID_Y = 6;

	/** @return -1 if there is none */
	private static int getFreePattern(TileEntityAssembler machine)
	{
		for(int i = 0; i < machine.patterns.length; i++)
			if(machine.patterns[i].getOutput()==null)
				return i;
		return -1;
	}
	@Override
	public boolean canFillCraftingGrid(GuiContainer gui, IRecipeHandler recipe, int index)
	{
		return getFreePattern(((GuiAssembler)gui).getMachine())>=0;
	}
	@Override
	public void overlayRecipe(GuiContainer gui, IRecipeHandler recipe, int index, boolean shift)
	{
		int pattern = getFreePattern(((GuiAssembler)gui).getMachine());
		if(pattern<0)
			return;
		Map<Integer, ItemStack> slots = new HashMap<Integer, ItemStack>();
		for(int i = 0; i < GRID; i++)
			slots.put(pattern*(GRID+1)+i, null);
		for(PositionedStack stack : recipe.getIngredientStacks(index))
		{
			int column = (stack.relx-GRID_X)/18;
			int row = (stack.rely-GRID_Y)/18;
			if(column>=0&&column<3&&row>=0&&row<3)
				slots.put(pattern*(GRID+1)+row*3+column, stack.items[0]);
		}
		ImmersiveEngineering.packetHandler.sendToServer(new MessageGhostSlots(slots));
	}
}
