package blusunrize.immersiveengineering.common.items;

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
public class ItemIETool extends ItemIEBase implements cofh.api.item.IToolHammer, ITool
{
	private static final String CUTTER_DAMAGE = "cutterDmg";
	static int hammerMaxDamage;
	static int cutterMaxDamage;
	public ItemIETool()
	{
		super("tool", 1, "hammer","wirecutter","voltmeter","manual","screwdriver");
		hammerMaxDamage = Config.getInt("hammerDurabiliy");
		cutterMaxDamage = Config.getInt("cutterDurabiliy");
	}

	@Override
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean adv)
	{
		if(adv && stack.getItemDamage()==0)
		{
			int nbtDamage = ItemNBTHelper.getInt(stack, "hammerDmg");
			list.add("Durability: " + (hammerMaxDamage-nbtDamage)+" / "+hammerMaxDamage);
		}
		if(adv && stack.getItemDamage()==1)
			list.add("Durability: " + (cutterMaxDamage-getCutterDamage(stack))+" / "+cutterMaxDamage);
		WireLink.addInformation(stack, list);
	}

	@Override
	public boolean hasContainerItem(ItemStack stack)
	{
		return stack.getItemDamage()<2;
	}
	@Override
	public ItemStack getContainerItem(ItemStack stack)
	{
		if(stack.getItemDamage()==0)
		{
			int nbtDamage = ItemNBTHelper.getInt(stack, "hammerDmg")+1;
			if(nbtDamage<hammerMaxDamage)
			{
				ItemStack container = stack.copy();
				ItemNBTHelper.setInt(container, "hammerDmg", nbtDamage);
				return container;
			}
		}
		else if(stack.getItemDamage()==1 && getCutterDamage(stack)+1<cutterMaxDamage)
		{
			ItemStack container = stack.copy();
			ItemNBTHelper.setInt(container, CUTTER_DAMAGE, getCutterDamage(stack)+1);
			return container;
		}
		return null;
	}
	@Override
	public boolean doesContainerItemLeaveCraftingGrid(ItemStack stack)
	{
		return stack.getItemDamage()>1;
	}

	@Override
	public boolean onItemUseFirst(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ)
	{
		if(!world.isRemote)
		{
			TileEntity tileEntity = world.getTileEntity(x, y, z);
			//			int chunkX = (x>>4);
			//			int chunkZ = (z>>4);
			//			MineralWorldInfo info = ExcavatorHandler.getMineralWorldInfo(world, chunkX, chunkZ);
			//			player.addChatMessage(new ChatComponentText("info for chunk; mineral: "+(info.mineral!=null?EnumChatFormatting.GREEN+info.mineral.name+EnumChatFormatting.RESET:"none")+"  override: "+(info.mineralOverride!=null?EnumChatFormatting.GREEN+info.mineralOverride.name+EnumChatFormatting.RESET:"none")+"  depletion: "+info.depletion));
			if(stack.getItemDamage()==0)
			{
				String[] interdictedMultiblocks = null;
				if(ItemNBTHelper.hasKey(stack, "multiblockInterdiction"))
				{
					NBTTagList list = stack.getTagCompound().getTagList("multiblockInterdiction", 8);
					interdictedMultiblocks = new String[list.tagCount()];
					for(int i=0; i<interdictedMultiblocks.length; i++)
						interdictedMultiblocks[i] = list.getStringTagAt(i);
				}
				for(IMultiblock mb : MultiblockHandler.getMultiblocks())
					if(mb.isBlockTrigger(world.getBlock(x, y, z), world.getBlockMetadata(x, y, z)))
					{
						boolean allowed = true;
						if(interdictedMultiblocks!=null)
							for(String s : interdictedMultiblocks)
								if(mb.getUniqueName().equalsIgnoreCase(s))
								{
									allowed = false;
									break;
								}
						if(allowed&&mb.createStructure(world, x, y, z, side, player))
							return true;
					}
				if (world.getBlock(x, y, z)==Blocks.piston)
				{
					int meta = world.getBlockMetadata(x, y, z);
					if (!BlockPistonBase.isExtended(meta))
					{
						int dir = BlockPistonBase.getPistonOrientation(meta);
						dir = (dir+1)%6;
						world.setBlockMetadataWithNotify(x, y, z, meta-(meta&7)+dir, 3);
					}

				}
				return false;
			}
			else if(stack.getItemDamage()==1)
				return cutWires(stack, player, world, tileEntity, new TargetingInfo(side, hitX, hitY, hitZ));
			else if(stack.getItemDamage()==2)
				return measure(stack, player, world, tileEntity, x, y, z, side, new TargetingInfo(side, hitX, hitY, hitZ));
		}
		return false;
	}

	private static int getCutterDamage(ItemStack stack)
	{
		return ItemNBTHelper.getInt(stack, CUTTER_DAMAGE);
	}
	private static void damageCutter(ItemStack stack, EntityPlayer player)
	{
		if(player.capabilities.isCreativeMode)
			return;
		int damage = getCutterDamage(stack)+1;
		if(damage<cutterMaxDamage)
			ItemNBTHelper.setInt(stack, CUTTER_DAMAGE, damage);
		else
		{
			player.renderBrokenItemStack(stack);
			stack.stackSize = 0;
			player.destroyCurrentEquippedItem();
		}
	}
	/** All wires of a connector, or else the one that is looked at */
	private static boolean cutWires(ItemStack stack, EntityPlayer player, World world, TileEntity tile, TargetingInfo target)
	{
		if(!(tile instanceof IImmersiveConnectable))
			return cutWire(stack, player, world);
		ChunkCoordinates master = ((IImmersiveConnectable)tile).getConnectionMaster(null, target);
		tile = world.getTileEntity(master.posX, master.posY, master.posZ);
		if(!(tile instanceof IImmersiveConnectable))
			return false;
		boolean[] cut = {false};
		GlobalWireNetwork.getNetwork(world).removeAllConnectionsAt((IImmersiveConnectable)tile, wire -> {
			dropCoil(world, player, wire);
			cut[0] = true;
		});
		if(cut[0])
			damageCutter(stack, player);
		return true;
	}
	private static boolean cutWire(ItemStack stack, EntityPlayer player, World world)
	{
		double reach = player instanceof EntityPlayerMP?((EntityPlayerMP)player).theItemInWorldManager.getBlockReachDistance(): 5;
		Connection wire = WireUtils.getTargetConnection(world, player, null, reach);
		if(wire==null)
			return false;
		GlobalWireNetwork.getNetwork(world).removeConnection(wire);
		dropCoil(world, player, wire);
		damageCutter(stack, player);
		return true;
	}
	private static void dropCoil(World world, EntityPlayer player, Connection wire)
	{
		ItemStack coil = wire.type.getWireCoil(wire);
		if(coil!=null && world.getGameRules().getGameRuleBooleanValue("doTileDrops"))
			world.spawnEntityInWorld(new EntityItem(world, player.posX, player.posY, player.posZ, coil));
	}

	private static boolean measure(ItemStack stack, EntityPlayer player, World world, TileEntity tile, int x, int y, int z, int side, TargetingInfo target)
	{
		if(!player.isSneaking())
		{
			ForgeDirection dir = ForgeDirection.getOrientation(side);
			if(!(tile instanceof IEnergyReceiver) && !(tile instanceof IEnergyProvider))
				return false;
			boolean receiver = tile instanceof IEnergyReceiver;
			int max = receiver?((IEnergyReceiver)tile).getMaxEnergyStored(dir): ((IEnergyProvider)tile).getMaxEnergyStored(dir);
			int stored = receiver?((IEnergyReceiver)tile).getEnergyStored(dir): ((IEnergyProvider)tile).getEnergyStored(dir);
			if(max>0)
				player.addChatMessage(new ChatComponentTranslation(Lib.CHAT_INFO+"energyStorage", stored, max));
			return true;
		}
		if(!measureLoss(stack, player, world, tile, x, y, z, target))
			player.addChatMessage(new ChatComponentTranslation(Lib.CANON_CHAT_INFO+"redstone_level", world.getStrongestIndirectPower(x, y, z)));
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
			return player.getCurrentEquippedItem().getItemDamage()==0||player.getCurrentEquippedItem().getItemDamage()==4;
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
		else if(stack.getItemDamage()==1 && !world.isRemote)
			cutWire(stack, player, world);
		return stack;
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
	public boolean showDurabilityBar(ItemStack stack)
	{
		return stack.getItemDamage()==0&&ItemNBTHelper.getInt(stack, "hammerDmg")>0 || stack.getItemDamage()==1&&getCutterDamage(stack)>0;
	}
	@Override
	public double getDurabilityForDisplay(ItemStack stack)
	{
		if(stack.getItemDamage()==1)
			return getCutterDamage(stack)/(double)cutterMaxDamage;
		return ItemNBTHelper.getInt(stack, "hammerDmg") / (double)hammerMaxDamage;
	}
	@Override
	public int getMaxDamage(ItemStack stack)
	{
		return hammerMaxDamage;
	}
	@Override
	public boolean isDamaged(ItemStack stack)
	{
		return false;
	}

	@Override
	public Set<String> getToolClasses(ItemStack stack)
	{
		int meta = stack.getItemDamage();
		return meta==0?ImmutableSet.of(Lib.TOOL_HAMMER): meta==1?ImmutableSet.of(Lib.TOOL_WIRECUTTER): meta==4?ImmutableSet.of(Lib.TOOL_SCREWDRIVER): new HashSet<String>();
	}

	@Override
	public float getDigSpeed(ItemStack stack, Block block, int meta)
	{
		if(ForgeHooks.isToolEffective(stack, block, meta))
			return 6;
		return super.getDigSpeed(stack, block, meta);
	}

	@Override
	@Optional.Method(modid = "CoFHAPI|item")
	public boolean isUsable(ItemStack stack, EntityLivingBase living, int x, int y, int z)
	{
		return stack!=null&&stack.getItemDamage()==0;
	}

	@Override
	@Optional.Method(modid = "CoFHAPI|item")
	public void toolUsed(ItemStack stack, EntityLivingBase living, int x, int y, int z)
	{
	}

	@Override
	public boolean isTool(ItemStack item) {
		return item.getItemDamage()!=3;
	}
}