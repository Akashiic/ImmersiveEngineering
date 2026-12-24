package blusunrize.immersiveengineering.common.blocks;

import blusunrize.immersiveengineering.ImmersiveEngineering;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.BlockStairs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.IIcon;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class BlockIEStairs extends BlockStairs
{
	public boolean hasFlavour = false;
	public boolean isFlammable = false;
	public String name;
	private final BlockIEBase base;
	private final int baseMeta;
	
	public BlockIEStairs(String name, BlockIEBase block, int meta)
	{
		super(block,meta);
		this.base = block;
		this.baseMeta = meta;
		this.name = name;
		this.setBlockName(ImmersiveEngineering.MODID+"."+name);
		GameRegistry.registerBlock(this, ItemBlockIEStairs.class, name);
		this.setCreativeTab(ImmersiveEngineering.creativeTab);
		this.useNeighborBrightness = true;
	}
	
	public BlockIEStairs setFlammable(boolean b)
	{
		this.isFlammable = b;
		return this;
	}
	
	public BlockIEStairs setHasFlavour(boolean hasFlavour)
	{
		this.hasFlavour = hasFlavour;
		return this;
	}

	@Override
	public float getBlockHardness(World world, int x, int y, int z)
	{
		return base.getHardness(baseMeta);
	}
	@Override
	public float getExplosionResistance(Entity entity, World world, int x, int y, int z, double explosionX, double explosionY, double explosionZ)
	{
		return base.getResistance(baseMeta);
	}
	@Override
	public boolean canHarvestBlock(EntityPlayer player, int meta)
	{
		return base.canHarvestBlock(player, baseMeta);
	}
	@Override
	public String getHarvestTool(int meta)
	{
		return base.getHarvestTool(baseMeta);
	}
	@Override
	public int getHarvestLevel(int meta)
	{
		return base.getHarvestLevel(baseMeta);
	}
	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(IBlockAccess world, int x, int y, int z, int side)
	{
		return base.getIcon(world, x, y, z, side, baseMeta);
	}

	@Override
	public AxisAlignedBB getSelectedBoundingBoxFromPool(World world, int x, int y, int z)
	{
		this.setBlockBounds(0,0,0, 1,1,1);
		return super.getCollisionBoundingBoxFromPool(world, x, y, z);
	}

	@Override
	public boolean isFlammable(IBlockAccess world, int x, int y, int z, ForgeDirection face)
	{
		return isFlammable;
	}
	@Override
	public int getFlammability(IBlockAccess world, int x, int y, int z, ForgeDirection face)
	{
		return isFlammable?20:0;
	}
	@Override
	public int getFireSpreadSpeed(IBlockAccess world, int x, int y, int z, ForgeDirection face)
	{
		return isFlammable?5:0;
	}
}