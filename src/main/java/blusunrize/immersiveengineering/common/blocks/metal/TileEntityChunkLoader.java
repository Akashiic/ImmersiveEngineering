package blusunrize.immersiveengineering.common.blocks.metal;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import cofh.api.energy.IEnergyStorage;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Vec3;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeChunkManager;
import net.minecraftforge.common.ForgeChunkManager.Ticket;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.common.Config;
import blusunrize.immersiveengineering.common.blocks.multiblocks.IEMultiblocks;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.AveragingEnergyStorage;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.BlockMachine;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Cell;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Face;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.ItemPort;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.MultiblockTemplate;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.RedstoneControl;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.SlotInventory;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.TileEntityMachine;
import blusunrize.immersiveengineering.common.crafting.canon.CanonNames;
import blusunrize.immersiveengineering.common.gui.ContainerChunkLoader;
import blusunrize.immersiveengineering.common.util.Lib;

/** The Resonanz Observer: keeps the chunks around it loaded, as long as it has power and paper */
public class TileEntityChunkLoader extends TileEntityMachine
{
	private static final Cell ENERGY = new Cell(2, 1, 1);
	private static final Cell REDSTONE = new Cell(0, 1, 2);
	private static final Cell PAPER = new Cell(0, 1, 1);
	private static final Cell CRYSTAL = new Cell(1, 3, 1);

	public final AveragingEnergyStorage energyStorage = new AveragingEnergyStorage(32000);
	public final SlotInventory inventory = new SlotInventory(this, 1).filter(0, 0, TileEntityChunkLoader::isPaper);
	public final RedstoneControl redstone = new RedstoneControl(this, REDSTONE);
	private final ItemPort input = ItemPort.Slots.input(inventory, 0, 1);
	/** In ticks */
	public int refreshTimer;
	private final List<Ticket> tickets = new ArrayList<Ticket>();
	/** From before the world was closed, until the first tick */
	private final List<Ticket> savedTickets = new ArrayList<Ticket>();
	/** For the GUI: item, damage, x, y, z of each block with a ticking tile */
	public int[] nearbyTiles = {};

	public static boolean isPaper(ItemStack stack)
	{
		return CanonNames.instance().tagContains("c:paper", stack);
	}
	@Override
	public MultiblockTemplate getTemplate()
	{
		return IEMultiblocks.CHUNK_LOADER;
	}

	@Override
	protected void tickServer()
	{
		int consumption = Config.getInt("resonanz_observer_consumption");
		boolean active = redstone.isEnabled()&&energyStorage.extractEnergy(consumption, true)==consumption;
		if(active)
		{
			energyStorage.extractEnergy(consumption, false);
			if(refreshTimer>0)
				refreshTimer--;
			if(refreshTimer<=0&&inventory.stacks[0]!=null)
			{
				inventory.decrStackSize(0, 1);
				refreshTimer = 20*Config.getInt("resonanz_observer_paper_duration");
			}
			active = refreshTimer>0;
			markDirty();
		}
		//Without power it only pauses
		if(active&&tickets.isEmpty())
			forceChunks();
		else if(!active)
			release(tickets);
		release(savedTickets);
		setActiveLook(active);
	}

	private static int[] getChunkRange(int middle)
	{
		int radius = Config.getInt("resonanz_observer_radius");
		return new int[]{middle-radius>>4, middle+radius>>4};
	}
	private List<ChunkCoordIntPair> getChunks()
	{
		List<ChunkCoordIntPair> chunks = new ArrayList<ChunkCoordIntPair>();
		int[] rangeX = getChunkRange(xCoord), rangeZ = getChunkRange(zCoord);
		for(int x=rangeX[0]; x<rangeX[1]; x++)
			for(int z=rangeZ[0]; z<rangeZ[1]; z++)
				chunks.add(new ChunkCoordIntPair(x, z));
		return chunks;
	}
	private void forceChunks()
	{
		Ticket ticket = null;
		int left = 0;
		for(ChunkCoordIntPair chunk : getChunks())
		{
			if(left<=0)
			{
				ticket = ForgeChunkManager.requestTicket(ImmersiveEngineering.instance, worldObj, ForgeChunkManager.Type.NORMAL);
				if(ticket==null)
					return;
				left = Math.max(1, ticket.getChunkListDepth());
				ticket.getModData().setIntArray("machine", new int[]{xCoord, yCoord, zCoord});
				tickets.add(ticket);
			}
			ForgeChunkManager.forceChunk(ticket, chunk);
			left--;
		}
	}
	private static void release(List<Ticket> tickets)
	{
		for(Ticket ticket : tickets)
			ForgeChunkManager.releaseTicket(ticket);
		tickets.clear();
	}
	/** Goes on with what was loaded when the world was closed */
	public static void onTicketsLoaded(List<Ticket> tickets, World world)
	{
		for(Ticket ticket : tickets)
		{
			int[] place = ticket.getModData().getIntArray("machine");
			TileEntity tile = place.length<3?null: world.getTileEntity(place[0], place[1], place[2]);
			//It asks for its own tickets with its first tick, and until then this one keeps it loaded
			if(tile instanceof TileEntityChunkLoader&&((TileEntityChunkLoader)tile).isMaster()&&((TileEntityChunkLoader)tile).refreshTimer>0)
			{
				((TileEntityChunkLoader)tile).savedTickets.add(ticket);
				ForgeChunkManager.forceChunk(ticket, new ChunkCoordIntPair(tile.xCoord>>4, tile.zCoord>>4));
			}
			else
				ForgeChunkManager.releaseTicket(ticket);
		}
	}
	@Override
	protected void onDisassembly()
	{
		release(tickets);
		release(savedTickets);
	}
	@Override
	public void invalidate()
	{
		super.invalidate();
		release(tickets);
		release(savedTickets);
	}

