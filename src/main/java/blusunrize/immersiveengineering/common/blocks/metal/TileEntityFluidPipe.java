package blusunrize.immersiveengineering.common.blocks.metal;

import blusunrize.immersiveengineering.common.blocks.metal.conveyors.ConveyorBase;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.WeakHashMap;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidHandler;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.api.fluid.IFluidPipe;
import blusunrize.immersiveengineering.api.fluid.IPressurizedFluidOutput;
import blusunrize.immersiveengineering.common.EventHandler;
import blusunrize.immersiveengineering.common.blocks.BlockIEScaffolding;
import blusunrize.immersiveengineering.common.blocks.devices.TileEntityDevice;
import blusunrize.immersiveengineering.common.util.RedstoneChannels;
import blusunrize.immersiveengineering.common.util.Utils;

/** Has no tank: what goes in at one side goes right on to the ends of the whole network */
public class TileEntityFluidPipe extends TileEntityDevice implements IFluidHandler, IFluidPipe
{
	private static final int MAX_PIPES = 1024;
	private static final Random RANDOM = new Random();
	private static final Map<World, Map<ChunkCoordinates, List<FluidOutput>>> OUTPUTS = new WeakHashMap<World, Map<ChunkCoordinates, List<FluidOutput>>>();
	/** Everything that can be put around a pipe */
	public static final List<ItemStack> validScaffoldCoverings = new ArrayList<ItemStack>();
	/** Those of them that can be climbed */
	public static final List<ItemStack> climbableCoverings = new ArrayList<ItemStack>();

	private final boolean[] open = {true, true, true, true, true, true};
	public ItemStack scaffoldCovering = null;
	/** A bit for each side that something is connected to */
	private int connections = 0;
	/** The channel of the dye, or -1 */
	private int colour = -1;

	public static void addCovering(ItemStack stack)
	{
		validScaffoldCoverings.add(stack);
		climbableCoverings.add(stack);
	}
	private static boolean contains(List<ItemStack> list, ItemStack stack)
	{
		if(stack!=null)
			for(ItemStack other : list)
				if(other.isItemEqual(stack))
					return true;
		return false;
	}
	/** @return what takes or gives fluid there, or null */
	static IFluidHandler getHandler(TileEntity tile, ForgeDirection from)
	{
		if(!(tile instanceof IFluidHandler))
			return null;
		FluidTankInfo[] tanks = ((IFluidHandler)tile).getTankInfo(from);
		return tanks!=null&&tanks.length>0?(IFluidHandler)tile: null;
	}

	/** An end of a network, from the side of the pipe */
	private static class FluidOutput
	{
		private final TileEntity tile;
		private final ForgeDirection from;

