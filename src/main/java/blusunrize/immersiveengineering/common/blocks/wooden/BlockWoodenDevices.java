package blusunrize.immersiveengineering.common.blocks.wooden;

import net.minecraft.block.material.Material;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import blusunrize.immersiveengineering.common.Config;
import blusunrize.immersiveengineering.common.blocks.BlockIEBase;
import blusunrize.immersiveengineering.common.blocks.ItemBlockIEBase;

public class BlockWoodenDevices extends BlockIEBase
{


	public BlockWoodenDevices()
	{
		super("woodenDevice", Material.wood, Config.getBoolean("christmas")?2:1, ItemBlockIEBase.class, "post","watermill","windmill","windmillAdvanced","crate","modificationWorkbench","barrel");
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