	@Override
	protected IEnergyStorage getEnergyPort(Cell cell, Face side)
	{
		return cell.equals(ENERGY)&&(side==null||side==Face.LEFT)?energyStorage: null;
	}
	@Override
	protected ItemPort getItemPort(Cell cell, Face side)
	{
		return cell.equals(PAPER)&&(side==null||side==Face.RIGHT)?input: null;
	}
	@Override
	protected RedstoneControl getRedstoneControl()
	{
		return redstone;
	}
	@Override
	protected int getGuiId()
	{
		return Lib.GUIID_ChunkLoader;
	}
	@Override
	public Container createContainer(InventoryPlayer player)
	{
		findNearbyTiles();
		return new ContainerChunkLoader(player, this);
	}
	@Override
	@SideOnly(Side.CLIENT)
	protected String getVisibleParts(Cell cell, int renderPass)
	{
		return renderPass==1?"glass": looksActive()?"base,amethyst,paper": "base,amethyst";
	}

	private void findNearbyTiles()
	{
		if(worldObj.isRemote)
			return;
		List<Integer> found = new ArrayList<Integer>();
		for(ChunkCoordIntPair place : getChunks())
		{
			if(!worldObj.getChunkProvider().chunkExists(place.chunkXPos, place.chunkZPos))
				continue;
			for(Object entry : worldObj.getChunkFromChunkCoords(place.chunkXPos, place.chunkZPos).chunkTileEntityMap.values())
			{
				TileEntity tile = (TileEntity)entry;
				if(tile==this||tile.isInvalid()||!tile.canUpdate())
					continue;
				Block block = worldObj.getBlock(tile.xCoord, tile.yCoord, tile.zCoord);
				if(Item.getItemFromBlock(block)==null)
					continue;
				found.addAll(Arrays.asList(Item.getIdFromItem(Item.getItemFromBlock(block)), block instanceof BlockMachine?0: block.getDamageValue(worldObj, tile.xCoord, tile.yCoord, tile.zCoord),
						tile.xCoord, tile.yCoord, tile.zCoord));
			}
		}
		nearbyTiles = new int[found.size()];
		for(int i=0; i<nearbyTiles.length; i++)
			nearbyTiles[i] = found.get(i);
	}
	/** Shows on the client where some of the tiles are */
	@SideOnly(Side.CLIENT)
	public void showTiles(List<Vec3> places)
	{
		Cell crystal = toWorld(CRYSTAL);
		for(Vec3 place : places)
			ImmersiveEngineering.proxy.spawnVibrationFX(worldObj, crystal.x+.5, crystal.y+.5, crystal.z+.5, place.xCoord+.5, place.yCoord+.5, place.zCoord+.5, 60);
	}
	@Override
	public void writeGui(NBTTagCompound nbt)
	{
		if(isTurn(20))
			findNearbyTiles();
		nbt.setInteger("energy", energyStorage.getEnergyStored());
		nbt.setInteger("refreshTimer", refreshTimer);
		nbt.setIntArray("nearbyTiles", nearbyTiles);
	}
	@Override
	public void readGui(NBTTagCompound nbt)
	{
		energyStorage.setEnergyStored(nbt.getInteger("energy"));
		refreshTimer = nbt.getInteger("refreshTimer");
		nearbyTiles = nbt.getIntArray("nearbyTiles");
	}

	@Override
	protected void addDrops(List<ItemStack> drops)
	{
		inventory.addDrops(drops);
	}
	@Override
	protected void save(NBTTagCompound nbt)
	{
		nbt.setTag("energy", energyStorage.save());
		nbt.setTag("inventory", inventory.save());
		nbt.setInteger("refreshTimer", refreshTimer);
		redstone.save(nbt);
	}
	@Override
	protected void load(NBTTagCompound nbt)
	{
		energyStorage.load(nbt.getCompoundTag("energy"));
		inventory.load(nbt.getTagList("inventory", 10));
		refreshTimer = nbt.getInteger("refreshTimer");
		redstone.load(nbt);
	}
}
