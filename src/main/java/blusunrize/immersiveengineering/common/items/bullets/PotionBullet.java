package blusunrize.immersiveengineering.common.items.bullets;

import blusunrize.immersiveengineering.api.tool.BulletHandler.DamagingBullet;
import blusunrize.immersiveengineering.common.fluids.FluidPotion;
import blusunrize.immersiveengineering.common.util.IEDamageSources;
import blusunrize.immersiveengineering.common.util.ItemNBTHelper;
import blusunrize.immersiveengineering.common.util.compat.EtFuturumHelper;
import com.google.common.collect.HashMultimap;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.potion.PotionHelper;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

/** Carries a potion: it works on what was hit, on everything around or as a cloud, depending on the bottle it came in */
public class PotionBullet extends DamagingBullet
{
	private static final String POTION = "potion";

	public PotionBullet()
	{
		super((shot, shooter, hit) -> IEDamageSources.causePotionDamage(shot, shooter), IEBullets.damage("Potion"), IEBullets.CASING);
	}

	/** @return the bottle that was filled in, or null */
	public static ItemStack getPotion(ItemStack cartridge)
	{
		ItemStack potion = cartridge!=null&&ItemNBTHelper.hasKey(cartridge, POTION)?ItemNBTHelper.getItemStack(cartridge, POTION): null;
		return potion!=null&&potion.getItem() instanceof ItemPotion?potion: null;
	}
	public static void setPotion(ItemStack cartridge, ItemStack potion)
	{
		ItemStack one = potion.copy();
		one.stackSize = 1;
		ItemNBTHelper.setItemStack(cartridge, POTION, one);
	}
	@SuppressWarnings("unchecked")
	private static List<PotionEffect> getEffects(ItemStack cartridge)
	{
		ItemStack potion = getPotion(cartridge);
		List<PotionEffect> effects = potion==null?null: ((ItemPotion)potion.getItem()).getEffects(potion);
		return effects==null?Collections.<PotionEffect>emptyList(): effects;
	}

	@Override
	public String getTranslationKey(ItemStack cartridge, String baseName)
	{
		ItemStack potion = getPotion(cartridge);
		if(potion==null||getEffects(cartridge).isEmpty())
			return baseName;
		if(EtFuturumHelper.isLingeringPotion(potion))
			return baseName+".linger";
		return ItemPotion.isSplash(potion.getItemDamage())?baseName+".splash": baseName;
	}

	@Override
	@SuppressWarnings("unchecked")
	public void onHitTarget(World world, MovingObjectPosition target, Entity shooter, Entity projectile, boolean headshot, ItemStack cartridge)
	{
		super.onHitTarget(world, target, shooter, projectile, headshot, cartridge);
		List<PotionEffect> effects = getEffects(cartridge);
		if(world.isRemote||effects.isEmpty())
			return;
		ItemStack potion = getPotion(cartridge);
		EntityLivingBase thrower = shooter instanceof EntityLivingBase?(EntityLivingBase)shooter: null;
		if(EtFuturumHelper.isLingeringPotion(potion))
			EtFuturumHelper.createLingeringPotionEffect(world, projectile.posX, projectile.posY, projectile.posZ, potion, thrower);
		else if(ItemPotion.isSplash(potion.getItemDamage()))
		{
			for(EntityLivingBase living : (List<EntityLivingBase>)world.getEntitiesWithinAABB(EntityLivingBase.class, projectile.boundingBox.expand(4, 2, 4)))
			{
				double distance = projectile.getDistanceSqToEntity(living);
				if(distance>=16)
					continue;
				double strength = living==target.entityHit?1: 1-Math.sqrt(distance)/4;
				for(PotionEffect effect : effects)
				{
					Potion type = Potion.potionTypes[effect.getPotionID()];
					if(type.isInstant())
						type.affectEntity(thrower, living, effect.getAmplifier(), strength);
					else
					{
						int duration = (int)(strength*effect.getDuration()+.5);
						if(duration>20)
							living.addPotionEffect(new PotionEffect(effect.getPotionID(), duration, effect.getAmplifier()));
					}
				}
			}
		}
		else if(target.entityHit instanceof EntityLivingBase)
			for(PotionEffect effect : effects)
				((EntityLivingBase)target.entityHit).addPotionEffect(effect.getDuration()<1?new PotionEffect(effect.getPotionID(), 1): new PotionEffect(effect));
		world.playAuxSFX(2002, MathHelper.floor_double(projectile.posX), MathHelper.floor_double(projectile.posY), MathHelper.floor_double(projectile.posZ), potion.getItemDamage());
	}

