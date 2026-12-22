package blusunrize.immersiveengineering.common.blocks.devices;

import java.util.List;

import cofh.api.energy.IEnergyReceiver;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;
import net.minecraftforge.common.util.ForgeDirection;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.api.wires.utils.WireUtils;
import blusunrize.immersiveengineering.common.blocks.TileEntityIEBase;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Orientation;
import blusunrize.immersiveengineering.common.blocks.shaped.BlockIEShaped;
import blusunrize.immersiveengineering.common.gui.IGuiState;
import blusunrize.immersiveengineering.common.util.Lib;
import blusunrize.immersiveengineering.common.util.Utils;
import blusunrize.immersiveengineering.common.util.chickenbones.Matrix4;

/**
 * What belongs to a {@link BlockDevice}. The metadata of the block is the side that this faces | active&lt;&lt;3.<br>
 * Sides of redstone are the ones from the asking block to this.
 */
public abstract class TileEntityDevice extends TileEntityIEBase implements IGuiState
{
	/** Which part of the device this is; the first is 0 */
	public int dummy = 0;

	public int getFacing()
	{
		return getBlockMetadata()&7;
	}
	protected ForgeDirection getDirection()
	{
		return ForgeDirection.getOrientation(getFacing());
	}
	public void setFacing(int facing)
	{
		setMetadata(getBlockMetadata()&8|facing);
	}
	public boolean isActive()
	{
		return (getBlockMetadata()&8)!=0;
	}
	public void setActive(boolean active)
	{
		setMetadata(active?getBlockMetadata()|8: getBlockMetadata()&7);
	}
	private void setMetadata(int meta)
	{
		if(meta!=getBlockMetadata())
			worldObj.setBlockMetadataWithNotify(xCoord, yCoord, zCoord, meta, 3);
	}
	protected void checkLight()
	{
		worldObj.func_147451_t(xCoord, yCoord, zCoord);
	}
	public void sendUpdate()
	{
		worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
	}
	@SuppressWarnings("unchecked")
	public <T extends TileEntityDevice> T getPart(int part)
	{
		if(part==dummy)
			return (T)this;
		if(!(getBlockType() instanceof BlockDevice))
			return null;
		int[] own = ((BlockDevice)getBlockType()).getPartOffset(getFacing(), dummy), other = ((BlockDevice)getBlockType()).getPartOffset(getFacing(), part);
		TileEntity tile = worldObj.getTileEntity(xCoord+other[0]-own[0], yCoord+other[1]-own[1], zCoord+other[2]-own[2]);
		return tile!=null&&tile.getClass()==getClass()?(T)tile: null;
	}

