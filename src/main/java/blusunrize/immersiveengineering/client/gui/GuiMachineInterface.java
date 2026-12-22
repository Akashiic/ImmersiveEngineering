package blusunrize.immersiveengineering.client.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

import net.minecraft.client.Minecraft;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import org.lwjgl.opengl.GL11;
import blusunrize.immersiveengineering.api.tool.MachineInterfaceHandler.CheckOption;
import blusunrize.immersiveengineering.api.tool.MachineInterfaceHandler.MachineCheck;
import blusunrize.immersiveengineering.common.blocks.wooden.TileEntityMachineInterface;
import blusunrize.immersiveengineering.common.blocks.wooden.TileEntityMachineInterface.Configuration;
import blusunrize.immersiveengineering.common.util.Lib;
import blusunrize.immersiveengineering.common.util.RedstoneChannels;

public class GuiMachineInterface extends GuiTile<TileEntityMachineInterface>
{
	private static final String NAME = "machine_interface.";
	private static final int ROWS = 6;
	private static final int ROW_HEIGHT = 24;
	/** The parts of the texture that are not repeated */
	private static final int LEFT_WIDTH = 23, MIDDLE_WIDTH = 16, RIGHT_WIDTH = 41;

	private final List<Configuration> configurations;
	private MachineCheck<?>[] checks;
	private int middleParts;
	private int checkWidth;
	private int optionWidth;
	private int scroll = 0;

	public GuiMachineInterface(TileEntityMachineInterface machine)
	{
		super(machine, 144, 186);
		configurations = new ArrayList<Configuration>(machine.configurations);
	}
	private static String getName(MachineCheck<?> check)
	{
		return translate(Lib.GUI_CONFIG+NAME+"check."+check.getName());
	}
	private static String getName(CheckOption<?> option)
	{
		return translate(Lib.GUI_CONFIG+NAME+"option."+option.getName());
	}
	@Override
	public void initGui()
	{
		checks = tile.getChecks();
		if(checks!=null)
		{
			checkWidth = optionWidth = 0;
			for(MachineCheck<?> check : checks)
			{
				checkWidth = Math.max(checkWidth, mc.fontRenderer.getStringWidth(getName(check)));
				for(CheckOption<?> option : check.getOptions())
					optionWidth = Math.max(optionWidth, mc.fontRenderer.getStringWidth(getName(option)));
			}
			middleParts = (int)Math.ceil((80+checkWidth+optionWidth-28)/(float)MIDDLE_WIDTH);
			xSize = LEFT_WIDTH+MIDDLE_WIDTH*middleParts+RIGHT_WIDTH;
		}
		super.initGui();
	}
	private void rebuild()
	{
		buttonList.clear();
		addButtons();
	}
	@Override
	protected void addButtons()
	{
		if(checks==null)
			return;
		for(int row=0; row<ROWS && row+scroll<configurations.size(); row++)
			addRow(row+scroll, 10+row*ROW_HEIGHT);
		add(new SettingButton(6, 162, 72, 18, () -> "machine_interface/add_button", this::addConfiguration)
		{
			@Override
			public void drawButton(Minecraft mc, int mouseX, int mouseY)
			{
				super.drawButton(mc, mouseX, mouseY);
				drawCenteredString(fontRendererObj, translate(Lib.GUI_CONFIG+NAME+"add"), xPosition+width/2, yPosition+(height-8)/2, isHovered(mouseX, mouseY)?0xffffa0: 0xe0e0e0);
			}
		});
		add(new DyeButton(xSize-40, 163, () -> tile.inputColour, colour -> {
			tile.inputColour = colour;
			send("inputColor", colour);
		}));
		add(new HoverButton(xSize-20, 12, 16, 12, "up", null, () -> scrollTo(scroll-1)));
		add(new HoverButton(xSize-20, 147, 16, 12, "down", null, () -> scrollTo(scroll+1)));
	}
	private void addRow(int index, int y)
	{
		Configuration configuration = configurations.get(index);
		add(new HoverButton(10, y, 16, 16, "delete", "remove", () -> {
			configurations.remove(index);
			NBTTagCompound message = new NBTTagCompound();
			message.setInteger("idx", index);
			message.setBoolean("delete", true);
			send(message);
			scrollTo(scroll);
		}));
		add(new DyeButton(30, y, () -> configuration.colour, colour -> {
			configuration.colour = colour;
			sendConfiguration(index);
		}));
		String[] names = new String[checks.length];
		for(int i=0; i<names.length; i++)
			names[i] = getName(checks[i]);
		int check = Math.min(configuration.check, checks.length-1);
		add(new SelectBox(50, y, checkWidth, names, () -> check, selected -> {
			configuration.check = selected;
			configuration.option = 0;
			sendConfiguration(index);
			rebuild();
		}));
		CheckOption<?>[] options = checks[check].getOptions();
		String[] optionNames = new String[options.length];
		for(int i=0; i<optionNames.length; i++)
			optionNames[i] = getName(options[i]);
		add(new SelectBox(74+checkWidth, y, optionWidth, optionNames, () -> Math.min(configuration.option, optionNames.length-1), selected -> {
			configuration.option = selected;
			sendConfiguration(index);
		}));
	}
	private void addConfiguration()
	{
		configurations.add(new Configuration());
		sendConfiguration(configurations.size()-1);
		scrollTo(Math.max(scroll, configurations.size()-ROWS));
	}
	private void scrollTo(int row)
	{
		scroll = Math.max(0, Math.min(row, configurations.size()-1));
		rebuild();
	}
	private void sendConfiguration(int index)
	{
		NBTTagCompound message = new NBTTagCompound();
		message.setInteger("idx", index);
		message.setTag("configuration", configurations.get(index).save());
		send(message);
	}

