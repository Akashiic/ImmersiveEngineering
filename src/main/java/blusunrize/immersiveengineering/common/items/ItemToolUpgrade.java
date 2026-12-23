package blusunrize.immersiveengineering.common.items;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.api.tool.IUpgrade;
import blusunrize.immersiveengineering.api.tool.IUpgradeableTool;
import blusunrize.immersiveengineering.common.crafting.canon.CanonNames;
import blusunrize.immersiveengineering.common.util.Lib;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;

public class ItemToolUpgrade extends ItemIEBase implements IUpgrade
{
	public static final int DRILL_WATERPROOF = 0, DRILL_LUBE = 1, DRILL_DAMAGE = 2, DRILL_CAPACITY = 3, REVOLVER_BAYONET = 4, REVOLVER_MAGAZINE = 5, REVOLVER_ELECTRO = 6,
			CHEMTHROWER_FOCUS = 7, RAILGUN_SCOPE = 8, RAILGUN_CAPACITORS = 9, DRILL_FORTUNE = 10, CHEMTHROWER_MULTITANK = 11, BUZZSAW_SPAREBLADES = 12,
			SKYHOOK_SLOPE = 13, SKYHOOK_INSULATION = 14, SKYHOOK_MACE = 15, SHIELD_FLASH = 16, SHIELD_SHOCK = 17, SHIELD_MAGNET = 18,
			POWERPACK_ANTENNA = 19, POWERPACK_INDUCTION = 20, POWERPACK_TESLA = 21, POWERPACK_MAGNET = 22;

	private static final String[] NAMES = {"drillWaterproof", "drillLube", "drillDamage", "drillCapacity", "revolverBayonet", "revolverMagazine", "revolverElectro",
			"chemthrowerFocus", "railgunScope", "railgunCapacitors", "drillFortune", "chemthrowerMultitank", "buzzsawSpareblades",
			"skyhookSlope", "skyhookInsulation", "skyhookMace", "shieldFlash", "shieldShock", "shieldMagnet",
			"powerpackAntenna", "powerpackInduction", "powerpackTesla", "powerpackMagnet"};
	private static final String[][] TOOLS = {{"DRILL"}, {"DRILL", "BUZZSAW"}, {"DRILL"}, {"DRILL", "CHEMTHROWER", "BUZZSAW"}, {"REVOLVER"}, {"REVOLVER"}, {"REVOLVER"},
			{"CHEMTHROWER"}, {"RAILGUN", "REVOLVER"}, {"RAILGUN"}, {"DRILL"}, {"CHEMTHROWER"}, {"BUZZSAW"},
			{"SKYHOOK"}, {"SKYHOOK"}, {"SKYHOOK"}, {"SHIELD"}, {"SHIELD"}, {"SHIELD"},
			{"POWERPACK"}, {"POWERPACK"}, {"POWERPACK"}, {"POWERPACK"}};

	public ItemToolUpgrade()
	{
		super("toolupgrade", 1, NAMES);
	}

	@Override
	@SuppressWarnings("unchecked")
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced)
	{
		String name = CanonNames.instance().getCanonicalName(stack);
		if(name!=null)
			list.addAll(Arrays.asList(ImmersiveEngineering.proxy.splitStringOnWidth(StatCollector.translateToLocal(Lib.CANON_DESC+"flavour."+name.substring(name.indexOf(':')+1)), 200)));
	}
	@Override
	public int getItemStackLimit(ItemStack stack)
	{
		return stack.getItemDamage()==DRILL_DAMAGE?3: 1;
	}

	@Override
	public Set<String> getUpgradeTypes(ItemStack upgrade)
	{
		int type = upgrade.getItemDamage();
		return new HashSet<String>(Arrays.asList(type >= 0&&type < TOOLS.length?TOOLS[type]: new String[0]));
	}
	/** Some upgrades keep each other out */
	private static String getRival(int type)
	{
		switch(type)
		{
			case DRILL_CAPACITY:
				return "multitank";
			case CHEMTHROWER_MULTITANK:
				return "capacity";
			case REVOLVER_MAGAZINE:
				return "bullets";
			case POWERPACK_ANTENNA:
				return "tesla";
			case POWERPACK_TESLA:
				return "antenna";
			default:
				return null;
		}
	}
	@Override
	public boolean canApplyUpgrades(ItemStack target, ItemStack upgrade)
	{
		String rival = getRival(upgrade.getItemDamage());
		return rival==null||!(target.getItem() instanceof IUpgradeableTool)||!((IUpgradeableTool)target.getItem()).getUpgrades(target).hasKey(rival);
	}
	@Override
	public void applyUpgrades(ItemStack target, ItemStack upgrade, HashMap<String, Object> modifications)
	{
		switch(upgrade.getItemDamage())
		{
			case DRILL_WATERPROOF:
				modifications.put("waterproof", true);
				break;
			case DRILL_LUBE:
				modifications.put("oiled", true);
				break;
			case DRILL_DAMAGE:
				modifications.merge("speed", upgrade.stackSize*2f, (a, b) -> (Float)a+(Float)b);
				modifications.merge("damage", upgrade.stackSize, (a, b) -> (Integer)a+(Integer)b);
				break;
			case DRILL_FORTUNE:
				modifications.put("fortune", true);
				break;
			case DRILL_CAPACITY:
				modifications.merge("capacity", 2000, (a, b) -> (Integer)a+(Integer)b);
				break;
			case REVOLVER_BAYONET:
				modifications.merge("melee", 6f, (a, b) -> (Float)a+(Float)b);
				break;
			case REVOLVER_MAGAZINE:
				modifications.merge("bullets", 6, (a, b) -> (Integer)a+(Integer)b);
				break;
			case REVOLVER_ELECTRO:
				modifications.put("electro", true);
				break;
			case CHEMTHROWER_FOCUS:
				modifications.put("focus", true);
				break;
			case RAILGUN_SCOPE:
				modifications.put("scope", true);
				break;
			case RAILGUN_CAPACITORS:
				modifications.put("speed", 1f);
				break;
			case CHEMTHROWER_MULTITANK:
				modifications.put("multitank", true);
				break;
			case BUZZSAW_SPAREBLADES:
				modifications.put("spareblades", true);
				break;
			case SKYHOOK_SLOPE:
				modifications.put("slope", .5f);
				break;
			case SKYHOOK_INSULATION:
				modifications.put("insulated", true);
				break;
			case SKYHOOK_MACE:
				modifications.put("mace", true);
				break;
			case SHIELD_FLASH:
				modifications.put("flash", true);
				break;
			case SHIELD_SHOCK:
				modifications.put("shock", true);
				break;
			case SHIELD_MAGNET:
			case POWERPACK_MAGNET:
				modifications.put("magnet", true);
				break;
			case POWERPACK_ANTENNA:
				modifications.put("antenna", true);
				break;
			case POWERPACK_INDUCTION:
				modifications.put("induction", true);
				break;
			case POWERPACK_TESLA:
				modifications.put("tesla", true);
				break;
			default:
				break;
		}
	}
}
