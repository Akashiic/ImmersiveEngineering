package blusunrize.immersiveengineering.common.blocks.shaped;

import java.util.List;

import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.entity.boss.EntityWither;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

/** A pane that lies across any axis; the metadata is the side it faces */
public class BlockWindow extends BlockIEShaped
{
	public BlockWindow(String name, String canonId, Material material, SoundType sound, float hardness, float resistance)
	{
		super(name, canonId, material, sound, hardness, resistance);
	}

	@Override
	protected void addShape(IBlockAccess world, int x, int y, int z, int meta, boolean collision, List<AxisAlignedBB> boxes)
	{
		double min = 6.75/16, max = 9.25/16;
		boxes.add(meta<2?box(0, min, 0, 1, max, 1): meta<4?box(0, 0, min, 1, 1, max): box(min, 0, 0, max, 1, 1));
	}
	@Override
	protected String getProperties(IBlockAccess world, int x, int y, int z, int meta)
	{
		return "facing="+SIDES[meta%6];
	}
	@Override
	public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack)
	{
		Vec3 look = placer.getLookVec();
		double ax = Math.abs(look.xCoord), ay = Math.abs(look.yCoord), az = Math.abs(look.zCoord);
		int side = ay>=ax&&ay>=az?look.yCoord<0?0: 1: ax>az?look.xCoord<0?4: 5: look.zCoord<0?2: 3;
		world.setBlockMetadataWithNotify(x, y, z, side, 3);
	}
	@Override
	public boolean canEntityDestroy(IBlockAccess world, int x, int y, int z, Entity entity)
	{
		return getHardness(0)<20 || !(entity instanceof EntityWither||entity instanceof EntityDragon);
	}
}
