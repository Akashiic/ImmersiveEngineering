package blusunrize.immersiveengineering.common.blocks.multiblocks;

import net.minecraft.block.Block;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import blusunrize.immersiveengineering.client.render.MachineRenderer;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityExcavator;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Cell;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.MultiblockTemplate;

/** Puts the wheel together as well, if it is there */
public class ExcavatorMultiblock extends MultiblockTemplate
{
	public ExcavatorMultiblock()
	{
		super("IE:Excavator", "excavator", new Cell(1, 1, 5), new Cell(1, 1, 5), new Cell(3, 3, 6), 12, TileEntityExcavator::new);
	}

	@Override
	public boolean createStructure(World world, int x, int y, int z, int side, EntityPlayer player)
	{
		if(!super.createStructure(world, x, y, z, side, player))
			return false;
		TileEntity tile = world.getTileEntity(x, y, z);
		if(!world.isRemote&&tile instanceof TileEntityExcavator)
		{
			Cell wheel = ((TileEntityExcavator)tile).toWorld(TileEntityExcavator.WHEEL_CENTER);
			IEMultiblocks.BUCKET_WHEEL.createStructure(world, wheel.x, wheel.y, wheel.z, TileEntityExcavator.turnCounterClockwise(side), player);
		}
		return true;
	}

	static class WithWheel extends MultiblockTemplate
	{
		WithWheel()
		{
			super("IE:ExcavatorDemo", "excavator_full", new Cell(1, 3, 7), new Cell(1, 3, 7), new Cell(3, 7, 8), 12, () -> null);
		}
		@Override
		public String getManualName()
		{
			return "immersiveengineering:excavator_demo";
		}
		@Override
		public boolean isBlockTrigger(Block block, int meta)
		{
			return false;
		}
		@Override
		@SideOnly(Side.CLIENT)
		public void renderFormedStructure()
		{
			MachineRenderer.renderInManual(IEMultiblocks.EXCAVATOR, -.5f, -.5f, 3, 0);
			MachineRenderer.renderInManual(IEMultiblocks.BUCKET_WHEEL, -.5f, -.5f, -1, 90);
		}
	}
}
