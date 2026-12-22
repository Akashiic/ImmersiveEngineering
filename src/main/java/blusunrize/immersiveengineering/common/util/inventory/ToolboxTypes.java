package blusunrize.immersiveengineering.common.util.inventory;

import java.util.Arrays;

import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;
import blusunrize.immersiveengineering.api.tool.ToolboxHandler;
import blusunrize.immersiveengineering.common.crafting.canon.CanonNames;

/** Items that belong into a toolbox though nothing else says so */
public class ToolboxTypes
{
	private static final String[] TOOLS = {"railgun", "chemthrower", "revolver", "speedloader", "manual", "wirecutter", "buzzsaw", "drill", "hammer", "screwdriver", "survey_tools", "voltmeter", "earmuffs", "skyhook"};
	private static final String[] WIRING = {"wirecoil_copper", "wirecoil_electrum", "wirecoil_steel", "wirecoil_structure_rope", "wirecoil_structure_steel", "wirecoil_redstone", "wirecoil_copper_ins", "wirecoil_electrum_ins", "connector_hv_relay", "connector_mv_relay", "connector_lv_relay", "connector_hv", "connector_mv", "connector_lv", "connector_structural", "transformer", "transformer_hv", "breaker_switch", "redstone_breaker", "current_transformer", "connector_redstone", "connector_probe", "connector_bundled", "redstone_state_cell", "balloon", "razor_wire"};
	private static final Item[] VANILLA_TOOLS = {Items.clock, Items.compass, Items.flint_and_steel, Items.fishing_rod, Items.bucket};

	public static void register()
	{
		ToolboxHandler.addToolType(stack -> Arrays.asList(VANILLA_TOOLS).contains(stack.getItem()) || contains(TOOLS, stack));
		ToolboxHandler.addWiringType(stack -> contains(WIRING, stack));
	}
	private static boolean contains(String[] ids, ItemStack stack)
	{
		for(String id : ids)
		{
			ItemStack item = CanonNames.instance().item("immersiveengineering:"+id);
			if(item!=null && OreDictionary.itemMatches(item, stack, false))
				return true;
		}
		return false;
	}
}
