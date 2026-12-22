package blusunrize.immersiveengineering.common.blocks.metal;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.common.util.ForgeDirection;
import blusunrize.immersiveengineering.api.tool.conveyor.ConveyorHandler;
import blusunrize.immersiveengineering.api.tool.conveyor.IConveyorBelt;
import blusunrize.immersiveengineering.api.tool.conveyor.IConveyorTile;
import blusunrize.immersiveengineering.common.blocks.devices.TileEntityDevice;
import blusunrize.immersiveengineering.common.blocks.metal.conveyors.ConveyorUtils;
import blusunrize.immersiveengineering.common.util.IEAchievements;

/** Things fall through it, or slide out at its front if it is diagonal */
public class TileEntityChute extends TileEntityDevice implements ISidedInventory
{
	private static final String NBT_POS = "immersiveengineering:chutePos";
	private static final String NBT_TIME = "immersiveengineering:chuteTime";
	private static final String NBT_GLITCH = "immersiveengineering:chuteGlitched";
	private static final String NBT_COUNT = "immersiveengineering:chuteCount";
	private static final int[] SLOTS = {0};

	public boolean isDiagonal()
	{
		return isActive();
	}

	@Override
	public boolean canUpdate()
	{
		return false;
	}
	@Override
	public void onEntityCollision(Entity entity)
	{
		ForgeDirection facing = getDirection();
		boolean diagonal = isDiagonal();
		double height = entity.boundingBox.minY-yCoord;
		boolean contact;
		if(diagonal)
			contact = (entity.posX-xCoord-.5)*facing.offsetX+(entity.posZ-zCoord-.5)*facing.offsetZ>=.375;
		else
			contact = height<=.125;
		int x = xCoord+facing.offsetX, z = zCoord+facing.offsetZ;
		if(diagonal && height<=.625)
		{
			TileEntity target = ConveyorHandler.getTile(worldObj, x, yCoord, z);
			if(target instanceof TileEntityChute && ((TileEntityChute)target).isDiagonal())
				return;
			NBTTagCompound data = entity.getEntityData();
			long time = worldObj.getTotalWorldTime(), since = time-data.getLong(NBT_TIME);
			long pos = xCoord&0x3ffffffL|(zCoord&0x3ffffffL)<<26|(long)yCoord<<52;
			boolean handled = data.hasKey(NBT_POS) && data.getLong(NBT_POS)==pos && since<20;
			boolean glitched = data.hasKey(NBT_GLITCH) && time-data.getLong(NBT_GLITCH)<1200;
			if(entity.width>.75 || entity.height>.75)
			{
				Block block = worldObj.getBlock(x, yCoord, z);
				if(block.isNormalCube())
					return;
				if(!glitched)
				{
					double oldX = entity.posX, oldY = entity.boundingBox.minY, oldZ = entity.posZ;
					ConveyorUtils.move(entity, x+.5, entity.height>1?yCoord+.125: oldY, z+.5);
					if(entity.isEntityInsideOpaqueBlock())
					{
						ConveyorUtils.move(entity, oldX, oldY, oldZ);
						data.setLong(NBT_GLITCH, time);
					}
				}
			}
			else
			{
				entity.motionX = facing.offsetX;
				if(entity.motionY==0)
					entity.motionY = .015;
				entity.motionZ = facing.offsetZ;
			}
			if(!contact && !handled && !glitched)
			{
				if(!worldObj.isRemote)
					worldObj.playSoundEffect(entity.posX, entity.posY, entity.posZ, "immersiveengineering:chute", .6f+.4f*worldObj.rand.nextFloat(), .5f+.5f*worldObj.rand.nextFloat());
				data.setLong(NBT_POS, pos);
				data.setLong(NBT_TIME, time);
				if(entity instanceof EntityPlayer && !worldObj.isRemote)
				{
					int count = since>200?1: data.getInteger(NBT_COUNT)+1;
					data.setInteger(NBT_COUNT, count);
					if(count>=6)
						((EntityPlayer)entity).triggerAchievement(IEAchievements.secret_chuteBonk);
				}
			}
		}
		if(entity instanceof EntityItem)
		{
			EntityItem item = (EntityItem)entity;
			item.delayBeforeCanPickup = 10;
			if(!contact)
				ConveyorUtils.keepAlive(item);
			else if(!worldObj.isRemote)
			{
				int y = yCoord;
				if(!diagonal)
				{
					x = xCoord;
					y--;
					z = zCoord;
				}
				if(isInventory(ConveyorHandler.getTile(worldObj, x, y, z)))
					ConveyorUtils.insert(worldObj, x, y, z, diagonal?facing.getOpposite(): ForgeDirection.UP, item);
			}
		}
	}
	/** Items fall on open conveyors and through other chutes */
	private static boolean isInventory(TileEntity tile)
	{
		if(tile instanceof IConveyorTile)
		{
			IConveyorBelt belt = ((IConveyorTile)tile).getConveyor();
			return belt!=null && belt.getCover()!=null;
		}
		return tile!=null && !(tile instanceof TileEntityChute);
	}

