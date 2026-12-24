package blusunrize.immersiveengineering.common.blocks.metal;

import java.util.List;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import blusunrize.immersiveengineering.api.energy.DieselHandler;
import blusunrize.immersiveengineering.api.energy.DieselHandler.SqueezerRecipe;
import blusunrize.immersiveengineering.common.blocks.multiblocks.IEMultiblocks;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.MultiblockTemplate;
import blusunrize.immersiveengineering.common.gui.ContainerExtractor;
import blusunrize.immersiveengineering.common.util.Lib;

public class TileEntitySqueezer extends TileEntityExtractor<SqueezerRecipe>
{
	private static final float PISTON_TOP = .6875f;
	private static final float PISTON_STEP = .03125f;

	@SideOnly(Side.CLIENT)
	public float piston;
	@SideOnly(Side.CLIENT)
	private boolean pistonGoesDown;

	@Override
	public MultiblockTemplate getTemplate()
	{
		return IEMultiblocks.SQUEEZER;
	}
	@Override
	protected List<SqueezerRecipe> getRecipes()
	{
		return DieselHandler.squeezerList;
	}
	@Override
	protected void tickServer()
	{
		work(redstone.isEnabled());
		startProcesses();
		outputItem();
		outputFluid();
	}
	@Override
	@SideOnly(Side.CLIENT)
	protected void tickClient()
	{
		boolean down = active&&pistonGoesDown;
		piston = down?Math.max(0, piston-PISTON_STEP): Math.min(PISTON_TOP, piston+PISTON_STEP);
		if(active)
			pistonGoesDown = down?piston>0: piston>=PISTON_TOP;
	}
	@Override
	protected int getGuiId()
	{
		return Lib.GUIID_Squeezer;
	}
	@Override
	public Container createContainer(InventoryPlayer player)
	{
		return new ContainerExtractor(player, this, 35);
	}
}
