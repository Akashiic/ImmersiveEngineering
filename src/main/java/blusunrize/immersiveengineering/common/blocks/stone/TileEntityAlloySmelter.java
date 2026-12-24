package blusunrize.immersiveengineering.common.blocks.stone;

import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityFurnace;
import blusunrize.immersiveengineering.api.crafting.AlloyRecipe;
import blusunrize.immersiveengineering.common.blocks.multiblocks.IEMultiblocks;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.FurnaceHandler;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.MultiblockTemplate;
import blusunrize.immersiveengineering.common.gui.ContainerAlloySmelter;
import blusunrize.immersiveengineering.common.gui.ContainerMachine;
import blusunrize.immersiveengineering.common.util.Lib;

public class TileEntityAlloySmelter extends TileEntityStoneFurnace<AlloyRecipe>
{
	public TileEntityAlloySmelter()
	{
		inventory.filter(2, 2, TileEntityFurnace::isItemFuel);
		inventory.filter(3, 3, stack -> false);
	}
	@Override
	protected FurnaceHandler<AlloyRecipe> createFurnace()
	{
		return new FurnaceHandler<AlloyRecipe>(this, 2, new int[]{0, 1}, new int[]{3});
	}
	@Override
	public MultiblockTemplate getTemplate()
	{
		return IEMultiblocks.ALLOY_SMELTER;
	}
	@Override
	protected int getGuiId()
	{
		return Lib.GUIID_AlloySmelter;
	}
	@Override
	public ContainerMachine<?> createContainer(InventoryPlayer player)
	{
		return new ContainerAlloySmelter(player, this);
	}

	@Override
	public AlloyRecipe getRecipeForInput()
	{
		return AlloyRecipe.findRecipe(inventory.stacks[0], inventory.stacks[1]);
	}
	@Override
	public int getProcessTime(AlloyRecipe recipe)
	{
		return recipe.time;
	}
	@Override
	public int getInputAmount(AlloyRecipe recipe, int inputSlot)
	{
		return (recipe.input0.matchesItemStackIgnoringSize(inventory.stacks[inputSlot])?recipe.input0: recipe.input1).inputSize;
	}
	@Override
	public ItemStack getOutput(AlloyRecipe recipe, int outputSlot)
	{
		return recipe.output;
	}
	@Override
	public int getBurnTime(ItemStack fuel)
	{
		return TileEntityFurnace.getItemBurnTime(fuel);
	}
}
