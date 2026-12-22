package blusunrize.immersiveengineering.common.blocks.shaped;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import blusunrize.immersiveengineering.client.canon.CanonModels;
import blusunrize.immersiveengineering.common.blocks.ItemBlockIEBase;
import cpw.mods.fml.common.registry.GameData;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** The signs with an icon; the metadata is the side that they hang on, and the damage of the item the icon */
public class BlockWarningSign extends BlockIEShaped
{
	public static final String[] ICONS = {"attention", "magnet", "cold", "electric", "hot", "fire", "falling", "sound", "ear_defenders", "cat", "villager",
			"turret", "creeper", "shrieker", "warden", "arrow_up", "arrow_down", "arrow_left", "arrow_right",
			"arrow_double_up", "arrow_double_down", "arrow_double_left", "arrow_double_right"};

	public BlockWarningSign()
	{
		super("warningSign", "warning_sign", Material.iron, soundTypeMetal, 3, 15, ItemBlockIEBase.class, ICONS);
	}

	@Override
	protected void addShape(IBlockAccess world, int x, int y, int z, int meta, boolean collision, List<AxisAlignedBB> boxes)
	{
		boxes.add(turn(box(.0625, .0625, 0, .9375, .9375, .0625), meta));
	}
	@Override
	protected String getProperties(IBlockAccess world, int x, int y, int z, int meta)
	{
		return "facing="+SIDES[meta%6];
	}
	private static int getIconIndex(IBlockAccess world, int x, int y, int z)
	{
		TileEntityShaped tile = TileEntityShaped.get(world, x, y, z);
		return tile==null||tile.value<0||tile.value>=ICONS.length?0: tile.value;
	}
	@Override
	public String getLook(IBlockAccess world, int x, int y, int z)
	{
		return canonId+"_"+ICONS[getIconIndex(world, x, y, z)]+"["+getProperties(world, x, y, z, world.getBlockMetadata(x, y, z))+"]";
	}
	@Override
	public String getItemLook(int damage)
	{
		return canonId+"_"+ICONS[damage%ICONS.length];
	}
	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(int side, int meta)
	{
		return CanonModels.getIcon(getItemLook(0));
	}

	@Override
	public int onBlockPlaced(World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int meta)
	{
		return 2;
	}
	@Override
	public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack)
	{
		world.setBlockMetadataWithNotify(x, y, z, getLookedAtSide(placer), 3);
		TileEntityShaped tile = TileEntityShaped.get(world, x, y, z);
		if(tile!=null)
			tile.set(stack.getItemDamage(), false);
	}
	@Override
	public int getLightValue(IBlockAccess world, int x, int y, int z)
	{
		TileEntityShaped tile = world.getBlock(x, y, z)==this?TileEntityShaped.get(world, x, y, z): null;
		return tile!=null&&tile.flag?9: 0;
	}
	/** Glowstone stands in for the glow ink, unless another mod brings it */
	private static boolean makesGlow(ItemStack stack)
	{
		if(stack==null)
			return false;
		String name = GameData.getItemRegistry().getNameForObject(stack.getItem());
		return stack.getItem()==Items.glowstone_dust || name!=null && name.endsWith(":glow_ink_sac");
	}
	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ)
	{
		ItemStack stack = player.getCurrentEquippedItem();
		TileEntityShaped tile = TileEntityShaped.get(world, x, y, z);
		if(tile==null || !makesGlow(stack))
			return false;
		if(!world.isRemote)
		{
			tile.set(tile.value, true);
			if(!player.capabilities.isCreativeMode)
				stack.stackSize--;
		}
		return true;
	}

	//The tile entity has to be there still when the drops are made
	@Override
	public boolean removedByPlayer(World world, EntityPlayer player, int x, int y, int z, boolean willHarvest)
	{
		return willHarvest || super.removedByPlayer(world, player, x, y, z, false);
	}
	@Override
	public void harvestBlock(World world, EntityPlayer player, int x, int y, int z, int meta)
	{
		super.harvestBlock(world, player, x, y, z, meta);
		world.setBlockToAir(x, y, z);
	}
	@Override
	public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int meta, int fortune)
	{
		ArrayList<ItemStack> drops = new ArrayList<ItemStack>();
		drops.add(new ItemStack(this, 1, getIconIndex(world, x, y, z)));
		return drops;
	}
	@Override
	public int getDamageValue(World world, int x, int y, int z)
	{
		return getIconIndex(world, x, y, z);
	}

	@Override
	public boolean hasTileEntity(int meta)
	{
		return true;
	}
	@Override
	public TileEntity createNewTileEntity(World world, int meta)
	{
		return new TileEntityShaped();
	}
}