	@Override
	public int getColour(ItemStack cartridge, int layer)
	{
		if(layer!=1)
			return 0xffffff;
		ItemStack potion = getPotion(cartridge);
		return PotionHelper.calcPotionLiquidColor(FluidPotion.getEffects(potion!=null?potion.getItemDamage(): 0));
	}

	@Override
	@SuppressWarnings({"unchecked", "rawtypes"})
	public void addTooltip(ItemStack cartridge, EntityPlayer player, List<String> list, boolean advanced)
	{
		if(getPotion(cartridge)==null)
			return;
		List effects = getEffects(cartridge);
		HashMultimap hashmultimap = HashMultimap.create();
		Iterator iterator1;
		if(effects != null && !effects.isEmpty())
		{
			iterator1 = effects.iterator();
			while(iterator1.hasNext())
			{
				PotionEffect potioneffect = (PotionEffect)iterator1.next();
				String s1 = StatCollector.translateToLocal(potioneffect.getEffectName()).trim();
				Potion potion = Potion.potionTypes[potioneffect.getPotionID()];
				Map map = potion.func_111186_k();

				if(map!=null && map.size()>0)
				{
					Iterator iterator = map.entrySet().iterator();
					while (iterator.hasNext())
					{
						Entry entry = (Entry)iterator.next();
						AttributeModifier attributemodifier = (AttributeModifier)entry.getValue();
						AttributeModifier attributemodifier1 = new AttributeModifier(attributemodifier.getName(), potion.func_111183_a(potioneffect.getAmplifier(), attributemodifier), attributemodifier.getOperation());
						hashmultimap.put(((IAttribute)entry.getKey()).getAttributeUnlocalizedName(), attributemodifier1);
					}
				}

				if (potioneffect.getAmplifier()>0)
					s1 = s1 + " " + StatCollector.translateToLocal("potion.potency." + potioneffect.getAmplifier()).trim();
				if (potioneffect.getDuration()>20)
					s1 = s1 + " (" + Potion.getDurationString(potioneffect) + ")";
				if (potion.isBadEffect())
					list.add(EnumChatFormatting.RED + s1);
				else
					list.add(EnumChatFormatting.GRAY + s1);
			}
		}
		else
		{
			String s = StatCollector.translateToLocal("potion.empty").trim();
			list.add(EnumChatFormatting.GRAY + s);
		}
		if(!hashmultimap.isEmpty())
		{
			list.add("");
			list.add(EnumChatFormatting.DARK_PURPLE + StatCollector.translateToLocal("potion.effects.whenDrank"));
			iterator1 = hashmultimap.entries().iterator();

			while(iterator1.hasNext())
			{
				Entry entry1 = (Entry)iterator1.next();
				AttributeModifier attributemodifier2 = (AttributeModifier)entry1.getValue();
				double d0 = attributemodifier2.getAmount();
				double d1;

				if(attributemodifier2.getOperation()!=1 && attributemodifier2.getOperation()!=2)
					d1 = attributemodifier2.getAmount();
				else
					d1 = attributemodifier2.getAmount() * 100.0D;

				if (d0>0.0D)
					list.add(EnumChatFormatting.BLUE + StatCollector.translateToLocalFormatted("attribute.modifier.plus." + attributemodifier2.getOperation(), new Object[] {ItemStack.field_111284_a.format(d1), StatCollector.translateToLocal("attribute.name." + (String)entry1.getKey())}));
				else if(d0<0.0D)
				{
					d1 *= -1.0D;
					list.add(EnumChatFormatting.RED + StatCollector.translateToLocalFormatted("attribute.modifier.take." + attributemodifier2.getOperation(), new Object[] {ItemStack.field_111284_a.format(d1), StatCollector.translateToLocal("attribute.name." + (String)entry1.getKey())}));
				}
			}
		}

	}
}
