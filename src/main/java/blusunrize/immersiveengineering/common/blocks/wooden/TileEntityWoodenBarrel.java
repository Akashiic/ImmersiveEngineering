package blusunrize.immersiveengineering.common.blocks.wooden;

import blusunrize.immersiveengineering.common.util.network.MessageStatus;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.StatCollector;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidHandler;
import blusunrize.immersiveengineering.common.Config;
import blusunrize.immersiveengineering.common.blocks.IEBlockInterfaces.IBlockOverlayText;
import blusunrize.immersiveengineering.common.blocks.devices.ISideConfig;
import blusunrize.immersiveengineering.common.blocks.devices.TileEntityDevice;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.MachineFluids;
import blusunrize.immersiveengineering.common.util.ItemNBTHelper;
import blusunrize.immersiveengineering.common.util.Lib;
import blusunrize.immersiveengineering.common.util.Utils;

/** Holds a fluid that is neither hot nor a gas; the top and the bottom can be opened */
public class TileEntityWoodenBarrel extends TileEntityDevice implements IFluidHandler, ISideConfig, IBlockOverlayText
{
	public static final int IGNITION_TEMPERATURE = 573;
	/** For the bottom and the top */
	public int[] sideConfig = {OUTPUT, INPUT};
	public FluidTank tank = new FluidTank(12000);

	@Override
	public void updateEntity()
	{
		if(worldObj.isRemote)
			return;
		for(int side=0; side<2; side++)
			if(tank.getFluidAmount()>0 && sideConfig[side]==OUTPUT)
			{
				TileEntity tile = getNeighbour(side);
				ForgeDirection from = ForgeDirection.getOrientation(side^1);
				if(!(tile instanceof IFluidHandler) || !((IFluidHandler)tile).canFill(from, tank.getFluid().getFluid()))
					continue;
				int accepted = ((IFluidHandler)tile).fill(from, Utils.copyFluidStackWithAmount(tank.getFluid(), Math.min(1000, tank.getFluidAmount()), false), false);
				FluidStack drained = accepted<=0?null: tank.drain(accepted, true);
				if(drained!=null)
				{
					((IFluidHandler)tile).fill(from, drained, true);
					onTankChanged();
				}
			}
	}
	private void onTankChanged()
	{
		markDirty();
		//There is none in a cart
		if(worldObj!=null)
			sendUpdate();
	}
	@Override
	public int getComparatorSignal()
	{
		return (int)(15*(tank.getFluidAmount()/(float)tank.getCapacity()));
	}

	@Override
	public String[] getOverlayText(EntityPlayer player, MovingObjectPosition mop, boolean hammer)
	{
		if(Utils.isFluidRelatedItemStack(player.getCurrentEquippedItem()))
			return new String[]{tank.getFluid()!=null?tank.getFluid().getLocalizedName()+": "+tank.getFluidAmount()+"mB": StatCollector.translateToLocal(Lib.GUI+"empty")};
		return hammer && mop.sideHit<2 && Config.getBoolean("showTextOverlay")?ISideConfig.getOverlay(this, mop.sideHit, "connectFluid"): null;
	}
	@Override
	public boolean useNixieFont(EntityPlayer player, MovingObjectPosition mop)
	{
		return false;
	}
	@Override
	public int getSideConfig(int side)
	{
		return side<2?sideConfig[side]: NONE;
	}
	@Override
	public boolean toggleSide(int side, EntityPlayer player)
	{
		if(side>=2)
			return false;
		if(!worldObj.isRemote)
		{
			sideConfig[side] = ISideConfig.next(sideConfig[side]);
			onTankChanged();
		}
		return true;
	}
	@Override
	public String getLook(String canonId)
	{
		return canonId+"["+ISideConfig.getLook(this)+"]";
	}

