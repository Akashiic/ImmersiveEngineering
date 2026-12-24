package blusunrize.immersiveengineering.common.blocks.metal;

import java.util.Arrays;
import java.util.List;

import cofh.api.energy.IEnergyStorage;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.chunk.Chunk;
import blusunrize.immersiveengineering.api.wires.redstone.IRedstoneBundle;
import blusunrize.immersiveengineering.api.wires.redstone.RedstoneNetworkHandler;
import blusunrize.immersiveengineering.common.Config;
import blusunrize.immersiveengineering.common.blocks.multiblocks.IEMultiblocks;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.AveragingEnergyStorage;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Cell;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Face;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.MultiblockTemplate;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.TileEntityMachine;
import blusunrize.immersiveengineering.common.gui.ContainerRadioTower;
import blusunrize.immersiveengineering.common.util.Lib;
import blusunrize.immersiveengineering.common.wires.WirelessRedstoneHandler;

/** Sends the redstone signals of a bundle to all other towers with the same frequency */
public class TileEntityRadioTower extends TileEntityMachine implements IRedstoneBundle, WirelessRedstoneHandler.Component
{
	public static final int FREQUENCY_MIN = 128;
	public static final int FREQUENCY_MAX = 384;
	private static final Cell ENERGY = new Cell(1, 1, 5);
	private static final Cell SIGNALS = new Cell(2, 1, 5);
	/** A signal on a channel chooses the saved frequency of its colour */
	private static final Cell CONTROL = new Cell(3, 1, 5);
	private static final Cell ANTENNA = new Cell(2, 13, 2);

	public final AveragingEnergyStorage energyStorage = new AveragingEnergyStorage(64000);
	public int frequency = 142;
	public int[] savedFrequencies = new int[16];
	/** In chunks. Unknown before the first tick */
	public int range = -1;
	/** For the GUI: x and y of the other towers in thousandths of the distance of the farthest */
	public int[] nearbyTowers = {};
	private boolean active = false;
	private byte[] receivedSignals = new byte[RedstoneNetworkHandler.CHANNELS];
	private byte[] sentSignals = new byte[RedstoneNetworkHandler.CHANNELS];
	private boolean sendingDirty = false;
	private boolean receivingDirty = false;
	private boolean bundleDirty = false;

	public TileEntityRadioTower()
	{
		Arrays.fill(savedFrequencies, frequency);
	}
	@Override
	public MultiblockTemplate getTemplate()
	{
		return IEMultiblocks.RADIO_TOWER;
	}
	private ChunkCoordinates getAntenna()
	{
		Cell antenna = toWorld(ANTENNA);
		return new ChunkCoordinates(antenna.x, antenna.y, antenna.z);
	}

	@Override
	protected void tickServer()
	{
		ChunkCoordinates antenna = getAntenna();
		if(range<0 || (worldObj.getTotalWorldTime()&8191)==((antenna.posX^antenna.posZ)&8191))
			range = calculateRange(antenna, 4);
		int consumption = Config.getInt("radio_tower_consumption");
		boolean wasActive = active;
		active = energyStorage.extractEnergy(consumption, false)>=consumption;
		if(active!=wasActive)
			markSignalsDirty();
		WirelessRedstoneHandler handler = WirelessRedstoneHandler.getHandler(worldObj);
		if(!handler.isRegistered(antenna, this))
			handler.register(antenna, this);
		if(sendingDirty)
		{
			handler.notifyComponents(antenna, this);
			sendingDirty = false;
		}
		if(receivingDirty)
		{
			receivedSignals = active?handler.fetchSignals(antenna, this): new byte[RedstoneNetworkHandler.CHANNELS];
			bundleDirty = true;
			receivingDirty = false;
		}
		if(active)
			markDirty();
	}
	/** The more of the land around rises above the antennas, the less far it reaches */
	private int calculateRange(ChunkCoordinates from, int chunkRadius)
	{
		int higher = 0;
		for(int chunkX=(from.posX>>4)-chunkRadius; chunkX<=(from.posX>>4)+chunkRadius; chunkX++)
			for(int chunkZ=(from.posZ>>4)-chunkRadius; chunkZ<=(from.posZ>>4)+chunkRadius; chunkZ++)
			{
				Chunk chunk = worldObj.getChunkFromChunkCoords(chunkX, chunkZ);
				for(int x=0; x<16; x++)
					for(int z=0; z<16; z++)
						if(chunk.getHeightValue(x, z)>from.posY+5)
							higher++;
			}
		double factor = 1.015-1/(1+Math.exp(-(higher/256d-6)));
		return MathHelper.clamp_int((int)(1024*factor), 16, 1024);
	}
	private void markSignalsDirty()
	{
		sendingDirty = true;
		receivingDirty = true;
	}
	@Override
	protected void onDisassembly()
	{
		leave();
	}
	@Override
	public void invalidate()
	{
		super.invalidate();
		leave();
	}
	@Override
	public void onChunkUnload()
	{
		super.onChunkUnload();
		leave();
	}
	private void leave()
	{
		if(worldObj==null || worldObj.isRemote || !isMaster())
			return;
		WirelessRedstoneHandler handler = WirelessRedstoneHandler.getHandler(worldObj);
		ChunkCoordinates antenna = getAntenna();
		if(!handler.isRegistered(antenna, this))
			return;
		handler.unregister(antenna, this);
		handler.notifyComponents(antenna, this);
	}

