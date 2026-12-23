package blusunrize.immersiveengineering.common.blocks.shaped;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import blusunrize.immersiveengineering.common.util.ModernSound;
import blusunrize.immersiveengineering.common.util.Utils;

/** A lamp whose light a screwdriver sets; the metadata is the side of the block that it hangs on */
public class BlockLantern extends BlockIEShaped
{
	private static final int DEFAULT_LIGHT = 14;

	public BlockLantern(String name, String canonId)
	{
		super(name, canonId, Material.iron, soundTypeMetal, 3, 15);
		this.setMetaToolNotRequired(0);
		for(int i=1; i<16; i++)
			this.setMetaToolNotRequired(i);
	}

	@Override
	protected void addShape(IBlockAccess world, int x, int y, int z, int meta, boolean collision, List<AxisAlignedBB> boxes)
	{
		boxes.add(meta==0?box(.25, .125, .25, .75, 1, .75): meta==1?box(.25, 0, .25, .75, .875, .75): turn(box(.25, .0625, .25, .75, .875, 1), meta));
	}
	@Override
	protected String getProperties(IBlockAccess world, int x, int y, int z, int meta)
	{
		return "";
	}
	@Override
	public String getLook(IBlockAccess world, int x, int y, int z)
	{
		int side = world.getBlockMetadata(x, y, z)%6;
		return canonId+"[]{base,attach_"+(side==0?'t': side==1?'b': SIDES[side].charAt(0))+"}";
	}
	@Override
	public int onBlockPlaced(World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int meta)
	{
		return side;
	}

	/** Whether the lamp is lit */
	protected boolean isLit(int meta)
	{
		return true;
	}
	@Override
	public int getLightValue(IBlockAccess world, int x, int y, int z)
	{
		if(world.getBlock(x, y, z)!=this || !isLit(world.getBlockMetadata(x, y, z)))
			return 0;
		TileEntityShaped tile = TileEntityShaped.get(world, x, y, z);
		return tile==null?DEFAULT_LIGHT: tile.value;
	}
	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ)
	{
		if(!Utils.isScrewdriver(player.getCurrentEquippedItem()))
			return false;
		TileEntityShaped tile = TileEntityShaped.get(world, x, y, z);
		if(!world.isRemote && tile!=null)
			useScrewdriver(world, x, y, z, player, tile);
		return true;
	}
	protected void useScrewdriver(World world, int x, int y, int z, EntityPlayer player, TileEntityShaped tile)
	{
		tile.set((tile.value+1)&15, tile.flag);
	}

	@Override
	public boolean hasTileEntity(int meta)
	{
		return true;
	}
	@Override
	public TileEntity createNewTileEntity(World world, int meta)
	{
		TileEntityShaped tile = new TileEntityShaped();
		tile.value = DEFAULT_LIGHT;
		return tile;
	}

	/** Lit by redstone, or without it; the metadata is the side | lit&lt;&lt;3 */
	public static class Cagelamp extends BlockLantern
	{
		private static final int LIT = 8;

		public Cagelamp(String name, String canonId)
		{
			super(name, canonId);
		}

		@Override
		protected void addShape(IBlockAccess world, int x, int y, int z, int meta, boolean collision, List<AxisAlignedBB> boxes)
		{
			int side = meta&7;
			boxes.add(side==0?box(.1875, .3125, .1875, .8125, 1, .8125): side==1?box(.1875, 0, .1875, .8125, .6875, .8125):
					turn(box(.1875, .1875, .3125, .8125, .8125, 1), side));
		}
		@Override
		public String getLook(IBlockAccess world, int x, int y, int z)
		{
			int meta = world.getBlockMetadata(x, y, z);
			return canonId+"[active="+isLit(meta)+",facing="+SIDES[(meta&7)%6]+"]";
		}
		@Override
		protected boolean isLit(int meta)
		{
			return (meta&LIT)!=0;
		}
		@Override
		protected void useScrewdriver(World world, int x, int y, int z, EntityPlayer player, TileEntityShaped tile)
		{
			if(player.isSneaking())
			{
				tile.set(tile.value, !tile.flag);
				update(world, x, y, z);
			}
			else
				super.useScrewdriver(world, x, y, z, player, tile);
		}
		@Override
		public void onBlockAdded(World world, int x, int y, int z)
		{
			super.onBlockAdded(world, x, y, z);
			update(world, x, y, z);
		}
		@Override
		public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbour)
		{
			update(world, x, y, z);
		}
		private void update(World world, int x, int y, int z)
		{
			TileEntityShaped tile = TileEntityShaped.get(world, x, y, z);
			if(world.isRemote || tile==null)
				return;
			int meta = world.getBlockMetadata(x, y, z);
			boolean lit = world.isBlockIndirectlyGettingPowered(x, y, z)^tile.flag;
			if(lit!=isLit(meta))
			{
				(lit?ModernSound.COPPER_BULB_ON: ModernSound.COPPER_BULB_OFF).play(world, x+.5, y+.5, z+.5, 1, 1);
				world.setBlockMetadataWithNotify(x, y, z, meta^LIT, 3);
			}
		}
	}
}