		private FluidOutput(TileEntity tile, ForgeDirection from)
		{
			this.tile = tile;
			this.from = from;
		}
		private int fill(FluidStack fluid, int amount, boolean doFill)
		{
			boolean stripPressure = !(tile instanceof IFluidPipe) || ((IFluidPipe)tile).stripPressureTag();
			return ((IFluidHandler)tile).fill(from, Utils.copyFluidStackWithAmount(fluid, amount, stripPressure), doFill);
		}
	}
	private List<FluidOutput> getOutputs()
	{
		Map<ChunkCoordinates, List<FluidOutput>> cache = OUTPUTS.get(worldObj);
		if(cache==null)
			OUTPUTS.put(worldObj, cache = new HashMap<ChunkCoordinates, List<FluidOutput>>());
		ChunkCoordinates here = new ChunkCoordinates(xCoord, yCoord, zCoord);
		List<FluidOutput> outputs = cache.get(here);
		if(outputs!=null)
			return outputs;
		outputs = new ArrayList<FluidOutput>();
		ArrayDeque<TileEntityFluidPipe> next = new ArrayDeque<TileEntityFluidPipe>();
		Set<TileEntityFluidPipe> done = new HashSet<TileEntityFluidPipe>();
		next.add(this);
		while(!next.isEmpty() && done.size()<MAX_PIPES)
		{
			TileEntityFluidPipe pipe = next.poll();
			if(!done.add(pipe))
				continue;
			for(ForgeDirection side : ForgeDirection.VALID_DIRECTIONS)
			{
				TileEntity tile = pipe.open[side.ordinal()]?pipe.getNeighbour(side.ordinal()): null;
				if(tile instanceof TileEntityFluidPipe)
					next.add((TileEntityFluidPipe)tile);
				else if(getHandler(tile, side.getOpposite())!=null)
					outputs.add(new FluidOutput(tile, side.getOpposite()));
			}
		}
		cache.put(here, outputs);
		return outputs;
	}
	/** @return the outputs that aren't the block where the fluid comes from */
	private List<FluidOutput> getOutputsExcept(ForgeDirection from)
	{
		List<FluidOutput> outputs = new ArrayList<FluidOutput>();
		for(FluidOutput output : getOutputs())
		{
			TileEntity tile = output.tile;
			boolean isSource = tile.xCoord==xCoord+from.offsetX && tile.yCoord==yCoord+from.offsetY && tile.zCoord==zCoord+from.offsetZ;
			if(!isSource && !tile.isInvalid() && worldObj.blockExists(tile.xCoord, tile.yCoord, tile.zCoord))
				outputs.add(output);
		}
		return outputs;
	}
	public static void forgetOutputs(World world)
	{
		OUTPUTS.remove(world);
	}

	private boolean isOpen(ForgeDirection side)
	{
		return side!=null && side!=ForgeDirection.UNKNOWN && open[side.ordinal()];
	}
	private int getLimit(FluidStack fluid, TileEntity target)
	{
		if(target instanceof IPressurizedFluidOutput)
			return ((IPressurizedFluidOutput)target).getMaxAcceptedFluidAmount(fluid);
		boolean pressurized = fluid!=null && fluid.tag!=null && fluid.tag.hasKey(NBT_PRESSURIZED);
		return IFluidPipe.getTransferableAmount(pressurized || canOutputPressurized(target, false));
	}
	private static boolean canOutputPressurized(TileEntity target, boolean consumePower)
	{
		return target instanceof IFluidPipe && ((IFluidPipe)target).canOutputPressurized(consumePower);
	}
	@Override
	public int fill(ForgeDirection from, FluidStack resource, boolean doFill)
	{
		if(resource==null || resource.amount<=0 || worldObj.isRemote || !isOpen(from))
			return 0;
		int left = resource.amount, sum = 0;
		Map<FluidOutput, Integer> accepted = new LinkedHashMap<FluidOutput, Integer>();
		for(FluidOutput output : getOutputsExcept(from))
			if(((IFluidHandler)output.tile).canFill(output.from, resource.getFluid()))
			{
				int amount = output.fill(resource, Math.min(getLimit(resource, output.tile), left), false);
				if(amount>0)
				{
					accepted.put(output, amount);
					sum += amount;
				}
			}
		int filled = 0;
		for(Map.Entry<FluidOutput, Integer> entry : accepted.entrySet())
		{
			TileEntity tile = entry.getKey().tile;
			int amount = entry.getValue();
			//If there isn't enough for all, everyone gets the same share of what they want
			if(sum>resource.amount)
			{
				float max = Math.min(resource.amount*(amount/(float)sum), Math.min(getLimit(resource, tile), left));
				amount = Math.min((int)Math.ceil(Math.min(Math.max(amount, 1), max)), left);
			}
			int taken = entry.getKey().fill(resource, amount, doFill);
			if(taken>AMOUNT_UNPRESSURIZED)
				canOutputPressurized(tile, true);
			filled += taken;
			left -= taken;
			if(left<=0)
				break;
		}
		return filled;
	}
	@Override
	public FluidStack drain(ForgeDirection from, FluidStack resource, boolean doDrain)
	{
		if(resource==null)
			return null;
		FluidStack available = drain(from, resource.amount, false);
		return available!=null && available.isFluidEqual(resource)?doDrain?drain(from, resource.amount, true): available: null;
	}
	/** Takes from one of the ends, a different one in every tick */
	@Override
	public FluidStack drain(ForgeDirection from, int maxDrain, boolean doDrain)
	{
		if(maxDrain<=0 || worldObj.isRemote || !isOpen(from))
			return null;
		List<FluidOutput> outputs = getOutputsExcept(from);
		if(outputs.isEmpty())
			return null;
		RANDOM.setSeed(worldObj.getTotalWorldTime()*0x9e3779b97f4a7c15L);
		FluidOutput output = outputs.get(outputs.size()==1?0: RANDOM.nextInt(outputs.size()));
		IFluidHandler handler = (IFluidHandler)output.tile;
		FluidStack available = handler.drain(output.from, maxDrain, false);
		return available==null?null: handler.drain(output.from, Math.min(getLimit(available, getNeighbour(from.ordinal())), maxDrain), doDrain);
	}
	@Override
	public boolean canFill(ForgeDirection from, Fluid fluid)
	{
		return isOpen(from);
	}
	@Override
	public boolean canDrain(ForgeDirection from, Fluid fluid)
	{
		return isOpen(from);
	}
	@Override
	public FluidTankInfo[] getTankInfo(ForgeDirection from)
	{
		return isOpen(from)?new FluidTankInfo[]{new FluidTankInfo(null, 1000)}: new FluidTankInfo[0];
	}

