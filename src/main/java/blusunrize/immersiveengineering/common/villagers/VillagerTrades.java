package blusunrize.immersiveengineering.common.villagers;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

import blusunrize.immersiveengineering.api.crafting.BlueprintCraftingRecipe;
import blusunrize.immersiveengineering.api.excavator.ExcavatorHandler;
import blusunrize.immersiveengineering.api.excavator.MineralMix;
import blusunrize.immersiveengineering.api.excavator.MineralVein;
import blusunrize.immersiveengineering.api.shader.ShaderRegistry;
import blusunrize.immersiveengineering.api.tool.BulletHandler;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.blocks.stone.MapSamples;
import blusunrize.immersiveengineering.common.crafting.canon.CanonNames;
import blusunrize.immersiveengineering.common.items.ItemRevolverPart;
import blusunrize.immersiveengineering.common.items.RevolverPerk;
import blusunrize.immersiveengineering.common.util.Utils;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.init.Items;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraft.world.storage.MapData;
import net.minecraftforge.oredict.OreDictionary;

/** What the engineer villagers trade at each of their five levels */
public final class VillagerTrades
{
	private static final String VEIN_MAP = "immersiveengineeringVeinMap";

	private static final String IE = "immersiveengineering:";
	private static final float NORMAL = .05f, HIGH = .2f;

	private VillagerTrades()
	{
	}

	public interface Listing
	{
		/** @return a new offer, or null if this villager can not make it */
		VillagerOffer getOffer(EntityVillager villager, Random random);
	}

	/** Offers that are different after each trade */
	public enum Reroll implements Listing
	{
		OREVEIN_MAP
		{
			@Override
			VillagerOffer create(EntityVillager villager, Random random)
			{
				return createVeinMap(villager, random);
			}
		},
		REVOLVER_PIECE
		{
			@Override
			VillagerOffer create(EntityVillager villager, Random random)
			{
				return createRevolverPiece(random);
			}
		};

		abstract VillagerOffer create(EntityVillager villager, Random random);

		@Override
		public VillagerOffer getOffer(EntityVillager villager, Random random)
		{
			VillagerOffer offer = create(villager, random);
			if(offer!=null)
				offer.reroll = this;
			return offer;
		}
		static Reroll get(String name)
		{
			for(Reroll reroll : values())
				if(reroll.name().equals(name))
					return reroll;
			return null;
		}
	}

	private static ItemStack item(String name)
	{
		ItemStack stack = CanonNames.instance().item(name.indexOf(':') < 0?IE+name: name);
		if(stack!=null&&stack.getItemDamage()==OreDictionary.WILDCARD_VALUE)
			stack.setItemDamage(0);
		return stack;
	}
	private static ItemStack blueprint(String category)
	{
		return new ItemStack(IEContent.itemBlueprint, 1, BlueprintCraftingRecipe.blueprintCategories.indexOf(category));
	}
	private static ItemStack emeralds(int amount)
	{
		return new ItemStack(Items.emerald, amount);
	}

	private static final class Tier extends ArrayList<Listing>
	{
		private Tier fixed(ItemStack cost, ItemStack secondCost, ItemStack result, int maxUses, int experience, float multiplier)
		{
			// things that this game does not have are not for sale
			if(cost!=null&&result!=null)
				add((villager, random) -> new VillagerOffer(cost.copy(), secondCost, result.copy(), maxUses, experience, multiplier));
			return this;
		}
		/** The villager buys an amount for one emerald */
		Tier buys(String item, int amount, int maxUses, int experience)
		{
			return fixed(Utils.copyStackWithAmount(item(item), amount), null, emeralds(1), maxUses, experience, NORMAL);
		}
		/** The villager pays many emeralds for one item */
		Tier buysDear(String item, int emeralds, int maxUses, int experience)
		{
			return fixed(item(item), null, emeralds(emeralds), maxUses, experience, NORMAL);
		}
		/** The villager sells an amount for one emerald */
		Tier sells(String item, int amount, int maxUses, int experience)
		{
			return fixed(emeralds(1), null, Utils.copyStackWithAmount(item(item), amount), maxUses, experience, NORMAL);
		}
		/** The villager wants many emeralds for one item */
		Tier sellsDear(ItemStack stack, int emeralds, int maxUses, int experience, float multiplier)
		{
			return fixed(emeralds(emeralds), null, stack, maxUses, experience, multiplier);
		}
		Tier sellsDear(String item, int emeralds, int maxUses, int experience)
		{
			return sellsDear(item(item), emeralds, maxUses, experience, NORMAL);
		}
		Tier with(Listing listing)
		{
			add(listing);
			return this;
		}
		/** Only one of these can be offered */
		Tier oneOf(Tier group)
		{
			return with((villager, random) -> group.get(random.nextInt(group.size())).getOffer(villager, random));
		}
		Tier loads(String casing, String bullet, int amount, int experience)
		{
			return fixed(emeralds(2), Utils.copyStackWithAmount(item(casing), amount), Utils.copyStackWithAmount(BulletHandler.getBulletStack(bullet), amount), 12, experience, NORMAL);
		}
	}