	/** Only for the plain one; metal holds everything */
	protected String getRefusal(FluidStack fluid)
	{
		return fluid.getFluid().isGaseous(fluid)?"noGasAllowed": fluid.getFluid().getTemperature(fluid)>=IGNITION_TEMPERATURE?"tooHot": null;
	}
	public boolean isFluidValid(FluidStack fluid)
	{
		return fluid!=null && fluid.getFluid()!=null && getRefusal(fluid)==null;
	}
	@Override
	public boolean activate(EntityPlayer player, int side, float hitX, float hitY, float hitZ)
	{
		return useContainer(player);
	}
	/** Fills or empties what the player holds */
	public boolean useContainer(EntityPlayer player)
	{
		ItemStack held = player.getCurrentEquippedItem();
		if(!MachineFluids.isContainer(held))
			return false;
		if(player.worldObj.isRemote)
			return true;
		FluidStack fluid = Utils.getFluidFromItemStack(held);
		String refusal = fluid==null || fluid.getFluid()==null?null: getRefusal(fluid);
		if(refusal!=null)
			MessageStatus.show(player, new ChatComponentTranslation(Lib.CANON_CHAT_INFO+refusal));
		else
		{
			MachineFluids.interact(player, tank);
			onTankChanged();
		}
		return true;
	}

	@Override
	public ItemStack getDrop(EntityPlayer player)
	{
		ItemStack stack = new ItemStack(getBlockType());
		writeTank(ItemNBTHelper.getTag(stack), true);
		if(stack.getTagCompound()!=null && stack.getTagCompound().hasNoTags())
			stack.setTagCompound(null);
		return stack;
	}
	@Override
	public void onPlaced(int side, float hitX, float hitY, float hitZ, EntityLivingBase placer, ItemStack stack)
	{
		if(stack.hasTagCompound())
			readTank(stack.getTagCompound());
	}
	public void readTank(NBTTagCompound nbt)
	{
		MachineFluids.load(tank, nbt.getCompoundTag("tank"));
	}
	public void writeTank(NBTTagCompound nbt, boolean toItem)
	{
		if(!toItem || tank.getFluidAmount()>0)
			nbt.setTag("tank", tank.writeToNBT(new NBTTagCompound()));
	}
	@Override
	public void readCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.readCustomNBT(nbt, descPacket);
		sideConfig = nbt.getIntArray("sideConfig");
		if(sideConfig.length<2)
			sideConfig = new int[]{OUTPUT, INPUT};
		readTank(nbt);
	}
	@Override
	public void writeCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.writeCustomNBT(nbt, descPacket);
		nbt.setIntArray("sideConfig", sideConfig.clone());
		writeTank(nbt, false);
	}

	private boolean isOpen(ForgeDirection side, int config)
	{
		return side==ForgeDirection.UNKNOWN || getSideConfig(side.ordinal())==config;
	}
	@Override
	public int fill(ForgeDirection from, FluidStack resource, boolean doFill)
	{
		if(!isOpen(from, INPUT) || !isFluidValid(resource))
			return 0;
		int filled = tank.fill(resource, doFill);
		if(filled>0 && doFill)
			onTankChanged();
		return filled;
	}
	@Override
	public FluidStack drain(ForgeDirection from, FluidStack resource, boolean doDrain)
	{
		return resource==null || !resource.isFluidEqual(tank.getFluid())?null: drain(from, resource.amount, doDrain);
	}
	@Override
	public FluidStack drain(ForgeDirection from, int maxDrain, boolean doDrain)
	{
		if(!isOpen(from, OUTPUT))
			return null;
		FluidStack drained = tank.drain(maxDrain, doDrain);
		if(drained!=null && doDrain)
			onTankChanged();
		return drained;
	}
	@Override
	public boolean canFill(ForgeDirection from, Fluid fluid)
	{
		return isOpen(from, INPUT);
	}
	@Override
	public boolean canDrain(ForgeDirection from, Fluid fluid)
	{
		return isOpen(from, OUTPUT);
	}
	@Override
	public FluidTankInfo[] getTankInfo(ForgeDirection from)
	{
		return isOpen(from, INPUT) || isOpen(from, OUTPUT)?new FluidTankInfo[]{tank.getInfo()}: new FluidTankInfo[0];
	}
}
