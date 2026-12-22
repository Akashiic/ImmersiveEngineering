package blusunrize.immersiveengineering.common.blocks.metal;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Queue;
import java.util.Set;
import java.util.TreeMap;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidBlock;
import net.minecraftforge.fluids.IFluidHandler;
import blusunrize.immersiveengineering.common.Config;
import blusunrize.immersiveengineering.common.blocks.IEBlockInterfaces.IBlockOverlayText;
import blusunrize.immersiveengineering.common.blocks.devices.ISideConfig;
import blusunrize.immersiveengineering.common.blocks.devices.TileEntityDevice;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.MachineFluids;
import blusunrize.immersiveengineering.common.util.Lib;
import blusunrize.immersiveengineering.common.util.Utils;

/** Fills the space around and below it with fluid, from the lowest layer up */
public class TileEntityFluidPlacer extends TileEntityDevice implements IFluidHandler, ISideConfig, IBlockOverlayText
{
	private static final int RANGE = 64;
	private final int[] sideConfig = {OUTPUT, INPUT, OUTPUT, OUTPUT, OUTPUT, OUTPUT};
	public final FluidTank tank = new FluidTank(4000);
	private boolean redstoneInverted = false;
	private int tickCount = 0;
	private final Set<ChunkCoordinates> checked = new HashSet<ChunkCoordinates>();
	/** The places to fill, by their height */
	private final TreeMap<Integer, Queue<ChunkCoordinates>> layers = new TreeMap<Integer, Queue<ChunkCoordinates>>();
	/** Places that have the fluid already and lead further */
	private final Queue<ChunkCoordinates> filled = new ArrayDeque<ChunkCoordinates>();

	@Override
	public void updateEntity()
	{
		if(worldObj.isRemote || isPowered()!=redstoneInverted)
			return;
		if(tickCount%16==0)
		{
			if(tickCount%512==0)
				startSearch();
			if(tank.getFluidAmount()>=1000 && !layers.isEmpty())
			{
				ChunkCoordinates target = layers.firstEntry().getValue().poll();
				if(target==null)
					layers.pollFirstEntry();
				else if(canFill(target) && place(target))
				{
					addAround(target);
					followFluid();
				}
			}
		}
		tickCount++;
	}
	private boolean place(ChunkCoordinates pos)
	{
		FluidStack fluid = tank.getFluid();
		Block block = fluid.getFluid().getBlock();
		if(block==null)
			return false;
		if(worldObj.provider.isHellWorld && fluid.getFluid()==FluidRegistry.WATER)
		{
			worldObj.playSoundEffect(pos.posX+.5, pos.posY+.5, pos.posZ+.5, "random.fizz", .5f, 2.6f+(worldObj.rand.nextFloat()-worldObj.rand.nextFloat())*.8f);
			for(int i=0; i<8; i++)
				((WorldServer)worldObj).func_147487_a("largesmoke", pos.posX+Math.random(), pos.posY+Math.random(), pos.posZ+Math.random(), 1, 0, 0, 0, 0);
			tank.drain(1000, true);
			return true;
		}
		if(!worldObj.isAirBlock(pos.posX, pos.posY, pos.posZ) && !worldObj.getBlock(pos.posX, pos.posY, pos.posZ).getMaterial().isLiquid())
			worldObj.func_147480_a(pos.posX, pos.posY, pos.posZ, true);
		if(!Utils.placeFluidBlock(worldObj, pos.posX, pos.posY, pos.posZ, Utils.copyFluidStackWithAmount(fluid, 1000, true)))
			return false;
		tank.drain(1000, true);
		return true;
	}
	private void startSearch()
	{
		checked.clear();
		layers.clear();
		filled.clear();
		addAround(new ChunkCoordinates(xCoord, yCoord, zCoord));
		followFluid();
	}
	private void followFluid()
	{
		while(!filled.isEmpty())
			addAround(filled.poll());
	}
	private void addAround(ChunkCoordinates pos)
	{
		boolean own = pos.posX==xCoord && pos.posY==yCoord && pos.posZ==zCoord;
		for(int side=0; side<6; side++)
			if(side!=1 && (!own || sideConfig[side]==OUTPUT))
			{
				ForgeDirection dir = ForgeDirection.getOrientation(side);
				addPlace(new ChunkCoordinates(pos.posX+dir.offsetX, pos.posY+dir.offsetY, pos.posZ+dir.offsetZ));
			}
	}
	private void addPlace(ChunkCoordinates pos)
	{
		if(pos.posY<0 || pos.posY>=worldObj.getHeight() || !checked.add(pos) || pos.getDistanceSquared(xCoord, yCoord, zCoord)>=RANGE*RANGE)
			return;
		if(tank.getFluid()!=null && isLoaded(pos) && isSource(pos) && getFluidAt(pos)==tank.getFluid().getFluid())
			filled.add(pos);
		if(canFill(pos))
			layers.computeIfAbsent(pos.posY, y -> new ArrayDeque<ChunkCoordinates>()).add(pos);
	}
	private boolean isLoaded(ChunkCoordinates pos)
	{
		return worldObj.checkChunksExist(pos.posX-1, pos.posY, pos.posZ-1, pos.posX+1, pos.posY, pos.posZ+1);
	}
	private boolean canFill(ChunkCoordinates pos)
	{
		return isLoaded(pos) && !isSource(pos) && !worldObj.getBlock(pos.posX, pos.posY, pos.posZ).getMaterial().isSolid();
	}
	private Fluid getFluidAt(ChunkCoordinates pos)
	{
		Block block = worldObj.getBlock(pos.posX, pos.posY, pos.posZ);
		return block==Blocks.flowing_water?FluidRegistry.WATER: block==Blocks.flowing_lava?FluidRegistry.LAVA:
				block instanceof IFluidBlock?((IFluidBlock)block).getFluid(): FluidRegistry.lookupFluidForBlock(block);
	}
	private boolean isSource(ChunkCoordinates pos)
	{
		Block block = worldObj.getBlock(pos.posX, pos.posY, pos.posZ);
		if(block instanceof IFluidBlock)
			return ((IFluidBlock)block).canDrain(worldObj, pos.posX, pos.posY, pos.posZ);
		return block.getMaterial().isLiquid() && worldObj.getBlockMetadata(pos.posX, pos.posY, pos.posZ)==0;
	}

