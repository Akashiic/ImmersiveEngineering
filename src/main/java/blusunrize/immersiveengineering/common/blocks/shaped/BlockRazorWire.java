package blusunrize.immersiveengineering.common.blocks.shaped;

import java.util.List;

import blusunrize.immersiveengineering.common.util.IEDamageSources;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

/** Metadata: side it faces-2 */
public class BlockRazorWire extends BlockIEShaped
{
	public BlockRazorWire()
	{
		super("razorWire", "razor_wire", Material.iron, soundTypeMetal, 3, 15);
	}

	private static TileEntityRazorWire getTile(IBlockAccess world, int x, int y, int z)
	{
		TileEntity tile = world.getTileEntity(x, y, z);
		return tile instanceof TileEntityRazorWire && tile.getWorldObj()!=null?(TileEntityRazorWire)tile: null;
	}
	@Override
	protected void addShape(IBlockAccess world, int x, int y, int z, int meta, boolean collision, List<AxisAlignedBB> boxes)
	{
		if(!collision)
		{
			boxes.add(box(0, 0, 0, 1, 1, 1));
			return;
		}
		TileEntityRazorWire tile = getTile(world, x, y, z);
		if(tile==null || !tile.isOnGround()&&!tile.isStacked())
			return;
		if(tile.hasSupport(true))
			boxes.add(turn(box(0, 0, 0, .1875, 1, 1), meta+2));
		if(tile.hasSupport(false))
			boxes.add(turn(box(.8125, 0, 0, 1, 1, 1), meta+2));
	}
	@Override
	protected String getProperties(IBlockAccess world, int x, int y, int z, int meta)
	{
		return "facing="+SIDES[(meta&3)+2];
	}
	@Override
	public String getLook(IBlockAccess world, int x, int y, int z)
	{
		TileEntityRazorWire tile = getTile(world, x, y, z);
		boolean wood = tile!=null&&(tile.isOnGround()||tile.isStacked());
		String ending = tile!=null&&tile.isStacked()?"_inverted": "";
		StringBuilder parts = new StringBuilder("wire_wide,barbs_wide");
		for(boolean left : new boolean[]{true, false})
		{
			String side = left?"left": "right";
			if(!wood || !tile.hasSupport(left))
				parts.append(",wire_"+side+",barbs_"+side);
			else
				parts.append(",wood_"+side+ending);
		}
		return super.getLook(world, x, y, z)+"{"+parts+"}";
	}

	@Override
	public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack)
	{
		world.setBlockMetadataWithNotify(x, y, z, getLookedAtSide(placer)-2, 3);
	}
	@Override
	public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor)
	{
		world.markBlockForUpdate(x, y, z);
	}
	@Override
	public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity)
	{
		if(!(entity instanceof EntityLivingBase))
			return;
		entity.motionX /= 5;
		entity.motionZ /= 5;
		EntityLivingBase living = (EntityLivingBase)entity;
		int protection = (living.getEquipmentInSlot(1)!=null?1: 0)+(living.getEquipmentInSlot(2)!=null?1: 0);
		living.attackEntityFrom(IEDamageSources.causeRazorWireDamage(), protection==2?.5f: protection==1?1: 1.5f);
	}
	@Override
	public boolean hasTileEntity(int meta)
	{
		return true;
	}
	@Override
	public TileEntity createNewTileEntity(World world, int meta)
	{
		return new TileEntityRazorWire();
	}
}
