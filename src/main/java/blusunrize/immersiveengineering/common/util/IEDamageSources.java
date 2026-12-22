package blusunrize.immersiveengineering.common.util;

import blusunrize.immersiveengineering.api.wires.utils.IElectricDamageSource;
import blusunrize.immersiveengineering.api.tool.IElectricEquipment.ElectricSource;
import blusunrize.immersiveengineering.api.tool.IElectricEquipment;
import com.emoniph.witchery.util.EntityDamageSourceIndirectSilver;

import blusunrize.immersiveengineering.common.entities.EntityRailgunShot;
import blusunrize.immersiveengineering.common.entities.EntityRevolvershot;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSource;
import net.minecraft.util.EntityDamageSourceIndirect;

public class IEDamageSources
{
	public static class IEDamageSource_Indirect extends EntityDamageSourceIndirect
	{
		public IEDamageSource_Indirect(String tag, Entity shot, Entity shooter)
		{
			super(tag, shot, shooter);
		}
	}
	public static class IEDamageSource_Direct extends EntityDamageSource
	{
		public IEDamageSource_Direct(String tag, Entity attacker)
		{
			super(tag, attacker);
		}
	}
	public static class IEDamageSource extends DamageSource
	{
		public IEDamageSource(String tag)
		{
			super(tag);
		}
	}

	public static DamageSource causeCasullDamage(EntityRevolvershot shot, Entity shooter)
	{
		return new IEDamageSource_Indirect(Lib.DMG_RevolverCasull, shot, shooter).setProjectile();
	}
	public static DamageSource causePiercingDamage(EntityRevolvershot shot, Entity shooter)
	{
		return new IEDamageSource_Indirect(Lib.DMG_RevolverAP, shot, shooter).setProjectile().setDamageBypassesArmor();
	}
	public static DamageSource causeBuckshotDamage(EntityRevolvershot shot, Entity shooter)
	{
		return new IEDamageSource_Indirect(Lib.DMG_RevolverBuck, shot, shooter).setProjectile();
	}
	public static DamageSource causeDragonsbreathDamage(EntityRevolvershot shot, Entity shooter)
	{
		return new IEDamageSource_Indirect(Lib.DMG_RevolverDragon, shot, shooter).setProjectile().setFireDamage();
	}
	public static DamageSource causeHomingDamage(EntityRevolvershot shot, Entity shooter)
	{
		return new IEDamageSource_Indirect(Lib.DMG_RevolverHoming, shot, shooter).setProjectile();
	}
	public static DamageSource causeWolfpackDamage(EntityRevolvershot shot, Entity shooter)
	{
		return new IEDamageSource_Indirect(Lib.DMG_RevolverWolfpack, shot, shooter).setProjectile();
	}
	public static DamageSource causeSilverDamage(EntityRevolvershot shot, Entity shooter)
	{
		EntityDamageSourceIndirectSilver silver = new EntityDamageSourceIndirectSilver(shot, shooter);
		silver.setProjectile();
		silver.damageType = Lib.DMG_RevolverSilver;
		return silver;
	}
	public static DamageSource causePotionDamage(EntityRevolvershot shot, EntityLivingBase shooter)
	{
		return new IEDamageSource_Indirect(Lib.DMG_RevolverPotion, shot, shooter).setProjectile();
	}

	public static DamageSource causeAcidDamage()
	{
		return new IEDamageSource(Lib.DMG_Acid);
	}

	public static DamageSource causeRazorWireDamage()
	{
		return new IEDamageSource(Lib.DMG_RazorWire);
	}
	public static DamageSource causeRazorShockDamage()
	{
		return new IEDamageSource(Lib.DMG_RazorShock).setDamageBypassesArmor();
	}

	/** Can be weakened or stopped by what a creature wears */
	public static class ElectricDamageSource extends IEDamageSource implements IElectricDamageSource
	{
		public final ElectricSource source;
		public float dmg;

		public ElectricDamageSource(String tag, ElectricSource source, float amount)
		{
			super(tag);
			this.source = source;
			this.dmg = amount;
			setDamageBypassesArmor();
		}

		@Override
		public boolean apply(Entity entity)
		{
			if(entity instanceof EntityLivingBase)
				IElectricEquipment.applyToEntity((EntityLivingBase)entity, this, source);
			if(dmg>0)
				entity.attackEntityFrom(this, dmg);
			return dmg>0;
		}
		@Override
		public float getDamage()
		{
			return dmg;
		}
	}
	private static final ElectricSource TESLA_LOW = new ElectricSource(.25f);
	private static final ElectricSource TESLA_HIGH = new ElectricSource(2);

	public static ElectricDamageSource causeWireDamage(float amount, ElectricSource source)
	{
		return new ElectricDamageSource(Lib.DMG_WireShock, source, amount);
	}
	public static ElectricDamageSource causeTeslaDamage(float amount, boolean lowPower)
	{
		return new ElectricDamageSource(Lib.DMG_Tesla, lowPower?TESLA_LOW: TESLA_HIGH, amount);
	}
	public static DamageSource causeTeslaPrimaryDamage()
	{
		return new IEDamageSource(Lib.DMG_TeslaPrimary).setDamageBypassesArmor();
	}

	public static DamageSource causeSawmillDamage()
	{
		return new IEDamageSource(Lib.DMG_Sawmill);
	}
	public static DamageSource causeCrusherDamage()
	{
		return new IEDamageSource(Lib.DMG_Crusher);
	}
	
	public static DamageSource causeRailgunDamage(EntityRailgunShot shot, Entity shooter)
	{
		return new IEDamageSource_Indirect(Lib.DMG_Railgun, shot, shooter).setProjectile().setDamageBypassesArmor();
	}
}