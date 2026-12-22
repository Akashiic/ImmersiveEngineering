package blusunrize.immersiveengineering.common.blocks.cloth;

import net.minecraft.block.material.Material;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import blusunrize.immersiveengineering.common.blocks.BlockIEBase;
import blusunrize.immersiveengineering.common.blocks.ItemBlockIEBase;

public class BlockClothDevices extends BlockIEBase
{


	public BlockClothDevices()
	{
		super("clothDevice", Material.cloth, 1, ItemBlockIEBase.class, "balloon");
	}
	@Override
	public boolean hasTileEntity(int meta)
	{
		return false;
	}
	@Override
	public TileEntity createNewTileEntity(World world, int meta)
	{
		return null;
	}
	@Override
	public boolean allowHammerHarvest(int meta)
	{
		return true;
	}
}
