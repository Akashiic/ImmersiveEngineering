package blusunrize.immersiveengineering.common.blocks.metal;

import java.util.List;

import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.api.energy.DieselHandler;
import blusunrize.immersiveengineering.api.energy.DieselHandler.FermenterRecipe;
import blusunrize.immersiveengineering.common.blocks.multiblocks.IEMultiblocks;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.MultiblockTemplate;
import blusunrize.immersiveengineering.common.gui.ContainerExtractor;
import blusunrize.immersiveengineering.common.util.Lib;

public class TileEntityFermenter extends TileEntityExtractor<FermenterRecipe>
{
	@Override
	public MultiblockTemplate getTemplate()
	{
		return IEMultiblocks.FERMENTER;
	}
	@Override
	protected List<FermenterRecipe> getRecipes()
	{
		return DieselHandler.fermenterList;
	}
	@Override
	protected void tickServer()
	{
		boolean enabled = redstone.isEnabled();
		work(enabled);
		if(!enabled)
			return;
		startProcesses();
		outputFluid();
		outputItem();
	}
	@Override
	protected void tickClient()
	{
		ImmersiveEngineering.proxy.handleMachineSound("fermenter", this, active, .25f, 1.5, 1.5, 1.5);
	}
	@Override
	protected int getGuiId()
	{
		return Lib.GUIID_Fermenter;
	}
	@Override
	public Container createContainer(InventoryPlayer player)
	{
		return new ContainerExtractor(player, this, 19);
	}
}