	private static Tier[][] trades;

	/** @return the trades for a level, which starts at 1 */
	static List<Listing> get(IEProfession profession, int level)
	{
		if(trades==null)
			trades = new Tier[][]{getEngineer(), getMachinist(), getElectrician(), getOutfitter(), getGunsmith()};
		return trades[profession.ordinal()][level-1];
	}

	private static Tier[] getEngineer()
	{
		return new Tier[]{
				new Tier().buys("treated_wood_horizontal", 6, 16, 2)
						.sells("treated_scaffold", 6, 16, 1)
						.buys("balloon", 2, 12, 2),
				new Tier().sells("steel_scaffolding_standard", 4, 12, 5)
						.sells("steel_catwalk", 4, 12, 5)
						.sells("alu_scaffolding_standard", 4, 12, 5)
						.sells("alu_catwalk", 4, 12, 5),
				new Tier().fixed(item("connector_structural"), item("wirecoil_structure_rope"), emeralds(1), 16, 20, NORMAL)
						.buys("concrete", 6, 12, 15)
						.sells("concrete_leaded", 4, 16, 10),
				new Tier().buys("insulating_glass", 4, 16, 30)
						.buys("clinker_brick", 8, 16, 10)
						.with(Reroll.OREVEIN_MAP),
				new Tier().buys("duroplast", 4, 16, 30)
						.with(Reroll.OREVEIN_MAP)
		};
	}
	private static Tier[] getMachinist()
	{
		return new Tier[]{
				new Tier().buys("coal_coke", 8, 16, 2)
						.sellsDear("hammer", 1, 4, 5)
						.sellsDear(blueprint("components"), 4, 3, 5, HIGH),
				new Tier().buys("minecraft:copper_ingot", 4, 12, 10)
						.sellsDear("component_iron", 2, 12, 5)
						.sellsDear("basic_engineering", 4, 12, 5),
				new Tier().buys("ingot_steel", 3, 12, 20)
						.sellsDear("component_steel", 3, 12, 10)
						.sellsDear("light_engineering", 4, 12, 10)
						.sellsDear("fluid_pipe", 2, 12, 10),
				new Tier().sellsDear("heavy_engineering", 5, 12, 15)
						.sellsDear("conveyor_basic", 2, 12, 15)
						.buysDear("generator", 4, 12, 30)
						.buysDear("radiator", 4, 12, 30),
				new Tier().sellsDear(item("drillhead_steel"), 24, 3, 30, HIGH)
						.sellsDear(item("grindingdisk"), 24, 3, 30, HIGH)
		};
	}
	private static Tier[] getElectrician()
	{
		return new Tier[]{
				new Tier().sells("wire_copper", 4, 16, 2)
						.buys("wirecoil_copper", 2, 16, 1)
						.sellsDear(item("wirecutter"), 2, 12, 1, HIGH),
				new Tier().buys("wire_electrum", 6, 12, 10)
						.buys("wire_aluminum", 6, 12, 10)
						.sellsDear("electric_lantern", 4, 12, 5),
				new Tier().sellsDear(item("armor_faraday_boots"), 4, 3, 15, HIGH)
						.sellsDear(item("armor_faraday_helmet"), 5, 3, 15, HIGH)
						.sellsDear(item("armor_faraday_chestplate"), 9, 3, 15, HIGH)
						.sellsDear(item("armor_faraday_leggings"), 7, 3, 15, HIGH),
				new Tier().buys("light_bulb", 3, 12, 30)
						.sellsDear("component_electronic", 4, 16, 15)
						.buysDear("fluorescent_tube", 16, 8, 30),
				new Tier().sellsDear("electron_tube", 8, 12, 30)
						.sellsDear("tesla_coil", 24, 12, 30)
		};
	}
	private static Tier[] getOutfitter()
	{
		String[] patterns = {"bannerpattern_bevels", "bannerpattern_treated_wood", "bannerpattern_ornate"};
		return new Tier[]{
				new Tier().buys("hemp_fabric", 8, 16, 2)
						.with((villager, random) -> new VillagerOffer(emeralds(1), null, new ItemStack(Items.dye, 4, random.nextInt(16)), 16, 1, NORMAL)),
				new Tier().with((villager, random) -> {
							ItemStack pattern = item(patterns[random.nextInt(patterns.length)]);
							return pattern==null?null: new VillagerOffer(pattern, null, emeralds(2), 12, 10, NORMAL);
						})
						.sellsDear(ShaderRegistry.makeShaderBag(EnumRarity.common), 4, 12, 5, NORMAL),
				new Tier().buys("dust_silver", 3, 12, 20)
						.sellsDear(ShaderRegistry.makeShaderBag(EnumRarity.uncommon), 8, 12, 10, NORMAL),
				new Tier().buys("dust_gold", 3, 12, 30)
						.sellsDear(ShaderRegistry.makeShaderBag(EnumRarity.rare), 12, 8, 15, NORMAL),
				new Tier().buys("minecraft:lapis_lazuli", 3, 12, 30)
						.sellsDear(ShaderRegistry.makeShaderBag(EnumRarity.epic), 16, 3, 30, HIGH)
		};
	}
	private static Tier[] getGunsmith()
	{
		return new Tier[]{
				new Tier().buys("minecraft:gunpowder", 4, 12, 2)
						.sellsDear("gunpowder_barrel", 3, 16, 1)
						.sellsDear(blueprint("bullet"), 4, 3, 5, HIGH),
				new Tier().buysDear("minecraft:target", 2, 12, 10)
						.oneOf(new Tier().loads("empty_casing", "casull", 4, 5)
								.loads("empty_casing", "silver", 4, 5)
								.loads("empty_shell", "buckshot", 4, 5)),
				new Tier().sellsDear(blueprint("specialBullet"), 12, 3, 20, HIGH)
						.oneOf(new Tier().buys("empty_casing", 8, 16, 20)
								.buys("empty_shell", 8, 16, 20)
								.with(Reroll.REVOLVER_PIECE)),
				new Tier().loads("empty_casing", "HE", 2, 15)
						.loads("empty_shell", "flare", 2, 15)
						.with(Reroll.REVOLVER_PIECE),
				new Tier().with(Reroll.REVOLVER_PIECE)
						.with(Reroll.REVOLVER_PIECE)
		};
	}

