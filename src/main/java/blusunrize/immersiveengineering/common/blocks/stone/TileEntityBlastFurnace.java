package blusunrize.immersiveengineering.common.blocks.stone;

import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import blusunrize.immersiveengineering.api.ApiUtils;
import blusunrize.immersiveengineering.api.crafting.BlastFurnaceRecipe;
import blusunrize.immersiveengineering.common.blocks.multiblocks.IEMultiblocks;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.FurnaceHandler;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.MultiblockTemplate;
import blusunrize.immersiveengineering.common.gui.ContainerBlastFurnace;
import blusunrize.immersiveengineering.common.gui.ContainerMachine;
import blusunrize.immersiveengineering.common.util.Lib;

public class TileEntityBlastFurnace extends TileEntityStoneFurnace<BlastFurnaceRecipe>
{
	public TileEntityBlastFurnace()
	{
		inventory.filter(0, 0, stack -> BlastFurnaceRecipe.findRecipe(stack)!=null);
		inventory.filter(1, 1, BlastFurnaceRecipe::isValidBlastFuel);
		inventory.filter(2, 3, stack -> false);
	}
	@Override
	protected FurnaceHandler<BlastFurnaceRecipe> createFurnace()
	{
		return new FurnaceHandler<BlastFurnaceRecipe>(this, 1, new int[]{0}, new int[]{2, 3});
	}
	@Override
	public MultiblockTemplate getTemplate()
	{
		return IEMultiblocks.BLAST_FURNACE;
	}
	@Override
	protected int getGuiId()
	{
		return Lib.GUIID_BlastFurnace;
	}
	@Override
	public ContainerMachine<?> createContainer(InventoryPlayer player)
	{
		return new ContainerBlastFurnace(player, this);
	}

	@Override
	public BlastFurnaceRecipe getRecipeForInput()
	{
		ItemStack input = inventory.stacks[0];
		BlastFurnaceRecipe recipe = input==null?null: BlastFurnaceRecipe.findRecipe(input);
		return recipe!=null&&input.stackSize>=ApiUtils.getInputSize(recipe.input)?recipe: null;
	}
	@Override
	public int getProcessTime(BlastFurnaceRecipe recipe)
	{
		return recipe.time;
	}
	@Override
	public int getInputAmount(BlastFurnaceRecipe recipe, int inputSlot)
	{
		return ApiUtils.getInputSize(recipe.input);
	}
	@Override
	public ItemStack getOutput(BlastFurnaceRecipe recipe, int outputSlot)
	{
		return outputSlot==2?recipe.output: recipe.slag;
	}
	@Override
	public int getBurnTime(ItemStack fuel)
	{
		return BlastFurnaceRecipe.getBlastFuelTime(fuel);
	}
	/** Whether a preheater helps, 0 for the one on the left and 1 for the right one */
	public boolean isHeated(int index)
	{
		return false;
	}
}
