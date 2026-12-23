package blusunrize.immersiveengineering.common.blocks.metal;

import cofh.api.energy.EnergyStorage;
import cofh.api.energy.IEnergyReceiver;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.common.util.ForgeDirection;
import blusunrize.immersiveengineering.common.Config;
import blusunrize.immersiveengineering.common.blocks.devices.TileEntityDevice;
import blusunrize.immersiveengineering.common.blocks.shaped.BlockIEShaped;
import blusunrize.immersiveengineering.common.blocks.stone.CoreSample;

public class TileEntitySampleDrill extends TileEntityDevice implements IEnergyReceiver
{
	public final EnergyStorage energyStorage = new EnergyStorage(8000);
	/** In ticks */
	public int process = 0;
	private boolean running = false;
	private ItemStack sample = null;

	@Override
	public void updateEntity()
	{
		if(dummy!=0 || sample!=null)
			return;
		int time = Config.getInt("coredrill_time");
		if(worldObj.isRemote)
		{
			if(running && ++process<=time/2)
				worldObj.spawnParticle("iconcrack_"+Item.getIdFromItem(Item.getItemFromBlock(Blocks.cobblestone))+"_0", xCoord+.5, yCoord+1.125, zCoord+.5,
						worldObj.rand.nextDouble()*.125-.0625, .0625, worldObj.rand.nextDouble()*.125-.0625);
			return;
		}
		int consumption = Config.getInt("coredrill_consumption");
		boolean canRun = process>0 && process<time && energyStorage.getEnergyStored()>=consumption && !isPowered() && !worldObj.isAirBlock(xCoord, yCoord-1, zCoord);
		if(canRun)
		{
			energyStorage.extractEnergy(consumption, false);
			if(++process>=time)
			{
				sample = CoreSample.take(worldObj, xCoord, zCoord).toStack();
				process = 0;
				canRun = false;
				sendUpdate();
			}
			markDirty();
		}
		if(canRun!=running)
		{
			running = canRun;
			markDirty();
			sendUpdate();
		}
	}
	public boolean isRunning()
	{
		return running;
	}
	public float getSampleProgress()
	{
		return process/(float)Config.getInt("coredrill_time");
	}
	public boolean isSamplingFinished()
	{
		return sample!=null;
	}
	/** @return null before the sample is taken */
	public CoreSample getSample()
	{
		return sample==null?null: CoreSample.get(sample);
	}
	public void reset()
	{
		process = 0;
		sample = null;
		markDirty();
		sendUpdate();
	}

	@Override
	public boolean activate(EntityPlayer player, int side, float hitX, float hitY, float hitZ)
	{
		TileEntitySampleDrill first = getPart(0);
		return first!=null && first.use(player);
	}
	private boolean use(EntityPlayer player)
	{
		if(sample!=null)
		{
			if(!worldObj.isRemote)
			{
				player.entityDropItem(sample, .5f);
				sample = null;
				markDirty();
				sendUpdate();
			}
			return true;
		}
		if(process>0)
			return false;
		if(!worldObj.isRemote && energyStorage.getEnergyStored()>=Config.getInt("coredrill_consumption"))
		{
			process = 1;
			markDirty();
			sendUpdate();
		}
		return true;
	}
	@Override
	public boolean canHammerRotate(EntityPlayer player, int side)
	{
		return false;
	}
	@Override
	public String getLook(String canonId)
	{
		return canonId+"[facing="+BlockIEShaped.SIDES[getFacing()]+"]@0,"+dummy+",0";
	}
	@Override
	@SideOnly(Side.CLIENT)
	public AxisAlignedBB getRenderBoundingBox()
	{
		return AxisAlignedBB.getBoundingBox(xCoord, yCoord, zCoord, xCoord+1, yCoord+3, zCoord+1);
	}

	@Override
	public boolean canConnectEnergy(ForgeDirection from)
	{
		return dummy==0 && from.offsetY==0;
	}
	@Override
	public int receiveEnergy(ForgeDirection from, int amount, boolean simulate)
	{
		return worldObj.isRemote || !canConnectEnergy(from)?0: energyStorage.receiveEnergy(amount, simulate);
	}
	@Override
	public int getEnergyStored(ForgeDirection from)
	{
		return energyStorage.getEnergyStored();
	}
	@Override
	public int getMaxEnergyStored(ForgeDirection from)
	{
		return energyStorage.getMaxEnergyStored();
	}

	@Override
	public void readCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.readCustomNBT(nbt, descPacket);
		energyStorage.readFromNBT(nbt);
		process = nbt.getInteger("process");
		running = nbt.getBoolean("isRunning");
		sample = ItemStack.loadItemStackFromNBT(nbt.getCompoundTag("sample"));
	}
	@Override
	public void writeCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.writeCustomNBT(nbt, descPacket);
		if(dummy!=0)
			return;
		energyStorage.writeToNBT(nbt);
		nbt.setInteger("process", process);
		nbt.setBoolean("isRunning", running);
		if(sample!=null)
			nbt.setTag("sample", sample.writeToNBT(new NBTTagCompound()));
	}
}
