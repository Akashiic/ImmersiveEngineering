package blusunrize.immersiveengineering.common.blocks.wooden;

import java.util.List;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.common.util.ForgeDirection;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.api.energy.IRotationAcceptor;
import blusunrize.immersiveengineering.api.energy.WindmillBiome;
import blusunrize.immersiveengineering.common.blocks.devices.TileEntityDevice;
import blusunrize.immersiveengineering.common.crafting.canon.CanonNames;
import blusunrize.immersiveengineering.common.util.ItemNBTHelper;

public class TileEntityWindmill extends TileEntityDevice
{
	private static final int MAX_SAILS = 8;

	/** In whole turns */
	public float rotation = 0;
	/** How well the wind reaches this */
	private float turnSpeed = 0;
	public int sails = 0;

	@Override
	public void updateEntity()
	{
		if(worldObj.isRemote)
		{
			rotation = (float)((rotation+getActualTurnSpeed())%1);
			ImmersiveEngineering.proxy.handleTileSound("mill_creaking", this, turnSpeed>0, .5f, 1);
			return;
		}
		if(isTurnOf(128))
		{
			float old = turnSpeed;
			turnSpeed = computeTurnSpeed();
			if(old!=turnSpeed)
				sendUpdate();
		}
		if(turnSpeed==0)
			return;
		TileEntity dynamo = getNeighbour(getFacing()^1);
		if(dynamo instanceof IRotationAcceptor && ((IRotationAcceptor)dynamo).canAcceptRotation(getDirection()))
			((IRotationAcceptor)dynamo).inputRotation(Math.abs(getActualTurnSpeed()*2400), getDirection());
	}
	/** @return the part of a whole turn that this makes in every tick */
	public double getActualTurnSpeed()
	{
		if(turnSpeed==0)
			return 0;
		double speed = .00005*turnSpeed*(.5+sails*.125);
		if(!worldObj.isRaining())
			speed *= .75;
		if(!worldObj.isThundering())
			speed *= .66;
		return speed*WindmillBiome.getModifier(worldObj.getBiomeGenForCoords(xCoord, zCoord));
	}
	private static int getReach(int height)
	{
		return Math.min(4, 5-Math.abs(height));
	}
	private float computeTurnSpeed()
	{
		if(getFacing()<2)
			return 0;
		ForgeDirection facing = getDirection(), right = facing.getRotation(ForgeDirection.UP);
		for(int h=-4; h<=4; h++)
			for(int w=-getReach(h); w<=getReach(h); w++)
				if((h!=0||w!=0) && !worldObj.isAirBlock(xCoord+w*right.offsetX, yCoord+h, zCoord+w*right.offsetZ))
					return 0;
		float speed = 0;
		int blocked = 0;
		for(int h=-4; h<=4; h++)
		{
			for(int w=-getReach(h); w<=getReach(h); w++)
				for(int d=1; d<8; d++)
				{
					int x = xCoord+d*facing.offsetX+w*right.offsetX, y = yCoord+h, z = zCoord+d*facing.offsetZ+w*right.offsetZ;
					if(!worldObj.blockExists(x, y, z) || worldObj.isAirBlock(x, y, z))
						speed++;
					else if(worldObj.getTileEntity(x, y, z) instanceof TileEntityWindmill)
					{
						blocked += 20;
						speed -= 179;
					}
					else
						blocked++;
				}
			if(blocked>100)
				return 0;
		}
		return speed;
	}

	@Override
	public boolean activate(EntityPlayer player, int side, float hitX, float hitY, float hitZ)
	{
		ItemStack held = player.getCurrentEquippedItem();
		if(sails>=MAX_SAILS || held==null || !held.isItemEqual(CanonNames.instance().item("immersiveengineering:windmill_sail")))
			return false;
		if(!worldObj.isRemote)
		{
			sails++;
			if(!player.capabilities.isCreativeMode)
				held.stackSize--;
			markDirty();
			sendUpdate();
		}
		return true;
	}
	@Override
	public void onPlaced(int side, float hitX, float hitY, float hitZ, EntityLivingBase placer, ItemStack stack)
	{
		sails = ItemNBTHelper.getInt(stack, "sails");
	}
	@Override
	public ItemStack getDrop(EntityPlayer player)
	{
		ItemStack stack = new ItemStack(getBlockType());
		if(sails>0)
			ItemNBTHelper.setInt(stack, "sails", sails);
		return stack;
	}
	@Override
	public boolean canHammerRotate(EntityPlayer player, int side)
	{
		return false;
	}
	@Override
	public void addShape(List<AxisAlignedBB> boxes)
	{
		boxes.add(getFacing()>=4?box(0, .0625, .0625, 1, .9375, .9375): box(.0625, .0625, 0, .9375, .9375, 1));
	}
	/** Everything of it turns */
	@Override
	public String getLook(String canonId)
	{
		return null;
	}
	@Override
	@SideOnly(Side.CLIENT)
	public AxisAlignedBB getRenderBoundingBox()
	{
		int x = getFacing()>=4?0: 6, z = 6-x;
		return AxisAlignedBB.getBoundingBox(xCoord-x, yCoord-6, zCoord-z, xCoord+1+x, yCoord+7, zCoord+1+z);
	}

	@Override
	public void readCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.readCustomNBT(nbt, descPacket);
		sails = nbt.getInteger("sails");
		//Only the client keeps turning it
		if(!descPacket || turnSpeed==0)
			rotation = nbt.getFloat("rotation");
		turnSpeed = nbt.getFloat("turnSpeed");
	}
	@Override
	public void writeCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.writeCustomNBT(nbt, descPacket);
		nbt.setInteger("sails", sails);
		nbt.setFloat("rotation", rotation);
		nbt.setFloat("turnSpeed", turnSpeed);
	}
}