	@Override
	public boolean canUpdate()
	{
		return false;
	}
	@Override
	public void validate()
	{
		super.validate();
		if(!worldObj.isRemote)
			EventHandler.SERVER_TASKS.add(() -> {
				if(!isInvalid() && worldObj.blockExists(xCoord, yCoord, zCoord) && worldObj.getTileEntity(xCoord, yCoord, zCoord)==this)
					onNeighbourChange();
			});
	}
	@Override
	public void invalidate()
	{
		super.invalidate();
		if(!worldObj.isRemote)
			forgetOutputs(worldObj);
	}
	@Override
	public void onChunkUnload()
	{
		super.onChunkUnload();
		if(!worldObj.isRemote)
			forgetOutputs(worldObj);
	}
	@Override
	public void onNeighbourChange()
	{
		boolean changed = false;
		for(int side=0; side<6; side++)
			changed |= checkConnection(side);
		if(!changed)
			return;
		forgetOutputs(worldObj);
		markDirty();
		sendUpdate();
		worldObj.notifyBlocksOfNeighborChange(xCoord, yCoord, zCoord, getBlockType());
	}
	private boolean checkConnection(int side)
	{
		ForgeDirection dir = ForgeDirection.getOrientation(side);
		if(!worldObj.blockExists(xCoord+dir.offsetX, yCoord+dir.offsetY, zCoord+dir.offsetZ))
			return false;
		int before = connections;
		connections &= ~(1<<side);
		if(open[side] && getHandler(getNeighbour(side), dir.getOpposite())!=null)
			connections |= 1<<side;
		return before!=connections;
	}
	/** @return whether a pipe is to be seen there, and if so, whether it has a flange at its end */
	private ConnectionStyle getStyle(int side)
	{
		if((connections&1<<side)==0)
			return ConnectionStyle.NO_CONNECTION;
		if(connections!=3 && connections!=12 && connections!=48)
			return ConnectionStyle.FLANGE;
		TileEntity tile = getNeighbour(side);
		//None between two pipes that go straight on
		return tile instanceof TileEntityFluidPipe && (((TileEntityFluidPipe)tile).connections|1<<(side^1))==connections?ConnectionStyle.PLAIN: ConnectionStyle.FLANGE;
	}
	private enum ConnectionStyle
	{
		NO_CONNECTION,
		PLAIN,
		FLANGE
	}
	/** Like the connections, with those that a hammer closed */
	private boolean isAvailable(int side)
	{
		if((connections&1<<side)!=0)
			return true;
		TileEntity tile = getNeighbour(side);
		return tile instanceof TileEntityFluidPipe || getHandler(tile, ForgeDirection.getOrientation(side^1))!=null;
	}

