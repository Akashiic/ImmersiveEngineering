package blusunrize.immersiveengineering.common.wires;

import blusunrize.immersiveengineering.api.wires.Connection;
import blusunrize.immersiveengineering.api.wires.GlobalWireNetwork;
import blusunrize.immersiveengineering.api.wires.IWireSyncManager;
import blusunrize.immersiveengineering.api.wires.proxy.DefaultProxyProvider;
import blusunrize.immersiveengineering.common.Config;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import cpw.mods.fml.common.gameevent.TickEvent.WorldTickEvent;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.world.WorldEvent;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

/** Every dimension saves its own network */
public class WireNetworks
{
	private static final String DATA_NAME = "immersiveengineering_wires";
	private static final IWireSyncManager NO_SYNC = new IWireSyncManager()
	{
		@Override
		public void onConnectionAdded(Connection connection)
		{
		}
		@Override
		public void onConnectionRemoved(Connection connection)
		{
		}
		@Override
		public void onConnectionEndpointsChanged(Connection connection)
		{
		}
	};
	private final Set<World> sanitized = Collections.newSetFromMap(new WeakHashMap<World, Boolean>());

	public static GlobalWireNetwork create(World world)
	{
		//Mods have worlds of their own for recipes and previews
		if(!(world instanceof WorldServer) || world.perWorldStorage==null)
			return new GlobalWireNetwork(world, new DefaultProxyProvider(world), NO_SYNC, () -> {
			});
		SavedWires data = (SavedWires)world.perWorldStorage.loadData(SavedWires.class, DATA_NAME);
		if(data==null)
			world.perWorldStorage.setData(DATA_NAME, data = new SavedWires(DATA_NAME));
		return data.getNetwork(world);
	}

	@SubscribeEvent
	public void onWorldTick(WorldTickEvent event)
	{
		if(event.phase!=Phase.END || event.world.isRemote)
			return;
		GlobalWireNetwork net = GlobalWireNetwork.getNetwork(event.world);
		if(sanitized.add(event.world) && Config.getBoolean("validateConnections"))
			net.sanitize();
		net.update();
	}
	//The tiles are told about the end of their world later
	@SubscribeEvent(priority=EventPriority.LOWEST)
	public void onUnload(WorldEvent.Unload event)
	{
		GlobalWireNetwork.onWorldUnload(event.world);
	}

	public static class SavedWires extends WorldSavedData
	{
		private GlobalWireNetwork net;
		/** What was saved, until the world is known */
		private NBTTagCompound saved;

		public SavedWires(String name)
		{
			super(name);
		}

		GlobalWireNetwork getNetwork(World world)
		{
			if(net==null)
			{
				net = new GlobalWireNetwork(world, new DefaultProxyProvider(world), new WireSyncManager(world), this::markDirty);
				if(saved!=null)
					net.readFromNBT(saved);
				saved = null;
			}
			return net;
		}
		@Override
		public void readFromNBT(NBTTagCompound nbt)
		{
			saved = nbt;
		}
		@Override
		public void writeToNBT(NBTTagCompound nbt)
		{
			if(net!=null)
				net.writeToNBT(nbt);
			else if(saved!=null)
				nbt.setTag("locals", saved.getTag("locals"));
		}
	}
}