	/** The boxes that this is made of, from 0 to 1 */
	public void addShape(List<AxisAlignedBB> boxes)
	{
		boxes.add(box(0, 0, 0, 1, 1, 1));
	}
	/** The boxes to walk against */
	public void addCollision(Entity entity, List<AxisAlignedBB> boxes)
	{
		addShape(boxes);
	}
	public void onEntityCollision(Entity entity)
	{
	}
	/** What is drawn, or null for the canonical state with the facing */
	public String getLook(String canonId)
	{
		return canonId+"[facing="+BlockIEShaped.SIDES[getFacing()]+",active="+isActive()+"]";
	}
	public int getTint(String part)
	{
		return 0xffffff;
	}
	public void onPlaced(int side, float hitX, float hitY, float hitZ, EntityLivingBase placer, ItemStack stack)
	{
	}
	/** @return the item that this turns into when it is broken, or null for the plain block */
	public ItemStack getDrop(EntityPlayer player)
	{
		return null;
	}
	/** Everything else that falls out of it. The block is still there. */
	public void onBroken()
	{
	}
	public boolean activate(EntityPlayer player, int side, float hitX, float hitY, float hitZ)
	{
		return false;
	}
	/** What the GUI has on the side of the server, or null if there is none */
	public Container createContainer(InventoryPlayer player)
	{
		return null;
	}
	/** Opens the GUI of the first part */
	protected boolean openGui(EntityPlayer player)
	{
		TileEntityDevice first = getPart(0);
		if(first==null)
			return false;
		if(!worldObj.isRemote)
			player.openGui(ImmersiveEngineering.instance, Lib.GUIID_Device, worldObj, first.xCoord, first.yCoord, first.zCoord);
		return true;
	}
	@Override
	public boolean canBeUsedBy(EntityPlayer player)
	{
		return !isInvalid() && worldObj.getTileEntity(xCoord, yCoord, zCoord)==this && player.getDistanceSq(xCoord+.5, yCoord+.5, zCoord+.5)<=64;
	}
	@Override
	public void writeGui(NBTTagCompound nbt)
	{
	}
	@Override
	public void readGui(NBTTagCompound nbt)
	{
	}
	@Override
	public void receiveMessageFromClient(EntityPlayer player, NBTTagCompound message)
	{
		if(player!=null && canBeUsedBy(player))
			receiveMessageFromClient(message);
	}
	/** Only on the client, see {@link blusunrize.immersiveengineering.common.util.network.MessageTileUpdate} */
	public void receiveMessageFromServer(NBTTagCompound message)
	{
	}
	/** @return whether a player, or another creature, can take this away */
	public boolean canBeBrokenBy(Entity entity)
	{
		return true;
	}
	/** @return whether a hammer turns this in the usual way of its {@link Placement} */
	public boolean canHammerRotate(EntityPlayer player, int side)
	{
		return true;
	}
	public void afterRotation(int oldFacing, int newFacing)
	{
	}
	public boolean useHammer(EntityPlayer player, int side, float hitX, float hitY, float hitZ)
	{
		return useHammer(player, side);
	}
	public boolean useHammer(EntityPlayer player, int side)
	{
		return false;
	}
	public boolean useScrewdriver(EntityPlayer player, int side)
	{
		return false;
	}
	public int getWeakPower(int side)
	{
		return 0;
	}
	public int getStrongPower(int side)
	{
		return 0;
	}
	public boolean canConnectRedstone(int side)
	{
		return false;
	}
	/** @return the strength of the signal for comparators, or -1 if they do not work with this */
	public int getComparatorSignal()
	{
		return -1;
	}
	public int getLight()
	{
		return 0;
	}
	public void onNeighbourChange()
	{
	}

	protected int getRedstoneInput(int side)
	{
		ForgeDirection dir = ForgeDirection.getOrientation(side);
		int x = xCoord+dir.offsetX, y = yCoord+dir.offsetY, z = zCoord+dir.offsetZ;
		if(!worldObj.blockExists(x, y, z))
			return 0;
		int signal = worldObj.getIndirectPowerLevelTo(x, y, z, side);
		if(signal==0 && canConnectRedstone(side) && worldObj.getBlock(x, y, z)==Blocks.redstone_wire)
			return worldObj.getBlockMetadata(x, y, z);
		return signal;
	}
	protected int getMaxRedstoneInput()
	{
		int max = 0;
		for(int side=0; side<6; side++)
			max = Math.max(max, getRedstoneInput(side));
		return max;
	}

	protected boolean isPowered()
	{
		return getMaxRedstoneInput()>0;
	}
	/** @return whether this is one of the ticks for things that need not happen in every one */
	protected boolean isTurnOf(int ticks)
	{
		return worldObj.getTotalWorldTime()%ticks==((xCoord^zCoord)&(ticks-1));
	}
	protected TileEntity getNeighbour(int side)
	{
		ForgeDirection dir = ForgeDirection.getOrientation(side);
		return Utils.getExistingTileEntity(worldObj, xCoord+dir.offsetX, yCoord+dir.offsetY, zCoord+dir.offsetZ);
	}
	/** @return how much the block at a side took */
	protected int sendEnergy(int side, int amount)
	{
		TileEntity tile = getNeighbour(side);
		ForgeDirection from = ForgeDirection.getOrientation(side^1);
		return tile instanceof IEnergyReceiver && ((IEnergyReceiver)tile).canConnectEnergy(from)?((IEnergyReceiver)tile).receiveEnergy(from, amount, false): 0;
	}
	protected void dropItem(ItemStack stack)
	{
		if(stack==null || worldObj.isRemote)
			return;
		EntityItem item = new EntityItem(worldObj, xCoord+.5, yCoord+.5, zCoord+.5, stack.copy());
		item.delayBeforeCanPickup = 10;
		worldObj.spawnEntityInWorld(item);
	}

