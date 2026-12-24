package blusunrize.immersiveengineering.common.blocks.metal.conveyors;

import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import blusunrize.immersiveengineering.api.tool.conveyor.ConveyorDirection;
import blusunrize.immersiveengineering.api.tool.conveyor.ConveyorHandler;
import blusunrize.immersiveengineering.api.tool.conveyor.ConveyorType;
import blusunrize.immersiveengineering.api.tool.conveyor.IConveyorBelt;
import blusunrize.immersiveengineering.api.tool.conveyor.IConveyorTile;
import blusunrize.immersiveengineering.common.blocks.devices.TileEntityDevice;
import blusunrize.immersiveengineering.common.util.Utils;

/** Belongs to all types of conveyors; what they do is in their {@link IConveyorBelt} */
public class TileEntityConveyorBelt extends TileEntityDevice implements IConveyorTile, ISidedInventory
{
	private static final int[] SLOTS = {0};

	private IConveyorBelt belt;
	private boolean powered = false;
	private boolean checkedPower = false;

	public TileEntityConveyorBelt()
	{
	}
	public TileEntityConveyorBelt(ConveyorType type)
	{
		belt = type.create(this);
	}
	@Override
	public IConveyorBelt getConveyor()
	{
		return belt;
	}
	@Override
	public ForgeDirection getConveyorFacing()
	{
		return getDirection();
	}
	@Override
	public boolean canUpdate()
	{
		return belt==null || belt.getType().ticking;
	}
	@Override
	public void updateEntity()
	{
		if(!worldObj.isRemote && belt!=null)
			belt.tickServer();
	}
	/** The client only knows what the server tells it */
	boolean hasRedstoneSignal()
	{
		if(!checkedPower && !worldObj.isRemote)
		{
			checkedPower = true;
			powered = isPowered();
		}
		return powered;
	}
	@Override
	public void onNeighbourChange()
	{
		boolean before = powered;
		checkedPower = false;
		if(hasRedstoneSignal()!=before)
		{
			markDirty();
			sendUpdate();
		}
	}

	@Override
	public void onEntityCollision(Entity entity)
	{
		if(belt!=null)
			belt.onEntityCollision(entity);
	}
	@Override
	public void addShape(List<AxisAlignedBB> boxes)
	{
		if(belt!=null)
			belt.addShape(boxes);
	}
	@Override
	public void addCollision(Entity entity, List<AxisAlignedBB> boxes)
	{
		if(belt!=null)
			belt.addCollision(boxes);
	}
	@Override
	public String getLook(String canonId)
	{
		return belt==null?null: belt.getLook();
	}
	@Override
	public int getTint(String part)
	{
		return "stripes".equals(part) && belt!=null && belt.getDyeColour()>=0?blusunrize.immersiveengineering.common.util.RedstoneChannels.getColour(belt.getDyeColour()): 0xffffff;
	}

	@Override
	public void onPlaced(int side, float hitX, float hitY, float hitZ, EntityLivingBase placer, ItemStack stack)
	{
		if(belt==null)
			return;
		belt.setCover(BlockConveyor.getCover(stack));
		ForgeDirection facing = getDirection();
		int x = xCoord+facing.offsetX, z = zCoord+facing.offsetZ;
		TileEntity next = ConveyorHandler.getTile(worldObj, x, yCoord, z), above = ConveyorHandler.getTile(worldObj, x, yCoord+1, z);
		if((!(next instanceof IConveyorTile) || ((IConveyorTile)next).getConveyorFacing()==facing.getOpposite())
				&& above instanceof IConveyorTile && ((IConveyorTile)above).getConveyorFacing()!=facing.getOpposite() && worldObj.isAirBlock(xCoord, yCoord+1, zCoord))
			belt.setConveyorDirection(ConveyorDirection.UP);
	}
	@Override
	public ItemStack getDrop(EntityPlayer player)
	{
		ItemStack stack = new ItemStack(getBlockType());
		if(belt!=null)
			BlockConveyor.setCover(stack, belt.getCover());
		return stack;
	}
	@Override
	public boolean canHammerRotate(EntityPlayer player, int side)
	{
		return !player.isSneaking();
	}
	@Override
	public void afterRotation(int oldFacing, int newFacing)
	{
		if(belt!=null)
			belt.afterRotation(ForgeDirection.getOrientation(oldFacing), ForgeDirection.getOrientation(newFacing));
	}
	@Override
	public boolean useHammer(EntityPlayer player, int side)
	{
		if(!player.isSneaking() || belt==null || !belt.changeConveyorDirection())
			return false;
		changed();
		return true;
	}
	private void changed()
	{
		if(worldObj.isRemote)
			return;
		markDirty();
		sendUpdate();
		//The ones beside this can lose or get walls
		worldObj.notifyBlocksOfNeighborChange(xCoord, yCoord, zCoord, getBlockType());
	}
	@Override
	public boolean activate(EntityPlayer player, int side, float hitX, float hitY, float hitZ)
	{
		if(belt==null)
			return false;
		ItemStack held = player.getCurrentEquippedItem();
		int dye = belt.getType().dyeable?Utils.getDye(held): -1;
		boolean used = dye>=0?belt.setDyeColour(15-dye): belt.onUsed(player, held, side, hitX, hitY, hitZ);
		if(used)
			changed();
		return used;
	}

	/** Puts an item on a conveyor */
	static void deploy(IConveyorBelt belt, ItemStack stack)
	{
		TileEntity tile = belt.getTile();
		World world = tile.getWorldObj();
		EntityItem entity = new EntityItem(world, tile.xCoord+.5, tile.yCoord+.1875, tile.zCoord+.5, stack);
		ConveyorUtils.move(entity, tile.xCoord+.5, tile.yCoord+.1875, tile.zCoord+.5);
		entity.motionX = entity.motionY = entity.motionZ = 0;
		world.spawnEntityInWorld(entity);
		belt.onItemDeployed(entity);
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
		if(stack!=null && belt!=null && !worldObj.isRemote)
			deploy(belt, stack.copy());
	}
	@Override
	public String getInventoryName()
	{
		return "IEConveyor";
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
		return belt!=null && !belt.isBlocked();
	}
	@Override
	public int[] getAccessibleSlotsFromSide(int side)
	{
		return SLOTS;
	}
	@Override
	public boolean canInsertItem(int slot, ItemStack stack, int side)
	{
		return isItemValidForSlot(slot, stack);
	}
	@Override
	public boolean canExtractItem(int slot, ItemStack stack, int side)
	{
		return false;
	}

	@Override
	public void readCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.readCustomNBT(nbt, descPacket);
		ConveyorType type = ConveyorHandler.getType(nbt.getString("conveyorType"));
		if(type!=null && (belt==null || belt.getType()!=type))
			belt = type.create(this);
		if(belt!=null)
			belt.readConveyorNBT(nbt.getCompoundTag("conveyorBeltSubtypeNBT"));
		powered = nbt.getBoolean("powered");
	}
	@Override
	public void writeCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.writeCustomNBT(nbt, descPacket);
		if(belt==null)
			return;
		nbt.setString("conveyorType", belt.getType().id);
		nbt.setTag("conveyorBeltSubtypeNBT", belt.writeConveyorNBT());
		nbt.setBoolean("powered", worldObj==null?powered: hasRedstoneSignal());
	}
}