	@Override
	public boolean isActive()
	{
		return active;
	}
	@Override
	public int getChunkRange()
	{
		return range;
	}
	@Override
	public int getFrequency()
	{
		return frequency;
	}
	@Override
	public byte[] getBroadcastSignal()
	{
		return sentSignals;
	}
	@Override
	public void onSignalChange()
	{
		receivingDirty = true;
	}

	/** @return the machine if this block has a bundle on that side */
	private TileEntityRadioTower getBundleMaster(int side, Cell place)
	{
		TileEntityMachine master = getCell().equals(place) && getOrientation().faceAt(side)==Face.UP?master(): null;
		return master instanceof TileEntityRadioTower?(TileEntityRadioTower)master: null;
	}
	@Override
	public boolean canConnectBundle(int side)
	{
		return getBundleMaster(side, SIGNALS)!=null || getBundleMaster(side, CONTROL)!=null;
	}
	@Override
	public void onBundleChange(byte[] signals, int side)
	{
		TileEntityRadioTower master = getBundleMaster(side, SIGNALS);
		if(master!=null && !Arrays.equals(master.sentSignals, signals))
		{
			master.sentSignals = signals.clone();
			master.sendingDirty = true;
		}
		master = getBundleMaster(side, CONTROL);
		if(master==null)
			return;
		int strongest = -1;
		for(int i=0; i<signals.length; i++)
			if(signals[i]>(strongest<0?0: signals[strongest]))
				strongest = i;
		if(strongest>=0)
		{
			master.frequency = master.savedFrequencies[strongest];
			master.receivingDirty = true;
		}
	}
	@Override
	public void updateBundleInput(byte[] signals, int side)
	{
		TileEntityRadioTower master = getBundleMaster(side, SIGNALS);
		if(master!=null)
			RedstoneNetworkHandler.addMax(master.receivedSignals, signals);
	}
	@Override
	public boolean pollBundleDirty(int side)
	{
		TileEntityRadioTower master = getBundleMaster(side, SIGNALS);
		boolean wasDirty = master!=null && master.bundleDirty;
		if(wasDirty)
			master.bundleDirty = false;
		return wasDirty;
	}
	@Override
	protected IEnergyStorage getEnergyPort(Cell cell, Face side)
	{
		return cell.equals(ENERGY)&&(side==null||side==Face.UP)?energyStorage: null;
	}

	@Override
	protected int getGuiId()
	{
		return Lib.GUIID_RadioTower;
	}
	@Override
	public Container createContainer(InventoryPlayer player)
	{
		return new ContainerRadioTower(this);
	}
	@Override
	public void receiveMessageFromClient(NBTTagCompound message)
	{
		if(message.hasKey("frequency"))
			frequency = clampFrequency(message.getInteger("frequency"));
		int[] saved = message.getIntArray("savedFrequencies");
		if(saved.length==savedFrequencies.length)
			for(int i=0; i<saved.length; i++)
				savedFrequencies[i] = clampFrequency(saved[i]);
		markSignalsDirty();
		markDirty();
	}
	private static int clampFrequency(int frequency)
	{
		return MathHelper.clamp_int(frequency, FREQUENCY_MIN, FREQUENCY_MAX);
	}
	private int[] findNearbyTowers()
	{
		List<Vec3> positions = WirelessRedstoneHandler.getHandler(worldObj).getRelativePositions(getAntenna(), this);
		double farthest = 0;
		for(Vec3 position : positions)
			farthest = Math.max(farthest, position.lengthVector());
		int[] towers = new int[positions.size()*2];
		for(int i=0; i<positions.size(); i++)
		{
			towers[2*i] = (int)Math.round(1000*positions.get(i).xCoord/farthest);
			towers[2*i+1] = (int)Math.round(1000*positions.get(i).zCoord/farthest);
		}
		return towers;
	}
	@Override
	public void writeGui(NBTTagCompound nbt)
	{
		nbt.setInteger("energy", energyStorage.getEnergyStored());
		nbt.setInteger("frequency", frequency);
		nbt.setIntArray("savedFrequencies", savedFrequencies.clone());
		nbt.setInteger("range", range);
		nbt.setIntArray("nearbyTowers", findNearbyTowers());
	}
	@Override
	public void readGui(NBTTagCompound nbt)
	{
		energyStorage.setEnergyStored(nbt.getInteger("energy"));
		frequency = nbt.getInteger("frequency");
		savedFrequencies = nbt.getIntArray("savedFrequencies");
		range = nbt.getInteger("range");
		nearbyTowers = nbt.getIntArray("nearbyTowers");
	}

	@Override
	protected void save(NBTTagCompound nbt)
	{
		nbt.setTag("energy", energyStorage.save());
		nbt.setInteger("frequency", frequency);
		nbt.setIntArray("savedFrequencies", savedFrequencies);
	}
	@Override
	protected void load(NBTTagCompound nbt)
	{
		energyStorage.load(nbt.getCompoundTag("energy"));
		frequency = clampFrequency(nbt.getInteger("frequency"));
		int[] saved = nbt.getIntArray("savedFrequencies");
		if(saved.length==savedFrequencies.length)
			savedFrequencies = saved;
	}
}
