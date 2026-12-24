package blusunrize.immersiveengineering.common.entities.illager;

import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.util.ModernSound;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

/** Shoots steel rods with a railgun */
public class EntityFusilier extends EntityEngineerIllager
{
	/** The meta of the steel rod */
	static final int STEEL_ROD = 15;

	public EntityFusilier(World world)
	{
		super(world);
	}

	@Override
	protected void addAttack()
	{
		tasks.addTask(3, new AIRailgunAttack(this, 1, 8));
	}
	@Override
	protected void equip()
	{
		setCurrentItemOrArmor(0, new ItemStack(IEContent.itemRailgun));
		setCurrentItemOrArmor(3, new ItemStack(IEContent.itemPowerpack));
	}
	@Override
	public void applyRaidBuffs()
	{
		ItemStack railgun = new ItemStack(IEContent.itemRailgun);
		NBTTagCompound nbt = new NBTTagCompound(), upgrades = new NBTTagCompound();
		upgrades.setFloat("speed", 1);
		nbt.setTag("upgrades", upgrades);
		railgun.setTagCompound(nbt);
		setCurrentItemOrArmor(0, railgun);
	}
	@Override
	public String getCanonicalName()
	{
		return "fusilier";
	}
	@Override
	protected String getLivingSound()
	{
		return ModernSound.PILLAGER_AMBIENT.getName();
	}
	@Override
	protected String getDeathSound()
	{
		return ModernSound.PILLAGER_DEATH.getName();
	}
	@Override
	protected void dropFewItems(boolean byPlayer, int looting)
	{
		if(!byPlayer)
			return;
		if(rand.nextBoolean())
			drop(new ItemStack(Items.emerald), addLooting(rand.nextInt(2), looting));
		else
			drop(new ItemStack(IEContent.itemMaterial, 1, STEEL_ROD), 1+rand.nextInt(4));
	}
}
