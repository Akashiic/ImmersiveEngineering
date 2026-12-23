package blusunrize.immersiveengineering.common.entities.illager;

import blusunrize.immersiveengineering.api.tool.BulletHandler;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.items.ItemRevolverPart;
import blusunrize.immersiveengineering.common.items.RevolverPerk;
import blusunrize.immersiveengineering.common.items.bullets.IEBullets;
import blusunrize.immersiveengineering.common.util.ModernSound;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

/** Shoots with a revolver, and hides behind a shield to load it again */
public class EntityCommando extends EntityEngineerIllager
{
	private static final String AMMO = "revolverAmmo";
	private AIRevolverAttack attack;
	private ItemStack revolverAmmo;

	public EntityCommando(World world)
	{
		super(world);
	}

	@Override
	protected void addAttack()
	{
		attack = new AIRevolverAttack(this, 18, 4);
		tasks.addTask(3, attack);
	}
	@Override
	protected void equip()
	{
		setCurrentItemOrArmor(0, new ItemStack(IEContent.itemRevolver));
		float chance = rand.nextFloat();
		revolverAmmo = BulletHandler.getBulletStack(chance < .02f?IEBullets.FIREWORK: chance < .12f?IEBullets.DRAGONS_BREATH: IEBullets.CASULL);
	}
	public ItemStack getRevolverAmmo()
	{
		if(revolverAmmo==null)
			revolverAmmo = BulletHandler.getBulletStack(IEBullets.CASULL);
		return revolverAmmo;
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
	public void applyRaidBuffs()
	{
		attack.setMaxBullets(8);
	}
	@Override
	public String getCanonicalName()
	{
		return "commando";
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
	public void writeEntityToNBT(NBTTagCompound nbt)
	{
		super.writeEntityToNBT(nbt);
		if(revolverAmmo!=null)
			nbt.setTag(AMMO, revolverAmmo.writeToNBT(new NBTTagCompound()));
	}
	@Override
	public void readEntityFromNBT(NBTTagCompound nbt)
	{
		super.readEntityFromNBT(nbt);
		revolverAmmo = ItemStack.loadItemStackFromNBT(nbt.getCompoundTag(AMMO));
	}
	@Override
	protected void dropFewItems(boolean byPlayer, int looting)
	{
		if(!byPlayer)
			return;
		int[] parts = {ItemRevolverPart.BARREL, ItemRevolverPart.DRUM, ItemRevolverPart.HAMMER};
		ItemStack part = new ItemStack(IEContent.itemRevolverPart, 1, parts[rand.nextInt(parts.length)]);
		RevolverPerk.write(part, RevolverPerk.generatePerkSet(rand, 0));
		drop(part, rand.nextInt(2));
	}
}
