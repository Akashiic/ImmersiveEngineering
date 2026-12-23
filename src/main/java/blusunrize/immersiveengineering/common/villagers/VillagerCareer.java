package blusunrize.immersiveengineering.common.villagers;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import blusunrize.immersiveengineering.common.util.IELogger;
import io.netty.buffer.Unpooled;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.server.S3FPacketCustomPayload;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.MathHelper;
import net.minecraft.village.MerchantRecipe;
import net.minecraft.village.MerchantRecipeList;
import net.minecraft.world.World;

/** Levels, experience, stock and workplace of an engineer villager, as in later versions of the game */
public class VillagerCareer
{
	/** Implemented by villagers */
	public interface Holder
	{
		VillagerCareer ie$getCareer();

		void ie$setOffers(MerchantRecipeList offers);

		boolean ie$hasOffers();
	}

	/** The title that a trading window gets. The client translates it */
	public static final String TITLE = "immersiveengineering:villager/";
	private static final String TAG = "ImmersiveEngineeringCareer";
	private static final int[] EXPERIENCE = {0, 10, 70, 150, 250};
	private static final int OFFERS_PER_LEVEL = 2;
	private static final int UPDATE_DELAY = 40, REGENERATION_TIME = 200;
	private static final int DAY = 24000, MAX_RESTOCKS = 2, RESTOCK_DELAY = 2400;
	private static final int CHECK_INTERVAL = 100, WORK_INTERVAL = 300;
	private static final int CLAIM_RANGE = 4, WORK_RANGE = 16, SOUND_RANGE = 3;

	private final EntityVillager villager;
	private final Holder holder;
	private final List<VillagerOffer> offers = new ArrayList<VillagerOffer>();
	private final Set<Long> soldVeins = new HashSet<Long>();
	private int level = 1, experience;
	/** Ticks after a trade until the level rises */
	private int updateTimer;
	private int[] workplace;
	/** What this villager did before it found a workplace, -1 if it was always an engineer */
	private int formerProfession = -1;
	private long lastRestock, lastDay;
	private int restocks;

	public VillagerCareer(EntityVillager villager)
	{
		this.villager = villager;
		this.holder = (Holder)villager;
	}

	public String getTitle()
	{
		return TITLE+IEProfession.get(villager).getName()+"/"+level;
	}
	public int getLevel()
	{
		return level;
	}

	/* TRADES */

	/** Makes the first offers if there are none */
	public void initOffers()
	{
		if(offers.isEmpty())
			addOffers();
		updateList();
	}
	private void addOffers()
	{
		Random random = villager.getRNG();
		List<VillagerTrades.Listing> listings = new ArrayList<VillagerTrades.Listing>(VillagerTrades.get(IEProfession.get(villager), level));
		for(int added = 0; added < OFFERS_PER_LEVEL&&!listings.isEmpty(); )
		{
			VillagerOffer offer = listings.remove(random.nextInt(listings.size())).getOffer(villager, random);
			if(offer!=null)
			{
				offers.add(offer);
				added++;
			}
		}
	}
	@SuppressWarnings("unchecked")
	private void updateList()
	{
		MerchantRecipeList list = new MerchantRecipeList();
		for(VillagerOffer offer : offers)
			list.add(offer.toRecipe());
		holder.ie$setOffers(list);
	}