	private void setOpen(int side, boolean isOpen, boolean first)
	{
		open[side] = isOpen;
		TileEntity neighbour = first?getNeighbour(side): null;
		if(neighbour instanceof TileEntityFluidPipe)
			((TileEntityFluidPipe)neighbour).setOpen(side^1, isOpen, false);
		if(first)
			checkConnection(side);
		forgetOutputs(worldObj);
		markDirty();
		sendUpdate();
		worldObj.notifyBlocksOfNeighborChange(xCoord, yCoord, zCoord, getBlockType());
	}
	@Override
	public boolean useHammer(EntityPlayer player, int side, float hitX, float hitY, float hitZ)
	{
		if(worldObj.isRemote)
			return true;
		Vec3 hit = Vec3.createVectorHelper(hitX, hitY, hitZ);
		for(AxisAlignedBB box : getBoxes(true))
			if(box.expand(.002, .002, .002).isVecInside(hit))
			{
				for(ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS)
					if(box.expand(.002, .002, .002).isVecInside(Vec3.createVectorHelper(.5+.5*dir.offsetX, .5+.5*dir.offsetY, .5+.5*dir.offsetZ)))
						side = dir.ordinal();
				break;
			}
		setOpen(side, !open[side], true);
		return true;
	}
	@Override
	public void onPlaced(int side, float hitX, float hitY, float hitZ, EntityLivingBase placer, ItemStack stack)
	{
		super.onPlaced(side, hitX, hitY, hitZ, placer, stack);
		if(worldObj.isRemote)
			return;
		for(int i=0; i<6; i++)
		{
			TileEntity tile = getNeighbour(i);
			if(tile instanceof TileEntityFluidPipe && (((TileEntityFluidPipe)tile).colour!=colour || !((TileEntityFluidPipe)tile).open[i^1]))
				setOpen(i, false, true);
		}
	}
	@Override
	public boolean activate(EntityPlayer player, int side, float hitX, float hitY, float hitZ)
	{
		ItemStack held = player.getCurrentEquippedItem();
		if(player.isSneaking())
		{
			if(held!=null || scaffoldCovering==null)
				return false;
			dropCovering(player);
			setCovering(null);
			return true;
		}
		int dye = Utils.getDye(held);
		if(dye>=0)
		{
			colour = 15-dye;
			change();
			return true;
		}
		if(!contains(validScaffoldCoverings, held) || scaffoldCovering!=null && scaffoldCovering.isItemEqual(held))
			return false;
		dropCovering(player);
		setCovering(Utils.copyStackWithAmount(held, 1));
		if(!player.capabilities.isCreativeMode)
			held.stackSize--;
		return true;
	}
	private void setCovering(ItemStack covering)
	{
		scaffoldCovering = covering;
		change();
	}
	private void change()
	{
		if(worldObj.isRemote)
			return;
		markDirty();
		sendUpdate();
	}
	private void dropCovering(EntityPlayer player)
	{
		if(worldObj.isRemote || scaffoldCovering==null || !worldObj.getGameRules().getGameRuleBooleanValue("doTileDrops"))
			return;
		EntityItem item = player.dropPlayerItemWithRandomChoice(scaffoldCovering.copy(), false);
		if(item!=null)
			item.delayBeforeCanPickup = 0;
	}
	@Override
	public void onBroken()
	{
		dropItem(scaffoldCovering);
	}
	@Override
	public void onEntityCollision(Entity entity)
	{
		if(entity instanceof EntityLivingBase && !((EntityLivingBase)entity).isOnLadder() && contains(climbableCoverings, scaffoldCovering))
			BlockIEScaffolding.climb(entity);
	}

