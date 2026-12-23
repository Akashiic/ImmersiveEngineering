package blusunrize.immersiveengineering.client.nei;

import cpw.mods.fml.common.event.FMLInterModComms;
import net.minecraft.nbt.NBTTagCompound;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.common.util.compat.EtFuturumWorkstations;

/** Tells NEI which machine belongs to which pages. Works without NEI, which has old names of these blocks by itself. */
public class NEITabs
{
	public static void send()
	{
		send("ieCokeOven", "coke_oven");
		send("ieBlastFurnace", "blast_furnace", "advanced_blast_furnace");
		send("ieBlastFuel", "blast_furnace", "advanced_blast_furnace");
		send("ieAlloySmelter", "alloy_smelter");
		send("ieCrusher", "crusher");
		send("ieMetalPress", "metal_press");
		send("ieBottlingMachine", "bottling_machine");
		send("ieBottlingPotions", "bottling_machine");
		send("ieBottlingBuckets", "bottling_machine");
		send("ieBlueprintCrafting", "workbench", "auto_workbench");
		send("ieSqueezer", "squeezer");
		send("ieFermenter", "fermenter");
		send("ieRefinery", "refinery");
		send("ieSawmill", "sawmill");
		send("ieCloche", "cloche");
		send("ieClocheFertilizer", "cloche");
		send("ieMixer", "mixer");
		send("ieMixerPotions", "mixer");
		send("ieArcFurnace", "arc_furnace");
		send("ieArcRecycling", "arc_furnace");
		if(EtFuturumWorkstations.getStonecutter()!=null)
			sendItems("ieStonecutting", "etfuturum:stonecutter");
	}
	/** @param machines the first one is the picture on the tab */
	private static void send(String pages, String... machines)
	{
		for(int i=0; i<machines.length; i++)
			machines[i] = ImmersiveEngineering.MODID+":"+machines[i];
		sendItems(pages, machines);
	}
	private static void sendItems(String pages, String... machines)
	{
		NBTTagCompound tab = new NBTTagCompound();
		tab.setString("handler", pages);
		tab.setString("modName", ImmersiveEngineering.MODNAME);
		tab.setString("modId", ImmersiveEngineering.MODID);
		tab.setBoolean("modRequired", true);
		tab.setString("itemName", machines[0]);
		tab.setInteger("handlerHeight", 65);
		tab.setInteger("handlerWidth", 166);
		tab.setInteger("maxRecipesPerPage", 5);
		FMLInterModComms.sendMessage("NotEnoughItems", "registerHandlerInfo", tab);
		for(String machine : machines)
		{
			NBTTagCompound catalyst = new NBTTagCompound();
			catalyst.setString("handlerID", pages);
			catalyst.setString("itemName", machine);
			FMLInterModComms.sendMessage("NotEnoughItems", "registerCatalystInfo", catalyst);
		}
	}
}