	/** @param list the current list of the villager */
	@SuppressWarnings("unchecked")
	public void onTrade(MerchantRecipe recipe, MerchantRecipeList list, EntityPlayer player)
	{
		int index = -1;
		for(int i = 0; i < list.size(); i++)
			if(list.get(i)==recipe)
				index = i;
		if(index < 0||index >= offers.size())
			return;
		VillagerOffer offer = offers.get(index);
		offer.uses++;
		experience += offer.experience;
		int orb = 3+villager.getRNG().nextInt(4);
		if(level < EXPERIENCE.length&&experience >= EXPERIENCE[level])
		{
			updateTimer = UPDATE_DELAY;
			orb += 5;
		}
		World world = villager.worldObj;
		world.spawnEntityInWorld(new EntityXPOrb(world, villager.posX, villager.posY+.5, villager.posZ, orb));
		if(offer.reroll!=null)
		{
			VillagerOffer next = offer.reroll.getOffer(villager, villager.getRNG());
			if(next!=null)
			{
				next.uses++;
				offers.set(index, next);
				list.set(index, next.toRecipe());
				sendOffers(player, list);
			}
		}
	}
	private void sendOffers(EntityPlayer player, MerchantRecipeList list)
	{
		if(!(player instanceof EntityPlayerMP)||((EntityPlayerMP)player).playerNetServerHandler==null)
			return;
		PacketBuffer buffer = new PacketBuffer(Unpooled.buffer());
		try
		{
			buffer.writeInt(player.openContainer.windowId);
			list.func_151391_a(buffer);
			((EntityPlayerMP)player).playerNetServerHandler.sendPacket(new S3FPacketCustomPayload("MC|TrList", buffer));
		} catch(IOException e)
		{
			IELogger.error("Could not send the new offers of a villager");
		} finally
		{
			buffer.release();
		}
	}

	boolean isVeinSold(int x, int z)
	{
		return soldVeins.contains(pack(x, z));
	}
	void addSoldVein(int x, int z)
	{
		soldVeins.add(pack(x, z));
	}
	private static long pack(int x, int z)
	{
		return (long)z<<32|x&0xffffffffL;
	}

	/* TIME */

	/** Called every tick for all villagers on the server */
	public void update()
	{
		if(villager.isChild())
			return;
		IEProfession profession = IEProfession.get(villager);
		int time = villager.ticksExisted+villager.getEntityId();
		if(profession!=null&&updateTimer > 0&&!villager.isTrading()&&--updateTimer==0)
		{
			if(level < EXPERIENCE.length&&experience >= EXPERIENCE[level])
			{
				level++;
				if(holder.ie$hasOffers())
				{
					addOffers();
					updateList();
				}
			}
			villager.addPotionEffect(new PotionEffect(Potion.regeneration.id, REGENERATION_TIME, 0));
		}
		if(time%CHECK_INTERVAL==0&&!villager.isTrading())
		{
			checkWorkplace(profession);
			profession = IEProfession.get(villager);
			if(profession!=null&&workplace!=null&&getDistanceSq() <= WORK_RANGE*WORK_RANGE)
				restockIfPossible();
		}
		if(time%WORK_INTERVAL==0&&profession!=null&&profession.workSound!=null&&workplace!=null&&villager.worldObj.isDaytime()&&getDistanceSq() <= SOUND_RANGE*SOUND_RANGE&&villager.getRNG().nextBoolean())
			villager.playSound(profession.workSound, 1, 1);
	}
	private double getDistanceSq()
	{
		return villager.getDistanceSq(workplace[0]+.5, workplace[1]+.5, workplace[2]+.5);
	}

	private void restockIfPossible()
	{
		boolean used = false;
		for(VillagerOffer offer : offers)
			used |= offer.uses > 0;
		if(!villager.worldObj.isDaytime())
			return;
		long now = villager.worldObj.getTotalWorldTime(), day = villager.worldObj.getWorldTime()/DAY;
		if(day!=lastDay)
		{
			lastDay = day;
			restocks = 0;
		}
		if(!used||restocks >= MAX_RESTOCKS||restocks > 0&&now < lastRestock+RESTOCK_DELAY)
			return;
		lastRestock = now;
		restocks++;
		for(VillagerOffer offer : offers)
			offer.restock();
		updateList();
	}

