package blusunrize.immersiveengineering.common.blocks.connectors;

import blusunrize.immersiveengineering.common.util.network.MessageStatus;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraftforge.client.model.obj.Vertex;
import net.minecraftforge.common.util.ForgeDirection;
import blusunrize.immersiveengineering.api.wires.ConnectionPoint;
import blusunrize.immersiveengineering.api.wires.WireType;
import blusunrize.immersiveengineering.api.wires.localhandlers.EnergyTransferHandler;
import blusunrize.immersiveengineering.api.wires.localhandlers.EnergyTransferHandler.EnergyConnector;
import blusunrize.immersiveengineering.api.wires.utils.WireUtils;
import blusunrize.immersiveengineering.common.Config;
import blusunrize.immersiveengineering.common.EventHandler;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.blocks.BlockFakeLight.TileEntityFakeLight;
import blusunrize.immersiveengineering.common.blocks.IEBlockInterfaces.ISpawnInterdiction;
import blusunrize.immersiveengineering.common.blocks.shaped.BlockIEShaped;
import blusunrize.immersiveengineering.common.util.Lib;
import blusunrize.immersiveengineering.common.util.Utils;
import blusunrize.immersiveengineering.common.util.chickenbones.Matrix4;

/** The metadata is the side of the block it stands on; the light looks along {@link #facing} before it is turned */
public class TileEntityFloodlight extends TileEntityWired implements EnergyConnector, ISpawnInterdiction
{
	private static final int SWITCH_COOLDOWN = 20;
	private static final int TURN_COOLDOWN = 20;

	public int energyStorage = 0;
	private boolean redstoneControlInverted = false;
	private int facing = 2;
	private float rotY = 0;
	private float rotX = 0;
	private final List<ChunkCoordinates> fakeLights = new ArrayList<ChunkCoordinates>();
	private final List<ChunkCoordinates> lightsToBePlaced = new ArrayList<ChunkCoordinates>();
	private final List<ChunkCoordinates> lightsToBeRemoved = new ArrayList<ChunkCoordinates>();
	private int switchCooldown = 0;
	private int turnCooldown = 0;
	private boolean shouldUpdate = true;
	/** How many computers decide if this is on, and what they want */
	private int computers;
	public boolean computerOn = true;

	public int getMaxStorage()
	{
		return Config.getInt("floodlight_storage");
	}
	@Override
	public void updateEntity()
	{
		if(worldObj.isRemote)
			return;
		if(turnCooldown>0)
			turnCooldown--;
		boolean wasActive = isActive();
		if(shouldUpdate)
		{
			lightsToBePlaced.clear();
			updateFakeLights(true, wasActive);
			markDirty();
			sendUpdate();
			shouldUpdate = false;
		}
		boolean enabled = computers>0?computerOn: getMaxRedstoneInput()>0^redstoneControlInverted;
		int draw = Config.getInt("floodlight_consumption");
		if(energyStorage>=(wasActive?draw: draw*10) && enabled && switchCooldown<=0)
		{
			energyStorage -= draw;
			setActive(true);
		}
		else if(wasActive)
		{
			setActive(false);
			switchCooldown = SWITCH_COOLDOWN;
		}
		switchCooldown--;
		boolean active = isActive();
		if(active!=wasActive || (worldObj.getTotalWorldTime()&511)==((xCoord^zCoord)&511))
		{
			sendUpdate();
			updateFakeLights(true, active);
			checkLight();
		}
		if(!active)
			lightsToBePlaced.clear();
		if((!lightsToBePlaced.isEmpty() || !lightsToBeRemoved.isEmpty()) && (worldObj.getTotalWorldTime()&7)==((xCoord^zCoord)&7))
			changeLights();
	}
	private void changeLights()
	{
		Iterator<ChunkCoordinates> it = lightsToBePlaced.iterator();
		int changed = 0, limit = Math.max(16, 32-lightsToBeRemoved.size());
		while(it.hasNext() && changed++<limit)
		{
			ChunkCoordinates pos = it.next();
			worldObj.setBlock(pos.posX, pos.posY, pos.posZ, IEContent.blockFakeLight, 0, 2);
			TileEntity tile = worldObj.getTileEntity(pos.posX, pos.posY, pos.posZ);
			if(tile instanceof TileEntityFakeLight)
				((TileEntityFakeLight)tile).floodlightCoords = new int[]{xCoord, yCoord, zCoord};
			fakeLights.add(pos);
			it.remove();
		}
		it = lightsToBeRemoved.iterator();
		while(it.hasNext() && changed++<32)
		{
			removeLight(it.next());
			it.remove();
		}
	}
	private void removeLight(ChunkCoordinates pos)
	{
		if(worldObj.blockExists(pos.posX, pos.posY, pos.posZ) && worldObj.getTileEntity(pos.posX, pos.posY, pos.posZ) instanceof TileEntityFakeLight)
			worldObj.setBlockToAir(pos.posX, pos.posY, pos.posZ);
	}

