package blusunrize.immersiveengineering.common.util;

import net.minecraft.stats.StatFileWriter;
import blusunrize.immersiveengineering.api.crafting.BlueprintCraftingRecipe;
import blusunrize.immersiveengineering.api.shader.ShaderRegistry;
import blusunrize.immersiveengineering.api.tool.conveyor.ConveyorType;
import blusunrize.immersiveengineering.api.tool.conveyor.ConveyorHandler;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.blocks.multiblocks.IEMultiblocks;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.MultiblockTemplate;
import blusunrize.immersiveengineering.common.crafting.canon.CanonNames;
import blusunrize.immersiveengineering.common.entities.illager.EntityEngineerIllager;
import blusunrize.immersiveengineering.common.items.ItemDrill;
import blusunrize.immersiveengineering.common.items.ItemShaderBag;
import blusunrize.immersiveengineering.common.items.ItemUpgradeableTool;
import blusunrize.immersiveengineering.common.villagers.VillagerTrades;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.IBossDisplayData;
import net.minecraft.entity.monster.EntityWitch;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.event.HoverEvent;
import net.minecraft.init.Items;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.stats.Achievement;
import net.minecraft.stats.StatBase;
import net.minecraft.stats.StatList;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.StatCollector;
import net.minecraftforge.common.AchievementPage;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.oredict.OreDictionary;
/** The canonical advancements. Unlike other achievements, they don't need their parents */
public class IEAchievements
{
	private static final String[] PAGES = {"main", "multiblocks", "tools"};
	private static final Map<String, AchievementIE> ALL = new LinkedHashMap<String, AchievementIE>();
	private static final Map<Item, List<AchievementIE>> BY_ITEM = new IdentityHashMap<Item, List<AchievementIE>>();
	private static final Set<Block> CONVEYORS = Collections.newSetFromMap(new IdentityHashMap<Block, Boolean>());
	private static final String[] ICONS = {"birthday", "lucky", "drillbreak", "ravenholm", "fried", "achtung", "snake", "bttf"};
	private static final Pattern MANUAL_PAGE = Pattern.compile("immersiveengineering:(manual/.*)");

	public static StatBase statDistanceSkyhook;
	public static StatBase statWireDeaths;

	/** @param id with the page, for example main/make_steel */
	public static AchievementIE get(String id)
	{
		return ALL.get(id);
	}
	/** @return the achievement that takes the place of a canonical advancement which unlocks parts of the manual, or null if there is none */
	public static AchievementIE getForManual(String advancement)
	{
		Matcher matcher = MANUAL_PAGE.matcher(advancement);
		return matcher.matches()?get(matcher.group(1)): null;
	}
	public static boolean has(EntityPlayer player, String id)
	{
		return player instanceof EntityPlayerMP&&((EntityPlayerMP)player).func_147099_x().hasAchievementUnlocked(get(id));
	}
	public static void unlock(EntityPlayer player, String id)
	{
		unlock(player, get(id));
	}
	private static void unlock(EntityPlayer player, AchievementIE achievement)
	{
		if(player instanceof EntityPlayerMP&&!(player instanceof FakePlayer)&&!((EntityPlayerMP)player).func_147099_x().hasAchievementUnlocked(achievement))
			player.triggerAchievement(achievement);
	}

	/* What unlocks them */

