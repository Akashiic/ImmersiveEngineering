package blusunrize.immersiveengineering.client;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;
import blusunrize.immersiveengineering.api.ManualHelper;
import blusunrize.immersiveengineering.api.crafting.StackWithChance;
import blusunrize.immersiveengineering.api.excavator.MineralMix;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.util.Utils;
import blusunrize.lib.manual.IManualPage;
import blusunrize.lib.manual.ManualPages;

/** The pages of the manual about what an excavator can find */
final class MineralManual
{
	private MineralManual()
	{
	}

	static void addPages()
	{
		List<IManualPage> pages = new ArrayList<IManualPage>();
		pages.add(new ManualPages.Text(ManualHelper.getManual(), "minerals0"));
		pages.add(new ManualPages.Crafting(ManualHelper.getManual(), "minerals1", new ItemStack(IEContent.blockSampleDrill)));
		pages.add(new ManualPages.Text(ManualHelper.getManual(), "minerals2"));
		List<MineralMix> mixes = new ArrayList<MineralMix>(MineralMix.getAll());
		Collections.sort(mixes, Comparator.comparing(mix -> MineralMix.getLocalizedName(mix.id), String.CASE_INSENSITIVE_ORDER));
		for(MineralMix mix : mixes)
		{
			List<StackWithChance> outputs = new ArrayList<StackWithChance>(mix.outputs);
			Collections.sort(outputs, (a, b) -> Float.compare(b.chance, a.chance));
			ItemStack[] stacks = new ItemStack[outputs.size()];
			StringBuilder list = new StringBuilder();
			for(int i = 0; i<stacks.length; i++)
			{
				stacks[i] = outputs.get(i).stack;
				list.append("<br>").append(Utils.formatDouble(outputs.get(i).chance*100, "00.00").replaceAll("\\G0", " ")).append("% ").append(stacks[i].getDisplayName());
			}
			String name = StatCollector.translateToLocalFormatted("ie.manual.entry.mineralsDimAny", MineralMix.getLocalizedName(mix.id));
			pages.add(new ManualPages.ItemDisplay(ManualHelper.getManual(), StatCollector.translateToLocalFormatted("ie.manual.entry.minerals3", name, list), stacks));
		}
		ManualHelper.addEntry("minerals", ManualHelper.CAT_GENERAL, pages.toArray(new IManualPage[0]));
	}
}
