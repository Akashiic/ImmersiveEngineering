package blusunrize.immersiveengineering.client.gui;

import java.util.List;
import java.util.function.BooleanSupplier;

import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.StatCollector;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityTurret;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityTurretChem;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityTurretGun;
import blusunrize.immersiveengineering.common.gui.ContainerTurret;
import blusunrize.immersiveengineering.common.util.Lib;

public class GuiTurret extends GuiMachine<TileEntityTurret>
{
	private static final String TEXT = Lib.GUI_CONFIG+"turret.";
	private static final int ADD = 0;
	private static final int BLACKLIST = 1;
	private static final int ANIMALS = 2;
	private static final int PLAYERS = 3;
	private static final int NEUTRALS = 4;
	/** Whether casings are thrown out or whether the fluid burns */
	private static final int SPECIAL = 5;

	private final TileEntityTurretGun gun;
	private final TileEntityTurretChem chem;
	private GuiTextField nameField;
	private GuiTextList names;

	public GuiTurret(InventoryPlayer player, TileEntityTurret turret)
	{
		super(new ContainerTurret(player, turret), "turret");
		ySize = 190;
		gun = turret instanceof TileEntityTurretGun?(TileEntityTurretGun)turret: null;
		chem = turret instanceof TileEntityTurretChem?(TileEntityTurretChem)turret: null;
		addEnergy(turret.energyStorage, 158, 16);
		if(chem!=null)
			addTank(chem.tank, 134, 16, 16, 47, "turret/tank_overlay", 20, 51);
	}
	@Override
	@SuppressWarnings("unchecked")
	public void initGui()
	{
		super.initGui();
		Keyboard.enableRepeatEvents(true);
		String name = nameField==null?"": nameField.getText();
		nameField = new GuiTextField(fontRendererObj, guiLeft+11, guiTop+88, 58, 12);
		nameField.setEnableBackgroundDrawing(false);
		nameField.setMaxStringLength(30);
		nameField.setText(name);
		names = new GuiTextList(guiLeft+10, guiTop+10, 60, 72, 2, 0xe0e0e0, ORANGE);
		buttonList.clear();
		buttonList.add(new AddButton());
		buttonList.add(new Checkbox(BLACKLIST, 10, "blacklist", () -> !machine.whitelist));
		buttonList.add(new Checkbox(ANIMALS, 26, "animals", () -> machine.attackAnimals));
		buttonList.add(new Checkbox(PLAYERS, 42, "players", () -> machine.attackPlayers));
		buttonList.add(new Checkbox(NEUTRALS, 58, "neutrals", () -> machine.attackNeutrals));
		if(gun!=null)
			buttonList.add(new SpriteButton(SPECIAL, 134, 31, 16, 16, () -> gun.expelCasings?"turret/eject": "turret/no_eject", () -> gun.expelCasings?"turret/eject": "turret/no_eject"));
		else
			buttonList.add(new SpriteButton(SPECIAL, 135, 68, 14, 14, () -> chem.ignite?"turret/burn": "turret/no_burn", () -> chem.ignite?"turret/burn": "turret/no_burn"));
	}
	@Override
	public void onGuiClosed()
	{
		super.onGuiClosed();
		Keyboard.enableRepeatEvents(false);
	}
	@Override
	public void updateScreen()
	{
		super.updateScreen();
		nameField.updateCursorCounter();
	}

	@Override
	protected void actionPerformed(GuiButton button)
	{
		NBTTagCompound message = new NBTTagCompound();
		switch(button.id)
		{
			case ADD:
				addName();
				return;
			case BLACKLIST:
				message.setBoolean("whitelist", !machine.whitelist);
				break;
			case ANIMALS:
				message.setBoolean("attackAnimals", !machine.attackAnimals);
				break;
			case PLAYERS:
				message.setBoolean("attackPlayers", !machine.attackPlayers);
				break;
			case NEUTRALS:
				message.setBoolean("attackNeutrals", !machine.attackNeutrals);
				break;
			default:
				if(gun!=null)
					message.setBoolean("expelCasings", !gun.expelCasings);
				else
					message.setBoolean("ignite", !chem.ignite);
		}
		sendToServer(message);
	}
	private void addName()
	{
		String name = nameField.getText();
		nameField.setText("");
		if(machine.names.contains(name))
			return;
		NBTTagCompound message = new NBTTagCompound();
		message.setString("add", name);
		sendToServer(message);
	}
	@Override
	protected void keyTyped(char typed, int key)
	{
		if(key==Keyboard.KEY_ESCAPE || !nameField.isFocused())
			super.keyTyped(typed, key);
		else if(key==Keyboard.KEY_RETURN)
			addName();
		else
			nameField.textboxKeyTyped(typed, key);
	}
	@Override
	protected void mouseClicked(int mouseX, int mouseY, int button)
	{
		super.mouseClicked(mouseX, mouseY, button);
		nameField.mouseClicked(mouseX, mouseY, button);
		int line = names.getLineAt(fontRendererObj, mouseX, mouseY, machine.names.size());
		if(line<0)
			return;
		NBTTagCompound message = new NBTTagCompound();
		message.setInteger("remove", line);
		sendToServer(message);
	}
	@Override
	public void handleMouseInput()
	{
		super.handleMouseInput();
		names.scroll(Mouse.getEventDWheel());
	}