	/** @return whether something comes in from the block at a side */
	public boolean isFedFrom(ForgeDirection side)
	{
		int x = xCoord+side.offsetX, z = zCoord+side.offsetZ;
		TileEntity tile = ConveyorHandler.getTile(worldObj, x, yCoord, z);
		if(tile instanceof IConveyorTile)
		{
			boolean outputs = false;
			for(ForgeDirection output : ((IConveyorTile)tile).getOutputDirections())
				if(output==side.getOpposite())
					outputs = true;
				else if(output==ForgeDirection.UP)
				{
					outputs = false;
					break;
				}
			if(outputs)
				return true;
		}
		else if(tile instanceof TileEntityChute)
			return ((TileEntityChute)tile).isDiagonal() && ((TileEntityChute)tile).getDirection()==side.getOpposite();
		tile = ConveyorHandler.getTile(worldObj, x, yCoord-1, z);
		if(!(tile instanceof IConveyorTile))
			return false;
		boolean here = false, up = false;
		for(ForgeDirection output : ((IConveyorTile)tile).getOutputDirections())
		{
			here |= output==side.getOpposite();
			up |= output==ForgeDirection.UP;
		}
		return here && up;
	}
	private boolean isOpen(int side)
	{
		return isDiagonal()?side==getFacing(): isFedFrom(ForgeDirection.getOrientation(side));
	}

	@Override
	public void addShape(List<AxisAlignedBB> boxes)
	{
		boxes.add(box(0, 0, 0, 1, 1, 1));
	}
	@Override
	public void addCollision(Entity entity, List<AxisAlignedBB> boxes)
	{
		boolean north = isOpen(2), south = isOpen(3), west = isOpen(4), east = isOpen(5);
		if(!north)
			boxes.add(box(0, 0, 0, 1, 1, .0625));
		if(!south)
			boxes.add(box(0, 0, .9375, 1, 1, 1));
		if(!west)
			boxes.add(box(0, 0, 0, .0625, 1, 1));
		if(!east)
			boxes.add(box(.9375, 0, 0, 1, 1, 1));
		//The posts between two open sides
		if(north && west)
			boxes.add(box(0, 0, 0, .0625, 1, .0625));
		if(north && east)
			boxes.add(box(.9375, 0, 0, 1, 1, .0625));
		if(south && west)
			boxes.add(box(0, 0, .9375, .0625, 1, 1));
		if(south && east)
			boxes.add(box(.9375, 0, .9375, 1, 1, 1));
		if(isDiagonal())
			boxes.add(box(0, 0, 0, 1, .125, 1));
	}
	@Override
	public String getLook(String canonId)
	{
		if(isDiagonal())
		{
			ForgeDirection facing = getDirection();
			int yaw = facing==ForgeDirection.NORTH?180: facing==ForgeDirection.EAST?90: facing==ForgeDirection.WEST?-90: 0;
			return canonId+"[]{diagonal}~.5,.5,.5,.5,.5,.5,0,"+yaw+",0";
		}
		List<String> parts = new ArrayList<String>();
		parts.add("base");
		for(int side=2; side<6; side++)
			if(!isOpen(side))
				parts.add(ForgeDirection.getOrientation(side).name().toLowerCase(java.util.Locale.ENGLISH));
		return canonId+"[]{"+String.join(",", parts)+"}";
	}
	/** The walls depend on what is around this */
	@Override
	public void onNeighbourChange()
	{
		sendUpdate();
	}

	@Override
	public boolean canHammerRotate(EntityPlayer player, int side)
	{
		return !player.isSneaking();
	}
	@Override
	public boolean useHammer(EntityPlayer player, int side)
	{
		if(!player.isSneaking())
			return false;
		if(!worldObj.isRemote)
		{
			setActive(!isDiagonal());
			markDirty();
			sendUpdate();
			worldObj.notifyBlocksOfNeighborChange(xCoord, yCoord, zCoord, getBlockType());
		}
		return true;
	}

	@Override
	public int getSizeInventory()
	{
		return 1;
	}
	@Override
	public ItemStack getStackInSlot(int slot)
	{
		return null;
	}
	@Override
	public ItemStack decrStackSize(int slot, int amount)
	{
		return null;
	}
	@Override
	public ItemStack getStackInSlotOnClosing(int slot)
	{
		return null;
	}
	@Override
	public void setInventorySlotContents(int slot, ItemStack stack)
	{
		if(stack==null || worldObj.isRemote)
			return;
		EntityItem entity = new EntityItem(worldObj, xCoord+.5, yCoord+.5, zCoord+.5, stack.copy());
		entity.motionX = entity.motionY = entity.motionZ = 0;
		entity.delayBeforeCanPickup = 10;
		worldObj.spawnEntityInWorld(entity);
	}
	@Override
	public String getInventoryName()
	{
		return "IEChute";
	}
	@Override
	public boolean hasCustomInventoryName()
	{
		return false;
	}
	@Override
	public int getInventoryStackLimit()
	{
		return 64;
	}
	@Override
	public boolean isUseableByPlayer(EntityPlayer player)
	{
		return canBeUsedBy(player);
	}
	@Override
	public void openInventory()
	{
	}
	@Override
	public void closeInventory()
	{
	}
	@Override
	public boolean isItemValidForSlot(int slot, ItemStack stack)
	{
		return true;
	}
	@Override
	public int[] getAccessibleSlotsFromSide(int side)
	{
		return SLOTS;
	}
	@Override
	public boolean canInsertItem(int slot, ItemStack stack, int side)
	{
		return true;
	}
	@Override
	public boolean canExtractItem(int slot, ItemStack stack, int side)
	{
		return false;
	}
}