	@Override
	public void readCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		dummy = nbt.getInteger("dummy");
	}
	@Override
	public void writeCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		if(dummy!=0)
			nbt.setInteger("dummy", dummy);
	}
	@Override
	public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity packet)
	{
		super.onDataPacket(net, packet);
		worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
	}

	protected static AxisAlignedBB box(double minX, double minY, double minZ, double maxX, double maxY, double maxZ)
	{
		return AxisAlignedBB.getBoundingBox(minX, minY, minZ, maxX, maxY, maxZ);
	}
	/** The box of something that stands on the block it faces */
	protected static AxisAlignedBB getConnectorBox(int facing, double length)
	{
		return getConnectorBox(facing, length, .3125);
	}
	protected static AxisAlignedBB getConnectorBox(int facing, double length, double edge)
	{
		double far = 1-edge;
		switch(facing)
		{
			case 0:
				return box(edge, 0, edge, far, length, far);
			case 1:
				return box(edge, 1-length, edge, far, 1, far);
			case 2:
				return box(edge, edge, 0, far, far, length);
			case 3:
				return box(edge, edge, 1-length, far, far, 1);
			case 4:
				return box(0, edge, edge, length, far, far);
			default:
				return box(1-length, edge, edge, 1, far, far);
		}
	}
	/** Turns a box that is meant for something that faces north */
	protected static AxisAlignedBB turn(AxisAlignedBB box, int facing)
	{
		return Orientation.of(facing, false).toWorld(box);
	}
	/** The middle of the block, moved away from the block it faces */
	protected Vec3 getOffset(double away)
	{
		ForgeDirection dir = getDirection();
		return WireUtils.vec(.5-away*dir.offsetX, .5-away*dir.offsetY, .5-away*dir.offsetZ);
	}
	/** Turns a model that faces north to any side, and before that by quarters around the axis from front to back */
	protected static Matrix4 getTurn(int facing, int quarters)
	{
		Matrix4 matrix = new Matrix4();
		turnToFacing(matrix, facing, 1);
		return matrix.translate(.5, .5, 0).rotate(Math.PI/2*quarters, 0, 0, 1).translate(-.5, -.5, 0);
	}
	protected static Matrix4 getInverseTurn(int facing, int quarters)
	{
		Matrix4 matrix = new Matrix4();
		matrix.translate(.5, .5, 0).rotate(-Math.PI/2*quarters, 0, 0, 1).translate(-.5, -.5, 0);
		turnToFacing(matrix, facing, -1);
		return matrix;
	}
	private static void turnToFacing(Matrix4 matrix, int facing, int sign)
	{
		matrix.translate(.5, .5, .5);
		switch(facing)
		{
			case 0:
				matrix.rotate(-sign*Math.PI/2, 1, 0, 0);
				break;
			case 1:
				matrix.rotate(sign*Math.PI/2, 1, 0, 0);
				break;
			case 3:
				matrix.rotate(Math.PI, 0, 1, 0);
				break;
			case 4:
				matrix.rotate(sign*Math.PI/2, 0, 1, 0);
				break;
			case 5:
				matrix.rotate(-sign*Math.PI/2, 0, 1, 0);
				break;
		}
		matrix.translate(-.5, -.5, -.5);
	}
	protected static AxisAlignedBB transform(Matrix4 matrix, AxisAlignedBB box)
	{
		Vec3 a = WireUtils.vec(box.minX, box.minY, box.minZ), b = WireUtils.vec(box.maxX, box.maxY, box.maxZ);
		matrix.apply(a);
		matrix.apply(b);
		return box(Math.min(a.xCoord, b.xCoord), Math.min(a.yCoord, b.yCoord), Math.min(a.zCoord, b.zCoord),
				Math.max(a.xCoord, b.xCoord), Math.max(a.yCoord, b.yCoord), Math.max(a.zCoord, b.zCoord));
	}
}