	public void updateFakeLights(boolean deleteOld, boolean genNew)
	{
		Iterator<ChunkCoordinates> it = this.fakeLights.iterator();
		ArrayList<ChunkCoordinates> tempRemove = new ArrayList<ChunkCoordinates>();
		while(it.hasNext())
		{
			ChunkCoordinates cc = it.next();
			TileEntity te = worldObj.getTileEntity(cc.posX, cc.posY, cc.posZ);
			if(te instanceof TileEntityFakeLight)
			{
				if(deleteOld)
					tempRemove.add(cc);
			}
			else
				it.remove();
		}

		if(genNew)
		{
			float angle = facing==2?180: facing==5?90: facing==4?-90: 0;
			double angleX = Math.toRadians(rotX);
			Vec3[] rays = {
					/*Straight*/Vec3.createVectorHelper(0,0,1),
					/*U,D,L,R*/Vec3.createVectorHelper(0,0,1),Vec3.createVectorHelper(0,0,1),Vec3.createVectorHelper(0,0,1),Vec3.createVectorHelper(0,0,1),
					/*Intermediate*/Vec3.createVectorHelper(0,0,1),Vec3.createVectorHelper(0,0,1),Vec3.createVectorHelper(0,0,1),Vec3.createVectorHelper(0,0,1),
					/*Diagonal*/Vec3.createVectorHelper(0,0,1),Vec3.createVectorHelper(0,0,1),Vec3.createVectorHelper(0,0,1),Vec3.createVectorHelper(0,0,1)};
			Matrix4 mat = new Matrix4();
			int side = getFacing();
			if(side==0)
				mat.scale(new Vertex(1, -1, 1));
			else if(side!=1)
			{
				angle = facing==0?180: facing==2?-90: facing==3?90: angle;
				mat.rotate(Math.PI/2, -1, 0, 0);
				if(side>=4)
					mat.rotate(Math.PI/2, 0, 0, side==5?-1: 1);
				else if(side==3)
				{
					mat.rotate(Math.PI, 0, 0, 1);
					if(facing>=4)
						angle = -angle;
				}
			}
			double angleY = Math.toRadians(angle+rotY);
			mat.rotate(angleY, 0,1,0);
			mat.rotate(-angleX, 1,0,0);
			mat.apply(rays[0]);

			mat.rotate(Math.PI/8, 0,1,0);
			mat.apply(rays[1]);
			mat.rotate(-Math.PI/16, 0,1,0);
			mat.apply(rays[5]);

			mat.rotate(-Math.PI/8, 0,1,0);
			mat.apply(rays[6]);
			mat.rotate(-Math.PI/16, 0,1,0);
			mat.apply(rays[2]);

			mat.rotate(Math.PI/8, 0,1,0);
			mat.rotate(Math.PI/8, 1,0,0);
			mat.apply(rays[3]);
			mat.rotate(-Math.PI/16, 1,0,0);
			mat.apply(rays[7]);

			mat.rotate(-Math.PI/8, 1,0,0);
			mat.apply(rays[8]);
			mat.rotate(-Math.PI/16, 1,0,0);
			mat.apply(rays[4]);

			mat.rotate(Math.PI/8, 1,0,0);
			mat.rotate(Math.PI/16, 1,0,0);
			mat.rotate(Math.PI/16, 0,1,0);
			mat.apply(rays[9]);
			mat.rotate(-Math.PI/8, 0,1,0);
			mat.apply(rays[10]);
			mat.rotate(-Math.PI/8, 1,0,0);
			mat.apply(rays[11]);
			mat.rotate(Math.PI/8, 0,1,0);
			mat.apply(rays[12]);

			for(int ray=0; ray<rays.length; ray++)
			{
				int offset = ray==0?0: ray<4?3: 1;
				placeLightAlongVector(rays[ray], offset, tempRemove);
			}
		}

		this.lightsToBeRemoved.addAll(tempRemove);
	}

