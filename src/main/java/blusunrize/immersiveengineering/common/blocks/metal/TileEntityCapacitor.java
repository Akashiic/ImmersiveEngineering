package blusunrize.immersiveengineering.common.blocks.metal;

import cofh.api.energy.EnergyStorage;
import cofh.api.energy.IEnergyProvider;
import cofh.api.energy.IEnergyReceiver;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MovingObjectPosition;
import net.minecraftforge.common.util.ForgeDirection;
import blusunrize.immersiveengineering.common.Config;
import blusunrize.immersiveengineering.common.blocks.IEBlockInterfaces.IBlockOverlayText;
import blusunrize.immersiveengineering.common.blocks.devices.ISideConfig;
import blusunrize.immersiveengineering.common.blocks.devices.TileEntityDevice;
import blusunrize.immersiveengineering.common.util.ItemNBTHelper;

/** Stores energy; a hammer sets what its sides are for */
public class TileEntityCapacitor extends TileEntityDevice implements IEnergyReceiver, IEnergyProvider, ISideConfig, IBlockOverlayText
{
	/** In the order of {@link #kind}; the last is the creative one */
	private static final String[] NAMES = {"capacitorLV", "capacitorMV", "capacitorHV"};
	private static final int CREATIVE = 3;
	private int kind;
	private final int[] sideConfig = new int[6];
	private EnergyStorage energyStorage;
	private int comparatorOutput = 0;

	public TileEntityCapacitor()
	{
		this(0);
	}
	public TileEntityCapacitor(int kind)
	{
		setKind(kind);
		for(int side=0; side<6; side++)
			sideConfig[side] = isCreative()?OUTPUT: side==1?INPUT: NONE;
	}
	private void setKind(int kind)
	{
		this.kind = kind;
		if(!isCreative())
			energyStorage = new EnergyStorage(getValue("storage"), getValue("input"), getValue("output"));
	}
	private int getValue(String name)
	{
		return Config.getInt(NAMES[kind]+"_"+name);
	}
	/** @return 0 to 2 from low to high voltage, 3 for the creative one */
	public int getKind()
	{
		return kind;
	}
	/** @return null for the creative one */
	public EnergyStorage getEnergyStorage()
	{
		return energyStorage;
	}
	public boolean isCreative()
	{
		return kind==CREATIVE;
	}

	@Override
	public void updateEntity()
	{
		if(worldObj.isRemote)
			return;
		for(int side=0; side<6; side++)
			if(sideConfig[side]==OUTPUT)
			{
				if(isCreative())
					sendEnergy(side, Integer.MAX_VALUE);
				else
				{
					int sent = sendEnergy(side, Math.min(energyStorage.getMaxExtract(), energyStorage.getEnergyStored()));
					if(sent>0)
					{
						energyStorage.modifyEnergyStored(-sent);
						worldObj.markTileEntityChunkModified(xCoord, yCoord, zCoord, this);
					}
				}
			}
		if(isTurnOf(32))
		{
			int output = isCreative()?15: (int)(15*(energyStorage.getEnergyStored()/(float)energyStorage.getMaxEnergyStored()));
			if(output!=comparatorOutput)
			{
				comparatorOutput = output;
				worldObj.func_147453_f(xCoord, yCoord, zCoord, getBlockType());
			}
		}
	}
	@Override
	public int getComparatorSignal()
	{
		return comparatorOutput;
	}

	@Override
	public int getSideConfig(int side)
	{
		return sideConfig[side];
	}
	@Override
	public boolean toggleSide(int side, EntityPlayer player)
	{
		if(!worldObj.isRemote)
		{
			sideConfig[side] = ISideConfig.next(sideConfig[side]);
			markDirty();
			sendUpdate();
		}
		return true;
	}
	@Override
	public String getLook(String canonId)
	{
		return canonId+"["+ISideConfig.getLook(this)+"]";
	}
	@Override
	public String[] getOverlayText(EntityPlayer player, MovingObjectPosition mop, boolean hammer)
	{
		return hammer && Config.getBoolean("showTextOverlay")?ISideConfig.getOverlay(this, mop.sideHit, "connectEnergy"): null;
	}
	@Override
	public boolean useNixieFont(EntityPlayer player, MovingObjectPosition mop)
	{
		return false;
	}

	@Override
	public boolean canConnectEnergy(ForgeDirection from)
	{
		return from!=ForgeDirection.UNKNOWN && sideConfig[from.ordinal()]!=NONE;
	}
	@Override
	public int receiveEnergy(ForgeDirection from, int amount, boolean simulate)
	{
		if(worldObj.isRemote || from==ForgeDirection.UNKNOWN || sideConfig[from.ordinal()]!=INPUT)
			return 0;
		if(isCreative())
			return amount;
		int received = energyStorage.receiveEnergy(amount, simulate);
		if(received>0 && !simulate)
			worldObj.markTileEntityChunkModified(xCoord, yCoord, zCoord, this);
		return received;
	}
	@Override
	public int extractEnergy(ForgeDirection from, int amount, boolean simulate)
	{
		if(worldObj.isRemote || from==ForgeDirection.UNKNOWN || sideConfig[from.ordinal()]!=OUTPUT)
			return 0;
		if(isCreative())
			return amount;
		int extracted = energyStorage.extractEnergy(amount, simulate);
		if(extracted>0 && !simulate)
			worldObj.markTileEntityChunkModified(xCoord, yCoord, zCoord, this);
		return extracted;
	}
	@Override
	public int getEnergyStored(ForgeDirection from)
	{
		return isCreative()?Integer.MAX_VALUE: energyStorage.getEnergyStored();
	}
	@Override
	public int getMaxEnergyStored(ForgeDirection from)
	{
		return isCreative()?Integer.MAX_VALUE: energyStorage.getMaxEnergyStored();
	}

	@Override
	public ItemStack getDrop(EntityPlayer player)
	{
		ItemStack stack = new ItemStack(getBlockType());
		if(!isCreative())
			ItemNBTHelper.setInt(stack, "energyStored", energyStorage.getEnergyStored());
		ItemNBTHelper.setIntArray(stack, "sideConfig", sideConfig.clone());
		return stack;
	}
	@Override
	public void onPlaced(int side, float hitX, float hitY, float hitZ, EntityLivingBase placer, ItemStack stack)
	{
		if(!isCreative() && ItemNBTHelper.hasKey(stack, "energyStored"))
			energyStorage.setEnergyStored(ItemNBTHelper.getInt(stack, "energyStored"));
		if(ItemNBTHelper.hasKey(stack, "sideConfig"))
			readSides(ItemNBTHelper.getIntArray(stack, "sideConfig"));
	}
	private void readSides(int[] sides)
	{
		if(sides.length==6)
			System.arraycopy(sides, 0, sideConfig, 0, 6);
	}

	@Override
	public void readCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.readCustomNBT(nbt, descPacket);
		setKind(nbt.getInteger("kind"));
		readSides(nbt.getIntArray("sideConfig"));
		if(!isCreative())
			energyStorage.setEnergyStored(nbt.getInteger("energyStored"));
	}
	@Override
	public void writeCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.writeCustomNBT(nbt, descPacket);
		nbt.setInteger("kind", kind);
		nbt.setIntArray("sideConfig", sideConfig.clone());
		if(!isCreative())
			nbt.setInteger("energyStored", energyStorage.getEnergyStored());
	}
}
