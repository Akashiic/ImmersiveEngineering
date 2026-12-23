package blusunrize.immersiveengineering.common.items;

import blusunrize.immersiveengineering.api.tool.IConfigurableTool;
import blusunrize.immersiveengineering.api.tool.IElectricEquipment;
import blusunrize.immersiveengineering.common.entities.EntityFluorescentTube;
import blusunrize.immersiveengineering.common.util.ItemNBTHelper;
import blusunrize.immersiveengineering.common.util.Lib;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.List;
import java.util.Map;

/** Shines near a Tesla coil */
public class ItemFluorescentTube extends ItemIEBase implements IConfigurableTool, IElectricEquipment
{
	public static final int LIT_TIME = 35;
	private static final String COLOUR = "colour";
	private static final String STRENGTH = "litStrength";
	private static final String TIME = "litTime";
	private static final String[] CHANNELS = {"red", "green", "blue"};

	public ItemFluorescentTube()
	{
		super("fluorescentTube", 1);
	}

	public static int getColour(ItemStack stack)
	{
		return ItemNBTHelper.hasKey(stack, COLOUR)?ItemNBTHelper.getInt(stack, COLOUR): 0xffffff;
	}
	public static void setColour(ItemStack stack, int colour)
	{
		ItemNBTHelper.setInt(stack, COLOUR, colour);
	}
	/** @return how bright the tube shines, or 0 if it doesn't */
	public static float getLitStrength(ItemStack stack)
	{
		return ItemNBTHelper.getFloat(stack, STRENGTH);
	}
	public static boolean isLit(ItemStack stack)
	{
		return ItemNBTHelper.hasKey(stack, TIME);
	}
	public static void setLit(ItemStack stack, float strength)
	{
		ItemNBTHelper.setFloat(stack, STRENGTH, Math.max(0, Math.min(1, strength)));
		ItemNBTHelper.setInt(stack, TIME, LIT_TIME);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public boolean isFull3D()
	{
		return true;
	}
	@Override
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced)
	{
		list.add(EnumChatFormatting.GRAY+StatCollector.translateToLocal(Lib.DESC_INFO+"colour")+String.format("#%06X", getColour(stack)));
	}
	@Override
	public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ)
	{
		if(side!=1)
			return false;
		if(!world.isRemote)
		{
			Vec3 look = player.getLookVec();
			EntityFluorescentTube tube = new EntityFluorescentTube(world, getColour(stack), (float)Math.toDegrees(Math.atan2(look.xCoord, look.zCoord)));
			tube.setPosition(x+hitX, y+hitY+1.5, z+hitZ);
			world.spawnEntityInWorld(tube);
			if(!player.capabilities.isCreativeMode)
				stack.stackSize--;
		}
		return true;
	}

	@Override
	public void onStrike(ItemStack equipped, int slot, EntityLivingBase owner, Map<String, Object> cache, DamageSource source, ElectricSource electricSource)
	{
		setLit(equipped, electricSource.level);
	}
	@Override
	public void onUpdate(ItemStack stack, World world, Entity entity, int slot, boolean isHeld)
	{
		if(world.isRemote||!isLit(stack))
			return;
		int time = ItemNBTHelper.getInt(stack, TIME);
		if(time > 1)
			ItemNBTHelper.setInt(stack, TIME, time-1);
		else
		{
			ItemNBTHelper.remove(stack, TIME);
			ItemNBTHelper.remove(stack, STRENGTH);
		}
	}

	@Override
	public boolean canConfigure(ItemStack stack)
	{
		return true;
	}
	@Override
	public ToolConfigBoolean[] getBooleanOptions(ItemStack stack)
	{
		return new ToolConfigBoolean[0];
	}
	@Override
	public ToolConfigFloat[] getFloatOptions(ItemStack stack)
	{
		ToolConfigFloat[] options = new ToolConfigFloat[3];
		for(int i = 0; i < 3; i++)
			options[i] = new ToolConfigFloat(CHANNELS[i], 60, 20+20*i, (getColour(stack)>>16-8*i&255)/255f);
		return options;
	}
	@Override
	public void applyConfigOption(ItemStack stack, String key, Object value)
	{
		for(int i = 0; i < 3; i++)
			if(CHANNELS[i].equals(key)&&value instanceof Float)
			{
				int shift = 16-8*i;
				setColour(stack, getColour(stack)&~(255<<shift)|Math.max(0, Math.min(255, Math.round((Float)value*255)))<<shift);
			}
	}
	@Override
	public String fomatConfigName(ItemStack stack, ToolConfig config)
	{
		return config.name;
	}
	@Override
	public String fomatConfigDescription(ItemStack stack, ToolConfig config)
	{
		return config.name;
	}
}