	public void placeLightAlongVector(Vec3 vec, int offset, ArrayList<ChunkCoordinates> checklist)
	{
		Vec3 light = Vec3.createVectorHelper(xCoord+.5,yCoord+.75,zCoord+.5);
		int range = 32;
		HashSet<ChunkCoordinates> ignore = new HashSet<ChunkCoordinates>();
		ignore.add(new ChunkCoordinates(xCoord, yCoord, zCoord));
		ChunkCoordinates hit = Utils.rayTraceForFirst(Utils.addVectors(vec,light), light.addVector(vec.xCoord*range,vec.yCoord*range,vec.zCoord*range), worldObj, ignore);
		double maxDistance = hit!=null?Vec3.createVectorHelper(hit.posX+.5,hit.posY+.75,hit.posZ+.5).squareDistanceTo(light):range*range;
		for(int i=1+offset; i<=range; i++)
		{
			int xx = xCoord+(int)Math.round(vec.xCoord*i);
			int yy = yCoord+(int)Math.round(vec.yCoord*i);
			int zz = zCoord+(int)Math.round(vec.zCoord*i);
			double dist = (vec.xCoord*i*vec.xCoord*i)+(vec.yCoord*i*vec.yCoord*i)+(vec.zCoord*i*vec.zCoord*i);
			if(dist>maxDistance)
				break;
			if(!worldObj.blockExists(xx, yy, zz))
				continue;
			//&&worldObj.getBlockLightValue(xx,yy,zz)<12 using this makes it not work in daylight .-.
			if((xx!=xCoord||yy!=yCoord||zz!=zCoord)&&worldObj.isAirBlock(xx,yy,zz))
			{
				ChunkCoordinates cc = new ChunkCoordinates(xx,yy,zz);
				if(!checklist.remove(cc))
					lightsToBePlaced.add(cc);
				i+=2;
			}
		}
	}

	@Override
	public int getLight()
	{
		return isActive()?15: 0;
	}
	@Override
	public double getInterdictionRangeSquared()
	{
		return isActive()?1024: 0;
	}
	@Override
	public void validate()
	{
		super.validate();
		if(!worldObj.isRemote && Config.getBoolean("floodlight_spawnPrevent"))
			synchronized(EventHandler.interdictionTiles)
			{
				if(!EventHandler.interdictionTiles.contains(this))
					EventHandler.interdictionTiles.add(this);
			}
	}
	@Override
	public void invalidate()
	{
		stopInterdiction();
		if(!worldObj.isRemote)
			for(ChunkCoordinates light : fakeLights)
				removeLight(light);
		super.invalidate();
	}
	@Override
	public void onChunkUnload()
	{
		stopInterdiction();
		super.onChunkUnload();
	}
	private void stopInterdiction()
	{
		synchronized(EventHandler.interdictionTiles)
		{
			EventHandler.interdictionTiles.remove(this);
		}
	}

	@Override
	public boolean canConnectCable(WireType cableType, ConnectionPoint target, ChunkCoordinates offset)
	{
		return WireType.LV_CATEGORY.equals(cableType.getCategory());
	}
	@Override
	public Vec3 getConnectionOffset(ConnectionPoint here, ConnectionPoint other, WireType type)
	{
		int dx = other.getX()-xCoord, dy = other.getY()-yCoord, dz = other.getZ()-zCoord;
		int facing = getFacing();
		double base = (facing&1)==0?.9375: .0625;
		if(facing<2)
			return Math.abs(dx)>=Math.abs(dz)?WireUtils.vec(getEdge(dx), base, .5): WireUtils.vec(.5, base, getEdge(dz));
		if(facing<4)
			return Math.abs(dx)>=Math.abs(dy)?WireUtils.vec(getEdge(dx), .5, base): WireUtils.vec(.5, getEdge(dy), base);
		return Math.abs(dy)>=Math.abs(dz)?WireUtils.vec(base, getEdge(dy), .5): WireUtils.vec(base, .5, getEdge(dz));
	}
	private static double getEdge(int distance)
	{
		return distance>=0?.9375: .0625;
	}
	@Override
	public Collection<ResourceLocation> getRequestedHandlers()
	{
		return Collections.singleton(EnergyTransferHandler.ID);
	}
	@Override
	public boolean isSource(ConnectionPoint point)
	{
		return false;
	}
	@Override
	public boolean isSink(ConnectionPoint point)
	{
		return true;
	}
	@Override
	public int getRequestedEnergy()
	{
		return Math.max(0, getMaxStorage()-energyStorage);
	}
	@Override
	public void insertEnergy(int amount)
	{
		energyStorage += amount;
		markDirty();
	}

