package blusunrize.immersiveengineering.common.util;

import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;
import net.minecraft.util.AxisAlignedBB;
import java.lang.reflect.Field;
import java.util.UUID;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.potion.Potion;
import net.minecraft.util.ResourceLocation;
import blusunrize.immersiveengineering.api.IEApi;
import blusunrize.immersiveengineering.common.Config;

public class IEPotions
{
	public static Potion flammable;
	public static Potion slippery;
	public static Potion conductive;
	public static Potion sticky;
	/** Keeps endermen from teleporting */
	public static Potion stunned;
	/** On those who stand in concrete that has set */
	public static Potion concreteFeet;
	/** Blinded by a shield */
	public static Potion flashed;
	public static Potion incognito;

	public static void init()
	{
		long potionUUIDBase = 109406000905L;

		int potionID = getPotionID(24, "Flammable");
		flammable = new IEPotion(potionID, true,0x8f3f1f,0, false,0).setPotionName("immersiveengineering.potion.flammable");

		potionID = getPotionID(potionID, "Slippery");
		slippery = new IEPotion(potionID, true,0x171003,0, false,1).setPotionName("immersiveengineering.potion.slippery");

		potionID = getPotionID(potionID, "Conductive");
		conductive = new IEPotion(potionID, true,0x690000,0, false,2).setPotionName("immersiveengineering.potion.conductive");

		potionID = getPotionID(potionID, "Sticky");
		sticky = new IEPotion(potionID, true,0x9c6800,0, false,3).setPotionName("immersiveengineering.potion.sticky").func_111184_a(SharedMonsterAttributes.movementSpeed, new UUID(potionUUIDBase,01L).toString(), -0.2D, 2);

		IEApi.potions = new Potion[]{flammable,slippery,conductive,sticky};
	}

	/**
	 * The effects that nothing asks for before the game runs. Many mods have fixed ids for their effects and make them later than we do,
	 * so these wait for them and move away from any id that is taken by then.
	 */
	public static void postInit()
	{
		long potionUUIDBase = 109406000905L;

		int potionID = getFreePotionID(24, "Incognito");
		incognito = new IEPotion(potionID, false,0x624a98,0, false,7).setPotionName("effect.immersiveengineering.incognito").func_111184_a(SharedMonsterAttributes.knockbackResistance, new UUID(potionUUIDBase,02L).toString(), 1, 0);

		potionID = getFreePotionID(potionID, "Stunned");
		stunned = new IEPotion(potionID, true,0x624a98,0, false,4).setPotionName("effect.immersiveengineering.stunned");

		potionID = getFreePotionID(potionID, "Concrete Feet");
		concreteFeet = new IEPotion(potionID, true,0x624a98,0, false,5).setPotionName("effect.immersiveengineering.concrete_feet").func_111184_a(SharedMonsterAttributes.movementSpeed, new UUID(potionUUIDBase,03L).toString(), -2, 2);

		potionID = getFreePotionID(potionID, "Flashed");
		flashed = new IEPotion(potionID, true,0x624a98,0, false,6).setPotionName("effect.immersiveengineering.flashed").func_111184_a(SharedMonsterAttributes.movementSpeed, new UUID(potionUUIDBase,04L).toString(), -0.15, 2);
	}

	/** Until they leave the concrete */
	public static void applyConcreteFeet(World world, int x, int y, int z)
	{
		for(Object living : world.getEntitiesWithinAABB(EntityLivingBase.class, AxisAlignedBB.getBoundingBox(x, y, z, x+1, y+1, z+1)))
			((EntityLivingBase)living).addPotionEffect(new PotionEffect(concreteFeet.id, Integer.MAX_VALUE));
	}

	private static int getFreePotionID(int id, String name)
	{
		int potionID = getPotionID(id, name);
		if(Potion.potionTypes[potionID]==null)
			return potionID;
		Config.removePotionID(name);
		return getPotionID(id, name);
	}

	public static int getPotionID(int id, String name)
	{
		int potionID = Config.getPotionID(id, name);

		/* if the potion type array is full we need to extend it */
		if (Potion.potionTypes.length <= potionID)
			setPotionArrayLength(potionID + 1);

		return potionID;
	}

	public static void setPotionArrayLength(int length)
	{
		IELogger.info("Attempting to set PotionArray length to " + length);
		Potion[] potions = new Potion[length];
		for (int i = 0; i < Potion.potionTypes.length; i++)
			potions[i] = Potion.potionTypes[i];

		try
		{
			Field field = null;
			Field[] fields = Potion.class.getDeclaredFields();
			for (Field f : fields)
				if (f.getType().toString().equals("class [Lnet.minecraft.potion.Potion;"))
				{
					field = f;
					break;
				}

			field.setAccessible(true);
			Field modifiersField = Field.class.getDeclaredField("modifiers");
			modifiersField.setAccessible(true);
			modifiersField.setInt(field, field.getModifiers() & 0xFFFFFFEF);
			field.set(null, potions);
			//			IELogger.info("Variable "+Potion.potionTypes.length);
			//			IELogger.info("Reflection "+((Potion[])Potion.class.getFields()[0].get(null)).length);
		}
		catch (Exception e)
		{
			throw new RuntimeException(e);
		}
	}
	public static int getNextPotionId(int start)
	{
		if (Potion.potionTypes == null)
			return -2;
		if (start<0)
			start = 0;
		int max = Math.min(Potion.potionTypes.length, 256);
		while (start<max && (Potion.potionTypes[start] != null))
			start++;

		if (start>=256)
			return -1;
		return start;
	}

	public static class IEPotion extends Potion
	{
		static ResourceLocation tex = new ResourceLocation("immersiveengineering","textures/gui/potioneffects.png");
		final int tickrate;
		final boolean halfTickRateWIthAmplifier;
		public IEPotion(int id, boolean isBad, int colour, int tick, boolean halveTick, int icon)
		{
			super(id, isBad, colour);
			this.tickrate = tick;
			this.halfTickRateWIthAmplifier = halveTick;
			this.setIconIndex(icon%8, icon/8);
		}

		@Override
		public int getStatusIconIndex()
		{
			Minecraft.getMinecraft().getTextureManager().bindTexture(tex);
			return super.getStatusIconIndex();
		}
		@Override
		public boolean isReady(int duration, int amplifier)
		{
			if(tickrate<0)
				return false;
			int k = tickrate >> amplifier;
			return k>0 ? duration%k == 0 : true;
		}
		@Override
		public void performEffect(EntityLivingBase living, int amplifier)
		{
			if(this==IEPotions.slippery)
			{
				if(living.onGround)
					living.moveFlying(0,1, 0.005F);
				if(!living.worldObj.isRemote && living.getRNG().nextInt(300)==0 && living.getEquipmentInSlot(0)!=null)
				{
					EntityItem dropped = living.entityDropItem(living.getEquipmentInSlot(0).copy(), 1);
					dropped.delayBeforeCanPickup = 20;
					living.setCurrentItemOrArmor(0, null);
				}
			}
		}
	}
}
