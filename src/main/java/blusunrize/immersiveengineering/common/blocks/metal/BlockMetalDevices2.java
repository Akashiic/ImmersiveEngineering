package blusunrize.immersiveengineering.common.blocks.metal;

import net.minecraft.block.material.Material;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import blusunrize.immersiveengineering.common.blocks.BlockIEBase;
import blusunrize.immersiveengineering.common.blocks.ItemBlockIEBase;

public class BlockMetalDevices2 extends BlockIEBase
{
	public static final int META_fluidPipe=5;
	public static final int META_fluidPump=6;
	public static final int META_barrel=7;
	public static final int META_capacitorCreative=8;
	public static final int META_chargingStation = 10;
	public static final int META_blastFurnacePreheater = 11;
	public static final int META_gardenCloche = 12;

	public BlockMetalDevices2()
	{
		super("metalDevice2", Material.iron, 1, ItemBlockIEBase.class,
				"","","","","","fluidPipe", "fluidPump", "barrel", "capacitorCreative", "","chargingStation","blastFurnacePreheater","gardenCloche");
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
