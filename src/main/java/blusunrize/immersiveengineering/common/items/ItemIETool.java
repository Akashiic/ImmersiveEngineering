package blusunrize.immersiveengineering.common.items;

import cpw.mods.fml.relauncher.SideOnly;
import cpw.mods.fml.relauncher.Side;
import net.minecraft.client.renderer.texture.IIconRegister;
import blusunrize.immersiveengineering.api.wires.ConnectionPoint;
import blusunrize.immersiveengineering.api.wires.Connection;
import blusunrize.immersiveengineering.api.wires.LocalWireNetwork;
import blusunrize.immersiveengineering.api.wires.GlobalWireNetwork;
import blusunrize.immersiveengineering.api.wires.IImmersiveConnectable;
import blusunrize.immersiveengineering.api.wires.localhandlers.EnergyTransferHandler;
import blusunrize.immersiveengineering.api.wires.utils.WireUtils;
import blusunrize.immersiveengineering.common.wires.WireLink;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.item.EntityItem;
import cofh.api.energy.IEnergyReceiver;
import cofh.api.energy.IEnergyProvider;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.block.BlockPistonBase;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.util.ForgeDirection;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.api.MultiblockHandler;
import blusunrize.immersiveengineering.api.MultiblockHandler.IMultiblock;
import blusunrize.immersiveengineering.api.TargetingInfo;
import blusunrize.immersiveengineering.api.tool.ITool;
import blusunrize.immersiveengineering.common.Config;
import blusunrize.immersiveengineering.common.util.IEAchievements;
import blusunrize.immersiveengineering.common.util.ItemNBTHelper;
import blusunrize.immersiveengineering.common.util.Lib;
import blusunrize.immersiveengineering.common.util.Utils;

import com.google.common.collect.ImmutableSet;

import cpw.mods.fml.common.Optional;

@Optional.Interface(iface = "cofh.api.item.IToolHammer", modid = "CoFHAPI|item")
public class ItemIETool extends ItemIEBase implements ITool
{
	public ItemIETool()
	{
		super("tool", 1, "hammer","wirecutter","voltmeter","manual","screwdriver");
		// the first two are items of their own now
		setMetaHidden(0, 1);
	}

	@Override
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean adv)
	{
		WireLink.addInformation(stack, list);
	}

	@Override
	public boolean onItemUseFirst(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ)
	{
		return !world.isRemote && stack.getItemDamage()==2
				&& measure(stack, player, world, world.getTileEntity(x, y, z), x, y, z, side, new TargetingInfo(side, hitX, hitY, hitZ));
	}

	private static boolean measure(ItemStack stack, EntityPlayer player, World world, TileEntity tile, int x, int y, int z, int side, TargetingInfo target)
	{
		if(!player.isSneaking())
		{
			int[] energy = VoltmeterReading.readEnergy(tile, side);
			if(energy==null)
				return false;
			player.addChatMessage(new ChatComponentTranslation(Lib.CHAT_INFO+"energyStorage", energy[0], energy[1]));
			return true;
		}
		if(!measureLoss(stack, player, world, tile, x, y, z, target))
			player.addChatMessage(new ChatComponentTranslation(Lib.CANON_CHAT_INFO+"redstone_level", VoltmeterReading.readRedstone(world, x, y, z)));
		return true;
	}
	/** Between two points of the same network: the first use remembers one, the second tells */
	private static boolean measureLoss(ItemStack stack, EntityPlayer player, World world, TileEntity tile, int x, int y, int z, TargetingInfo target)
	{
		if(!(tile instanceof IImmersiveConnectable))
			return false;
		ChunkCoordinates master = ((IImmersiveConnectable)tile).getConnectionMaster(null, target);
		ChunkCoordinates offset = new ChunkCoordinates(x-master.posX, y-master.posY, z-master.posZ);
		ConnectionPoint point = ((IImmersiveConnectable)tile).getTargetedPoint(target, offset);
		GlobalWireNetwork net = GlobalWireNetwork.getNetwork(world);
		LocalWireNetwork local = point==null?null: net.getNullableLocalNet(point);
		EnergyTransferHandler energy = local==null?null: local.getHandler(EnergyTransferHandler.ID, EnergyTransferHandler.class);
		if(energy==null)
			return false;
		WireLink link = WireLink.take(stack);
		if(link==null)
			new WireLink(point, world.provider.dimensionId, offset, target).writeTo(stack);
		else if(link.dimension==world.provider.dimensionId && net.getNullableLocalNet(link.point)==local)
		{
			EnergyTransferHandler.Path path = energy.getPath(link.point, point);
			player.addChatMessage(new ChatComponentTranslation(Lib.CHAT_INFO+"averageLoss", Utils.formatDouble((path==null?1: path.loss)*100, "###.000")));
		}
		return true;
	}

	@Override
	public boolean doesSneakBypassUse(World world, int x, int y, int z, EntityPlayer player)
	{
		if(player.getCurrentEquippedItem()!=null && this.equals(player.getCurrentEquippedItem().getItem()))
			return player.getCurrentEquippedItem().getItemDamage()==4;
		return false;
	}

	@Override
	public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player)
	{
		if(stack.getItemDamage()==3)
		{
			player.triggerAchievement(IEAchievements.openManual);
			if(world.isRemote)
				player.openGui(ImmersiveEngineering.instance, Lib.GUIID_Manual, world, (int)player.posX,(int)player.posY,(int)player.posZ);
		}
		return stack;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerIcons(IIconRegister ir)
	{
		for(int i=2; i<icons.length; i++)
			icons[i] = ir.registerIcon("immersiveengineering:"+itemName+"_"+getSubNames()[i]);
	}

	@Override
	public int getHarvestLevel(ItemStack stack, String toolClass)
	{
		if(getToolClasses(stack).contains(toolClass))
			return 2;
		else
			return -1;
	}

	@Override
	public Set<String> getToolClasses(ItemStack stack)
	{
		int meta = stack.getItemDamage();
		return meta==4?ImmutableSet.of(Lib.TOOL_SCREWDRIVER): new HashSet<String>();
	}

	@Override
	public boolean isTool(ItemStack item) {
		return item.getItemDamage()!=3;
	}
}