package blusunrize.immersiveengineering.common.items;

import blusunrize.immersiveengineering.api.tool.IConfigurableTool;
import blusunrize.immersiveengineering.common.util.AttachedItems;
import blusunrize.immersiveengineering.common.util.ItemNBTHelper;
import blusunrize.immersiveengineering.common.util.Lib;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;

import java.util.List;

/** Makes some kinds of sounds quieter */
public class ItemEarmuffs extends ItemIEBase implements IConfigurableTool
{
	public static final String COLOUR = "colour";
	public static final int DEFAULT_COLOUR = 0x486c94;
	public static final float MIN_MULTIPLIER = .05f;
	private static final float MAX_REDUCTION = 1-MIN_MULTIPLIER;
	private static final float DEFAULT_VOLUME = .1f;
	private static final String VOLUME = "volumeMod";
	private static final String UNAFFECTED = "unaffected";
	private static final String[] CATEGORIES = {"ambient", "weather", "record", "block", "neutral", "hostile", "player"};

	@SideOnly(Side.CLIENT)
	private IIcon overlay;

	public ItemEarmuffs()
	{
		super("earmuffs", 1);
	}

	public static int getColour(ItemStack stack)
	{
		return ItemNBTHelper.hasKey(stack, COLOUR)?ItemNBTHelper.getInt(stack, COLOUR): DEFAULT_COLOUR;
	}
	@Override
	@SideOnly(Side.CLIENT)
	public void registerIcons(IIconRegister ir)
	{
		super.registerIcons(ir);
		overlay = ir.registerIcon("immersiveengineering:earmuffs_overlay");
	}
	@Override
	@SideOnly(Side.CLIENT)
	public boolean requiresMultipleRenderPasses()
	{
		return true;
	}
	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIconFromDamageForRenderPass(int meta, int pass)
	{
		return pass==0?icons[0]: overlay;
	}
	@Override
	@SideOnly(Side.CLIENT)
	public int getColorFromItemStack(ItemStack stack, int pass)
	{
		return pass==0?getColour(stack): 0xffffff;
	}
	@Override
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced)
	{
		list.add(EnumChatFormatting.GRAY+StatCollector.translateToLocal(Lib.DESC_INFO+"colour")+String.format("#%06X", getColour(stack)));
	}
	@Override
	public boolean isValidArmor(ItemStack stack, int armorType, Entity entity)
	{
		return armorType==AttachedItems.EARMUFFS.armorType;
	}

	/** @return what the volume of the affected sounds is multiplied with */
	public static float getVolume(ItemStack stack)
	{
		return ItemNBTHelper.hasKey(stack, VOLUME)?ItemNBTHelper.getFloat(stack, VOLUME): DEFAULT_VOLUME;
	}
	public static boolean isMuted(ItemStack stack, String category)
	{
		for(String affected : CATEGORIES)
			if(affected.equals(category))
				return !ItemNBTHelper.getTagCompound(stack, UNAFFECTED).getBoolean(category);
		return false;
	}

	@Override
	public boolean canConfigure(ItemStack stack)
	{
		return true;
	}
	@Override
	public ToolConfigBoolean[] getBooleanOptions(ItemStack stack)
	{
		ToolConfigBoolean[] options = new ToolConfigBoolean[CATEGORIES.length];
		for(int i = 0; i < options.length; i++)
			options[i] = new ToolConfigBoolean(CATEGORIES[i], 60+i/4*55, 32+10*(i%4), isMuted(stack, CATEGORIES[i]));
		return options;
	}
	@Override
	public ToolConfigFloat[] getFloatOptions(ItemStack stack)
	{
		return new ToolConfigFloat[]{new ToolConfigFloat("reductionValue", 60, 20, MAX_REDUCTION-getVolume(stack), 0, MAX_REDUCTION)};
	}
	@Override
	public void applyConfigOption(ItemStack stack, String key, Object value)
	{
		if(value instanceof Boolean)
		{
			NBTTagCompound unaffected = (NBTTagCompound)ItemNBTHelper.getTagCompound(stack, UNAFFECTED).copy();
			unaffected.setBoolean(key, !(Boolean)value);
			ItemNBTHelper.setTagCompound(stack, UNAFFECTED, unaffected);
		}
		else if(value instanceof Float)
			ItemNBTHelper.setFloat(stack, VOLUME, Math.max(0, MAX_REDUCTION-(Float)value));
	}
	@Override
	public String fomatConfigName(ItemStack stack, ToolConfig config)
	{
		return StatCollector.translateToLocal(Lib.GUI_CONFIG+(config instanceof ToolConfigFloat?"earmuffs.noisegate": "earmuffs.soundcategory."+config.name));
	}
	@Override
	public String fomatConfigDescription(ItemStack stack, ToolConfig config)
	{
		return null;
	}
}