	@Override
	protected void drawBackground(int mouseX, int mouseY)
	{
		mc.getTextureManager().bindTexture(GuiMachine.getTexture("machine_interface"));
		GL11.glColor4f(1, 1, 1, 1);
		GL11.glEnable(GL11.GL_BLEND);
		if(checks==null)
		{
			int y = guiTop+(ySize-74)/2;
			drawTexturedModalRect(guiLeft, y, 112, 80, xSize, 106);
			fontRendererObj.drawSplitString(translate(Lib.GUI_CONFIG+NAME+"not_connected").replace("\\n", "\n"), guiLeft+12, y+14, 122, 0x555555);
			return;
		}
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, LEFT_WIDTH, ySize);
		for(int i=0; i<middleParts; i++)
			drawTexturedModalRect(guiLeft+LEFT_WIDTH+i*MIDDLE_WIDTH, guiTop, LEFT_WIDTH+2, 0, MIDDLE_WIDTH, ySize);
		drawTexturedModalRect(guiLeft+LEFT_WIDTH+middleParts*MIDDLE_WIDTH, guiTop, LEFT_WIDTH+MIDDLE_WIDTH+4, 0, RIGHT_WIDTH, ySize);
		String label = translate(Lib.GUI_CONFIG+NAME+"input_color");
		fontRendererObj.drawString(label, guiLeft+xSize-48-fontRendererObj.getStringWidth(label), guiTop+167, 0xe0e0e0);
	}

	private class HoverButton extends SettingButton
	{
		private final String name;
		private final String label;

		HoverButton(int x, int y, int width, int height, String name, String label, Runnable onClick)
		{
			super(x, y, width, height, null, onClick);
			this.name = name;
			this.label = label;
		}
		@Override
		public void drawButton(Minecraft mc, int mouseX, int mouseY)
		{
			drawSprite("machine_interface/"+name+(isHovered(mouseX, mouseY)?"_hovered": ""), xPosition, yPosition, width, height);
		}
		@Override
		protected void addTooltip(List<String> tooltip)
		{
			if(label!=null)
				tooltip.add(translate(Lib.GUI_CONFIG+NAME+label));
		}
	}
	/** Goes through the colours with every click */
	private class DyeButton extends SettingButton
	{
		private final IntSupplier colour;

		DyeButton(int x, int y, IntSupplier colour, IntConsumer onChanged)
		{
			super(x, y, 16, 16, () -> "machine_interface/color_button", () -> onChanged.accept(colour.getAsInt()+1&15));
			this.colour = colour;
		}
		@Override
		public void drawButton(Minecraft mc, int mouseX, int mouseY)
		{
			super.drawButton(mc, mouseX, mouseY);
			drawRect(xPosition+2, yPosition+2, xPosition+14, yPosition+14, 0xff000000|RedstoneChannels.getColour(colour.getAsInt()));
			GL11.glColor4f(1, 1, 1, 1);
		}
		@Override
		protected void addTooltip(List<String> tooltip)
		{
			tooltip.add(translate(Lib.GUI_CONFIG+"item_batcher.redstone_color"));
			tooltip.add(EnumChatFormatting.GRAY+RedstoneChannels.getName(colour.getAsInt()));
		}
	}
}
