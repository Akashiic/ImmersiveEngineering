package blusunrize.immersiveengineering.client.gui;

import net.minecraft.client.gui.GuiTextField;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;
import blusunrize.immersiveengineering.common.blocks.TileEntityIEBase;
import blusunrize.immersiveengineering.common.gui.ContainerMachine;
import blusunrize.immersiveengineering.common.gui.IGuiState;

/** A GUI with a name that can be changed, where others have their title */
public abstract class GuiNamed<T extends TileEntityIEBase & IGuiState> extends GuiMachine<T>
{
	private final int maxNameLength;
	protected GuiTextField nameField;
	protected GuiNamed(ContainerMachine<T> container, String name, int maxNameLength)
	{
		super(container, name);
		this.maxNameLength = maxNameLength;
	}
	protected abstract String getName();
	protected abstract void setName(String name);
	@Override
	public void initGui()
	{
		super.initGui();
		Keyboard.enableRepeatEvents(true);
		String name = nameField==null?getName(): nameField.getText();
		nameField = new GuiTextField(fontRendererObj, guiLeft+8, guiTop+6, 162, 12);
		nameField.setTextColor(ORANGE);
		nameField.setEnableBackgroundDrawing(false);
		nameField.setMaxStringLength(maxNameLength);
		nameField.setText(name);
	}
	@Override
	public void onGuiClosed()
	{
		super.onGuiClosed();
		Keyboard.enableRepeatEvents(false);
	}
	@Override
	protected void keyTyped(char typed, int key)
	{
		if(key==Keyboard.KEY_ESCAPE || !nameField.isFocused())
		{
			super.keyTyped(typed, key);
			return;
		}
		String before = nameField.getText();
		nameField.textboxKeyTyped(typed, key);
		if(!before.equals(nameField.getText()))
			setName(nameField.getText());
	}
	@Override
	protected void mouseClicked(int mouseX, int mouseY, int button)
	{
		super.mouseClicked(mouseX, mouseY, button);
		nameField.mouseClicked(mouseX, mouseY, button);
	}
	@Override
	public void updateScreen()
	{
		super.updateScreen();
		nameField.updateCursorCounter();
	}
	@Override
	protected void drawBackground()
	{
		nameField.drawTextBox();
		GL11.glColor4f(1, 1, 1, 1);
		bindTexture();
	}
}