	/** Called every tick on the server */
	public static void checkPlayer(EntityPlayer player)
	{
		for(ItemStack stack : player.inventory.mainInventory)
			checkItem(player, stack);
		for(ItemStack stack : player.inventory.armorInventory)
			checkItem(player, stack);
		if(player.isPotionActive(IEPotions.concreteFeet))
			unlock(player, "multiblocks/liquid_concrete");
	}
	private static void checkItem(EntityPlayer player, ItemStack stack)
	{
		List<AchievementIE> achievements = stack==null?null: BY_ITEM.get(stack.getItem());
		if(achievements!=null)
			for(AchievementIE achievement : achievements)
				if(achievement.needsItem(stack))
					unlock(player, achievement);
	}
	public static void onPlaced(EntityPlayer player, Block block)
	{
		if(CONVEYORS.contains(block))
			unlock(player, "main/place_conveyor");
		for(AchievementIE achievement : ALL.values())
			if(achievement.placed==block)
				unlock(player, achievement);
	}
	public static void onFormed(EntityPlayer player, MultiblockTemplate multiblock)
	{
		for(AchievementIE achievement : ALL.values())
			if(achievement.formed==multiblock)
				unlock(player, achievement);
	}
	public static void onTraded(EntityPlayer player, ItemStack bought)
	{
		if(bought.getItem() instanceof ItemShaderBag&&bought.getRarity()!=EnumRarity.epic&&bought.getRarity()!=IEShaders.RARITY_MASTERWORK)
			unlock(player, "main/buy_shaderbag");
		if(VillagerTrades.isVeinMap(bought))
			unlock(player, "main/buy_oremap");
	}
	public static void onKilled(EntityPlayer player, EntityLivingBase victim, DamageSource source)
	{
		ItemStack held = player.getCurrentEquippedItem();
		if(held==null)
			return;
		//The wither, the dragon, and what other mods call a boss
		if(victim instanceof IBossDisplayData&&held.getItem() instanceof ItemDrill)
			unlock(player, "tools/secret_drillbreak");
		if((victim instanceof EntityEngineerIllager||victim instanceof EntityWitch)
				&&(held.getItem()==IEContent.itemChemthrower||source.isProjectile()&&(held.getItem()==IEContent.itemRevolver||held.getItem()==IEContent.itemRailgun)))
			unlock(player, "main/kill_illager");
	}
	/** Called before somebody gets an achievement, also from commands */
	public static void giveReward(EntityPlayer player, AchievementIE achievement)
	{
		if(achievement.reward==null||player.worldObj.isRemote||((EntityPlayerMP)player).func_147099_x().hasAchievementUnlocked(achievement))
			return;
		ItemStack bag = ShaderRegistry.makeShaderBag(achievement.reward);
		if(player.inventory.addItemStackToInventory(bag))
		{
			player.worldObj.playSoundAtEntity(player, "random.pop", .2f, ((player.getRNG().nextFloat()-player.getRNG().nextFloat())*.7f+1)*2);
			player.inventoryContainer.detectAndSendChanges();
		}
		else
			player.func_146097_a(bag, false, true);
	}

	/* All of them */

