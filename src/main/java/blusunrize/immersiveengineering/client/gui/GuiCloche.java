package blusunrize.immersiveengineering.client.gui;

import java.util.List;

import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.StatCollector;
import org.lwjgl.opengl.GL11;
import blusunrize.immersiveengineering.common.Config;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityCloche;
import blusunrize.immersiveengineering.common.gui.ContainerCloche;
import blusunrize.immersiveengineering.common.util.Lib;
import blusunrize.immersiveengineering.common.util.Utils;

public class GuiCloche extends GuiMachine<TileEntityCloche>
{
	public GuiCloche(InventoryPlayer player, TileEntityCloche cloche)
	{
		super(new ContainerCloche(player, cloche), "cloche");
		addTank(cloche.tank, 8, 8, 16, 47, "cloche/tank_overlay", 20, 51);
		addEnergy(cloche.energyStorage, 158, 22);
		add(new Area(30, 22, 7, 47)
		{
			private float getFill()
			{
				return machine.fertilizerAmount/(float)Config.getInt("cloche_fertilizer");
			}
			@Override
			protected void draw(int x, int y)
			{
				int stored = (int)(height*getFill());
				drawGradientRect(x, y+height-stored, x+width, y+height, 0xff95ed00, 0xff8a5a00);
				GL11.glColor4f(1, 1, 1, 1);
			}
			@Override
			protected void addTooltip(List<String> tooltip)
			{
				tooltip.add(StatCollector.translateToLocalFormatted(Lib.CANON_DESC+"info.fertFill", Utils.formatDouble(getFill(), "0.00")));
				tooltip.add(StatCollector.translateToLocalFormatted(Lib.CANON_DESC+"info.fertMod", Utils.formatDouble(machine.fertilizerMod, "0.00")));
			}
		});
	}
	@Override
	protected void drawBackground()
	{
		if(machine.getGuiProgress()>0)
			drawSprite("cloche/progress", guiLeft+101, guiTop+36, 0, 0, (int)Math.max(1, machine.getGuiProgress()*12), 12, 12, 12);
	}
}
