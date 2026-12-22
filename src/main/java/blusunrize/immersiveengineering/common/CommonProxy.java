package blusunrize.immersiveengineering.common;

import blusunrize.immersiveengineering.common.entities.EntitySkylineHook;
import blusunrize.immersiveengineering.common.util.network.MessageSkyhookSync;
import net.minecraft.util.ChunkCoordinates;
import java.util.Collection;
import blusunrize.immersiveengineering.common.util.network.MessageWireSync;
import blusunrize.immersiveengineering.api.wires.Connection;
import java.util.UUID;

import com.mojang.authlib.GameProfile;
import cpw.mods.fml.common.network.IGuiHandler;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.fluids.FluidStack;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityConveyorSorter;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityGardenCloche;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.TileEntityMachine;
import blusunrize.immersiveengineering.common.blocks.wooden.TileEntityModWorkbench;
import blusunrize.immersiveengineering.common.blocks.wooden.TileEntityWoodenCrate;
import blusunrize.immersiveengineering.common.gui.ContainerCrate;
import blusunrize.immersiveengineering.common.gui.ContainerGardenCloche;
import blusunrize.immersiveengineering.common.gui.ContainerModWorkbench;
import blusunrize.immersiveengineering.common.gui.ContainerRevolver;
import blusunrize.immersiveengineering.common.gui.ContainerSorter;
import blusunrize.immersiveengineering.common.gui.ContainerToolbox;
import blusunrize.immersiveengineering.common.items.ItemRevolver;
import blusunrize.immersiveengineering.common.items.ItemToolbox;
import blusunrize.immersiveengineering.common.util.Lib;

public class CommonProxy implements IGuiHandler
{
	public void init(){}

	@Override
	public Object getServerGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z)
	{
		TileEntity te = world.getTileEntity(x, y, z);
		if(te instanceof TileEntityMachine)
		{
			Container container = ((TileEntityMachine)te).openContainer(player.inventory);
			if(container!=null)
				return container;
		}
		if(ID==Lib.GUIID_Revolver && player.getCurrentEquippedItem()!=null && player.getCurrentEquippedItem().getItem() instanceof ItemRevolver)
			return new ContainerRevolver(player.inventory, world);
		if(ID==Lib.GUIID_WoodenCrate && te instanceof TileEntityWoodenCrate)
			return new ContainerCrate(player.inventory, (TileEntityWoodenCrate) te);
		if(ID==Lib.GUIID_Sorter && te instanceof TileEntityConveyorSorter)
			return new ContainerSorter(player.inventory, (TileEntityConveyorSorter) te);
		//		if(ID==Lib.GUIID_Workbench && player.getCurrentEquippedItem()!=null && player.getCurrentEquippedItem().getItem() instanceof ItemDrill)
		//			return new ContainerDrill(player.inventory, world);
		if(ID==Lib.GUIID_Workbench && te instanceof TileEntityModWorkbench)
			return new ContainerModWorkbench(player.inventory, (TileEntityModWorkbench) te);
		if(ID==Lib.GUIID_Toolbox && player.getCurrentEquippedItem()!=null && player.getCurrentEquippedItem().getItem() instanceof ItemToolbox)
			return new ContainerToolbox(player.inventory, world);
		if(ID==Lib.GUIID_GardenCloche && te instanceof TileEntityGardenCloche)
			return new ContainerGardenCloche(player.inventory, (TileEntityGardenCloche)te);
		return null;
	}

	@Override
	public Object getClientGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z)
	{
		return null;
	}

	public void postInit()
	{
	}
	public void serverStarting()
	{
	}

	public void handleTileSound(String soundName, TileEntity tile, boolean tileActive, float volume, float pitch)
	{
	}
	public void stopTileSound(String soundName, TileEntity tile)
	{
	}
	/** Plays a sound at a place in a machine for as long as it is active; to be called every tick */
	public void handleMachineSound(String soundName, TileEntityMachine machine, boolean active, float volume, double x, double y, double z)
	{
	}
	public void stopMachineSounds(TileEntityMachine machine)
	{
	}
	public void receiveGuiState(int windowId, NBTTagCompound state)
	{
	}
	public void receiveWire(MessageWireSync message)
	{
	}
	/** @param blocking the blocks in the way of the wire */
	public void showObstructedWire(Connection connection, Collection<ChunkCoordinates> blocking)
	{
	}
	public void receiveSkyhook(MessageSkyhookSync message)
	{
	}
	public void startSkyhookSound(EntitySkylineHook hook)
	{
	}
	/** Opens the settings of a block that has no items */
	public void openTileScreen(TileEntity tile)
	{
	}
	/** The thick smoke of a chimney */
	public void spawnChimneySmoke(World world, double x, double y, double z, double mx, double my, double mz)
	{
	}
	/** A wave that arrives at the second place after some ticks */
	public void spawnVibrationFX(World world, double x, double y, double z, double targetX, double targetY, double targetZ, int time)
	{
	}
	public void spawnBubbleFX(World world, double x, double y, double z)
	{
	}
	public void spawnFluidSplashFX(World world, FluidStack fluid, double x, double y, double z)
	{
	}
	public void spawnSparkFX(World world, double x, double y, double z, double mx, double my, double mz)
	{
	}
	public void spawnRedstoneFX(World world, double x, double y, double z, double mx, double my, double mz, float size, float r, float g, float b)
	{
	}
	public void draw3DBlockCauldron()
	{
	}
	public String[] splitStringOnWidth(String s, int w)
	{
		return new String[]{s};
	}
	public World getClientWorld()
	{
		return null;
	}
	public String getNameFromUUID(String uuid)
	{
		return MinecraftServer.getServer().func_147130_as().fillProfileProperties(new GameProfile(UUID.fromString(uuid.replaceAll("(\\w{8})(\\w{4})(\\w{4})(\\w{4})(\\w{12})", "$1-$2-$3-$4-$5")), null), false).getName();
	}
}