	public static void init()
	{
		add("main/main_root", null, -2, 0, "manual").has();
		add("main/place_conveyor", "main/main_root", -1, -4, "conveyor_basic");
		add("main/craft_drop_conveyor", "main/place_conveyor", 0, -4, "conveyor_dropper").has();
		add("main/chute_bonk", "main/craft_drop_conveyor", 1, -4, "chute_iron");
		add("main/craft_extract_conveyor", "main/place_conveyor", 0, -3, "conveyor_extract").has();
		add("main/craft_router", "main/craft_extract_conveyor", 1, -3, "sorter").has();
		add("main/craft_batcher", "main/craft_router", 2, -3, "item_batcher").has();
		add("main/connect_wire", "main/main_root", -1, -1, "wirecoil_copper");
		add("main/place_dynamo", "main/connect_wire", 0, -2, "dynamo").placed();
		add("main/place_windmill", "main/place_dynamo", 1, -2, "windmill").placed();
		add("main/craft_heater", "main/connect_wire", 0, -1, "furnace_heater").has();
		add("main/craft_pump", "main/craft_heater", 1, -1, "fluid_pump").has();
		add("main/chorus_cloche", "main/craft_pump", 2, -1, "cloche");
		add("main/craft_hammer", "main/main_root", -1, 1, "hammer").has();
		add("main/mb_cokeoven", "main/craft_hammer", 0, 1, "coke_oven").formed(IEMultiblocks.COKE_OVEN);
		add("main/mb_blastfurnace", "main/mb_cokeoven", 1, 0, "blast_furnace").formed(IEMultiblocks.BLAST_FURNACE);
		add("main/make_steel", "main/mb_blastfurnace", 2, 0, "ingot_steel").has();
		add("main/creosote", "main/mb_cokeoven", 1, 1, "creosote_bucket").has();
		add("main/craft_treatedwood", "main/creosote", 2, 1, "treated_wood_horizontal").has();
		add("main/craft_workbench", "main/craft_treatedwood", 3, 1, "workbench").has();
		add("main/villager", "main/main_root", -1, 3, "minecraft:emerald");
		add("main/buy_shaderbag", "main/villager", 0, 2, ShaderRegistry.makeShaderBag(EnumRarity.common));
		add("main/buy_oremap", "main/villager", 0, 3, new ItemStack(Items.filled_map));
		add("main/kill_illager", "main/villager", 0, 4, makeRaidBanner()).reward(EnumRarity.rare);
		add("main/secret_friedbird", "main/connect_wire", 0, 0, makeIcon("fried")).challenge().hidden().reward(IEShaders.RARITY_MASTERWORK);
		add("main/secret_luckofthedraw", "main/buy_shaderbag", 1, 2, makeIcon("lucky")).challenge().hidden().reward(IEShaders.RARITY_MASTERWORK);
		add("main/secret_achtung", "main/main_root", -1, 4, makeIcon("achtung")).challenge().hidden().reward(IEShaders.RARITY_MASTERWORK);
		add("main/secret_snake", "main/craft_treatedwood", 3, 2, makeIcon("snake")).challenge().hidden().reward(IEShaders.RARITY_MASTERWORK);

		add("multiblocks/multiblocks_root", null, -2, 0, "steel_scaffolding_standard").has("ingot_steel").quiet();
		add("multiblocks/mb_improvedblastfurnace", "multiblocks/multiblocks_root", -1, -2, "advanced_blast_furnace").formed(IEMultiblocks.ADVANCED_BLAST_FURNACE);
		add("multiblocks/mb_arcfurnace", "multiblocks/mb_improvedblastfurnace", 0, -2, "arc_furnace").formed(IEMultiblocks.ARC_FURNACE).challenge();
		add("multiblocks/mb_metalpress", "multiblocks/multiblocks_root", -1, -1, "metal_press").formed(IEMultiblocks.METAL_PRESS);
		add("multiblocks/craft_sheetmetal", "multiblocks/mb_metalpress", 0, -1, "sheetmetal_iron").has();
		add("multiblocks/mb_silo", "multiblocks/craft_sheetmetal", 1, -2, "silo").formed(IEMultiblocks.SILO);
		add("multiblocks/mb_tank", "multiblocks/craft_sheetmetal", 1, -1, "tank").formed(IEMultiblocks.SHEETMETAL_TANK);
		add("multiblocks/mb_squeezer", "multiblocks/multiblocks_root", -1, 1, "squeezer").formed(IEMultiblocks.SQUEEZER);
		add("multiblocks/mb_fermenter", "multiblocks/mb_squeezer", 0, 1, "fermenter").formed(IEMultiblocks.FERMENTER);
		add("multiblocks/mb_mixer", "multiblocks/mb_fermenter", 1, 0, "mixer").formed(IEMultiblocks.MIXER);
		add("multiblocks/liquid_concrete", "multiblocks/mb_mixer", 2, 0, "concrete_bucket");
		add("multiblocks/mb_refinery", "multiblocks/mb_fermenter", 1, 2, "refinery").formed(IEMultiblocks.REFINERY);
		add("multiblocks/craft_duroplast", "multiblocks/mb_refinery", 2, 1, "plate_duroplast").has();
		add("multiblocks/mb_dieselgen", "multiblocks/mb_refinery", 2, 2, "diesel_generator").formed(IEMultiblocks.DIESEL_GENERATOR).challenge();
		add("multiblocks/mb_crusher", "multiblocks/multiblocks_root", -1, 2, "crusher").formed(IEMultiblocks.CRUSHER);
		add("multiblocks/mb_excavator", "multiblocks/mb_crusher", 0, 2, "excavator").formed(IEMultiblocks.EXCAVATOR).challenge();

		add("tools/tools_root", null, -1, 0, "workbench").has().quiet();
		add("tools/craft_revolver", "tools/tools_root", 0, -3, "revolver").has();
		add("tools/upgrade_revolver", "tools/craft_revolver", 1, -3, makeUpgraded(IEContent.itemRevolver, 20, 18, 5, 19, 6)).challenge().reward(EnumRarity.rare);
		add("tools/craft_wolfpack", "tools/craft_revolver", 1, -2, "bullet_wolfpack").has().hidden();
		add("tools/craft_drill", "tools/tools_root", 0, -1, "drill").has();
		add("tools/upgrade_drill", "tools/craft_drill", 1, -1, makeUpgraded(IEContent.itemDrill, 4, 1, 2, 2, 0, 3, 1)).challenge().reward(EnumRarity.rare);
		add("tools/craft_buzzsaw", "tools/tools_root", 0, 0, "buzzsaw").has();
		add("tools/upgrade_buzzsaw", "tools/craft_buzzsaw", 1, 0, makeUpgraded(IEContent.itemBuzzsaw, 5, 1, 1, 2, 12)).challenge().reward(EnumRarity.rare);
		add("tools/skyhook_distance", "tools/tools_root", 0, 1, "skyhook");
		add("tools/craft_chemthrower", "tools/tools_root", 0, 2, "chemthrower").has();
		add("tools/craft_railgun", "tools/tools_root", 0, 3, "railgun").has();
		add("tools/upgrade_railgun", "tools/craft_railgun", 1, 3, makeUpgraded(IEContent.itemRailgun, 2, 0, 8, 1, 9)).challenge().reward(EnumRarity.rare);
		add("tools/craft_powerpack", "tools/tools_root", 0, 4, "powerpack").has();
		add("tools/upgrade_powerpack", "tools/craft_powerpack", 1, 4, makeUpgraded(IEContent.itemPowerpack, 4, 2, 19, 3, 20)).challenge().reward(EnumRarity.rare);
		add("tools/secret_birthdayparty", "tools/upgrade_revolver", 2, -3, makeIcon("birthday")).challenge().hidden().reward(IEShaders.RARITY_MASTERWORK);
		add("tools/secret_drillbreak", "tools/upgrade_drill", 2, -1, makeIcon("drillbreak")).challenge().hidden().reward(IEShaders.RARITY_MASTERWORK);
		add("tools/secret_ravenholm", "tools/upgrade_railgun", 2, 3, makeIcon("ravenholm")).challenge().hidden().reward(IEShaders.RARITY_MASTERWORK);
		add("tools/secret_bttf", "tools/upgrade_powerpack", 2, 4, makeIcon("bttf")).challenge().hidden().reward(IEShaders.RARITY_MASTERWORK);

		add("manual/automatons", null, 0, 0, "manual").hidden().quiet().hasBlueprint("automatons");
		ItemStack echoShard = CanonNames.instance().standIn("minecraft:echo_shard");
		add("manual/resonanz", null, 0, 0, "manual").hidden().quiet().has(echoShard.getItem(), echoShard.getItemDamage());

		for(ConveyorType type : ConveyorHandler.getTypes())
			CONVEYORS.add(ConveyorHandler.getBlock(type));
		for(String page : PAGES)
		{
			List<Achievement> content = new ArrayList<Achievement>();
			for(AchievementIE achievement : ALL.values())
				if(achievement.id.startsWith(page+"/"))
					content.add(achievement);
			AchievementPage.registerAchievementPage(new AdvancementPage(page, content));
		}

		statDistanceSkyhook = new StatBase("stat.immersiveengineering.skyhook_distance", new ChatComponentTranslation("stat.immersiveengineering.skyhook_distance"), StatBase.distanceStatType)
				.initIndependentStat().registerStat();
		statWireDeaths = new StatBase("stat.immersiveengineering.wire_deaths", new ChatComponentTranslation("stat.immersiveengineering.wire_deaths"))
				.initIndependentStat().registerStat();
		StatList.generalStats.add(statDistanceSkyhook);
		StatList.generalStats.add(statWireDeaths);
	}
	private static AchievementIE add(String id, String parent, int x, int y, String icon)
	{
		return add(id, parent, x, y, CanonNames.instance().item(icon.indexOf(':') < 0?"immersiveengineering:"+icon: icon));
	}
	private static AchievementIE add(String id, String parent, int x, int y, ItemStack icon)
	{
		AchievementIE achievement = new AchievementIE(id, x, y, icon, parent==null?null: get(parent));
		ALL.put(id, achievement);
		return achievement;
	}

