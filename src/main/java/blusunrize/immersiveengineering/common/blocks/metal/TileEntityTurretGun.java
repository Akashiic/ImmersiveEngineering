package blusunrize.immersiveengineering.common.blocks.metal;

import blusunrize.immersiveengineering.common.entities.EntityRevolvershot;
import blusunrize.immersiveengineering.api.tool.BulletHandler.IBullet;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.Vec3;
import net.minecraft.world.WorldServer;
import blusunrize.immersiveengineering.api.tool.BulletHandler;
import blusunrize.immersiveengineering.common.Config;
import blusunrize.immersiveengineering.common.util.FakePlayerUtil;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.ItemPort;
import blusunrize.immersiveengineering.common.util.network.MessageTileUpdate;

/** Shoots bullets */
public class TileEntityTurretGun extends TileEntityTurret
{
	public static final int BULLETS = 0;
	public static final int CASINGS = 1;

	public boolean expelCasings = false;
	/** How long the slide still moves, on the client */
	public int cycle = 0;

	public TileEntityTurretGun()
	{
		super(2);
		inventory.filter(BULLETS, BULLETS, TileEntityTurretGun::isBullet);
	}
	public static boolean isBullet(ItemStack stack)
	{
		IBullet bullet = BulletHandler.getBullet(stack);
		return bullet!=null && bullet.isValidForTurret();
	}

	@Override
	protected double getRange()
	{
		return 16;
	}
	@Override
	protected boolean canShoot()
	{
		return energyStorage.getEnergyStored()>=Config.getInt("turret_gun_consumption") && inventory.stacks[BULLETS]!=null;
	}
	@Override
	protected int getChargeTicks()
	{
		return 5;
	}
	@Override
	protected int getPauseTicks()
	{
		return 5;
	}

	@Override
	public void updateEntity()
	{
		super.updateEntity();
		if(cycle>0)
			cycle--;
	}
	@Override
	protected void shoot()
	{
		ItemStack bullet = inventory.stacks[BULLETS], casings = inventory.stacks[CASINGS];
		int consumption = Config.getInt("turret_gun_consumption");
		if(!isBullet(bullet) || energyStorage.extractEnergy(consumption, true)<consumption)
			return;
		IBullet type = BulletHandler.getBullet(bullet);
		ItemStack casing = type.getCasing(bullet);
		if(casing!=null && !expelCasings && casings!=null && (!ItemPort.areSame(casing, casings) || casings.stackSize+casing.stackSize>casings.getMaxStackSize()))
			return;
		energyStorage.extractEnergy(consumption, false);
		NBTTagCompound message = new NBTTagCompound();
		message.setBoolean("cycle", true);
		MessageTileUpdate.send(this, message);
		Vec3 gun = getGunPosition(), direction = getWay(target).normalize();
		EntityRevolvershot.shoot(worldObj, null, gun, direction, bullet, false);
		decrStackSize(BULLETS, 1);
		if(casing!=null)
		{
			if(expelCasings)
			{
				//To the right of the gun
				EntityItem entity = new EntityItem(worldObj, gun.xCoord-direction.zCoord, gun.yCoord+direction.yCoord, gun.zCoord+direction.xCoord, casing.copy());
				entity.motionX = entity.motionZ = 0;
				entity.motionY = -.01;
				worldObj.spawnEntityInWorld(entity);
			}
			else if(casings==null)
				inventory.stacks[CASINGS] = casing.copy();
			else
				casings.stackSize += casing.stackSize;
		}
		worldObj.playSoundEffect(xCoord+.5, yCoord+.5, zCoord+.5, type.getSound()==null?"immersiveengineering:revolver_fire": type.getSound(), 1, 1);
		markDirty();
	}

	@Override
	public void receiveMessageFromServer(NBTTagCompound message)
	{
		if(message.hasKey("cycle"))
			cycle = 5;
	}
	@Override
	public boolean canInsertItem(int slot, ItemStack stack, int side)
	{
		return slot==BULLETS && isBullet(stack);
	}
	@Override
	public boolean canExtractItem(int slot, ItemStack stack, int side)
	{
		return slot==CASINGS;
	}
	@Override
	public void receiveMessageFromClient(NBTTagCompound message)
	{
		if(message.hasKey("expelCasings"))
			expelCasings = message.getBoolean("expelCasings");
		super.receiveMessageFromClient(message);
	}
	@Override
	public void writeGui(NBTTagCompound nbt)
	{
		super.writeGui(nbt);
		nbt.setBoolean("expelCasings", expelCasings);
	}
	@Override
	public void readGui(NBTTagCompound nbt)
	{
		super.readGui(nbt);
		expelCasings = nbt.getBoolean("expelCasings");
	}
	@Override
	public void readCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.readCustomNBT(nbt, descPacket);
		expelCasings = nbt.getBoolean("expelCasings");
	}
	@Override
	public void writeCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.writeCustomNBT(nbt, descPacket);
		nbt.setBoolean("expelCasings", expelCasings);
	}
}
