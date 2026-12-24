package blusunrize.immersiveengineering.common.blocks.wooden;

import java.util.HashSet;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.common.blocks.devices.ItemBlockDevice;
import blusunrize.immersiveengineering.common.util.IEPotions;
import blusunrize.immersiveengineering.common.util.network.MessageIncognitoSync;

/** An empty crate can be worn, and those who crouch under it are hard to notice */
public class ItemBlockCrate extends ItemBlockDevice
{
	private static final int CHEST = 1;
	private static final int HIDING_TICKS = 60;
	/** The players that nobody sees, by their entity ids. For the client. */
	public static final Set<Integer> HIDDEN_PLAYERS = new HashSet<Integer>();
	public ItemBlockCrate(Block block)
	{
		super(block);
		setMaxStackSize(1);
	}
	@Override
	public boolean isValidArmor(ItemStack stack, int armorType, Entity entity)
	{
		return armorType==CHEST && (!stack.hasTagCompound() || stack.getTagCompound().getTagList("inventory", 10).tagCount()==0);
	}
	@Override
	public void onArmorTick(World world, EntityPlayer player, ItemStack stack)
	{
		if(world.isRemote || !player.isSneaking() || isMoving(player))
			return;
		PotionEffect effect = player.getActivePotionEffect(IEPotions.incognito);
		if(effect==null)
			hide(player, HIDING_TICKS, 0);
		else if(effect.getAmplifier()<1 && effect.getDuration()<20)
		{
			hide(player, Integer.MAX_VALUE, 1);
			ImmersiveEngineering.packetHandler.sendToAll(new MessageIncognitoSync(player.getEntityId(), true));
		}
	}
	private static void hide(EntityPlayer player, int ticks, int amplifier)
	{
		player.addPotionEffect(new PotionEffect(IEPotions.incognito.id, ticks, amplifier, true));
	}
	private static boolean isMoving(EntityPlayer player)
	{
		return player.posX!=player.lastTickPosX || player.posZ!=player.lastTickPosZ;
	}
	/** To be called every tick */
	public static void updateHiding(EntityPlayer player)
	{
		PotionEffect effect = player.getActivePotionEffect(IEPotions.incognito);
		if(effect==null)
			return;
		ItemStack chest = player.getCurrentArmor(2);
		if(!player.isSneaking() || isMoving(player) || chest==null || !(chest.getItem() instanceof ItemBlockCrate))
		{
			player.removePotionEffect(IEPotions.incognito.id);
			ImmersiveEngineering.packetHandler.sendToAll(new MessageIncognitoSync(player.getEntityId(), false));
			return;
		}
		//No bubbles around the crate
		if(player.getActivePotionEffects().size()==1)
			player.getDataWatcher().updateObject(7, 0);
		if(player.ticksExisted%10==0)
			for(Object o : player.worldObj.getEntitiesWithinAABB(EntityCreature.class, player.boundingBox.expand(32, 16, 32)))
				if(((EntityCreature)o).getEntityToAttack()==player && !canNotice((EntityCreature)o, player))
					((EntityCreature)o).setTarget(null);
	}
	public static boolean isHidden(EntityPlayer player)
	{
		PotionEffect effect = player.getActivePotionEffect(IEPotions.incognito);
		return effect!=null && effect.getAmplifier()>0;
	}
	/** @return whether a mob sees the player, or their crate */
	public static boolean canNotice(EntityLivingBase mob, EntityPlayer player)
	{
		if(player.getActivePotionEffect(IEPotions.incognito)==null)
			return true;
		IAttributeInstance range = mob.getEntityAttribute(SharedMonsterAttributes.followRange);
		double distance = (range==null?16: range.getAttributeValue())*.125;
		return !isHidden(player) && mob.getDistanceSqToEntity(player)<=distance*distance;
	}
}
