package blusunrize.immersiveengineering.common.blocks.metal;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.Vec3;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidHandler;
import blusunrize.immersiveengineering.api.tool.ChemthrowerHandler;
import blusunrize.immersiveengineering.common.Config;
import blusunrize.immersiveengineering.common.entities.EntityChemthrowerShot;
import blusunrize.immersiveengineering.common.util.FakePlayerUtil;

/** Sprays fluids */
public class TileEntityTurretChem extends TileEntityTurret implements IFluidHandler
{
	private static final int SHOTS = 8;

	public final FluidTank tank = new FluidTank(4000);
	public boolean ignite = false;

	public TileEntityTurretChem()
	{
		super(0);
	}
	@Override
	protected double getRange()
	{
		return 8;
	}
	@Override
	protected boolean canShoot()
	{
		return tank.getFluidAmount()>0 && energyStorage.getEnergyStored()>=Config.getInt("turret_chem_consumption");
	}
	@Override
	protected int getChargeTicks()
	{
		return 10;
	}
	@Override
	protected int getPauseTicks()
	{
		return 0;
	}
	@Override
	protected void shoot()
	{
		FluidStack fluid = tank.getFluid();
		int amount = Config.getInt("chemthrower_consumption"), consumption = Config.getInt("turret_chem_consumption");
		if(fluid==null || fluid.amount<amount || energyStorage.extractEnergy(consumption, true)<consumption)
			return;
		Fluid type = fluid.getFluid();
		tank.drain(amount, true);
		energyStorage.extractEnergy(consumption, false);
		Vec3 gun = getGunPosition(), direction = getWay(target).normalize();
		boolean gas = type.isGaseous() || ChemthrowerHandler.isGas(type);
		boolean burning = ignite && ChemthrowerHandler.isFlammable(type);
		double scatter = gas?.15: .05, speed = gas?.5: 1;
		EntityPlayer shooter = FakePlayerUtil.getFakePlayer((WorldServer)worldObj);
		for(int i=0; i<SHOTS; i++)
		{
			EntityChemthrowerShot shot = new EntityChemthrowerShot(worldObj, gun.xCoord+direction.xCoord*.875, gun.yCoord+direction.yCoord*.875, gun.zCoord+direction.zCoord*.875, 0, 0, 0, type);
			shot.shootingEntity = shooter;
			shot.setShooterSynced();
			shot.motionX = (direction.xCoord+worldObj.rand.nextGaussian()*scatter)*speed;
			shot.motionY = (direction.yCoord+worldObj.rand.nextGaussian()*scatter)*speed;
			shot.motionZ = (direction.zCoord+worldObj.rand.nextGaussian()*scatter)*speed;
			if(burning)
				shot.setFire(10);
			worldObj.spawnEntityInWorld(shot);
		}
		if(getTicks()%4==0)
			worldObj.playSoundEffect(xCoord+.5, yCoord+.5, zCoord+.5, "immersiveengineering:"+(burning?"spray_fire": "spray"), .5f, burning?1.5f: .75f);
		markDirty();
	}

	@Override
	public int fill(ForgeDirection from, FluidStack fluid, boolean doFill)
	{
		if(!canFill(from, null))
			return 0;
		int filled = tank.fill(fluid, doFill);
		if(doFill && filled>0)
			markDirty();
		return filled;
	}
	@Override
	public FluidStack drain(ForgeDirection from, FluidStack fluid, boolean doDrain)
	{
		return null;
	}
	@Override
	public FluidStack drain(ForgeDirection from, int amount, boolean doDrain)
	{
		return null;
	}
	@Override
	public boolean canFill(ForgeDirection from, Fluid fluid)
	{
		return isSupplySide(from.ordinal());
	}
	@Override
	public boolean canDrain(ForgeDirection from, Fluid fluid)
	{
		return false;
	}
	@Override
	public FluidTankInfo[] getTankInfo(ForgeDirection from)
	{
		return canFill(from, null)?new FluidTankInfo[]{tank.getInfo()}: new FluidTankInfo[0];
	}

	@Override
	public void receiveMessageFromClient(NBTTagCompound message)
	{
		if(message.hasKey("ignite"))
			ignite = message.getBoolean("ignite");
		super.receiveMessageFromClient(message);
	}
	@Override
	public void writeGui(NBTTagCompound nbt)
	{
		super.writeGui(nbt);
		write(nbt);
	}
	@Override
	public void readGui(NBTTagCompound nbt)
	{
		super.readGui(nbt);
		read(nbt);
	}
	private void read(NBTTagCompound nbt)
	{
		tank.setFluid(FluidStack.loadFluidStackFromNBT(nbt.getCompoundTag("tank")));
		ignite = nbt.getBoolean("ignite");
	}
	private void write(NBTTagCompound nbt)
	{
		nbt.setTag("tank", tank.writeToNBT(new NBTTagCompound()));
		nbt.setBoolean("ignite", ignite);
	}
	@Override
	public void readCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.readCustomNBT(nbt, descPacket);
		read(nbt);
	}
	@Override
	public void writeCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.writeCustomNBT(nbt, descPacket);
		write(nbt);
	}
}