	/** @param upgrades slots, each followed by the upgrade in it */
	private static ItemStack makeUpgraded(Item item, int slots, int... upgrades)
	{
		ItemStack stack = new ItemStack(item);
		ItemUpgradeableTool tool = (ItemUpgradeableTool)item;
		ItemStack[] contents = new ItemStack[slots];
		if(tool==IEContent.itemDrill)
			contents[0] = CanonNames.instance().item("immersiveengineering:drillhead_steel");
		if(tool==IEContent.itemBuzzsaw)
			contents[0] = new ItemStack(IEContent.itemSawblade);
		for(int i = 0; i < upgrades.length; i += 2)
			contents[upgrades[i]] = new ItemStack(IEContent.itemToolUpgrades, 1, upgrades[i+1]);
		tool.setContainedItems(stack, contents);
		tool.recalculateUpgrades(stack);
		return stack;
	}
	private static ItemStack makeIcon(String name)
	{
		return new ItemStack(IEContent.itemFakeIcons, 1, Arrays.asList(ICONS).indexOf(name));
	}
	public static String[] getIconNames()
	{
		return ICONS.clone();
	}
	/** The banner of the leader of a raid, if there are banners */
	private static ItemStack makeRaidBanner()
	{
		Item item = GameRegistry.findItem("etfuturum", "banner");
		if(item==null)
			return new ItemStack(Items.iron_axe);
		ItemStack banner = new ItemStack(item);
		NBTTagCompound data = new NBTTagCompound();
		NBTTagList patterns = new NBTTagList();
		//Et Futurum has the colours of wool
		String[] shapes = {"mr", "bs", "cs", "bo", "ms", "hh", "mc", "bo"};
		int[] colours = {9, 8, 7, 8, 15, 8, 8, 15};
		for(int i = 0; i < shapes.length; i++)
		{
			NBTTagCompound pattern = new NBTTagCompound();
			pattern.setString("Pattern", shapes[i]);
			pattern.setInteger("Color", colours[i]);
			patterns.appendTag(pattern);
		}
		data.setTag("Patterns", patterns);
		banner.setTagInfo("BlockEntityTag", data);
		return banner;
	}

