package blusunrize.immersiveengineering.client.gui;

import java.util.List;
import java.util.function.Supplier;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.StatCollector;
import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityMixer;
import blusunrize.immersiveengineering.common.gui.ContainerMixer;
import blusunrize.immersiveengineering.common.util.Lib;

public class GuiMixer extends GuiMachine<TileEntityMixer>
{
	private static final int TANK_X = 76;
	private static final int TANK_Y = 11;
	private static final int TANK_WIDTH = 58;
	private static final int TANK_HEIGHT = 47;

	public GuiMixer(InventoryPlayer player, TileEntityMixer machine)
	{
		super(new ContainerMixer(player, machine), "mixer");
		this.ySize = 167;
		addEnergy(machine.energyStorage, 158, 22);
	}
	@Override
	@SuppressWarnings("unchecked")
	public void initGui()
	{
		super.initGui();
		buttonList.clear();
		Supplier<String> sprite = () -> machine.outputAll?"mixer/output_all": "mixer/output_bottom";
		buttonList.add(new SpriteButton(0, 106, 61, 30, 16, sprite, sprite));
	}
	@Override
	protected void actionPerformed(GuiButton button)
	{
		NBTTagCompound message = new NBTTagCompound();
		message.setBoolean("outputAll", !machine.outputAll);
		sendToServer(message);
	}

	/** @return how high the fluids up to this one stand, which are stacked from the last to the first */
	private int getLevel(int index)
	{
		int amount = 0;
		for(int i=machine.tank.getFluidTypes()-1; i>=index; i--)
			amount += machine.tank.getFluidAt(i).amount;
		return (int)(TANK_HEIGHT*(amount/(float)machine.tank.getCapacity()));
	}
	@Override
	protected void drawBackground()
	{
		for(int i=0; i+1<machine.progress.length; i += 2)
		{
			int slot = machine.progress[i];
			int height = Math.max(1, (1000-machine.progress[i+1])*16/1000);
			drawSprite("mixer/progress", guiLeft+24+slot%2*21, guiTop+7+slot/2*18+16-height, 0, 16-height, 2, height, 3, 16);
		}
		for(int i=machine.tank.getFluidTypes()-1; i>=0; i--)
		{
			int bottom = getLevel(i+1);
			int top = getLevel(i);
			ClientUtils.drawRepeatedFluidIcon(machine.tank.getFluidAt(i), guiLeft+TANK_X, guiTop+TANK_Y+TANK_HEIGHT-top, TANK_WIDTH, top-bottom);
		}
		bindTexture();
	}
	@Override
	protected void addTooltip(int mouseX, int mouseY, List<String> tooltip)
	{
		if(isMouseIn(mouseX, mouseY, 106, 61, 30, 16))
			tooltip.add(StatCollector.translateToLocal(Lib.GUI_CONFIG+"mixer.output"+(machine.outputAll?"All": "Single")));
		if(!isMouseIn(mouseX, mouseY, TANK_X, TANK_Y, TANK_WIDTH, TANK_HEIGHT))
			return;
		int height = guiTop+TANK_Y+TANK_HEIGHT-mouseY;
		for(int i=machine.tank.getFluidTypes()-1; i>=0; i--)
			if(height<=getLevel(i))
			{
				addFluidTooltip(machine.tank.getFluidAt(i), machine.tank.getCapacity(), tooltip);
				return;
			}
		if(machine.tank.getFluidTypes()==0)
			tooltip.add(StatCollector.translateToLocal("gui.ImmersiveEngineering.empty"));
	}
}
