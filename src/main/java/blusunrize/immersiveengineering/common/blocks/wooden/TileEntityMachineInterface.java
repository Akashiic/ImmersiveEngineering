package blusunrize.immersiveengineering.common.blocks.wooden;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.api.tool.MachineInterfaceHandler.IMachineInterfaceConnection;
import blusunrize.immersiveengineering.api.tool.MachineInterfaceHandler.MachineCheck;
import blusunrize.immersiveengineering.api.wires.redstone.IRedstoneBundle;
import blusunrize.immersiveengineering.common.blocks.devices.TileEntityDevice;
import blusunrize.immersiveengineering.common.util.DirtySides;

/** Tells a redstone network about the machine in front of it, and controls it with one of the colours */
public class TileEntityMachineInterface extends TileEntityDevice implements IRedstoneBundle
{
	public final List<Configuration> configurations = new ArrayList<Configuration>();
	public int inputColour = 0;
	private int input = 0;
	private int[] outputs = new int[16];
	private final DirtySides dirty = new DirtySides();

	/** One question about the machine, and the colour of the answer */
	public static class Configuration
	{
		public int check;
		public int option;
		public int colour;

		public Configuration()
		{
		}
		public Configuration(NBTTagCompound nbt)
		{
			check = nbt.getInteger("selectedCheck");
			option = nbt.getInteger("selectedOption");
			colour = nbt.getInteger("outputColor")&15;
		}
		public NBTTagCompound save()
		{
			NBTTagCompound nbt = new NBTTagCompound();
			nbt.setInteger("selectedCheck", check);
			nbt.setInteger("selectedOption", option);
			nbt.setInteger("outputColor", colour);
			return nbt;
		}
	}

	/** @return null if there is no machine */
	public MachineCheck<?>[] getChecks()
	{
		TileEntity tile = getNeighbour(getFacing());
		return tile instanceof IMachineInterfaceConnection?((IMachineInterfaceConnection)tile).getAvailableChecks(): null;
	}
	@Override
	public void updateEntity()
	{
		if(worldObj.isRemote)
			return;
		MachineCheck<?>[] checks = getChecks();
		if(checks==null)
		{
			if(!configurations.isEmpty())
			{
				configurations.clear();
				markDirty();
				sendUpdate();
			}
			return;
		}
		int[] now = new int[16];
		for(Configuration configuration : configurations)
			if(configuration.check>=0 && configuration.check<checks.length)
				now[configuration.colour] = checks[configuration.check].getValue(configuration.option);
			else
				now[configuration.colour] = 0;
		if(Arrays.equals(now, outputs))
			return;
		outputs = now;
		dirty.markAll();
	}

	@Override
	public boolean canConnectBundle(int side)
	{
		return true;
	}
	@Override
	public void onBundleChange(byte[] signals, int side)
	{
		if(signals[inputColour]==input)
			return;
		input = signals[inputColour];
		markDirty();
		worldObj.notifyBlocksOfNeighborChange(xCoord, yCoord, zCoord, getBlockType());
	}
	@Override
	public void updateBundleInput(byte[] signals, int side)
	{
		for(int i=0; i<16; i++)
			signals[i] = (byte)outputs[i];
	}
	@Override
	public boolean pollBundleDirty(int side)
	{
		return dirty.poll(side);
	}
	@Override
	public boolean canConnectRedstone(int side)
	{
		return side==(getFacing()^1);
	}
	@Override
	public int getWeakPower(int side)
	{
		return getStrongPower(side);
	}
	@Override
	public int getStrongPower(int side)
	{
		return canConnectRedstone(side)?input: 0;
	}

	@Override
	public boolean activate(EntityPlayer player, int side, float hitX, float hitY, float hitZ)
	{
		if(worldObj.isRemote)
			ImmersiveEngineering.proxy.openTileScreen(this);
		return true;
	}
	@Override
	public void receiveMessageFromClient(NBTTagCompound message)
	{
		int index = message.getInteger("idx");
		if(message.hasKey("configuration"))
		{
			Configuration configuration = new Configuration(message.getCompoundTag("configuration"));
			if(index<0 || index>=configurations.size())
				configurations.add(configuration);
			else
				configurations.set(index, configuration);
		}
		else if(message.getBoolean("delete"))
		{
			if(index>=0 && index<configurations.size())
				configurations.remove(index);
		}
		else if(message.hasKey("inputColor"))
			inputColour = message.getInteger("inputColor")&15;
		markDirty();
		sendUpdate();
		//Asks for the signal of the new colour
		dirty.markAll();
	}
	@Override
	public void readCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.readCustomNBT(nbt, descPacket);
		configurations.clear();
		NBTTagList list = nbt.getTagList("configurations", 10);
		for(int i=0; i<list.tagCount(); i++)
			configurations.add(new Configuration(list.getCompoundTagAt(i)));
		inputColour = nbt.getInteger("inputColor")&15;
	}
	@Override
	public void writeCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.writeCustomNBT(nbt, descPacket);
		NBTTagList list = new NBTTagList();
		for(Configuration configuration : configurations)
			list.appendTag(configuration.save());
		nbt.setTag("configurations", list);
		nbt.setInteger("inputColor", inputColour);
	}
}