	private static class AdvancementPage extends AchievementPage
	{
		private AdvancementPage(String page, List<Achievement> content)
		{
			super("advancement.immersiveengineering."+page+"_root", content.toArray(new Achievement[0]));
		}
		@Override
		public String getName()
		{
			return StatCollector.translateToLocal(super.getName());
		}
	}

	public static boolean isOwnPage(AchievementPage page)
	{
		return page instanceof AdvancementPage;
	}

	public static class AchievementIE extends Achievement
	{
		private static final int VISIBLE_STEPS = 2;

		public final String id;
		private final String key;
		private ItemStack needed;
		private String blueprint;
		private Block placed;
		private MultiblockTemplate formed;
		private EnumRarity reward;
		private boolean hidden;
		private boolean quiet;

		private AchievementIE(String id, int x, int y, ItemStack icon, Achievement parent)
		{
			super("achievement.immersiveengineering."+id.replace('/', '.'), "immersiveengineering."+id.replace('/', '.'), x, y, icon, parent);
			this.id = id;
			key = "advancement.immersiveengineering."+id.substring(id.indexOf('/')+1);
			if(parent==null)
				initIndependentStat();
			registerStat();
		}

		private AchievementIE has()
		{
			return has(theItemStack.getItem(), theItemStack.getItemDamage());
		}
		private AchievementIE has(String item)
		{
			ItemStack stack = CanonNames.instance().item("immersiveengineering:"+item);
			return has(stack.getItem(), stack.getItemDamage());
		}
		private AchievementIE has(Item item, int meta)
		{
			needed = new ItemStack(item, 1, meta);
			List<AchievementIE> others = BY_ITEM.get(item);
			if(others==null)
				BY_ITEM.put(item, others = new ArrayList<AchievementIE>());
			others.add(this);
			return this;
		}
		private AchievementIE hasBlueprint(String category)
		{
			has(IEContent.itemBlueprint, OreDictionary.WILDCARD_VALUE);
			blueprint = category;
			return this;
		}
		private boolean needsItem(ItemStack stack)
		{
			if(blueprint!=null&&BlueprintCraftingRecipe.blueprintCategories.indexOf(blueprint)!=stack.getItemDamage())
				return false;
			int meta = needed.getItemDamage();
			return meta==OreDictionary.WILDCARD_VALUE||!stack.getHasSubtypes()||meta==stack.getItemDamage();
		}
		private AchievementIE placed()
		{
			placed = Block.getBlockFromItem(theItemStack.getItem());
			return this;
		}
		private AchievementIE formed(MultiblockTemplate multiblock)
		{
			formed = multiblock;
			return this;
		}
		private AchievementIE challenge()
		{
			setSpecial();
			return this;
		}
		private AchievementIE hidden()
		{
			hidden = true;
			return this;
		}
		private AchievementIE quiet()
		{
			quiet = true;
			return this;
		}
		private AchievementIE reward(EnumRarity rarity)
		{
			reward = rarity;
			return this;
		}