	private static final int VEIN_RADIUS = 256;

	private static VillagerOffer createVeinMap(EntityVillager villager, Random random)
	{
		World world = villager.worldObj;
		VillagerCareer career = ((VillagerCareer.Holder)villager).ie$getCareer();
		List<MineralVein> veins = ExcavatorHandler.findVeinsForVillager(world, MathHelper.floor_double(villager.posX), MathHelper.floor_double(villager.posZ),
				VEIN_RADIUS, vein -> !career.isVeinSold(vein.x, vein.z));
		if(veins.isEmpty())
			return null;
		MineralVein vein = veins.get(random.nextInt(Math.min(10, veins.size())));
		career.addSoldVein(vein.x, vein.z);

		ItemStack map = new ItemStack(Items.filled_map, 1, world.getUniqueDataId("map"));
		String name = "map_"+map.getItemDamage();
		MapData data = new MapData(name);
		data.scale = 1;
		int size = 128<<data.scale;
		data.xCenter = MathHelper.floor_double((vein.x+64.)/size)*size+size/2-64;
		data.zCenter = MathHelper.floor_double((vein.z+64.)/size)*size+size/2-64;
		data.dimension = world.provider.dimensionId;
		data.markDirty();
		world.setItemData(name, data);
		MapSamples.addTreasure(map, vein.x, vein.z, world);
		map.setStackDisplayName(EnumChatFormatting.RESET+StatCollector.translateToLocal("item.immersiveengineering.map_orevein"));
		map.getTagCompound().setBoolean(VEIN_MAP, true);
		NBTTagCompound display = map.getTagCompound().getCompoundTag("display");
		NBTTagList lore = new NBTTagList();
		lore.appendTag(new NBTTagString(MineralMix.getLocalizedName(vein.mineral)));
		display.setTag("Lore", lore);
		return new VillagerOffer(emeralds(8+random.nextInt(8)), new ItemStack(Items.compass), map, 1, 30, .5f);
	}
	/** Whether it shows the way to a mineral vein */
	public static boolean isVeinMap(ItemStack stack)
	{
		return stack.getItem()==Items.filled_map&&stack.hasTagCompound()&&stack.getTagCompound().getBoolean(VEIN_MAP);
	}
	private static VillagerOffer createRevolverPiece(Random random)
	{
		int[] parts = {ItemRevolverPart.BARREL, ItemRevolverPart.DRUM, ItemRevolverPart.HAMMER};
		ItemStack part = new ItemStack(IEContent.itemRevolverPart, 1, parts[random.nextInt(3)]);
		Map<RevolverPerk, Double> perks = RevolverPerk.generatePerkSet(random, 0);
		RevolverPerk.write(part, perks);
		int tier = Math.max(1, RevolverPerk.calculateTier(perks));
		return new VillagerOffer(emeralds(5*tier+random.nextInt(5)), null, part, 1, 45, .25f);
	}
}
