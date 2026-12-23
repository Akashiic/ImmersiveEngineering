package blusunrize.immersiveengineering.common.blocks.connectors;

import java.util.ArrayList;
import java.util.Collection;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import blusunrize.immersiveengineering.api.MultiblockHandler.IMultiblock;
import blusunrize.immersiveengineering.api.wires.Connection;
import blusunrize.immersiveengineering.api.wires.ConnectionPoint;
import blusunrize.immersiveengineering.api.wires.GlobalWireNetwork;
import blusunrize.immersiveengineering.api.wires.WireType;
import blusunrize.immersiveengineering.api.wires.utils.WireUtils;
import blusunrize.immersiveengineering.common.IEContent;

/** Two connectors on opposite sides of a full block become a way through it */
public class FeedthroughMultiblock implements IMultiblock
{
	@Override
	public String getUniqueName()
	{
		return "IE:Feedthrough";
	}
	@Override
	public boolean isBlockTrigger(Block block, int meta)
	{
		return TileEntityFeedthrough.getWireOf(block)!=null;
	}

	/** @return the point of a connector that faces that side and has one wire at most, or null */
	private static ConnectionPoint findConnector(World world, int x, int y, int z, int facing)
	{
		TileEntity tile = world.getTileEntity(x, y, z);
		if(!(tile instanceof TileEntityWired) || ((TileEntityWired)tile).getFacing()!=facing)
			return null;
		ConnectionPoint point = ((TileEntityWired)tile).getConnectionPoints().iterator().next();
		return getWires(world, point).size()>1?null: point;
	}
	private static Collection<Connection> getWires(World world, ConnectionPoint point)
	{
		return new ArrayList<Connection>(GlobalWireNetwork.getNetwork(world).getLocalNet(point).getConnections(point));
	}

	@Override
	public boolean createStructure(World world, int x, int y, int z, int side, EntityPlayer player)
	{
		if(!(world.getTileEntity(x, y, z) instanceof TileEntityWired))
			return false;
		side = ((TileEntityWired)world.getTileEntity(x, y, z)).getFacing();
		ForgeDirection dir = ForgeDirection.getOrientation(side);
		int mx = x+dir.offsetX, my = y+dir.offsetY, mz = z+dir.offsetZ;
		int ox = mx+dir.offsetX, oy = my+dir.offsetY, oz = mz+dir.offsetZ;
		WireType type = TileEntityFeedthrough.getWireOf(world.getBlock(x, y, z));
		Block middle = world.getBlock(mx, my, mz);
		int middleMeta = world.getBlockMetadata(mx, my, mz);
		if(type==null || TileEntityFeedthrough.getWireOf(world.getBlock(ox, oy, oz))!=type || !isFullBlock(world, mx, my, mz, middle, middleMeta))
			return false;
		ConnectionPoint here = findConnector(world, x, y, z, side), other = findConnector(world, ox, oy, oz, side^1);
		if(here==null || other==null)
			return false;
		Collection<Connection> wiresHere = getWires(world, here), wiresOther = getWires(world, other);
		for(Connection wire : wiresOther)
		{
			ConnectionPoint end = wire.getOtherEnd(other);
			if(end.equals(here))
				return false;
			for(Connection wireHere : wiresHere)
				if(wireHere.isEnd(end))
					return false;
		}
		if(world.isRemote)
			return true;
		TileEntityFeedthrough master = place(world, mx, my, mz, side, type, middle, middleMeta, 0);
		if(master==null)
			return false;
		for(Connection wire : wiresOther)
			WireUtils.moveConnectionEnd(wire, other, master.getPointAt(1), world);
		for(Connection wire : wiresHere)
			WireUtils.moveConnectionEnd(wire, here, master.getPointAt(-1), world);
		place(world, x, y, z, side, type, middle, middleMeta, -1);
		place(world, ox, oy, oz, side, type, middle, middleMeta, 1);
		return true;
	}
	private static boolean isFullBlock(World world, int x, int y, int z, Block block, int meta)
	{
		if(block.hasTileEntity(meta) || block.isAir(world, x, y, z) || block.getRenderType()==-1 || Item.getItemFromBlock(block)==null)
			return false;
		block.setBlockBoundsBasedOnState(world, x, y, z);
		return block.getBlockBoundsMinX()==0 && block.getBlockBoundsMinY()==0 && block.getBlockBoundsMinZ()==0
				&& block.getBlockBoundsMaxX()==1 && block.getBlockBoundsMaxY()==1 && block.getBlockBoundsMaxZ()==1 && !block.getMaterial().isLiquid();
	}
	private static TileEntityFeedthrough place(World world, int x, int y, int z, int facing, WireType type, Block middle, int middleMeta, int offset)
	{
		//The network asks for the points as soon as the tile is there
		TileEntityFeedthrough tile = new TileEntityFeedthrough();
		tile.reference = type;
		tile.middle = middle;
		tile.middleMeta = middleMeta;
		tile.offset = offset;
		world.setBlock(x, y, z, IEContent.blockFeedthrough, facing, 3);
		world.setTileEntity(x, y, z, tile);
		world.markBlockForUpdate(x, y, z);
		world.func_147451_t(x, y, z);
		return tile;
	}

	@Override
	public ItemStack[][][] getStructureManual()
	{
		ItemStack connector = new ItemStack(IEContent.blockConnectorLV);
		return new ItemStack[][][]{{{connector, new ItemStack(Blocks.bookshelf), connector}}};
	}
	@Override
	public ItemStack[] getTotalMaterials()
	{
		return new ItemStack[]{new ItemStack(IEContent.blockConnectorLV, 2), new ItemStack(Blocks.bookshelf)};
	}
	@Override
	public String getManualName()
	{
		return "immersiveengineering:feedthrough";
	}
	@Override
	public void placeForManual(World world)
	{
		world.setBlock(0, 0, 0, IEContent.blockConnectorLV, 5, 0);
		world.setBlock(1, 0, 0, Blocks.bookshelf, 0, 0);
		world.setBlock(2, 0, 0, IEContent.blockConnectorLV, 4, 0);
	}
	@Override
	public float getManualScale()
	{
		return 12;
	}
	@Override
	@SideOnly(Side.CLIENT)
	public boolean canRenderFormedStructure()
	{
		return false;
	}
	@Override
	@SideOnly(Side.CLIENT)
	public void renderFormedStructure()
	{
	}
}
