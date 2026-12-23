package blusunrize.immersiveengineering.common.crafting;

import blusunrize.immersiveengineering.common.items.bullets.PotionBullet;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.potion.PotionHelper;
import blusunrize.immersiveengineering.api.crafting.BottlingMachineRecipe;
import blusunrize.immersiveengineering.api.crafting.MixerRecipe;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.fluids.FluidPotion;
import blusunrize.immersiveengineering.common.items.ItemBullet;
import blusunrize.immersiveengineering.common.util.IELogger;
import blusunrize.immersiveengineering.common.util.ItemNBTHelper;

/** What the brewing stand can do, for the mixer and the bottling machine */
public class PotionRecipes
{
	private static final int ENERGY = 6400;
	private static final int BUCKET = 1000;
	private static final int BOTTLE = 250;
	private static final int AWKWARD = 16;
	private static final Set<Integer> drinkable = new LinkedHashSet<Integer>();

	/** @return all potions that can be made, as the damage of their bottles, but for water */
	public static Set<Integer> getDrinkable()
	{
		return Collections.unmodifiableSet(drinkable);
	}

	/** Has to come after all items are registered */
	public static void register()
	{
		List<ItemStack> reagents = getReagents();
		List<Integer> open = new ArrayList<Integer>(Collections.singletonList(0));
		for(int i=0; i<open.size(); i++)
		{
			int input = open.get(i);
			for(ItemStack reagent : reagents)
			{
				int output = brew(input, reagent);
				if(output==input||ItemPotion.isSplash(output))
					continue;
				if(!open.contains(output))
				{
					open.add(output);
					drinkable.add(output);
				}
				addMixing(output, input, reagent);
				int splash = getSplash(output);
				if(splash!=output&&input!=0&&getSplash(input)!=input)
					addMixing(splash, getSplash(input), reagent);
			}
		}
		addBottling(0, new ItemStack(Items.potionitem));
		for(int potion : drinkable)
		{
			addBottling(potion, new ItemStack(Items.potionitem, 1, potion));
			int splash = getSplash(potion);
			if(splash!=potion)
			{
				addMixing(splash, potion, new ItemStack(Items.gunpowder));
				addBottling(splash, new ItemStack(Items.potionitem, 1, splash));
			}
			ItemStack bullet = new ItemStack(IEContent.itemBullet, 1, ItemBullet.POTION);
			ItemStack filled = bullet.copy();
			PotionBullet.setPotion(filled, new ItemStack(Items.potionitem, 1, potion));
			BottlingMachineRecipe.addRecipe(filled, bullet, FluidPotion.getStack(potion, BOTTLE));
		}
		IELogger.info("Found "+drinkable.size()+" potions for the mixer");
	}
	private static void addMixing(int output, int input, ItemStack reagent)
	{
		MixerRecipe.addRecipe(FluidPotion.getStack(output, BUCKET), FluidPotion.getStack(input, BUCKET), new Object[]{reagent}, ENERGY);
	}
	private static void addBottling(int potion, ItemStack bottle)
	{
		BottlingMachineRecipe.addRecipe(bottle, new ItemStack(Items.glass_bottle), FluidPotion.getStack(potion, BOTTLE));
	}

	private static List<ItemStack> getReagents()
	{
		List<ItemStack> reagents = new ArrayList<ItemStack>();
		for(Object o : Item.itemRegistry)
		{
			Item item = (Item)o;
			for(int damage=0; damage<(item.getHasSubtypes()?16: 1); damage++)
			{
				ItemStack stack = new ItemStack(item, 1, damage);
				if(item.isPotionIngredient(stack)&&item.getPotionEffect(stack)!=null)
					reagents.add(stack);
			}
		}
		return reagents;
	}
	/** By the rules of the brewing stand
	 * @return the input if nothing happens or nothing useful comes out */
	private static int brew(int input, ItemStack reagent)
	{
		int output = PotionHelper.applyIngredient(input, reagent.getItem().getPotionEffect(reagent));
		List<PotionEffect> before = FluidPotion.getEffects(input);
		List<PotionEffect> after = FluidPotion.getEffects(output);
		return output==AWKWARD&&input==0||!after.isEmpty()&&!after.equals(before)?output: input;
	}
	/** @return the potion itself if there is no such bottle */
	private static int getSplash(int potion)
	{
		int splash = PotionHelper.applyIngredient(potion, PotionHelper.gunpowderEffect);
		return ItemPotion.isSplash(splash)?splash: potion;
	}
}
