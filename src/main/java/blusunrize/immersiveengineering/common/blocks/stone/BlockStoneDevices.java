package blusunrize.immersiveengineering.common.blocks.stone;

import java.util.List;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import blusunrize.immersiveengineering.common.blocks.BlockIEBase;
import blusunrize.immersiveengineering.common.blocks.ItemBlockIEBase;

/** Coal coke as the ore dictionary knows it, and insulating glass */
public class BlockStoneDevices extends BlockIEBase
{
	public BlockStoneDevices()
	{
		super("stoneDevice", Material.rock, 1, ItemBlockIEBase.class, "hempcrete", "cokeOven", "blastFurnace", "coalCoke", "insulatorGlass");
		setHardness(2.0F);
		setResistance(20f);
		setMetaStrength(4, .5f, .5f);
	}

	@Override
	public void getSubBlocks(Item item, CreativeTabs tab, List list)
	{
		list.add(new ItemStack(item, 1, 4));
	}
	@Override
	public boolean isOpaqueCube()
	{
		return false;
	}
	@Override
	public int getRenderBlockPass()
	{
		return 1;
	}
	@Override
	public boolean isSideSolid(IBlockAccess world, int x, int y, int z, ForgeDirection side)
	{
		return true;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister iconRegister)
	{
		for(int i=0; i<icons.length; i++)
			icons[i][0] = iconRegister.registerIcon("immersiveengineering:"+name+"_"+(i<3?subNames[4]: subNames[i]));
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
	public boolean allowHammerHarvest(int metadata)
	{
		return false;
	}
}