	@Override
	protected void drawBackground()
	{
		if(gun!=null)
		{
			drawDarkSlot(134, 13);
			drawDarkSlot(134, 49);
		}
		else
			drawTexturedModalRect(guiLeft+132, guiTop+14, 176, 0, 20, 51);
		int mouseX = Mouse.getX()*width/mc.displayWidth, mouseY = height-Mouse.getY()*height/mc.displayHeight-1;
		names.draw(fontRendererObj, machine.names, mouseX, mouseY, this::drawSprite);
		nameField.drawTextBox();
		GL11.glColor4f(1, 1, 1, 1);
		bindTexture();
	}
	private void drawDarkSlot(int x, int y)
	{
		int left = guiLeft+x, top = guiTop+y;
		drawRect(left-1, top-1, left+16, top, 0x77222222);
		drawRect(left-1, top, left, top+16, 0x77222222);
		drawRect(left, top+16, left+17, top+17, 0x77999999);
		drawRect(left+16, top, left+17, top+16, 0x77999999);
		drawRect(left, top, left+16, top+16, 0x77111111);
		GL11.glColor4f(1, 1, 1, 1);
		bindTexture();
	}
	@Override
	protected void addTooltip(int mouseX, int mouseY, List<String> tooltip)
	{
		if(gun!=null && isMouseIn(mouseX, mouseY, 134, 31, 16, 16))
			tooltip.add(StatCollector.translateToLocal(TEXT+"expel_casings_"+(gun.expelCasings?"on": "off")));
		if(chem!=null && isMouseIn(mouseX, mouseY, 135, 68, 14, 14))
			tooltip.add(StatCollector.translateToLocal(TEXT+"ignite_fluid"));
	}
	@Override
	protected int getInventoryLabelY()
	{
		return 99;
	}

	private class AddButton extends SpriteButton
	{
		AddButton()
		{
			super(ADD, 74, 84, 24, 16, () -> "turret/button_add", () -> "turret/button_add");
		}
		@Override
		public void drawButton(Minecraft mc, int mouseX, int mouseY)
		{
			super.drawButton(mc, mouseX, mouseY);
			boolean hovered = isMouseIn(mouseX, mouseY, 74, 84, 24, 16);
			drawCenteredString(fontRendererObj, StatCollector.translateToLocal(TEXT+"add"), xPosition+width/2, yPosition+height/2-3, hovered?ORANGE: 0xe0e0e0);
		}
	}
	private class Checkbox extends SpriteButton
	{
		private final BooleanSupplier state;
		private final String label;
		private final int top;

		Checkbox(int id, int y, String label, BooleanSupplier state)
		{
			super(id, 74, y, 8, 8, () -> "hud/checkbox", () -> "hud/checkbox");
			this.top = y;
			this.label = label;
			this.state = state;
		}
		@Override
		public void drawButton(Minecraft mc, int mouseX, int mouseY)
		{
			super.drawButton(mc, mouseX, mouseY);
			int colour = isMouseIn(mouseX, mouseY, 74, top, 8, 8)?ORANGE: 0xe0e0e0;
			fontRendererObj.drawString(StatCollector.translateToLocal(TEXT+label), xPosition+width+1, yPosition+height/2-3, colour);
			if(state.getAsBoolean())
				drawCenteredString(fontRendererObj, "\u2714", xPosition+width/2, yPosition-2, colour);
		}
	}
}
