package blusunrize.immersiveengineering.common.entities;

import cpw.mods.fml.relauncher.SideOnly;
import cpw.mods.fml.relauncher.Side;
import net.minecraft.util.MathHelper;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.World;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import blusunrize.immersiveengineering.api.tool.ChemthrowerHandler;
import blusunrize.immersiveengineering.api.tool.ChemthrowerHandler.ChemthrowerEffect;

public class EntityChemthrowerShot extends EntityIEProjectile
{
	private Fluid fluid;
	private NBTTagCompound fluidTag;
	final static int dataMarker_fluid = 13;
	private static final int dataMarker_color = 14;

	public EntityChemthrowerShot(World world)
	{
		super(world);
	}
	public EntityChemthrowerShot(World world, double x, double y, double z, double ax, double ay, double az, Fluid fluid)
	{
		super(world, x,y,z, ax,ay,az);
		this.fluid = fluid;
		this.setFluidSynced();
	}
	public EntityChemthrowerShot(World world, EntityLivingBase living, double ax, double ay, double az, Fluid fluid)
	{
		super(world, living, ax, ay, az);
		this.fluid = fluid;
		this.setFluidSynced();
	}
	@Override
	protected void entityInit()
	{
		super.entityInit();
		this.dataWatcher.addObject(dataMarker_fluid, Integer.valueOf(0));
		this.dataWatcher.addObject(dataMarker_color, Integer.valueOf(0xffffff));
	}

	public void setFluidSynced()
	{
		if(this.getFluid()!=null)
			this.dataWatcher.updateObject(dataMarker_fluid, Integer.valueOf(FluidRegistry.getFluidID(this.getFluid())));
	}
	/** For fluids that depend on their tag */
	public void setFluidTag(NBTTagCompound tag)
	{
		this.fluidTag = tag;
		FluidStack stack = getFluidStack();
		if(stack!=null)
			this.dataWatcher.updateObject(dataMarker_color, Integer.valueOf(stack.getFluid().getColor(stack)));
	}
	private FluidStack getFluidStack()
	{
		if(getFluid()==null)
			return null;
		FluidStack stack = new FluidStack(getFluid(), 1);
		stack.tag = fluidTag;
		return stack;
	}
	public int getColor()
	{
		return this.dataWatcher.getWatchableObjectInt(dataMarker_color);
	}
	public Fluid getFluidSynced()
	{
		return FluidRegistry.getFluid(this.dataWatcher.getWatchableObjectInt(dataMarker_fluid));
	}
	public Fluid getFluid()
	{
		return fluid;
	}

	@Override
	public double getGravity()
	{
		if(getFluid()!=null)
		{
			boolean isGas = getFluid().isGaseous()||ChemthrowerHandler.isGas(getFluid());
			return (isGas?.025f:.05F) * (getFluid().getDensity()<0?-1:1);
		}
		return super.getGravity();
	}

	@Override
	public boolean canIgnite()
	{
		return ChemthrowerHandler.isFlammable(getFluid());
	}

	@Override
	public void setFire(int seconds)
	{
		if(this.canIgnite())
			super.setFire(seconds);
	}
	@Override
	@SideOnly(Side.CLIENT)
	public int getBrightnessForRender(float partialTicks)
	{
		int brightness = super.getBrightnessForRender(partialTicks);
		int own = this.isBurning()?15: getFluid()!=null?getFluid().getLuminosity(): 0;
		return Math.max(brightness&0xffff, own<<4)|brightness&0xffff0000;
	}

	@Override
	public void onEntityUpdate()
	{
		if(this.getFluid() == null && this.worldObj.isRemote)
			this.fluid = getFluidSynced();
		Block b = worldObj.getBlock(MathHelper.floor_double(posX), MathHelper.floor_double(posY), MathHelper.floor_double(posZ));
		if(b!=null && this.canIgnite() && (b.getMaterial()==Material.fire||b.getMaterial()==Material.lava))
			this.setFire(6);
		super.onEntityUpdate();
	}

	@Override
	public void onImpact(MovingObjectPosition mop)
	{
		if(!this.worldObj.isRemote && getFluid()!=null)
		{
			ChemthrowerEffect effect = ChemthrowerHandler.getEffect(getFluid());
			boolean fire = getFluid().getTemperature()>1000;
			if(effect!=null)
			{
				ItemStack thrower = null;
				EntityPlayer shooter = this.getShooter() instanceof EntityPlayer?(EntityPlayer)this.getShooter(): null;
				if(shooter!=null)
					thrower = shooter.getCurrentEquippedItem();

				if(mop.entityHit instanceof EntityLivingBase)
					effect.applyToEntity((EntityLivingBase)mop.entityHit, shooter, this, thrower, getFluidStack());
				else if(mop.typeOfHit==MovingObjectType.BLOCK)
					effect.applyToBlock(worldObj, mop, shooter, this, thrower, getFluidStack());
			}
			else if(mop.entityHit!=null && getFluid().getTemperature()>500)
			{
				int tempDiff = getFluid().getTemperature()-300;
				int damage = Math.abs(tempDiff)/500;
				if(mop.entityHit.attackEntityFrom(DamageSource.lava, damage))
					mop.entityHit.hurtResistantTime = (int)(mop.entityHit.hurtResistantTime*.75);
			}
			if(mop.entityHit!=null)
			{
				int f = this.isBurning()?this.fire: fire?3: 0;
				if(f>0)
				{
					mop.entityHit.setFire(f);
					if(mop.entityHit.attackEntityFrom(DamageSource.inFire, 2))
						mop.entityHit.hurtResistantTime = (int)(mop.entityHit.hurtResistantTime*.75);
				}
			}
		}
	}

//	@Override
//	protected void writeEntityToNBT(NBTTagCompound nbt)
//	{
//		super.writeEntityToNBT(nbt);
//		if(this.fluid!=null)
//			nbt.setString("fluid", this.fluid.getName());
//	}
//
//	@Override
//	protected void readEntityFromNBT(NBTTagCompound nbt)
//	{
//		super.readEntityFromNBT(nbt);
//		this.fluid = FluidRegistry.getFluid(nbt.getString("fluid"));
//	}
}
