package blusunrize.immersiveengineering.common.blocks.stone;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import blusunrize.immersiveengineering.common.blocks.BlockIECubes;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** The clinker bricks that face somewhere: the sill faces up or down, the quoin (from metadata 2) north, south, west or east */
public class BlockClinkerBrick extends BlockIECubes
{
	private static final String BRICK = "stone_decoration/clinker_brick/clinker_brick0";
	private static final String[] FACINGS = {"north", "south", "west", "east"};

	public BlockClinkerBrick()
	{
		super("clinkerBrick", Material.rock, Block.soundTypeStone,
				new Cube("sill", 2, 8, "minecraft:hardened_clay_stained_white", BRICK, "stone_decoration/clinker_brick/clinker_brick_sill_side_up"),
				new Cube("sill", 2, 8, BRICK, "minecraft:hardened_clay_stained_white", "stone_decoration/clinker_brick/clinker_brick_sill_side_down"),
				new Cube("quoin", 2, 8, BRICK),
				new Cube("quoin", 2, 8, BRICK),
				new Cube("quoin", 2, 8, BRICK),
				new Cube("quoin", 2, 8, BRICK));
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister iconRegister)
	{
		super.registerBlockIcons(iconRegister);
		for(int i=0; i<FACINGS.length; i++)
			for(int side=0; side<6; side++)
				icons[2+i][side] = iconRegister.registerIcon("immersiveengineering:stone_decoration/clinker_brick/quoin_"+FACINGS[i]+"_"+side);
	}

	@Override
	public int onBlockPlaced(World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int meta)
	{
		if(meta<2)
			return side==1||side>1&&hitY<.5?0: 1;
		return meta;
	}
	@Override
	public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack)
	{
		if(world.getBlockMetadata(x, y, z)>=2)
		{
			//Towards the player: south, west, north, east of the view
			int view = MathHelper.floor_double(placer.rotationYaw*4/360+.5)&3;
			world.setBlockMetadataWithNotify(x, y, z, 2+(view==0?0: view==1?3: view==2?1: 2), 2);
		}
	}
	@Override
	public int damageDropped(int meta)
	{
		return meta<2?0: 2;
	}
	@Override
	@SideOnly(Side.CLIENT)
	public void getSubBlocks(Item item, CreativeTabs tab, List list)
	{
		list.add(new ItemStack(item, 1, 0));
		list.add(new ItemStack(item, 1, 2));
	}
}
