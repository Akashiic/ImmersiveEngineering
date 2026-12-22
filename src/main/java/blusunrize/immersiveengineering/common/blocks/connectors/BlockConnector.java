package blusunrize.immersiveengineering.common.blocks.connectors;

import java.util.List;
import java.util.function.Supplier;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.client.ForgeHooksClient;
import blusunrize.immersiveengineering.api.TargetingInfo;
import blusunrize.immersiveengineering.api.wires.Connection;
import blusunrize.immersiveengineering.api.wires.ConnectionPoint;
import blusunrize.immersiveengineering.common.blocks.shaped.BlockIEShaped;
import blusunrize.immersiveengineering.common.util.Utils;

/** All blocks at which wires end; what they do is in their {@link TileEntityWired} */
public class BlockConnector extends BlockIEShaped
{
	public enum Placement
	{
		/** Facing the block it was put on */
		ATTACHED,
		/** Facing away from it */
		SIDE,
		/** Facing the side that the player looks to */
		LOOKED_AT,
		/** Facing the player */
		TO_PLAYER,
		/** Attached to a wall or facing the side that the player looks to */
		WALL_OR_LOOKED_AT,
		/** Any side that the player looks to */
		LOOKED_AT_3D,
		LOOKED_AT_3D_NOT_DOWN,
		DOWN,
		/** Attached to a post beside it */
		POST;

		int getFacing(World world, int x, int y, int z, int side, EntityLivingBase placer)
		{
			switch(this)
			{
				case ATTACHED:
					return side^1;
				case SIDE:
					return side;
				case LOOKED_AT:
					return getLookedAtSide(placer);
				case TO_PLAYER:
					return getLookedAtSide(placer)^1;
				case WALL_OR_LOOKED_AT:
					return side>=2?side^1: getLookedAtSide(placer);
				case LOOKED_AT_3D:
				case LOOKED_AT_3D_NOT_DOWN:
					double pitch = Math.toRadians(placer.rotationPitch), yaw = Math.toRadians(placer.rotationYaw);
					double horizontal = Math.cos(pitch)*Math.max(Math.abs(Math.cos(yaw)), Math.abs(Math.sin(yaw)));
					int looked = Math.abs(Math.sin(pitch))<horizontal?getLookedAtSide(placer): pitch>0?0: 1;
					return this==LOOKED_AT_3D_NOT_DOWN&&looked==0?1: looked;
				case POST:
					return TileEntityPostTransformer.findPost(world, x, y, z, side^1);
				default:
					return 0;
			}
		}
	}

	final Placement placement;
	final int height;
	private final Supplier<? extends TileEntityWired> tile;

	public BlockConnector(String name, String canonId, Supplier<? extends TileEntityWired> tile, Placement placement)
	{
		this(name, canonId, tile, placement, 1);
	}
	public BlockConnector(String name, String canonId, Supplier<? extends TileEntityWired> tile, Placement placement, int height)
	{
		super(name, canonId, Material.iron, soundTypeMetal, 3, 15, ItemBlockConnector.class, canonId);
		this.tile = tile;
		this.placement = placement;
		this.height = height;
	}

	private static TileEntityWired getTile(IBlockAccess world, int x, int y, int z)
	{
		TileEntity tile = world.getTileEntity(x, y, z);
		return tile instanceof TileEntityWired && tile.getWorldObj()!=null?(TileEntityWired)tile: null;
	}
	@Override
	public boolean hasTileEntity(int meta)
	{
		return true;
	}
	@Override
	public TileEntity createNewTileEntity(World world, int meta)
	{
		return tile.get();
	}

