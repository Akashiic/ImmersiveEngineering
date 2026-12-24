package blusunrize.immersiveengineering.common.blocks.shaped;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import blusunrize.immersiveengineering.common.util.Utils;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** A ladder, alone on a wall or in a cage; the metadata is the side it faces | open&lt;&lt;3 */
public class BlockMetalLadder extends BlockIEShaped
{
	private static final int OPEN = 8;
	private final boolean caged;

	public BlockMetalLadder(String name, String canonId, boolean caged)
	{
		super(name, canonId, Material.iron, soundTypeMetal, 3, 15);
		this.caged = caged;
	}

	@Override
	protected void addShape(IBlockAccess world, int x, int y, int z, int meta, boolean collision, List<AxisAlignedBB> boxes)
	{
		int facing = meta&7;
		boxes.add(turn(box(0, 0, .8125, 1, 1, 1), facing));
		if(!caged)
			return;
		boxes.add(turn(box(0, 0, 0, .0625, 1, 1), facing));
		boxes.add(turn(box(.9375, 0, 0, 1, 1, 1), facing));
		//The open side is opposite to the ladder
		if((meta&OPEN)==0)
			boxes.add(turn(box(0, 0, 0, 1, 1, .0625), facing));
	}
	@Override
	protected String getProperties(IBlockAccess world, int x, int y, int z, int meta)
	{
		return "facing="+SIDES[(meta&7)%6]+",open="+((meta&OPEN)!=0);
	}
	@Override
	public String getItemLook(int damage)
	{
		return caged?canonId: null;
	}
	@Override
	@SideOnly(Side.CLIENT)
	public String getItemIconName()
	{
		return caged?null: "immersiveengineering:metal_ladder";
	}

	@Override
	public boolean isLadder(IBlockAccess world, int x, int y, int z, EntityLivingBase entity)
	{
		return true;
	}
	private static boolean hasSupport(World world, int x, int y, int z, int facing)
	{
		ForgeDirection back = ForgeDirection.getOrientation(opposite(facing));
		return world.isSideSolid(x+back.offsetX, y, z+back.offsetZ, back.getOpposite());
	}
	@Override
	public boolean canPlaceBlockOnSide(World world, int x, int y, int z, int side)
	{
		return super.canPlaceBlockOnSide(world, x, y, z, side) && (caged || findSupport(world, x, y, z, side)>=0);
	}
	private static int findSupport(World world, int x, int y, int z, int preferred)
	{
		if(preferred>1 && hasSupport(world, x, y, z, preferred))
			return preferred;
		for(int facing=2; facing<6; facing++)
			if(hasSupport(world, x, y, z, facing))
				return facing;
		return -1;
	}
	@Override
	public int onBlockPlaced(World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int meta)
	{
		return caged?2: Math.max(2, findSupport(world, x, y, z, side));
	}
	@Override
	public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack)
	{
		if(caged)
			world.setBlockMetadataWithNotify(x, y, z, opposite(getLookedAtSide(placer)), 3);
	}
	@Override
	public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbour)
	{
		if(!caged && !hasSupport(world, x, y, z, world.getBlockMetadata(x, y, z)&7))
		{
			this.dropBlockAsItem(world, x, y, z, 0, 0);
			world.setBlockToAir(x, y, z);
		}
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ)
	{
		if(!Utils.isHammer(player.getCurrentEquippedItem()))
			return false;
		if(!world.isRemote)
		{
			int meta = world.getBlockMetadata(x, y, z);
			if(caged && player.isSneaking())
				world.setBlockMetadataWithNotify(x, y, z, meta^OPEN, 3);
			else
				rotateBlock(world, x, y, z, ForgeDirection.UP);
		}
		return true;
	}
	@Override
	public boolean rotateBlock(World world, int x, int y, int z, ForgeDirection axis)
	{
		int meta = world.getBlockMetadata(x, y, z);
		int facing = meta&7;
		for(int i=0; i<3; i++)
		{
			facing = clockwise(facing);
			if(caged || hasSupport(world, x, y, z, facing))
				return world.setBlockMetadataWithNotify(x, y, z, facing|meta&OPEN, 3);
		}
		return false;
	}
}