	@Override
	public void onPlaced(int side, float hitX, float hitY, float hitZ, EntityLivingBase placer, ItemStack stack)
	{
		facing = BlockIEShaped.getLookedAtSide(placer);
		if(facing==(side^1))
			facing = placer.rotationPitch>0?0: 1;
	}
	@Override
	public boolean useHammer(EntityPlayer player, int side)
	{
		if(!worldObj.isRemote)
			if(side/2==getFacing()/2)
				turnY(player.isSneaking());
			else
				turnX(player.isSneaking());
		return true;
	}
	@Override
	public boolean useScrewdriver(EntityPlayer player, int side)
	{
		if(!worldObj.isRemote)
		{
			redstoneControlInverted = !redstoneControlInverted;
			MessageStatus.show(player, new ChatComponentTranslation(Lib.CANON_CHAT_INFO+"rsControl."+(redstoneControlInverted?"invertedOn": "invertedOff")));
			markDirty();
		}
		return true;
	}
	public void setComputerAttached(boolean attached)
	{
		computers = Math.max(0, computers+(attached?1: -1));
		if(computers==0)
			computerOn = true;
	}
	public int getTurnCooldown()
	{
		return turnCooldown;
	}
	public boolean canTurn()
	{
		return turnCooldown<=0 || !isActive();
	}
	/** @return whether it could be turned already */
	public boolean turnX(boolean back)
	{
		if(!canTurn())
			return false;
		rotX = MathHelper.clamp_float(rotX+(back?-11.25f: 11.25f), -11.25f, 191.25f);
		onTurned();
		return true;
	}
	public boolean turnY(boolean back)
	{
		if(!canTurn())
			return false;
		rotY = (rotY+(back?-11.25f: 11.25f))%360;
		onTurned();
		return true;
	}
	private void onTurned()
	{
		markDirty();
		sendUpdate();
		if(isActive())
		{
			turnCooldown = TURN_COOLDOWN;
			shouldUpdate = true;
		}
	}

	@Override
	public void addShape(List<AxisAlignedBB> boxes)
	{
		boxes.add(getConnectorBox(getFacing(), 1, .0625));
	}
	/** All parts have their own angles, so this doesn't use the turned states of the block */
	@Override
	public String getLook(String canonId)
	{
		int side = getFacing();
		ForgeDirection dir = getDirection();
		float yaw = 0, pitch = 0, roll = 0;
		if(side<2)
		{
			yaw = facing==3?180: facing==4?90: facing==5?-90: 0;
			roll = side==0?180: 0;
		}
		else
		{
			pitch = 90;
			yaw = side==2?180: side==4?-90: side==5?90: 0;
			int sign = (facing&1)==(side&1)?1: -1;
			if(facing==0)
				roll = 180;
			else if(side>=4 && (facing==2||facing==3))
				roll = 90*sign;
			else if(side<4 && facing>=4)
				roll = -90*sign;
		}
		String state = canonId+"[facing=down,active="+isActive()+"]";
		String position = "~0,0,0,"+(.5f+dir.offsetX*.125f)+","+(.5f+dir.offsetY*.125f)+","+(.5f+dir.offsetZ*.125f)+",";
		float turnedYaw = yaw+(side<2?rotY: 0), turnedRoll = roll+(side<2?0: rotY);
		return state+"{base}"+position+pitch+","+yaw+","+roll
				+"+"+state+"{axis}"+position+pitch+","+turnedYaw+","+turnedRoll
				+"+"+state+"{light,off,glass}"+position+(pitch+rotX)+","+turnedYaw+","+turnedRoll;
	}

	@Override
	public void readCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.readCustomNBT(nbt, descPacket);
		redstoneControlInverted = nbt.getBoolean("redstoneControlInverted");
		facing = nbt.getInteger("facing");
		rotY = nbt.getFloat("rotY");
		rotX = nbt.getFloat("rotX");
		if(descPacket)
			return;
		energyStorage = nbt.getInteger("energyStorage");
		int[] lights = nbt.getIntArray("fakeLights");
		fakeLights.clear();
		for(int i=0; i+2<lights.length; i+=3)
			fakeLights.add(new ChunkCoordinates(lights[i], lights[i+1], lights[i+2]));
	}
	@Override
	public void writeCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.writeCustomNBT(nbt, descPacket);
		nbt.setBoolean("redstoneControlInverted", redstoneControlInverted);
		nbt.setInteger("facing", facing);
		nbt.setFloat("rotY", rotY);
		nbt.setFloat("rotX", rotX);
		if(descPacket)
			return;
		nbt.setInteger("energyStorage", energyStorage);
		int[] lights = new int[fakeLights.size()*3];
		for(int i=0; i<fakeLights.size(); i++)
		{
			ChunkCoordinates light = fakeLights.get(i);
			lights[i*3] = light.posX;
			lights[i*3+1] = light.posY;
			lights[i*3+2] = light.posZ;
		}
		nbt.setIntArray("fakeLights", lights);
	}
}