	@Override
	protected void addShape(IBlockAccess world, int x, int y, int z, int meta, boolean collision, List<AxisAlignedBB> boxes)
	{
		TileEntityWired tile = getTile(world, x, y, z);
		if(tile!=null)
			tile.addShape(boxes);
	}
	@Override
	protected String getProperties(IBlockAccess world, int x, int y, int z, int meta)
	{
		return "";
	}
	@Override
	public String getLook(IBlockAccess world, int x, int y, int z)
	{
		TileEntityWired tile = getTile(world, x, y, z);
		return tile==null?null: tile.getLook(canonId);
	}
	@Override
	public int getTint(IBlockAccess world, int x, int y, int z, int index, String part)
	{
		TileEntityWired tile = getTile(world, x, y, z);
		return tile==null?0xffffff: tile.getTint(part);
	}
	@Override
	public int getLightValue(IBlockAccess world, int x, int y, int z)
	{
		TileEntityWired tile = world.getBlock(x, y, z)==this?getTile(world, x, y, z): null;
		return tile==null?0: tile.getLight();
	}
	/** Glass is drawn with the see-through blocks */
	@Override
	@SideOnly(Side.CLIENT)
	public int getRenderBlockPass()
	{
		return hasGlass()?1: 0;
	}
	@Override
	@SideOnly(Side.CLIENT)
	public boolean canRenderInPass(int pass)
	{
		if(!hasGlass())
			return pass==0;
		ForgeHooksClient.setRenderPass(pass);
		return true;
	}
	private boolean hasGlass()
	{
		return canonId.equals("connector_probe") || canonId.equals("floodlight");
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ)
	{
		TileEntityWired tile = getTile(world, x, y, z);
		ItemStack held = player.getCurrentEquippedItem();
		if(tile==null)
			return false;
		if(Utils.isHammer(held))
			return tile.useHammer(player, side);
		if(Utils.isScrewdriver(held) && tile.useScrewdriver(player, side))
			return true;
		return tile.activate(player, side, hitX, hitY, hitZ);
	}
	@Override
	public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbour)
	{
		TileEntityWired tile = getTile(world, x, y, z);
		if(tile!=null)
			tile.onNeighbourChange();
	}

	@Override
	public boolean canProvidePower()
	{
		return true;
	}
	@Override
	public int isProvidingWeakPower(IBlockAccess world, int x, int y, int z, int side)
	{
		TileEntityWired tile = getTile(world, x, y, z);
		return tile==null?0: tile.getWeakPower(side);
	}
	@Override
	public int isProvidingStrongPower(IBlockAccess world, int x, int y, int z, int side)
	{
		TileEntityWired tile = getTile(world, x, y, z);
		return tile==null?0: tile.getStrongPower(side);
	}
	@Override
	public boolean canConnectRedstone(IBlockAccess world, int x, int y, int z, int dir)
	{
		TileEntityWired tile = dir<0?null: getTile(world, x, y, z);
		return tile!=null && tile.canConnectRedstone(new int[]{3, 4, 2, 5}[dir]);
	}
	@Override
	public boolean hasComparatorInputOverride()
	{
		return height==2;
	}
	@Override
	public int getComparatorInputOverride(World world, int x, int y, int z, int side)
	{
		TileEntityWired tile = getTile(world, x, y, z);
		return tile==null?0: Math.max(0, tile.getComparatorSignal());
	}

	/** Takes all parts away with the first */
	@Override
	public void breakBlock(World world, int x, int y, int z, Block block, int meta)
	{
		TileEntityWired tile = getTile(world, x, y, z);
		int bottom = tile==null?y: y-tile.dummy;
		super.breakBlock(world, x, y, z, block, meta);
		if(tile!=null)
			for(int i=0; i<height; i++)
				if(bottom+i!=y && world.getBlock(x, bottom+i, z)==this)
					world.setBlockToAir(x, bottom+i, z);
	}
	@Override
	public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z, EntityPlayer player)
	{
		TileEntityWired tile = getTile(world, x, y, z);
		if(tile!=null && player.isSneaking())
		{
			ItemStack coil = getCoil(tile, target, x, y, z);
			if(coil!=null)
				return coil;
		}
		return new ItemStack(this);
	}
	/** The coil of a wire at the point that is looked at */
	private static ItemStack getCoil(TileEntityWired tile, MovingObjectPosition target, int x, int y, int z)
	{
		TargetingInfo info = new TargetingInfo(target.sideHit, (float)(target.hitVec.xCoord-x), (float)(target.hitVec.yCoord-y), (float)(target.hitVec.zCoord-z));
		TileEntityWired master = tile.getPart(tile.getConnectionMaster(null, info).posY-y+tile.dummy);
		ConnectionPoint point = master==null?null: master.getTargetedPoint(info, new ChunkCoordinates(0, y-master.yCoord, 0));
		if(point!=null)
			for(Connection connection : master.getNet().getLocalNet(point).getConnections(point))
				if(!connection.isInternal())
				{
					ItemStack coil = connection.type.getWireCoil(connection);
					if(coil!=null)
						coil.stackSize = 1;
					return coil;
				}
		return null;
	}
}