	@Override
	public int getSideConfig(int side)
	{
		return sideConfig[side];
	}
	@Override
	public boolean toggleSide(int side, EntityPlayer player)
	{
		if(!worldObj.isRemote)
		{
			sideConfig[side] = ISideConfig.next(sideConfig[side]);
			startSearch();
			markDirty();
			sendUpdate();
		}
		return true;
	}
	@Override
	public boolean useScrewdriver(EntityPlayer player, int side)
	{
		if(!worldObj.isRemote)
		{
			redstoneInverted = !redstoneInverted;
			player.addChatMessage(new ChatComponentTranslation(Lib.CANON_CHAT_INFO+"rsControl."+(redstoneInverted?"invertedOn": "invertedOff")));
			markDirty();
			sendUpdate();
		}
		return true;
	}
	@Override
	public boolean canConnectRedstone(int side)
	{
		return true;
	}
	@Override
	public String getLook(String canonId)
	{
		return canonId+"["+ISideConfig.getLook(this)+"]";
	}
	@Override
	public String[] getOverlayText(EntityPlayer player, MovingObjectPosition mop, boolean hammer)
	{
		return hammer && Config.getBoolean("showTextOverlay")?ISideConfig.getOverlay(this, mop.sideHit, "connectFluid"): null;
	}
	@Override
	public boolean useNixieFont(EntityPlayer player, MovingObjectPosition mop)
	{
		return false;
	}

	private boolean isInput(ForgeDirection from)
	{
		return from==ForgeDirection.UNKNOWN || sideConfig[from.ordinal()]==INPUT;
	}
	@Override
	public int fill(ForgeDirection from, FluidStack resource, boolean doFill)
	{
		int filled = isInput(from)?tank.fill(resource, doFill): 0;
		if(filled>0 && doFill)
			markDirty();
		return filled;
	}
	@Override
	public FluidStack drain(ForgeDirection from, FluidStack resource, boolean doDrain)
	{
		return null;
	}
	@Override
	public FluidStack drain(ForgeDirection from, int maxDrain, boolean doDrain)
	{
		return null;
	}
	@Override
	public boolean canFill(ForgeDirection from, Fluid fluid)
	{
		return isInput(from);
	}
	@Override
	public boolean canDrain(ForgeDirection from, Fluid fluid)
	{
		return false;
	}
	@Override
	public FluidTankInfo[] getTankInfo(ForgeDirection from)
	{
		return isInput(from)?new FluidTankInfo[]{tank.getInfo()}: new FluidTankInfo[0];
	}

	@Override
	public void readCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.readCustomNBT(nbt, descPacket);
		int[] sides = nbt.getIntArray("sideConfig");
		if(sides.length==6)
			System.arraycopy(sides, 0, sideConfig, 0, 6);
		MachineFluids.load(tank, nbt.getCompoundTag("tank"));
		redstoneInverted = nbt.getBoolean("redstoneInverted");
	}
	@Override
	public void writeCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.writeCustomNBT(nbt, descPacket);
		nbt.setIntArray("sideConfig", sideConfig.clone());
		nbt.setTag("tank", tank.writeToNBT(new NBTTagCompound()));
		nbt.setBoolean("redstoneInverted", redstoneInverted);
	}
}
