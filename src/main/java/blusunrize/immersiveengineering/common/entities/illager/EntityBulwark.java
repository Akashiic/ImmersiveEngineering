package blusunrize.immersiveengineering.common.entities.illager;

import blusunrize.immersiveengineering.api.shader.ShaderRegistry;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.util.IEShaders;
import blusunrize.immersiveengineering.common.util.ModernSound;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/** Walks behind a shield in thick armour, and burns what is in front of it */
public class EntityBulwark extends EntityEngineerIllager
{
	private static final int ARMOUR = 17;
	private static final float TOUGHNESS = 4;
	private AIChemthrowerAttack attack;

	public EntityBulwark(World world)
	{
		super(world);
		setSize(.7f, 2.25f);
	}

	@Override
	protected void addAttack()
	{
		attack = new AIChemthrowerAttack(this, 18);
		tasks.addTask(3, attack);
	}
	@Override
	protected void applyEntityAttributes()
	{
		super.applyEntityAttributes();
		getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(.25);
	}
	@Override
	protected void equip()
	{
		setCurrentItemOrArmor(0, new ItemStack(IEContent.itemChemthrower));
	}
	@Override
	public ItemStack getShield()
	{
		return new ItemStack(IEContent.itemShield);
	}
	@Override
	public void disableShield()
	{
		attack.disableShield();
	}
	@Override
	public int getTotalArmorValue()
	{
		return ARMOUR;
	}
	/** Tough armour is not weakened as much by strong attacks */
	@Override
	protected float applyArmorCalculations(DamageSource source, float damage)
	{
		if(source.isUnblockable())
			return damage;
		float armour = MathHelper.clamp_float(ARMOUR-damage/(2+TOUGHNESS/4), ARMOUR*.2f, 20);
		return damage*(1-armour/25);
	}
	@Override
	public String getCanonicalName()
	{
		return "bulwark";
	}
	@Override
	protected String getLivingSound()
	{
		return ModernSound.VINDICATOR_AMBIENT.getName();
	}
	@Override
	protected String getDeathSound()
	{
		return ModernSound.VINDICATOR_DEATH.getName();
	}
	@Override
	protected void dropFewItems(boolean byPlayer, int looting)
	{
		if(!byPlayer)
			return;
		if(rand.nextBoolean())
			drop(new ItemStack(Items.emerald), addLooting(1+rand.nextInt(2), looting));
		else
			drop(ShaderRegistry.makeShaderBag(IEShaders.RARITY_MASTERWORK), rand.nextInt(2));
	}
}