	private void checkWorkplace(IEProfession profession)
	{
		World world = villager.worldObj;
		if(workplace!=null)
		{
			int x = workplace[0], y = workplace[1], z = workplace[2];
			if(!world.blockExists(x, y, z)||profession!=null&&profession.isWorkstation(world, x, y, z))
				return;
			workplace = null;
			// those without experience give up
			if(profession!=null&&formerProfession >= 0&&experience==0&&level==1)
			{
				villager.setProfession(formerProfession);
				formerProfession = -1;
				offers.clear();
				holder.ie$setOffers(null);
				return;
			}
		}
		// others can not change once they have traded
		if(profession==null&&(holder.ie$hasOffers()||villager.getProfession() > 4))
			return;
		int xx = MathHelper.floor_double(villager.posX), yy = MathHelper.floor_double(villager.posY), zz = MathHelper.floor_double(villager.posZ);
		int range = profession==null?CLAIM_RANGE: WORK_RANGE;
		int[] best = null;
		int distance = Integer.MAX_VALUE;
		if(world.checkChunksExist(xx-range, yy-3, zz-range, xx+range, yy+3, zz+range))
			for(int y = yy-3; y <= yy+3; y++)
				for(int z = zz-range; z <= zz+range; z++)
					for(int x = xx-range; x <= xx+range; x++)
					{
						int d = (x-xx)*(x-xx)+(y-yy)*(y-yy)+(z-zz)*(z-zz);
						if(d >= distance)
							continue;
						IEProfession found = IEProfession.getByWorkstation(world, x, y, z);
						if(found!=null&&(profession==null||profession==found)&&!isClaimed(x, y, z))
						{
							distance = d;
							best = new int[]{x, y, z};
						}
					}
		if(best==null)
			return;
		workplace = best;
		if(profession==null)
		{
			formerProfession = villager.getProfession();
			villager.setProfession(IEProfession.getByWorkstation(world, best[0], best[1], best[2]).getId());
			world.setEntityState(villager, (byte)14);
		}
	}
	@SuppressWarnings("unchecked")
	private boolean isClaimed(int x, int y, int z)
	{
		int range = 48;
		for(EntityVillager other : (List<EntityVillager>)villager.worldObj.getEntitiesWithinAABB(EntityVillager.class, villager.boundingBox.expand(range, range, range)))
		{
			int[] place = ((Holder)other).ie$getCareer().workplace;
			if(other!=villager&&place!=null&&place[0]==x&&place[1]==y&&place[2]==z)
				return true;
		}
		return false;
	}

	/* DATA */

	public void write(NBTTagCompound entity)
	{
		if(IEProfession.get(villager)==null)
			return;
		NBTTagCompound nbt = new NBTTagCompound();
		nbt.setInteger("level", level);
		nbt.setInteger("xp", experience);
		nbt.setInteger("updateTimer", updateTimer);
		nbt.setInteger("formerProfession", formerProfession);
		nbt.setLong("lastRestock", lastRestock);
		nbt.setLong("lastDay", lastDay);
		nbt.setInteger("restocks", restocks);
		if(workplace!=null)
			nbt.setIntArray("workplace", workplace);
		NBTTagList list = new NBTTagList();
		for(VillagerOffer offer : offers)
			list.appendTag(offer.write());
		nbt.setTag("offers", list);
		int[] veins = new int[soldVeins.size()*2];
		int i = 0;
		for(long vein : soldVeins)
		{
			veins[i++] = (int)vein;
			veins[i++] = (int)(vein>>32);
		}
		nbt.setIntArray("soldVeins", veins);
		entity.setTag(TAG, nbt);
	}
	public void read(NBTTagCompound entity)
	{
		if(!entity.hasKey(TAG)||IEProfession.get(villager)==null)
			return;
		NBTTagCompound nbt = entity.getCompoundTag(TAG);
		level = MathHelper.clamp_int(nbt.getInteger("level"), 1, EXPERIENCE.length);
		experience = nbt.getInteger("xp");
		updateTimer = nbt.getInteger("updateTimer");
		formerProfession = nbt.getInteger("formerProfession");
		lastRestock = nbt.getLong("lastRestock");
		lastDay = nbt.getLong("lastDay");
		restocks = nbt.getInteger("restocks");
		workplace = nbt.hasKey("workplace")?nbt.getIntArray("workplace"): null;
		int[] veins = nbt.getIntArray("soldVeins");
		for(int i = 0; i+1 < veins.length; i += 2)
			addSoldVein(veins[i], veins[i+1]);
		offers.clear();
		NBTTagList list = nbt.getTagList("offers", 10);
		for(int i = 0; i < list.tagCount(); i++)
		{
			VillagerOffer offer = new VillagerOffer(list.getCompoundTagAt(i));
			if(offer.isValid())
				offers.add(offer);
		}
		if(!offers.isEmpty())
			updateList();
	}
}