		/** Shows what is unlocked, up to two steps further, and everything that leads there */
		public boolean isVisible(StatFileWriter stats)
		{
			if(parentAchievement==null)
				return true;
			AchievementIE source = this;
			for(int i = 0; i <= VISIBLE_STEPS&&source!=null; i++)
			{
				if(stats.hasAchievementUnlocked(source))
					return true;
				if(source.hidden)
					break;
				source = (AchievementIE)source.parentAchievement;
			}
			return leadsToUnlocked(stats);
		}
		private boolean leadsToUnlocked(StatFileWriter stats)
		{
			for(AchievementIE other : ALL.values())
				if(other.parentAchievement==this&&(stats.hasAchievementUnlocked(other)||other.leadsToUnlocked(stats)))
					return true;
			return false;
		}
		/** Nobody can see it before it is unlocked */
		public boolean isHidden()
		{
			return hidden;
		}
		/** Unlocking it is not worth a message */
		public boolean isQuiet()
		{
			return quiet;
		}
		public boolean isForManual()
		{
			return id.startsWith("manual/");
		}

		@Override
		public IChatComponent func_150951_e()
		{
			IChatComponent name = new ChatComponentTranslation(key);
			name.getChatStyle().setColor(getSpecial()?EnumChatFormatting.DARK_PURPLE: EnumChatFormatting.GREEN);
			name.getChatStyle().setChatHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_ACHIEVEMENT, new ChatComponentText(statId)));
			return name;
		}
		@Override
		@SideOnly(Side.CLIENT)
		public String getDescription()
		{
			return StatCollector.translateToLocal(key+".desc");
		}
	}
}
