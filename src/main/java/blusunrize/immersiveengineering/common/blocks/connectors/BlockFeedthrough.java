package blusunrize.immersiveengineering.common.blocks.connectors;

import blusunrize.immersiveengineering.common.blocks.devices.Placement;
import java.util.ArrayList;
import java.util.List;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.client.ForgeHooksClient;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.util.ForgeDirection;
import blusunrize.immersiveengineering.api.wires.Connection;
import blusunrize.immersiveengineering.api.wires.ConnectionPoint;
import blusunrize.immersiveengineering.api.wires.GlobalWireNetwork;
import blusunrize.immersiveengineering.client.render.BlockRenderFeedthrough;

/** Is made with a hammer and turns back into its parts when one of them breaks */
public class BlockFeedthrough extends BlockConnector
{
	public BlockFeedthrough()
	{
		super("feedthrough", "feedthrough", TileEntityFeedthrough::new, Placement.LOOKED_AT_3D);
	}

	private static TileEntityFeedthrough getFeedthrough(IBlockAccess world, int x, int y, int z)
	{
		TileEntity tile = world.getTileEntity(x, y, z);
		return tile instanceof TileEntityFeedthrough?(TileEntityFeedthrough)tile: null;
	}
	@Override
	public float getPlayerRelativeBlockHardness(EntityPlayer player, World world, int x, int y, int z)
	{
		TileEntityFeedthrough tile = getFeedthrough(world, x, y, z);
		if(tile==null)
			return super.getPlayerRelativeBlockHardness(player, world, x, y, z);
		float hardness = tile.middle.getBlockHardness(world, x, y, z);
		if(hardness<0)
			return 0;
		boolean harvests = tile.middle.getMaterial().isToolNotRequired() || ForgeHooks.canToolHarvestBlock(tile.middle, tile.middleMeta, player.getCurrentEquippedItem());
		float speed = player.getBreakSpeed(tile.middle, !harvests, tile.middleMeta, x, y, z);
		return speed/hardness/(harvests?30: 100);
	}
	@Override
	public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int meta, int fortune)
	{
		TileEntityFeedthrough tile = getFeedthrough(world, x, y, z);
		ArrayList<ItemStack> drops = new ArrayList<ItemStack>();
		if(tile==null)
			return drops;
		if(tile.offset==0)
			return tile.middle.getDrops(world, x, y, z, tile.middleMeta, fortune);
		drops.add(new ItemStack(TileEntityFeedthrough.Info.of(tile.reference).getConnector()));
		return drops;
	}
	/** The drops need the tile */
	@Override
	public boolean removedByPlayer(World world, EntityPlayer player, int x, int y, int z, boolean willHarvest)
	{
		return willHarvest || super.removedByPlayer(world, player, x, y, z, false);
	}
	@Override
	public void harvestBlock(World world, EntityPlayer player, int x, int y, int z, int meta)
	{
		super.harvestBlock(world, player, x, y, z, meta);
		world.setBlockToAir(x, y, z);
	}
	@Override
	public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z, EntityPlayer player)
	{
		TileEntityFeedthrough tile = getFeedthrough(world, x, y, z);
		if(tile!=null && tile.offset==0)
			return Item.getItemFromBlock(tile.middle)==null?null: new ItemStack(tile.middle, 1, tile.middle.damageDropped(tile.middleMeta));
		return tile==null?null: new ItemStack(TileEntityFeedthrough.Info.of(tile.reference).getConnector());
	}
	@Override
	public void breakBlock(World world, int x, int y, int z, Block block, int meta)
	{
		TileEntityFeedthrough tile = getFeedthrough(world, x, y, z);
		if(tile!=null && !tile.isDisassembling && !world.isRemote)
			disassemble(world, x, y, z, tile);
		super.breakBlock(world, x, y, z, block, meta);
	}
	private void disassemble(World world, int x, int y, int z, TileEntityFeedthrough broken)
	{
		int facing = broken.getFacing();
		ForgeDirection dir = ForgeDirection.getOrientation(facing);
		int centerX = x-dir.offsetX*broken.offset, centerY = y-dir.offsetY*broken.offset, centerZ = z-dir.offsetZ*broken.offset;
		TileEntityFeedthrough center = getFeedthrough(world, centerX, centerY, centerZ);
		GlobalWireNetwork net = GlobalWireNetwork.getNetwork(world);
		for(int offset : new int[]{-1, 1, 0})
		{
			if(offset==broken.offset)
				continue;
			int px = centerX+dir.offsetX*offset, py = centerY+dir.offsetY*offset, pz = centerZ+dir.offsetZ*offset;
			TileEntityFeedthrough part = getFeedthrough(world, px, py, pz);
			if(part!=null)
				part.isDisassembling = true;
			if(offset==0)
			{
				world.setBlock(px, py, pz, broken.middle, broken.middleMeta, 3);
				continue;
			}
			List<Connection> wires = new ArrayList<Connection>();
			ConnectionPoint oldEnd = center==null?null: center.getPointAt(offset);
			if(oldEnd!=null)
				net.removeAllConnectionsAt(oldEnd, wire -> {
					if(!wire.isInternal())
						wires.add(wire);
				});
			world.setBlock(px, py, pz, TileEntityFeedthrough.Info.of(broken.reference).getConnector(), offset<0?facing: facing^1, 3);
			ConnectionPoint newEnd = new ConnectionPoint(px, py, pz, 0);
			for(Connection wire : wires)
				net.addConnection(new Connection(wire.type, newEnd, wire.getOtherEnd(oldEnd), net));
		}
	}
	/** Only made in the world */
	@Override
	@SideOnly(Side.CLIENT)
	public void getSubBlocks(Item item, CreativeTabs tab, List list)
	{
	}
	@Override
	@SideOnly(Side.CLIENT)
	public int getRenderType()
	{
		return BlockRenderFeedthrough.renderID;
	}
	@Override
	@SideOnly(Side.CLIENT)
	public int getRenderBlockPass()
	{
		return 1;
	}
	@Override
	@SideOnly(Side.CLIENT)
	public boolean canRenderInPass(int pass)
	{
		ForgeHooksClient.setRenderPass(pass);
		return true;
	}
	@Override
	public String getItemLook(int damage)
	{
		return null;
	}
	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(int side, int meta)
	{
		return Blocks.dirt.getIcon(side, 0);
	}
}
