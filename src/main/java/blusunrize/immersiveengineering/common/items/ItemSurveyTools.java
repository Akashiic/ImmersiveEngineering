package blusunrize.immersiveengineering.common.items;

import blusunrize.immersiveengineering.common.util.network.MessageStatus;
import blusunrize.immersiveengineering.api.excavator.ExcavatorHandler;
import blusunrize.immersiveengineering.api.excavator.MineralMix;
import blusunrize.immersiveengineering.api.excavator.MineralVein;
import blusunrize.immersiveengineering.common.crafting.canon.CanonNames;
import blusunrize.immersiveengineering.common.util.Lib;
import blusunrize.immersiveengineering.common.util.Utils;
import blusunrize.immersiveengineering.common.util.ModernSound;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.World;
import net.minecraftforge.common.util.Constants.NBT;
import net.minecraftforge.oredict.OreDictionary;

import java.util.HashSet;
import java.util.Set;

/** Finds out what the ground holds: first the kind of the vein, then its direction and last its distance */
public class ItemSurveyTools extends ItemIEBase
{
	private static final String VEINS = "veinData";
	private static final int[] SURVEYED_TERRACOTTA = {0, 1, 4, 7, 8, 12, 14};
	/** Canonical names of what a survey can be made on; some only exist with other mods */
	private static final String[] TARGETS = {
			"stone", "granite", "diorite", "andesite", "deepslate", "tuff", "infested_stone", "dripstone_block", "calcite", "sandstone", "red_sandstone",
			"dirt", "grass_block", "podzol", "coarse_dirt", "mycelium", "rooted_dirt", "mud", "muddy_mangrove_roots", "gravel", "sand", "red_sand", "clay", "terracotta",
			"netherrack", "basalt", "blackstone", "crimson_nylium", "warped_nylium", "soul_sand", "soul_soil", "end_stone"
	};
	private static final String[] TARGET_ORES = {"stone", "gravel", "sand", "netherrack", "endstone", "blockStone"};
	private static Set<String> targets;

	public ItemSurveyTools()
	{
		super("surveyTools", 1);
		setHasSubtypes(false);
		setMaxDamage(300);
	}

	private static String key(Block block, int meta)
	{
		return Block.blockRegistry.getNameForObject(block)+":"+meta;
	}
	private static boolean canSurvey(World world, int x, int y, int z)
	{
		if(targets==null)
		{
			Set<String> found = new HashSet<String>();
			for(String name : TARGETS)
			{
				ItemStack stack = CanonNames.instance().item("minecraft:"+name);
				if(stack!=null && Block.getBlockFromItem(stack.getItem())!=null)
					found.add(key(Block.getBlockFromItem(stack.getItem()), stack.getItemDamage()));
			}
			for(int meta : SURVEYED_TERRACOTTA)
				found.add("minecraft:stained_hardened_clay:"+meta);
			targets = found;
		}
		Block block = world.getBlock(x, y, z);
		int meta = block.getDamageValue(world, x, y, z);
		if(targets.contains(key(block, meta)))
			return true;
		Item item = Item.getItemFromBlock(block);
		if(item!=null)
			for(int id : OreDictionary.getOreIDs(new ItemStack(item, 1, meta)))
				for(String ore : TARGET_ORES)
					if(OreDictionary.getOreName(id).equals(ore))
						return true;
		return false;
	}

