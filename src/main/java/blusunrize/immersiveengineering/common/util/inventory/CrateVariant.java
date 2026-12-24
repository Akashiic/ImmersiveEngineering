package blusunrize.immersiveengineering.common.util.inventory;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagList;
import blusunrize.immersiveengineering.common.crafting.canon.CanonNames;
import blusunrize.immersiveengineering.common.util.ItemNBTHelper;
import blusunrize.immersiveengineering.common.util.Utils;

/** A kind of crate that fits into a shelf and keeps what is in it as an item */
public class CrateVariant
{
	public static final int SLOTS = 27;
	private static final String CRATE = "immersiveengineering:multiblocks/shelf_crate";
	private static final String REINFORCED_CRATE = "immersiveengineering:multiblocks/shelf_crate_reinforced";
	/** Those that no block puts on the sheet of the blocks */
	public static final String[] TEXTURES = {CRATE, REINFORCED_CRATE};

	private static final String SHULKER_BOX = "shulker_box";
	private static final Map<String, Integer> SHULKER_COLOURS = new HashMap<String, Integer>();
	static
	{
		SHULKER_COLOURS.put("white_", 0xffffff);
		SHULKER_COLOURS.put("orange_", 0xff681f);
		SHULKER_COLOURS.put("magenta_", 0xff00ff);
		SHULKER_COLOURS.put("light_blue_", 0x9ac0cd);
		SHULKER_COLOURS.put("yellow_", 0xffff00);
		SHULKER_COLOURS.put("lime_", 0xbfff00);
		SHULKER_COLOURS.put("pink_", 0xff69b4);
		SHULKER_COLOURS.put("gray_", 0x808080);
		SHULKER_COLOURS.put("light_gray_", 0xd3d3d3);
		SHULKER_COLOURS.put("cyan_", 0x00ffff);
		SHULKER_COLOURS.put("purple_", 0xa020f0);
		SHULKER_COLOURS.put("blue_", 0x0000ff);
		SHULKER_COLOURS.put("brown_", 0x8b4513);
		SHULKER_COLOURS.put("green_", 0x00ff00);
		SHULKER_COLOURS.put("red_", 0xff0000);
		SHULKER_COLOURS.put("black_", 0x000000);
	}

	/** For the block */
	public final String texture;
	/** For the GUI; -1 for one that has its own background there */
	public final int colour;
	/** The list of its items in its NBT */
	private final String contentsKey;

	private CrateVariant(String texture, int colour, String contentsKey)
	{
		this.texture = texture;
		this.colour = colour;
		this.contentsKey = contentsKey;
	}

	/** @return null if it is no crate */
	public static CrateVariant of(ItemStack stack)
	{
		if(stack==null||stack.getItem()==null)
			return null;
		if(is(stack, "immersiveengineering:crate"))
			return new CrateVariant(CRATE, -1, "inventory");
		if(is(stack, "immersiveengineering:reinforced_crate"))
			return new CrateVariant(REINFORCED_CRATE, -1, "inventory");
		if(!isShulkerBox(stack)||stack.hasTagCompound()&&stack.getTagCompound().getByte("Type")!=0)
			return null;
		String name = stack.getUnlocalizedName();
		name = name.substring(name.lastIndexOf('.')+1);
		Integer colour = name.endsWith(SHULKER_BOX)?SHULKER_COLOURS.get(name.substring(0, name.length()-SHULKER_BOX.length())): null;
		return new CrateVariant(colour==null?SHULKER_BOX: name, colour==null?0x503750: colour, "Items");
	}
	private static boolean is(ItemStack stack, String canonicalName)
	{
		ItemStack crate = CanonNames.instance().item(canonicalName);
		return crate!=null&&crate.getItem()==stack.getItem()&&crate.getItemDamage()==stack.getItemDamage();
	}
	private static boolean isShulkerBox(ItemStack stack)
	{
		return "etfuturum:shulker_box".equals(Item.itemRegistry.getNameForObject(stack.getItem()));
	}

	/** Whether something can be put into a crate; what holds items itself can not */
	public static boolean canHold(ItemStack stack)
	{
		return stack!=null&&!is(stack, "immersiveengineering:crate")&&!is(stack, "immersiveengineering:reinforced_crate")&&!is(stack, "immersiveengineering:toolbox")
				&&!isShulkerBox(stack);
	}

	public ItemStack[] getContents(ItemStack crate)
	{
		return Utils.readInventory(ItemNBTHelper.getTag(crate).getTagList(contentsKey, 10), SLOTS);
	}
	public void setContents(ItemStack crate, ItemStack[] contents)
	{
		NBTTagList list = Utils.writeInventory(contents);
		if(list.tagCount()>0)
			ItemNBTHelper.getTag(crate).setTag(contentsKey, list);
		else
		{
			//Like one that was never used, so that they stack
			ItemNBTHelper.remove(crate, contentsKey);
			if(crate.hasTagCompound()&&crate.getTagCompound().hasNoTags())
				crate.setTagCompound(null);
		}
	}
}
