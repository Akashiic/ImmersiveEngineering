package blusunrize.immersiveengineering.common.blocks;

import java.util.List;

import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFenceGate;
import net.minecraft.block.BlockWall;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.common.crafting.canon.CanonNames;

/** Walls that look and break like full blocks */
public class BlockIEWalls extends BlockWall
{
	private final BlockIEBase[] bases;
	private final int[] baseMetas;
	private final String[][] textures;
	private final int[] variants;
	@SideOnly(Side.CLIENT)
	private IIcon[][][] icons;

	/** @param bases the full blocks, each one an ItemStack of a BlockIEBase */
	public BlockIEWalls(String name, ItemStack... bases)
	{
		super(Block.getBlockFromItem(bases[0].getItem()));
		this.bases = new BlockIEBase[bases.length];
		this.baseMetas = new int[bases.length];
		this.textures = new String[bases.length][];
		this.variants = new int[bases.length];
		for(int i=0; i<bases.length; i++)
		{
			this.bases[i] = (BlockIEBase)Block.getBlockFromItem(bases[i].getItem());
			this.baseMetas[i] = bases[i].getItemDamage();
		}
		this.setBlockName(ImmersiveEngineering.MODID+"."+name);
		GameRegistry.registerBlock(this, ItemBlockIEWalls.class, name);
		this.setCreativeTab(ImmersiveEngineering.creativeTab);
	}

	/** Gives a wall top and side textures of its own, numbered from 0 if there are several */
	public BlockIEWalls setTexture(int meta, String top, String side, int variants)
	{
		this.textures[meta] = new String[]{top, side};
		this.variants[meta] = variants;
		return this;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister iconRegister)
	{
		icons = new IIcon[textures.length][][];
		for(int i=0; i<textures.length; i++)
			if(textures[i]!=null)
			{
				icons[i] = new IIcon[Math.max(1, variants[i])][2];
				for(int variant=0; variant<icons[i].length; variant++)
					for(int j=0; j<2; j++)
						icons[i][variant][j] = iconRegister.registerIcon("immersiveengineering:"+textures[i][j]+(variants[i]>0?variant: ""));
			}
	}
	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(int side, int meta)
	{
		meta = Math.min(meta, bases.length-1);
		return side>0&&icons!=null&&icons[meta]!=null?icons[meta][0][side==1?0: 1]: bases[meta].getIcon(side, baseMetas[meta]);
	}
	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(IBlockAccess world, int x, int y, int z, int side)
	{
		int meta = Math.min(world.getBlockMetadata(x, y, z), bases.length-1);
		if(side>0 && icons[meta]!=null)
			return icons[meta][BlockIEBase.getVariant(x, y, z, icons[meta].length)][side==1?0: 1];
		return bases[meta].getIcon(world, x, y, z, side, baseMetas[meta]);
	}

	@Override
	public boolean canConnectWallTo(IBlockAccess world, int x, int y, int z)
	{
		Block block = world.getBlock(x, y, z);
		return block instanceof BlockWall || block instanceof BlockFenceGate || super.canConnectWallTo(world, x, y, z);
	}
	@Override
	public boolean canPlaceTorchOnTop(World world, int x, int y, int z)
	{
		return true;
	}

	@Override
	public float getBlockHardness(World world, int x, int y, int z)
	{
		int meta = Math.min(world.getBlockMetadata(x, y, z), bases.length-1);
		return bases[meta].getHardness(baseMetas[meta]);
	}
	@Override
	public float getExplosionResistance(Entity entity, World world, int x, int y, int z, double explosionX, double explosionY, double explosionZ)
	{
		int meta = Math.min(world.getBlockMetadata(x, y, z), bases.length-1);
		return bases[meta].getResistance(baseMetas[meta]);
	}
	@Override
	public boolean canHarvestBlock(EntityPlayer player, int meta)
	{
		return meta>=bases.length || bases[meta].canHarvestBlock(player, baseMetas[meta]);
	}
	@Override
	public String getHarvestTool(int meta)
	{
		return meta<bases.length?bases[meta].getHarvestTool(baseMetas[meta]): null;
	}
	@Override
	public int getHarvestLevel(int meta)
	{
		return meta<bases.length?bases[meta].getHarvestLevel(baseMetas[meta]): -1;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void getSubBlocks(Item item, CreativeTabs tab, List list)
	{
		for(int i=0; i<bases.length; i++)
			list.add(new ItemStack(item, 1, i));
	}

	public static class ItemBlockIEWalls extends ItemBlock
	{
		public ItemBlockIEWalls(Block block)
		{
			super(block);
			setHasSubtypes(true);
		}

		@Override
		public int getMetadata(int damage)
		{
			return damage;
		}
		@Override
		public String getItemStackDisplayName(ItemStack stack)
		{
			return CanonNames.getDisplayName(stack, super.getItemStackDisplayName(stack));
		}
		@Override
		public String getUnlocalizedName(ItemStack stack)
		{
			BlockIEWalls walls = (BlockIEWalls)field_150939_a;
			int meta = Math.min(stack.getItemDamage(), walls.bases.length-1);
			return getUnlocalizedName()+"."+walls.bases[meta].subNames[walls.baseMetas[meta]];
		}
	}
}
