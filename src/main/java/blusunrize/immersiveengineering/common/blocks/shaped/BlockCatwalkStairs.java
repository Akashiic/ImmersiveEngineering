package blusunrize.immersiveengineering.common.blocks.shaped;

import java.util.List;

import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

/** Two steps of a catwalk; the metadata is side-2 | left railing&lt;&lt;2 | right railing&lt;&lt;3 */
public class BlockCatwalkStairs extends BlockCatwalk
{
	private static final int LEFT = 4;
	private static final int RIGHT = 8;

	public BlockCatwalkStairs(String name, String canonId, Material material, SoundType sound, float hardness, float resistance)
	{
		super(name, canonId, material, sound, hardness, resistance);
	}

	@Override
	protected void addShape(IBlockAccess world, int x, int y, int z, int meta, boolean collision, List<AxisAlignedBB> boxes)
	{
		int facing = (meta&3)+2;
		double height = collision?1.5: 1;
		boxes.add(turn(box(0, 0, .5, 1, .125, 1), facing));
		boxes.add(turn(box(0, .5, 0, 1, .625, .5), facing));
		if((meta&LEFT)!=0)
		{
			boxes.add(turn(box(0, 0, .5, .0625, height, 1), facing));
			boxes.add(turn(box(0, .5, 0, .0625, height+.5, .5), facing));
		}
		if((meta&RIGHT)!=0)
		{
			boxes.add(turn(box(.9375, 0, .5, 1, height, 1), facing));
			boxes.add(turn(box(.9375, .5, 0, 1, height+.5, .5), facing));
		}
	}
	@Override
	protected String getProperties(IBlockAccess world, int x, int y, int z, int meta)
	{
		return "facing="+SIDES[(meta&3)+2]+",railing_left="+((meta&LEFT)!=0)+",railing_right="+((meta&RIGHT)!=0);
	}
	@Override
	protected int getRailing(int meta, float x, float z)
	{
		int facing = (meta&3)+2;
		boolean left = facing==2?x<0: facing==3?x>=0: facing==4?z>=0: z<0;
		return left?LEFT: RIGHT;
	}
	@Override
	public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack)
	{
		world.setBlockMetadataWithNotify(x, y, z, getLookedAtSide(placer)-2, 3);
	}
	@Override
	public boolean rotateBlock(World world, int x, int y, int z, ForgeDirection axis)
	{
		int meta = world.getBlockMetadata(x, y, z);
		return world.setBlockMetadataWithNotify(x, y, z, meta&12|clockwise((meta&3)+2)-2, 3);
	}
}
