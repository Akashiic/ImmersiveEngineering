package blusunrize.immersiveengineering.common.wires;

import blusunrize.immersiveengineering.api.wires.Connection;
import blusunrize.immersiveengineering.api.wires.ConnectionPoint;
import blusunrize.immersiveengineering.api.wires.GlobalWireNetwork;
import blusunrize.immersiveengineering.api.wires.LocalWireNetwork;
import blusunrize.immersiveengineering.api.wires.WireCollisionData;
import blusunrize.immersiveengineering.api.wires.WireCollisionData.CollisionInfo;
import blusunrize.immersiveengineering.api.wires.localhandlers.ICollisionHandler;
import blusunrize.immersiveengineering.api.wires.localhandlers.LocalNetworkHandler;
import blusunrize.immersiveengineering.api.wires.utils.WireUtils;
import blusunrize.immersiveengineering.common.Config;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.IWorldAccess;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.event.entity.living.LivingEvent.LivingUpdateEvent;
import net.minecraftforge.event.world.WorldEvent;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

/** What happens where wires meet creatures and blocks */
public class WireCollisions
{
	@SubscribeEvent
	public void onLivingUpdate(LivingUpdateEvent event)
	{
		EntityLivingBase entity = event.entityLiving;
		if(entity.worldObj.isRemote || !(entity.worldObj instanceof WorldServer) || !Config.getBoolean("enableWireDamage"))
			return;
		if(entity instanceof EntityPlayer && ((EntityPlayer)entity).capabilities.disableDamage)
			return;
		GlobalWireNetwork global = GlobalWireNetwork.getNetwork(entity.worldObj);
		WireCollisionData data = global.getCollisionData();
		if(data.isEmpty())
			return;
		int maxX = MathHelper.floor_double(entity.boundingBox.maxX-.001), maxY = MathHelper.floor_double(entity.boundingBox.maxY-.001),
				maxZ = MathHelper.floor_double(entity.boundingBox.maxZ-.001);
		for(int x = MathHelper.floor_double(entity.boundingBox.minX+.001); x<=maxX; x++)
			for(int y = MathHelper.floor_double(entity.boundingBox.minY+.001); y<=maxY; y++)
				for(int z = MathHelper.floor_double(entity.boundingBox.minZ+.001); z<=maxZ; z++)
				{
					ChunkCoordinates pos = new ChunkCoordinates(x, y, z);
					Collection<CollisionInfo> infos = data.getCollisionInfo(pos);
					if(infos.isEmpty())
						continue;
					//Being hurt can have any effect
					for(CollisionInfo info : new ArrayList<CollisionInfo>(infos))
					{
						LocalWireNetwork local = info.getLocalNet(global);
						if(local==null)
							continue;
						for(LocalNetworkHandler handler : new ArrayList<LocalNetworkHandler>(local.getAllHandlers()))
							if(handler instanceof ICollisionHandler)
								((ICollisionHandler)handler).onCollided(entity, pos, info);
					}
				}
	}

	@SubscribeEvent
	public void onWorldLoad(WorldEvent.Load event)
	{
		if(event.world instanceof WorldServer)
			event.world.addWorldAccess(new BlockListener(event.world));
	}

	static void onBlockChanged(World world, int x, int y, int z)
	{
		if(!Config.getBoolean("blocksBreakWires"))
			return;
		WireCollisionData data = GlobalWireNetwork.getNetwork(world).getCollisionData();
		if(data.isEmpty())
			return;
		ChunkCoordinates pos = new ChunkCoordinates(x, y, z);
		Collection<CollisionInfo> infos = data.getCollisionInfo(pos);
		if(infos.isEmpty())
			return;
		Block block = world.getBlock(x, y, z);
		Map<Connection, ChunkCoordinates> toBreak = new HashMap<Connection, ChunkCoordinates>();
		for(CollisionInfo info : infos)
			if(info.isInBlock && !endsIn(info.connection, info.connection.getEndA(), pos) && !endsIn(info.connection, info.connection.getEndB(), pos)
					&& WireUtils.preventsConnection(world, pos, block, info.intersectA, info.intersectB))
			{
				ChunkCoordinates dropAt = pos;
				for(ForgeDirection side : ForgeDirection.VALID_DIRECTIONS)
					if(world.isAirBlock(x+side.offsetX, y+side.offsetY, z+side.offsetZ))
					{
						dropAt = new ChunkCoordinates(x+side.offsetX, y+side.offsetY, z+side.offsetZ);
						break;
					}
				toBreak.put(info.connection, dropAt);
			}
		for(Entry<Connection, ChunkCoordinates> entry : toBreak.entrySet())
			GlobalWireNetwork.getNetwork(world).removeAndDropConnection(entry.getKey(), entry.getValue());
	}
	private static boolean endsIn(Connection connection, ConnectionPoint end, ChunkCoordinates pos)
	{
		Vec3 point = connection.getPoint(0, end);
		double x = point.xCoord+end.getX()-pos.posX, y = point.yCoord+end.getY()-pos.posY, z = point.zCoord+end.getZ()-pos.posZ;
		return x>=-1e-3 && x<=1.001 && y>=-1e-3 && y<=1.001 && z>=-1e-3 && z<=1.001;
	}

	private static class BlockListener implements IWorldAccess
	{
		private final World world;

		BlockListener(World world)
		{
			this.world = world;
		}

		@Override
		public void markBlockForUpdate(int x, int y, int z)
		{
			onBlockChanged(world, x, y, z);
		}
		@Override
		public void markBlockForRenderUpdate(int x, int y, int z)
		{
		}
		@Override
		public void markBlockRangeForRenderUpdate(int minX, int minY, int minZ, int maxX, int maxY, int maxZ)
		{
		}
		@Override
		public void playSound(String name, double x, double y, double z, float volume, float pitch)
		{
		}
		@Override
		public void playSoundToNearExcept(EntityPlayer player, String name, double x, double y, double z, float volume, float pitch)
		{
		}
		@Override
		public void spawnParticle(String name, double x, double y, double z, double mx, double my, double mz)
		{
		}
		@Override
		public void onEntityCreate(Entity entity)
		{
		}
		@Override
		public void onEntityDestroy(Entity entity)
		{
		}
		@Override
		public void playRecord(String name, int x, int y, int z)
		{
		}
		@Override
		public void broadcastSound(int id, int x, int y, int z, int data)
		{
		}
		@Override
		public void playAuxSFX(EntityPlayer player, int id, int x, int y, int z, int data)
		{
		}
		@Override
		public void destroyBlockPartially(int breaker, int x, int y, int z, int progress)
		{
		}
		@Override
		public void onStaticEntitiesChanged()
		{
		}
	}
}
