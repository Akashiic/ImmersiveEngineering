package blusunrize.immersiveengineering.common.blocks.metal;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

import cofh.api.energy.EnergyStorage;
import cofh.api.energy.IEnergyReceiver;
import cofh.api.energy.IEnergyStorage;
import io.netty.buffer.Unpooled;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.server.S2CPacketSpawnGlobalEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraftforge.common.util.ForgeDirection;
import blusunrize.immersiveengineering.common.Config;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.blocks.multiblocks.IEMultiblocks;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Cell;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Face;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.MultiblockTemplate;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Orientation;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.TileEntityMachine;
import blusunrize.immersiveengineering.common.util.IELogger;

public class TileEntityLightningRod extends TileEntityMachine
{
	private static final Face[] SIDES = {Face.FRONT, Face.LEFT, Face.BACK, Face.RIGHT};

	public final EnergyStorage energyStorage = new EnergyStorage(Config.getInt("lightning_output"));
	/** All connected fences, null if they have to be counted */
	private List<ChunkCoordinates> fences;
	/** Of the fences right above the machine */
	private int height;

	@Override
	public MultiblockTemplate getTemplate()
	{
		return IEMultiblocks.LIGHTNING_ROD;
	}

	@Override
	protected void tickServer()
	{
		if(energyStorage.getEnergyStored()>0)
			for(Face side : SIDES)
			{
				TileEntity tile = getTile(new Cell(1+side.step.x*2, 1, 1+side.step.z*2));
				ForgeDirection from = ForgeDirection.getOrientation(getOrientation().toWorld(side.opposite()));
				if(tile instanceof IEnergyReceiver&&((IEnergyReceiver)tile).canConnectEnergy(from))
					energyStorage.modifyEnergyStored(-((IEnergyReceiver)tile).receiveEnergy(from, energyStorage.getEnergyStored(), false));
			}
		if(fences==null||isTurn(256))
			countFences();
		if(!fences.isEmpty()&&isTurn(128)&&(worldObj.isThundering()||worldObj.isRaining()&&worldObj.rand.nextInt(10)==0))
		{
			int size = height+fences.size();
			if(worldObj.rand.nextInt(4096*worldObj.getHeight())<size*(yCoord-1+size))
			{
				energyStorage.setEnergyStored(energyStorage.getMaxEnergyStored());
				markDirty();
				strike(fences.get(worldObj.rand.nextInt(fences.size())));
			}
		}
	}
	/** Lightning that hurts nobody and sets nothing on fire */
	private void strike(ChunkCoordinates place)
	{
		double x = place.posX+.5, y = place.posY, z = place.posZ+.5;
		try
		{
			PacketBuffer data = new PacketBuffer(Unpooled.buffer());
			data.writeVarIntToBuffer(-1);
			data.writeByte(1);
			data.writeInt(MathHelper.floor_double(x*32));
			data.writeInt(MathHelper.floor_double(y*32));
			data.writeInt(MathHelper.floor_double(z*32));
			S2CPacketSpawnGlobalEntity packet = new S2CPacketSpawnGlobalEntity();
			packet.readPacketData(data);
			MinecraftServer.getServer().getConfigurationManager().sendToAllNear(x, y, z, 512, worldObj.provider.dimensionId, packet);
		} catch(IOException e)
		{
			IELogger.error("Couldn't show a lightning: "+e);
		}
		worldObj.playSoundEffect(x, y, z, "ambient.weather.thunder", 10000, .8f+worldObj.rand.nextFloat()*.2f);
		worldObj.playSoundEffect(x, y, z, "random.explode", 2, .5f+worldObj.rand.nextFloat()*.2f);
	}

	private boolean isFence(int x, int y, int z)
	{
		return worldObj.getBlock(x, y, z)==IEContent.blockMetalDecoration&&worldObj.getBlockMetadata(x, y, z)==BlockMetalDecoration.META_fence;
	}
	/** There has to be a straight pole of fences with nothing above it; all fences that touch its top belong to it */
	private void countFences()
	{
		fences = new ArrayList<ChunkCoordinates>();
		height = 0;
		int y = yCoord+2;
		while(isFence(xCoord, y+height, zCoord))
			height++;
		if(height==0)
			return;
		for(int i=y+height; i<worldObj.getHeight()-1; i++)
			if(!worldObj.isAirBlock(xCoord, i, zCoord))
				return;
		LinkedList<ChunkCoordinates> open = new LinkedList<ChunkCoordinates>();
		Set<ChunkCoordinates> known = new HashSet<ChunkCoordinates>();
		open.add(new ChunkCoordinates(xCoord, y+height-1, zCoord));
		while(!open.isEmpty()&&fences.size()<256)
		{
			ChunkCoordinates next = open.removeFirst();
			if(!known.add(next)||!isFence(next.posX, next.posY, next.posZ))
				continue;
			fences.add(next);
			for(int side=1; side<6; side++)
			{
				Cell step = Orientation.stepOf(side);
				open.add(new ChunkCoordinates(next.posX+step.x, next.posY+step.y, next.posZ+step.z));
			}
		}
	}

	@Override
	protected IEnergyStorage getEnergyPort(Cell cell, Face side)
	{
		return cell.y==1&&(cell.x+cell.z)%2==1?new OutputOnly(energyStorage): null;
	}
	private static class OutputOnly implements IEnergyStorage
	{
		private final EnergyStorage storage;

		private OutputOnly(EnergyStorage storage)
		{
			this.storage = storage;
		}
		@Override
		public int receiveEnergy(int maxReceive, boolean simulate)
		{
			return 0;
		}
		@Override
		public int extractEnergy(int maxExtract, boolean simulate)
		{
			return storage.extractEnergy(maxExtract, simulate);
		}
		@Override
		public int getEnergyStored()
		{
			return storage.getEnergyStored();
		}
		@Override
		public int getMaxEnergyStored()
		{
			return storage.getMaxEnergyStored();
		}
	}

	@Override
	protected void save(NBTTagCompound nbt)
	{
		energyStorage.writeToNBT(nbt);
	}
	@Override
	protected void load(NBTTagCompound nbt)
	{
		energyStorage.readFromNBT(nbt);
	}
}
