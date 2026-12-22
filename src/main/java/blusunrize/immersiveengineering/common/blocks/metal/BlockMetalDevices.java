package blusunrize.immersiveengineering.common.blocks.metal;

import net.minecraft.block.material.Material;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import blusunrize.immersiveengineering.common.blocks.BlockIEBase;
import blusunrize.immersiveengineering.common.blocks.ItemBlockIEBase;

public class BlockMetalDevices extends BlockIEBase
{

	public static final int META_capacitorLV=1;
	public static final int META_capacitorMV=3;
	public static final int META_capacitorHV=7;
	public static final int META_dynamo=9;
	public static final int META_thermoelectricGen=10;
	public static final int META_conveyorBelt=11;
	public static final int META_furnaceHeater=12;
	public static final int META_sorter=13;
	public static final int META_sampleDrill=14;
	public static final int META_conveyorDropper=15;

	public BlockMetalDevices()
	{
		super("metalDevice", Material.iron, 4, ItemBlockIEBase.class,
				"","capacitorLV",
				"","capacitorMV","",
				"","","capacitorHV","",
				"dynamo","thermoelectricGen",
				"conveyorBelt","furnaceHeater","sorter",
				"sampleDrill","conveyorDropper");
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
