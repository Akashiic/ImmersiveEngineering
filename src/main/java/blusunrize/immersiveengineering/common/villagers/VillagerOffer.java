package blusunrize.immersiveengineering.common.villagers;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.village.MerchantRecipe;

/** An offer with the parts that the game does not know: experience, demand and the way it changes after a trade */
public class VillagerOffer
{
	private static final int DEFAULT_MAX_USES = 7;

	public final ItemStack cost, secondCost, result;
	public final int maxUses, experience;
	private final float priceMultiplier;
	/** How to make a new offer after each trade, or null if it stays the same */
	VillagerTrades.Reroll reroll;
	int uses;
	private int demand;

	public VillagerOffer(ItemStack cost, ItemStack secondCost, ItemStack result, int maxUses, int experience, float priceMultiplier)
	{
		this.cost = cost;
		this.secondCost = secondCost;
		this.result = result;
		this.maxUses = maxUses;
		this.experience = experience;
		this.priceMultiplier = priceMultiplier;
	}
	VillagerOffer(NBTTagCompound nbt)
	{
		this(ItemStack.loadItemStackFromNBT(nbt.getCompoundTag("buy")), nbt.hasKey("buyB")?ItemStack.loadItemStackFromNBT(nbt.getCompoundTag("buyB")): null,
				ItemStack.loadItemStackFromNBT(nbt.getCompoundTag("sell")), nbt.getInteger("maxUses"), nbt.getInteger("xp"), nbt.getFloat("priceMultiplier"));
		uses = nbt.getInteger("uses");
		demand = nbt.getInteger("demand");
		reroll = VillagerTrades.Reroll.get(nbt.getString("reroll"));
	}
	NBTTagCompound write()
	{
		NBTTagCompound nbt = new NBTTagCompound();
		nbt.setTag("buy", cost.writeToNBT(new NBTTagCompound()));
		if(secondCost!=null)
			nbt.setTag("buyB", secondCost.writeToNBT(new NBTTagCompound()));
		nbt.setTag("sell", result.writeToNBT(new NBTTagCompound()));
		nbt.setInteger("uses", uses);
		nbt.setInteger("maxUses", maxUses);
		nbt.setInteger("xp", experience);
		nbt.setFloat("priceMultiplier", priceMultiplier);
		nbt.setInteger("demand", demand);
		if(reroll!=null)
			nbt.setString("reroll", reroll.name());
		return nbt;
	}
	/** Items of removed mods can make an offer useless */
	boolean isValid()
	{
		return cost!=null&&result!=null;
	}

	/** Things that sell well get more expensive */
	void restock()
	{
		demand += uses-(maxUses-uses);
		uses = 0;
	}

	MerchantRecipe toRecipe()
	{
		ItemStack price = cost.copy();
		int extra = Math.max(0, MathHelper.floor_float(cost.stackSize*demand*priceMultiplier));
		price.stackSize = MathHelper.clamp_int(cost.stackSize+extra, 1, cost.getMaxStackSize());
		MerchantRecipe recipe = new MerchantRecipe(price, secondCost==null?null: secondCost.copy(), result.copy());
		recipe.func_82783_a(maxUses-DEFAULT_MAX_USES);
		for(int i = 0; i < uses; i++)
			recipe.incrementToolUses();
		return recipe;
	}
}
