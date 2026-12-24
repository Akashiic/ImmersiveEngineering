package blusunrize.immersiveengineering.common.entities;

import blusunrize.immersiveengineering.api.tool.ITeslaEntity;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityTeslaCoil;
import blusunrize.immersiveengineering.common.items.ItemFluorescentTube;
import blusunrize.immersiveengineering.common.util.Utils;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

/** A tube on a stand */
public class EntityFluorescentTube extends Entity implements ITeslaEntity
{
	public static final float TUBE_LENGTH = 1.5f;
	private static final int WATCHER_COLOUR = 20;
	private static final int WATCHER_ACTIVE = 21;
	private static final int WATCHER_ANGLE = 22;

	private int timer = 0;

	public EntityFluorescentTube(World world)
	{
		super(world);
		setSize(TUBE_LENGTH/2, 1+TUBE_LENGTH/2);
		preventEntitySpawning = true;
	}
	public EntityFluorescentTube(World world, int colour, float yaw)
	{
		this(world);
		rotationYaw = prevRotationYaw = yaw;
		dataWatcher.updateObject(WATCHER_COLOUR, colour);
	}
	@Override
	protected void entityInit()
	{
		dataWatcher.addObject(WATCHER_COLOUR, 0xffffff);
		dataWatcher.addObject(WATCHER_ACTIVE, (byte)0);
		dataWatcher.addObject(WATCHER_ANGLE, 0f);
	}

	public int getColour()
	{
		return dataWatcher.getWatchableObjectInt(WATCHER_COLOUR);
	}
	public boolean isActive()
	{
		return dataWatcher.getWatchableObjectByte(WATCHER_ACTIVE)!=0;
	}
	/** @return how far the tube is tilted on its stand, in degrees */
	public float getTilt()
	{
		return dataWatcher.getWatchableObjectFloat(WATCHER_ANGLE);
	}

	@Override
	public void onUpdate()
	{
		super.onUpdate();
		prevPosX = posX;
		prevPosY = posY;
		prevPosZ = posZ;
		motionY -= .4;
		moveEntity(motionX, motionY, motionZ);
		motionX *= .98;
		motionY *= .98;
		motionZ *= .98;
		if(onGround)
		{
			motionX *= .7;
			motionY *= -.5;
			motionZ *= .7;
		}
		if(!worldObj.isRemote&&timer > 0&&--timer <= 0)
			dataWatcher.updateObject(WATCHER_ACTIVE, (byte)0);
	}
	@Override
	public void onHit(TileEntity coil, boolean lowPower)
	{
		if(coil instanceof TileEntityTeslaCoil&&((TileEntityTeslaCoil)coil).energyStorage.extractEnergy(1, false) > 0)
		{
			timer = ItemFluorescentTube.LIT_TIME;
			dataWatcher.updateObject(WATCHER_ACTIVE, (byte)1);
		}
	}

	@Override
	public boolean canBeCollidedWith()
	{
		return !isDead;
	}
	private void drop(double x, double y, double z)
	{
		ItemStack stack = new ItemStack(IEContent.itemFluorescentTube);
		ItemFluorescentTube.setColour(stack, getColour());
		EntityItem item = new EntityItem(worldObj, x, y, z, stack);
		worldObj.spawnEntityInWorld(item);
		setDead();
	}
	@Override
	public boolean attackEntityFrom(DamageSource source, float amount)
	{
		if(isEntityInvulnerable())
			return false;
		if(!isDead&&!worldObj.isRemote)
			drop(posX, posY, posZ);
		return true;
	}
	@Override
	public boolean interactFirst(EntityPlayer player)
	{
		if(Utils.isHammer(player.getCurrentEquippedItem()))
		{
			if(!worldObj.isRemote)
				dataWatcher.updateObject(WATCHER_ANGLE, (getTilt()+(player.isSneaking()?10: 1))%360);
			return true;
		}
		if(!player.isSneaking())
			return false;
		if(!isDead&&!worldObj.isRemote&&player.getCurrentEquippedItem()==null)
			drop(player.posX, player.boundingBox.minY, player.posZ);
		return true;
	}

	@Override
	protected void readEntityFromNBT(NBTTagCompound nbt)
	{
		dataWatcher.updateObject(WATCHER_COLOUR, nbt.getInteger("colour"));
		dataWatcher.updateObject(WATCHER_ANGLE, nbt.getFloat("angleHor"));
	}
	@Override
	protected void writeEntityToNBT(NBTTagCompound nbt)
	{
		nbt.setInteger("colour", getColour());
		nbt.setFloat("angleHor", getTilt());
	}
}
