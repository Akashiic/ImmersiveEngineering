package blusunrize.immersiveengineering.client.nei;

import java.util.Map.Entry;

import net.minecraftforge.oredict.OreDictionary;
import static codechicken.lib.gui.GuiDraw.changeTexture;
import static codechicken.lib.gui.GuiDraw.drawTexturedModalRect;
import blusunrize.immersiveengineering.api.crafting.BlastFurnaceRecipe;

/** How long the fuels of the blast furnace burn */
public class NEIBlastFuelHandler extends NEIMachineHandler<Entry<Object, Integer>>
{
	public NEIBlastFuelHandler()
	{
		super("gui.immersiveengineering.blastFurnace.fuel", "ieBlastFuel", 86, 36);
	}
	@Override
	protected Iterable<Entry<Object, Integer>> getRecipes()
	{
		return BlastFurnaceRecipe.blastFuels.entrySet();
	}
	@Override
	protected void addSlots(Entry<Object, Integer> fuel, Layout layout)
	{
		Object item = fuel.getKey();
		layout.input(item instanceof String?OreDictionary.getOres((String)item): item, 1, 17);
	}
	@Override
	protected void drawPicture()
	{
		changeTexture("textures/gui/container/furnace.png");
		drawTexturedModalRect(0, 0, 55, 36, 18, 36);
	}
	@Override
	protected void draw(Entry<Object, Integer> fuel)
	{
		int gone = 14*(cycleticks%80)/80;
		drawTexturedModalRect(1, gone, 176, gone, 14, 14-gone);
		drawText(getSeconds(fuel.getValue()/20*20), 24, 12);
	}
}
