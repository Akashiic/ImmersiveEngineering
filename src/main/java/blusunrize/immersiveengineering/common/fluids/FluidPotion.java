package blusunrize.immersiveengineering.common.fluids;

import java.util.Collections;
import java.util.List;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.potion.PotionHelper;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidContainerRegistry;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import blusunrize.immersiveengineering.api.tool.ChemthrowerHandler;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.items.ItemPotionBucket;

/** Any potion as a fluid. Which one it is, is told by the damage of its bottle, which is written to the tag. */
public class FluidPotion extends Fluid
{
	private static final String KEY = "Potion";

	public FluidPotion()
	{
		super("immersiveengineering_potion");
		this.setDensity(1300);
	}

	/** @param potion the damage of the bottle */
	public static FluidStack getStack(int potion, int amount)
	{
		if(potion==0)
			return new FluidStack(FluidRegistry.WATER, amount);
		FluidStack stack = new FluidStack(IEContent.fluidPotion, amount);
		stack.tag = new NBTTagCompound();
		stack.tag.setInteger(KEY, potion);
		return stack;
	}
	public static boolean isPotion(FluidStack stack)
	{
		return stack!=null&&stack.getFluid() instanceof FluidPotion;
	}
	/** @return the damage of the bottle */
	public static int getPotion(FluidStack stack)
	{
		return stack.tag==null?0: stack.tag.getInteger(KEY);
	}
	/** @return the same potion in a bottle to drink */
	public static int getDrinkable(int potion)
	{
		return ItemPotion.isSplash(potion)?potion&~0x4000|0x2000: potion;
	}
	@SuppressWarnings("unchecked")
	public static List<PotionEffect> getEffects(int potion)
	{
		List<PotionEffect> effects = Items.potionitem.getEffects(potion);
		return effects==null?Collections.<PotionEffect>emptyList(): effects;
	}
	public static String getName(int potion)
	{
		return new ItemStack(Items.potionitem, 1, potion).getDisplayName();
	}

	@Override
	public int getColor(FluidStack stack)
	{
		return PotionHelper.calcPotionLiquidColor(getEffects(getPotion(stack)));
	}
	@Override
	public String getLocalizedName(FluidStack stack)
	{
		return stack==null||stack.tag==null?StatCollector.translateToLocal("fluid_type.immersiveengineering.potion"): getName(getPotion(stack));
	}

	public static void addTooltip(int potion, List<String> tooltip)
	{
		List<PotionEffect> effects = getEffects(potion);
		if(effects.isEmpty())
			tooltip.add(EnumChatFormatting.GRAY+StatCollector.translateToLocal("potion.empty").trim());
		for(PotionEffect effect : effects)
		{
			String text = StatCollector.translateToLocal(effect.getEffectName()).trim();
			if(effect.getAmplifier()>0)
				text += " "+StatCollector.translateToLocal("potion.potency."+effect.getAmplifier()).trim();
			if(effect.getDuration()>20)
				text += " ("+Potion.getDurationString(effect)+")";
			tooltip.add((Potion.potionTypes[effect.getPotionID()].isBadEffect()?EnumChatFormatting.RED: EnumChatFormatting.GRAY)+text);
		}
	}

	/** Buckets can not go into the registry of Forge, which does not look at tags
	 * @return the bucket with the potion, or null if the container is not empty or there is not enough */
	public static ItemStack fillBucket(FluidStack stack, ItemStack container)
	{
		if(!isPotion(stack)||stack.amount<FluidContainerRegistry.BUCKET_VOLUME||container==null||container.getItem()!=Items.bucket)
			return null;
		return ItemPotionBucket.getStack(getPotion(stack));
	}

	/** What the chemical thrower does with it */
	public static class ChemthrowerEffect extends ChemthrowerHandler.ChemthrowerEffect
	{
		@Override
		public void applyToEntity(EntityLivingBase target, EntityPlayer shooter, ItemStack thrower, FluidStack fluid)
		{
			for(PotionEffect effect : getEffects(getPotion(fluid)))
			{
				Potion potion = Potion.potionTypes[effect.getPotionID()];
				if(potion.isInstant())
					potion.affectEntity(shooter, target, effect.getAmplifier(), 1);
				else
					target.addPotionEffect(new PotionEffect(effect.getPotionID(), (int)Math.ceil(effect.getDuration()*.05), effect.getAmplifier()));
			}
		}
		@Override
		public void applyToEntity(EntityLivingBase target, EntityPlayer shooter, ItemStack thrower, Fluid fluid)
		{
		}
		@Override
		public void applyToBlock(World world, MovingObjectPosition mop, EntityPlayer shooter, ItemStack thrower, Fluid fluid)
		{
		}
	}
}
