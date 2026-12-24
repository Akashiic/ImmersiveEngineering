package blusunrize.immersiveengineering.client.nei;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Collections;

import codechicken.nei.PositionedStack;
import codechicken.nei.api.API;
import codechicken.nei.api.IConfigureNEI;
import codechicken.nei.guihook.GuiContainerManager;
import codechicken.nei.recipe.DefaultOverlayHandler;
import codechicken.nei.recipe.ICraftingHandler;
import codechicken.nei.recipe.IUsageHandler;
import codechicken.nei.recipe.TemplateRecipeHandler;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.client.gui.GuiAlloySmelter;
import blusunrize.immersiveengineering.client.gui.GuiArcFurnace;
import blusunrize.immersiveengineering.client.gui.GuiAssembler;
import blusunrize.immersiveengineering.client.gui.GuiAutoWorkbench;
import blusunrize.immersiveengineering.client.gui.GuiBlastFurnace;
import blusunrize.immersiveengineering.client.gui.GuiCokeOven;
import blusunrize.immersiveengineering.client.gui.GuiCraftingTable;
import blusunrize.immersiveengineering.client.gui.GuiExtractor;
import blusunrize.immersiveengineering.client.gui.GuiMixer;
import blusunrize.immersiveengineering.client.gui.GuiModWorkbench;
import blusunrize.immersiveengineering.client.gui.GuiRefinery;
import blusunrize.immersiveengineering.client.gui.GuiStonecutter;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.blocks.multiblocks.IEMultiblocks;
import blusunrize.immersiveengineering.common.util.compat.EtFuturumWorkstations;

public class NEIConfig implements IConfigureNEI
{
	@Override
	public void loadConfig()
	{
		registerDualHandler(new NEIShaderBagHandler());

		registerDualHandler(new NEIBlueprintHandler());
		
		registerDualHandler(new NEICokeOvenHandler());
		registerDualHandler(new NEIBlastFurnaceHandler());
		registerDualHandler(new NEIBlastFuelHandler());
		registerDualHandler(new NEIAlloySmelterHandler());

		registerDualHandler(new NEISqueezerHandler());
		registerDualHandler(new NEIFermenterHandler());
		registerDualHandler(new NEIRefineryHandler());
		registerDualHandler(new NEISawmillHandler());
		registerDualHandler(new NEIClocheHandler());
		registerDualHandler(new NEIClocheHandler.Fertilizer());
		registerDualHandler(new NEIMixerHandler());
		registerDualHandler(new NEIMixerHandler.Potions());
		
		registerDualHandler(new NEIBottlingMachineHandler());
		registerDualHandler(new NEIBottlingMachineHandler.Potions());
		registerDualHandler(new NEIBottlingMachineHandler.Buckets());

		registerDualHandler(new NEIMetalPressHandler());
		
		registerDualHandler(new NEICrusherHandler());
		if(EtFuturumWorkstations.getStonecutter()!=null)
			registerDualHandler(new NEIStonecutterHandler());
		
		registerDualHandler(new NEIArcFurnaceHandler());
		registerDualHandler(new NEIArcFurnaceHandler.Recycling());


		API.hideItem(new ItemStack(IEContent.blockFakeLight,1,OreDictionary.WILDCARD_VALUE));
		API.hideItem(new ItemStack(IEContent.itemFakeIcons,1,OreDictionary.WILDCARD_VALUE));

		API.registerGuiOverlay(GuiAssembler.class, "crafting", (ArrayList<PositionedStack> stacks) -> stacks);
		API.registerGuiOverlayHandler(GuiAssembler.class, new AssemblerNEIHelper(), "crafting");
		API.registerGuiOverlay(GuiCraftingTable.class, "crafting", 5, 11);
		API.registerGuiOverlayHandler(GuiCraftingTable.class, new DefaultOverlayHandler(5, 11), "crafting");
		API.addRecipeCatalyst(new ItemStack(IEMultiblocks.ASSEMBLER.getBlock()), "crafting");
		API.addRecipeCatalyst(new ItemStack(IEContent.blockCraftingTable), "crafting");
		API.registerNEIGuiHandler(new NEIGhostHandler());
		GuiContainerManager.addTooltipHandler(new NEIPictureHandler());

		addClickArea(GuiCokeOven.class, 58, 36, 11, 13, "ieCokeOven");
		addClickArea(GuiAlloySmelter.class, 84, 35, 22, 16, "ieAlloySmelter");
		addClickArea(GuiBlastFurnace.class, 76, 35, 22, 15, "ieBlastFurnace", "ieBlastFuel");
		addClickArea(GuiBlastFurnace.Advanced.class, 76, 35, 22, 15, "ieBlastFurnace", "ieBlastFuel");
		addClickArea(GuiExtractor.Squeezer.class, 90, 19, 20, 33, "ieSqueezer");
		addClickArea(GuiExtractor.Fermenter.class, 90, 19, 20, 33, "ieFermenter");
		addClickArea(GuiRefinery.class, 92, 24, 14, 20, "ieRefinery");
		addClickArea(GuiArcFurnace.class, 81, 38, 23, 35, "ieArcFurnace", "ieArcRecycling");
		addClickArea(GuiStonecutter.class, 46, 40, 5, 6, "ieStonecutting");
		addClickArea(GuiMixer.class, 52, 11, 16, 47, "ieMixer", "ieMixerPotions");
		addClickArea(GuiModWorkbench.class, 4, 41, 53, 18, "ieBlueprintCrafting");
		addClickArea(GuiAutoWorkbench.class, 90, 12, 39, 37, "ieBlueprintCrafting");
		TemplateRecipeHandler.RecipeTransferRectHandler.registerRectsToGuis(Collections.singletonList(GuiCraftingTable.class),
				Collections.singletonList(new TemplateRecipeHandler.RecipeTransferRect(getClickArea(88, 31, 28, 23), "crafting")));
	}
	
	/** Clicking there shows all recipes of these handlers */
	private static void addClickArea(Class<? extends GuiContainer> gui, int x, int y, int width, int height, String... handlers)
	{
		TemplateRecipeHandler.RecipeTransferRectHandler.registerRectsToGuis(Collections.singletonList(gui),
				Collections.singletonList(new TemplateRecipeHandler.RecipeTransferRect(getClickArea(x, y, width, height), NEIMachineHandler.ALL_RECIPES, (Object[])handlers)));
	}
	/** NEI measures from the corner of its pages */
	private static Rectangle getClickArea(int x, int y, int width, int height)
	{
		return new Rectangle(x-5, y-11, width, height);
	}
	void registerDualHandler(Object handler)
	{
		API.registerRecipeHandler((ICraftingHandler) handler);
		API.registerUsageHandler((IUsageHandler) handler);
	}


	@Override
	public String getName()
	{
		return "Immersive Engineering NEI";
	}
	@Override
	public String getVersion()
	{
		return ImmersiveEngineering.VERSION;
	}
}
