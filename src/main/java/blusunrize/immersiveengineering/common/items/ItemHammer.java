package blusunrize.immersiveengineering.common.items;

import java.util.ArrayList;
import java.util.List;

import blusunrize.immersiveengineering.api.MultiblockHandler;
import blusunrize.immersiveengineering.api.MultiblockHandler.IMultiblock;
import blusunrize.immersiveengineering.common.Config;
import blusunrize.immersiveengineering.common.util.Lib;
import cpw.mods.fml.common.Optional;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBed;
import net.minecraft.block.BlockChest;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.BlockPistonBase;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class ItemHammer extends ItemWearingTool implements cofh.api.item.IToolHammer
{
	/** Lists of names of multiblocks: with the first, only those can be formed; with the second, all but those */
	public static final String ALLOWED = "multiblockPermission", FORBIDDEN = "multiblockInterdiction";

	public ItemHammer()
	{
		super("hammer", Lib.TOOL_HAMMER, Config.getInt("hammerDurabiliy"));
	}

	@Override
	@SuppressWarnings({"unchecked", "rawtypes"})
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean adv)
	{
		addNames(list, "multiblocksAllowed", readNames(stack, ALLOWED));
		addNames(list, "multiblockForbidden", readNames(stack, FORBIDDEN));
	}
	private static void addNames(List<String> list, String title, List<String> names)
	{
		if(names==null)
			return;
		String text = StatCollector.translateToLocal(Lib.CANON_DESC+"info."+title);
		if(!GuiScreen.isShiftKeyDown())
		{
			list.add(text+" "+StatCollector.translateToLocal(Lib.CANON_DESC+"info.holdShift"));
			return;
		}
		list.add(text);
		for(IMultiblock multiblock : MultiblockHandler.getMultiblocks())
			if(contains(names, multiblock))
				list.add(EnumChatFormatting.DARK_GRAY+multiblock.getDisplayName());
	}
	/** @return null if the hammer has no such list */
	private static List<String> readNames(ItemStack stack, String key)
	{
		if(!stack.hasTagCompound()||!stack.getTagCompound().hasKey(key))
			return null;
		NBTTagList tags = stack.getTagCompound().getTagList(key, 8);
		List<String> names = new ArrayList<String>();
		for(int i=0; i<tags.tagCount(); i++)
			names.add(tags.getStringTagAt(i));
		return names;
	}
	private static boolean contains(List<String> names, IMultiblock multiblock)
	{
		for(String name : names)
			if(name.equalsIgnoreCase(multiblock.getUniqueName()))
				return true;
		return false;
	}
	private static boolean isAllowed(ItemStack stack, IMultiblock multiblock)
	{
		List<String> allowed = readNames(stack, ALLOWED);
		if(allowed!=null)
			return contains(allowed, multiblock);
		List<String> forbidden = readNames(stack, FORBIDDEN);
		return forbidden==null||!contains(forbidden, multiblock);
	}

	@Override
	public boolean onItemUseFirst(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ)
	{
		if(world.isRemote)
			return false;
		Block block = world.getBlock(x, y, z);
		int meta = world.getBlockMetadata(x, y, z);
		// from above or below, the side towards the player counts
		int multiblockSide = side>1?side: new int[]{2, 5, 3, 4}[MathHelper.floor_double(player.rotationYaw*4/360f+.5)&3];
		for(IMultiblock multiblock : MultiblockHandler.getMultiblocks())
			if(multiblock.isBlockTrigger(block, meta) && isAllowed(stack, multiblock)
					&& multiblock.createStructure(world, x, y, z, multiblockSide, player))
				return true;
		return rotateBlock(world, x, y, z, block, meta, player.isSneaking()!=(side==0));
	}

	/** Blocks of this mod answer to the hammer themselves */
	private static boolean rotateBlock(World world, int x, int y, int z, Block block, int meta, boolean inverse)
	{
		if(block instanceof BlockBed||block instanceof BlockDoor)
			return false;
		if(block instanceof BlockPistonBase && (BlockPistonBase.isExtended(meta)||BlockPistonBase.getPistonOrientation(meta)<2))
			return false;
		if(block instanceof BlockChest)
			for(int i=2; i<6; i++)
			{
				ForgeDirection dir = ForgeDirection.getOrientation(i);
				if(world.getBlock(x+dir.offsetX, y, z+dir.offsetZ)==block)
					return false;
			}
		if(block==Blocks.end_portal_frame || !isVanillaLike(block))
			return false;
		return block.rotateBlock(world, x, y, z, inverse?ForgeDirection.DOWN: ForgeDirection.UP);
	}
	/** Machines of other mods have their own ideas about wrenches */
	private static boolean isVanillaLike(Block block)
	{
		String name = Block.blockRegistry.getNameForObject(block);
		return name!=null && (name.startsWith("minecraft:")||name.startsWith("ImmersiveEngineering:")||name.startsWith("etfuturum:"));
	}

	@Override
	public boolean itemInteractionForEntity(ItemStack stack, EntityPlayer player, EntityLivingBase target)
	{
		String name = EntityList.getEntityString(target);
		if(!player.worldObj.isRemote && name!=null && name.endsWith("armor_stand"))
			target.rotationYaw = target.renderYawOffset = target.rotationYawHead = (target.rotationYaw+22.5f)%360;
		return false;
	}

	@Override
	public boolean doesSneakBypassUse(World world, int x, int y, int z, EntityPlayer player)
	{
		return true;
	}

	@Override
	@Optional.Method(modid = "CoFHAPI|item")
	public boolean isUsable(ItemStack stack, EntityLivingBase living, int x, int y, int z)
	{
		return true;
	}
	@Override
	@Optional.Method(modid = "CoFHAPI|item")
	public void toolUsed(ItemStack stack, EntityLivingBase living, int x, int y, int z)
	{
	}
}
