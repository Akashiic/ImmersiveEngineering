package blusunrize.immersiveengineering.common.items;

import blusunrize.immersiveengineering.common.util.network.MessageStatus;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.api.TargetingInfo;
import blusunrize.immersiveengineering.api.wires.Connection;
import blusunrize.immersiveengineering.api.wires.ConnectionPoint;
import blusunrize.immersiveengineering.api.wires.GlobalWireNetwork;
import blusunrize.immersiveengineering.api.wires.IImmersiveConnectable;
import blusunrize.immersiveengineering.api.wires.IWireCoil;
import blusunrize.immersiveengineering.api.wires.WireType;
import blusunrize.immersiveengineering.api.wires.utils.WireUtils;
import blusunrize.immersiveengineering.common.util.IEAchievements;
import blusunrize.immersiveengineering.common.util.Lib;
import blusunrize.immersiveengineering.common.util.network.MessageObstructedConnection;
import blusunrize.immersiveengineering.common.wires.IEWireTypes;
import blusunrize.immersiveengineering.common.wires.WireLink;

/** The metadata is the wire, in the order of {@link IEWireTypes} */
public class ItemWireCoil extends ItemIEBase implements IWireCoil
{
	public ItemWireCoil()
	{
		super("coil", 64, "copper", "electrum", "HV", "rope", "structural", "redstone", "copper_ins", "electrum_ins");
	}

	@Override
	public WireType getWireType(ItemStack stack)
	{
		switch(stack.getItemDamage())
		{
			case 1:
				return WireType.ELECTRUM;
			case 2:
				return WireType.STEEL;
			case 3:
				return WireType.STRUCTURE_ROPE;
			case 4:
				return WireType.STRUCTURE_STEEL;
			case 5:
				return WireType.REDSTONE;
			case 6:
				return WireType.COPPER_INSULATED;
			case 7:
				return WireType.ELECTRUM_INSULATED;
			default:
				return WireType.COPPER;
		}
	}
	@Override
	public boolean canConnectCable(ItemStack stack, TileEntity target)
	{
		return true;
	}
	@Override
	public int getMaxLength(ItemStack stack)
	{
		return getWireType(stack).getMaxLength();
	}
	@Override
	public void consumeWire(ItemStack stack, int length)
	{
		stack.stackSize--;
	}

	@Override
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean adv)
	{
		String category = getWireType(stack).getCategory();
		boolean redstone = WireType.REDSTONE_CATEGORY.equals(category);
		if(redstone || WireType.STRUCTURE_CATEGORY.equals(category))
		{
			list.add(StatCollector.translateToLocal(Lib.DESC_FLAVOUR+"coil."+(redstone?"redstone": "construction0")));
			list.add(StatCollector.translateToLocal(Lib.DESC_FLAVOUR+"coil.construction1"));
		}
		WireLink.addInformation(stack, list);
	}

	/** Only the server does something, and only hears of it if the client doesn't stop here */
	@Override
	public boolean onItemUseFirst(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ)
	{
		return !world.isRemote && use(this, stack, player, world, x, y, z, new TargetingInfo(side, hitX, hitY, hitZ));
	}

	/** What all coils do, also those of other mods */
	public static boolean use(IWireCoil coil, ItemStack stack, EntityPlayer player, World world, int x, int y, int z, TargetingInfo target)
	{
		TileEntity tile = world.getTileEntity(x, y, z);
		if(!(tile instanceof IImmersiveConnectable) || !((IImmersiveConnectable)tile).canConnect())
			return false;
		WireType type = coil.getWireType(stack);
		ChunkCoordinates master = ((IImmersiveConnectable)tile).getConnectionMaster(type, target);
		ChunkCoordinates offset = new ChunkCoordinates(x-master.posX, y-master.posY, z-master.posZ);
		tile = world.getTileEntity(master.posX, master.posY, master.posZ);
		if(!(tile instanceof IImmersiveConnectable) || !((IImmersiveConnectable)tile).canConnect())
			return false;
		IImmersiveConnectable here = (IImmersiveConnectable)tile;
		ConnectionPoint point = here.getTargetedPoint(target, offset);
		if(point==null || !here.canConnectCable(type, point, offset) || !coil.canConnectCable(stack, tile))
		{
			MessageStatus.show(player, new ChatComponentTranslation(Lib.CHAT_WARN+"wrongCable"));
			return true;
		}
		WireLink link = WireLink.take(stack);
		if(link==null)
		{
			new WireLink(point, world.provider.dimensionId, offset, target).writeTo(stack);
			return true;
		}
		String problem = connect(coil, stack, player, world, type, tile, point, link);
		if(problem!=null)
			MessageStatus.show(player, new ChatComponentTranslation(Lib.CHAT_WARN+problem));
		return true;
	}
	/** @return the name of what is wrong, or null */
	private static String connect(IWireCoil coil, ItemStack stack, EntityPlayer player, World world, WireType type, TileEntity tileHere, ConnectionPoint point, WireLink link)
	{
		int dx = point.getX()-link.point.getX(), dy = point.getY()-link.point.getY(), dz = point.getZ()-link.point.getZ();
		int distanceSq = dx*dx+dy*dy+dz*dz, maxLength = coil.getMaxLength(stack);
		if(link.dimension!=world.provider.dimensionId)
			return "wrongDimension";
		if(distanceSq==0)
			return "sameConnection";
		if(distanceSq>maxLength*maxLength)
			return "tooFar";
		TileEntity tileThere = world.getTileEntity(link.point.getX(), link.point.getY(), link.point.getZ());
		if(!(tileThere instanceof IImmersiveConnectable))
			return "invalidPoint";
		IImmersiveConnectable here = (IImmersiveConnectable)tileHere, there = (IImmersiveConnectable)tileThere;
		if(!there.canConnectCable(type, link.point, link.offset) || !coil.canConnectCable(stack, tileThere))
			return "invalidPoint";
		GlobalWireNetwork net = GlobalWireNetwork.getNetwork(world);
		for(Connection wire : net.getLocalNet(point).getConnections(point))
			if(!wire.isInternal() && wire.getOtherEnd(point).equals(link.point))
				return "connectionExists";
		Set<ChunkCoordinates> ignored = new HashSet<ChunkCoordinates>(here.getIgnored(there));
		ignored.addAll(there.getIgnored(here));
		Connection wire = new Connection(type, point, link.point, net);
		Set<ChunkCoordinates> blocking = WireUtils.findObstructingBlocks(world, wire, ignored);
		if(!blocking.isEmpty())
		{
			if(player instanceof EntityPlayerMP)
				ImmersiveEngineering.packetHandler.sendTo(new MessageObstructedConnection(wire, blocking), (EntityPlayerMP)player);
			return "cantSee";
		}
		net.addConnection(wire);
		here.connectCable(type, point, there, link.point);
		there.connectCable(type, link.point, here, point);
		player.triggerAchievement(IEAchievements.connectWire);
		if(!player.capabilities.isCreativeMode)
			coil.consumeWire(stack, (int)Math.sqrt(distanceSq));
		for(TileEntity tile : new TileEntity[]{tileHere, tileThere})
		{
			tile.markDirty();
			world.markBlockForUpdate(tile.xCoord, tile.yCoord, tile.zCoord);
		}
		return null;
	}
}