	private List<AxisAlignedBB> getBoxes(boolean forHammer)
	{
		List<AxisAlignedBB> boxes = new ArrayList<AxisAlignedBB>();
		if(!forHammer && scaffoldCovering!=null)
		{
			boxes.add(box(.03125, .03125, .03125, .96875, .96875, .96875));
			return boxes;
		}
		for(int side=0; side<6; side++)
			if((connections&1<<side)!=0 || forHammer && isAvailable(side))
			{
				boxes.add(getEnd(side, .25, .25));
				if(getStyle(side)==ConnectionStyle.FLANGE)
					boxes.add(getEnd(side, .125, .125));
			}
		double edge = scaffoldCovering!=null?.002: .25;
		boxes.add(box(edge, edge, edge, 1-edge, 1-edge, 1-edge));
		return boxes;
	}
	/** @return a box at a side of the block that is some way from the four sides next to it */
	private static AxisAlignedBB getEnd(int side, double length, double edge)
	{
		double[] box = {edge, edge, edge, 1-edge, 1-edge, 1-edge};
		int axis = side<2?1: side<4?2: 0;
		box[axis] = (side&1)==0?0: 1-length;
		box[axis+3] = (side&1)==0?length: 1;
		return box(box[0], box[1], box[2], box[3], box[4], box[5]);
	}
	@Override
	public void addShape(List<AxisAlignedBB> boxes)
	{
		EntityPlayer player = worldObj.isRemote?ImmersiveEngineering.proxy.getClientPlayer(): null;
		boxes.addAll(getBoxes(player!=null && Utils.isHammer(player.getCurrentEquippedItem())));
	}
	@Override
	public void addCollision(Entity entity, List<AxisAlignedBB> boxes)
	{
		boxes.addAll(getBoxes(false));
	}

	@Override
	public String getLook(String canonId)
	{
		StringBuilder flanges = new StringBuilder();
		String[] names = {"con_yMin", "con_yMax", "con_zMin", "con_zMax", "con_xMin", "con_xMax"};
		if(connections==3 || connections==12 || connections==48)
			for(int side=0; side<6; side++)
				if(getStyle(side)==ConnectionStyle.FLANGE)
					flanges.append(",").append(names[side]);
		String pipe = PipeShape.get(connections).getLook(canonId, flanges.toString());
		return scaffoldCovering==null?pipe: "cover:"+ConveyorBase.getBlockLook(scaffoldCovering)+"+"+pipe;
	}
	@Override
	public int getTint(String part)
	{
		return colour<0 || part.equals("cover")?0xffffff: RedstoneChannels.getColour(colour);
	}

	@Override
	public void readCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.readCustomNBT(nbt, descPacket);
		int[] sides = nbt.getIntArray("sideConfig");
		for(int i=0; i<sides.length && i<6; i++)
			open[i] = sides[i]!=0;
		scaffoldCovering = nbt.hasKey("scaffold")?ItemStack.loadItemStackFromNBT(nbt.getCompoundTag("scaffold")): null;
		connections = nbt.getByte("connections");
		colour = nbt.hasKey("colour")?nbt.getInteger("colour"): -1;
	}
	@Override
	public void writeCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.writeCustomNBT(nbt, descPacket);
		int[] sides = new int[6];
		for(int i=0; i<6; i++)
			sides[i] = open[i]?1: 0;
		nbt.setIntArray("sideConfig", sides);
		if(scaffoldCovering!=null)
			nbt.setTag("scaffold", scaffoldCovering.writeToNBT(new NBTTagCompound()));
		nbt.setByte("connections", (byte)connections);
		if(colour>=0)
			nbt.setInteger("colour", colour);
	}
}
