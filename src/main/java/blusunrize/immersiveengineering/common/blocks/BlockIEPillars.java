package blusunrize.immersiveengineering.common.blocks;

import net.minecraft.block.material.Material;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Up to four pillars that lie along any axis, with the metadata of vanilla logs: type | axis&lt;&lt;2, where the axes are y, x, z */
public class BlockIEPillars extends BlockIECubes
{
	/** @param pillars each with an end and a side texture */
	public BlockIEPillars(String name, Material material, SoundType sound, Cube... pillars)
	{
		super(name, material, sound, pillars);
		for(int axis=1; axis<3; axis++)
			for(int i=0; i<pillars.length; i++)
				apply(i|axis<<2, pillars[i]);
	}

	@Override
	public int getRenderType()
	{
		//Turns the side textures of logs
		return 31;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(int side, int meta)
	{
		int type = meta&3;
		if(type>=icons.length)
			return null;
		int axis = side<2?0: side<4?2: 1;
		return icons[type][axis==meta>>2?0: 2];
	}

	@Override
	public int onBlockPlaced(World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int meta)
	{
		return meta&3|(side<2?0: side<4?8: 4);
	}
	@Override
	public int damageDropped(int meta)
	{
		return meta&3;
	}
	@Override
	public int getLightOpacity(IBlockAccess world, int x, int y, int z)
	{
		return 255;
	}
}