	@Override
	public EnumAction getItemUseAction(ItemStack stack)
	{
		return EnumAction.bow;
	}
	@Override
	public int getMaxItemUseDuration(ItemStack stack)
	{
		return 50;
	}
	/** The client would not tell the server about it if this was true there */
	@Override
	public boolean onItemUseFirst(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ)
	{
		return !world.isRemote && start(stack, player, world, x, y, z);
	}
	@Override
	public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ)
	{
		return start(stack, player, world, x, y, z);
	}
	private boolean start(ItemStack stack, EntityPlayer player, World world, int x, int y, int z)
	{
		if(canSurvey(world, x, y, z))
			player.setItemInUse(stack, getMaxItemUseDuration(stack));
		else if(!world.isRemote)
			MessageStatus.show(player, new ChatComponentTranslation(Lib.CANON_CHAT_INFO+"survey.wrong_block"));
		return true;
	}

	@Override
	public ItemStack onEaten(ItemStack stack, World world, EntityPlayer player)
	{
		if(world.isRemote)
			return stack;
		MovingObjectPosition target = Utils.getMovingObjectPositionFromPlayer(world, player, false);
		if(target==null || target.typeOfHit!=MovingObjectType.BLOCK)
			return stack;
		int x = target.blockX, z = target.blockZ;
		MineralVein vein = ExcavatorHandler.getRandomMineral(world, x, z);
		if(vein==null || vein.getMineral()==null)
		{
			MessageStatus.show(player, new ChatComponentTranslation(Lib.CANON_CHAT_INFO+"survey.no_vein"));
			return stack;
		}
		NBTTagList points = getPoints(stack, world.provider.dimensionId, vein);
		for(int i = 0; i<points.tagCount(); i++)
		{
			NBTTagCompound point = points.getCompoundTagAt(i);
			int dx = point.getInteger("x")-x, dz = point.getInteger("z")-z;
			if(dx*dx+dz*dz<16)
			{
				MessageStatus.show(player, new ChatComponentTranslation(Lib.CANON_CHAT_INFO+"survey.too_close"));
				return stack;
			}
		}
		IChatComponent hint = getHint(vein, x, z, points.tagCount());
		player.addChatMessage(hint);
		NBTTagCompound point = new NBTTagCompound();
		point.setInteger("x", x);
		point.setInteger("z", z);
		point.setString("hintText", IChatComponent.Serializer.func_150696_a(hint));
		points.appendTag(point);
		ModernSound.PAGE_TURN.play(world, player.posX, player.posY, player.posZ, 1, 1+(world.rand.nextFloat()-world.rand.nextFloat())*.4f);
		stack.damageItem(1, player);
		return stack;
	}
	private static IChatComponent getHint(MineralVein vein, int x, int z, int known)
	{
		IChatComponent mineral = new ChatComponentTranslation(Lib.CANON_DESC+"info.mineral."+MineralMix.getPlainName(vein.mineral));
		int dx = vein.x-x, dz = vein.z-z;
		if(dx==0 && dz==0)
			return new ChatComponentTranslation(Lib.CANON_CHAT_INFO+"survey.hint.center", mineral);
		if(known==0)
			return new ChatComponentTranslation(Lib.CANON_CHAT_INFO+"survey.hint.1", mineral);
		int segment = (int)((Math.toDegrees(Math.atan2(dz, dx))+270)%360/45);
		IChatComponent direction = new ChatComponentTranslation(Lib.CANON_CHAT_INFO+"survey.direction."+segment);
		if(known==1)
			return new ChatComponentTranslation(Lib.CANON_CHAT_INFO+"survey.hint.2", mineral, direction);
		return new ChatComponentTranslation(Lib.CANON_CHAT_INFO+"survey.hint.3", mineral, Math.round(Math.sqrt(dx*dx+dz*dz)), direction);
	}

	/** @return where this vein was surveyed already; can be added to */
	private static NBTTagList getPoints(ItemStack stack, int dimension, MineralVein vein)
	{
		if(!stack.hasTagCompound())
			stack.setTagCompound(new NBTTagCompound());
		NBTTagList veins = stack.getTagCompound().getTagList(VEINS, NBT.TAG_COMPOUND);
		stack.getTagCompound().setTag(VEINS, veins);
		for(int i = 0; i<veins.tagCount(); i++)
		{
			NBTTagCompound entry = veins.getCompoundTagAt(i);
			if(entry.getInteger("x")==vein.x && entry.getInteger("z")==vein.z && entry.getInteger("level")==dimension)
				return entry.getTagList("hinted", NBT.TAG_COMPOUND);
		}
		NBTTagCompound entry = new NBTTagCompound();
		entry.setInteger("x", vein.x);
		entry.setInteger("z", vein.z);
		entry.setInteger("level", dimension);
		NBTTagList points = new NBTTagList();
		entry.setTag("hinted", points);
		veins.appendTag(entry);
		return points;
	}

	@Override
	public boolean doesSneakBypassUse(World world, int x, int y, int z, EntityPlayer player)
	{
		return true;
	}
	@Override
	public boolean isItemTool(ItemStack stack)
	{
		return false;
	}
	@Override
	public int getItemEnchantability()
	{
		return 0;
	}
}
