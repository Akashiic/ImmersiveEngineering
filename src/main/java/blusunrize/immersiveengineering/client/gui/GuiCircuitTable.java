package blusunrize.immersiveengineering.client.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;
import blusunrize.immersiveengineering.api.tool.LogicCircuitHandler.LogicCircuitInstruction;
import blusunrize.immersiveengineering.api.tool.LogicCircuitHandler.LogicCircuitOperator;
import blusunrize.immersiveengineering.api.tool.LogicCircuitHandler.LogicCircuitRegister;
import blusunrize.immersiveengineering.common.blocks.wooden.TileEntityCircuitTable;
import blusunrize.immersiveengineering.common.gui.ContainerCircuitTable;
import blusunrize.immersiveengineering.common.items.ItemLogicCircuitBoard;
import blusunrize.immersiveengineering.common.util.Lib;
import blusunrize.immersiveengineering.common.util.RedstoneChannels;

public class GuiCircuitTable extends GuiMachine<TileEntityCircuitTable>
{
	private static final int LIGHT_GRAY = 0xd3d3d3;
	private static final int GREEN = 0x00ff00;
	private static final int RED = 0xff0000;

	private final ContainerCircuitTable container;
	private final List<String> operators = new ArrayList<String>();
	private final RegisterButton[] inputs = new RegisterButton[2];
	private RegisterButton output;
	private GuiTextList operatorList;
	private GuiTextField name;
	private int operator = -1;
	private LogicCircuitInstruction instruction;
	private LogicCircuitInstruction lastEdit;

	public GuiCircuitTable(InventoryPlayer player, TileEntityCircuitTable table)
	{
		super(new ContainerCircuitTable(player, table), "circuit_table");
		container = (ContainerCircuitTable)inventorySlots;
		xSize = 234;
		ySize = 182;
		addEnergy(table.energy, 217, 26);
		for(LogicCircuitOperator operator : LogicCircuitOperator.values())
			operators.add(operator.name());
	}

	/** Shows a register and goes on to the next one when it is clicked */
	private class RegisterButton extends GuiButton
	{
		private int state;
		private RegisterButton(int id, int x, int y, int state)
		{
			super(id, guiLeft+x, guiTop+y, 18, 18, "");
			this.state = state;
		}
		private LogicCircuitRegister getRegister()
		{
			return LogicCircuitRegister.values()[state];
		}
		private boolean isHovered(int mouseX, int mouseY)
		{
			return visible && mouseX>=xPosition && mouseY>=yPosition && mouseX<xPosition+width && mouseY<yPosition+height;
		}
		@Override
		public void drawButton(Minecraft mc, int mouseX, int mouseY)
		{
			if(!visible)
				return;
			GL11.glColor4f(1, 1, 1, 1);
			drawSprite("circuit_table/register_button", xPosition, yPosition, width, height);
			if(getRegister().isColour())
				drawRect(xPosition+3, yPosition+3, xPosition+15, yPosition+15, 0xff000000|RedstoneChannels.getColour(state));
			else
				fontRendererObj.drawString(getRegister().name(), xPosition+3, yPosition+5, isHovered(mouseX, mouseY)?ORANGE: 0xe0e0e0);
			GL11.glColor4f(1, 1, 1, 1);
		}
		/** @return whether the key chose another register: a number, or the first letter of a colour */
		private boolean type(char typed)
		{
			if(typed>='0' && typed<='7')
			{
				state = LogicCircuitRegister.COLOURS+typed-'0';
				return true;
			}
			typed = Character.toLowerCase(typed);
			for(int i=0; i<LogicCircuitRegister.COLOURS; i++)
			{
				int next = state<LogicCircuitRegister.COLOURS?(state+1+i)%LogicCircuitRegister.COLOURS: i;
				String name = RedstoneChannels.getName(next).toLowerCase(Locale.ROOT);
				if(!name.isEmpty() && name.charAt(0)==typed)
				{
					state = next;
					return true;
				}
			}
			return false;
		}
	}

	@Override
	@SuppressWarnings("unchecked")
	public void initGui()
	{
		super.initGui();
		Keyboard.enableRepeatEvents(true);
		operatorList = new GuiTextList(guiLeft+58, guiTop+17, 36, 55, 1, 0xe0e0e0, ORANGE);
		operatorList.shadow = true;
		output = new RegisterButton(0, 121, 56, output==null?0: output.state);
		buttonList.add(output);
		for(int i=0; i<inputs.length; i++)
			buttonList.add(inputs[i] = new RegisterButton(1+i, 0, 18, inputs[i]==null?0: inputs[i].state));
		String text = name==null?"": name.getText();
		name = new GuiTextField(fontRendererObj, guiLeft+172, guiTop+10, 54, 12);
		name.setEnableBackgroundDrawing(false);
		name.setTextColor(0xffffff);
		name.setMaxStringLength(50);
		name.setText(text);
		lastEdit = null;
		setOperator(operator);
	}
	@Override
	public void onGuiClosed()
	{
		super.onGuiClosed();
		Keyboard.enableRepeatEvents(false);
	}
	private void setOperator(int operator)
	{
		this.operator = operator;
		operatorList.selected = operator;
		int count = operator<0?0: LogicCircuitOperator.values()[operator].getArgumentCount();
		for(int i=0; i<inputs.length; i++)
		{
			inputs[i].visible = i<count;
			inputs[i].xPosition = guiLeft+130-(count*10-1)+20*i;
		}
	}
	private void copy(LogicCircuitInstruction from)
	{
		setOperator(from.getOperator().ordinal());
		output.state = from.getOutput().ordinal();
		for(int i=0; i<from.getInputs().length; i++)
			inputs[i].state = from.getInputs()[i].ordinal();
	}
	private void updateInstruction()
	{
		instruction = null;
		if(operator>=0)
		{
			LogicCircuitOperator chosen = LogicCircuitOperator.values()[operator];
			LogicCircuitRegister[] registers = new LogicCircuitRegister[chosen.getArgumentCount()];
			for(int i=0; i<registers.length; i++)
				registers[i] = inputs[i].getRegister();
			instruction = new LogicCircuitInstruction(chosen, output.getRegister(), registers);
		}
		container.setInstruction(instruction, name.getText());
		NBTTagCompound message = instruction==null?new NBTTagCompound(): instruction.serialize();
		if(instruction!=null && !name.getText().isEmpty())
			message.setString("itemName", name.getText());
		sendToServer(message);
	}
	@Override
	public void updateScreen()
	{
		super.updateScreen();
		name.updateCursorCounter();
		LogicCircuitInstruction edit = container.getEditInstruction();
		if(edit==null?lastEdit==null: edit.equals(lastEdit))
			return;
		lastEdit = edit;
		if(edit!=null)
		{
			copy(edit);
			ItemStack stack = machine.getStackInSlot(TileEntityCircuitTable.EDIT_SLOT);
			if(stack.hasDisplayName())
				name.setText(stack.getDisplayName());
		}
		updateInstruction();
	}
	@Override
	protected void actionPerformed(GuiButton button)
	{
		if(!(button instanceof RegisterButton))
			return;
		RegisterButton register = (RegisterButton)button;
		register.state = (register.state+1)%LogicCircuitRegister.values().length;
		updateInstruction();
	}
	@Override
	protected void mouseClicked(int mouseX, int mouseY, int button)
	{
		LogicCircuitInstruction held = ItemLogicCircuitBoard.getInstruction(mc.thePlayer.inventory.getItemStack());
		if(held!=null && isMouseIn(mouseX, mouseY, 52, 7, 100, 70))
		{
			copy(held);
			updateInstruction();
			return;
		}
		super.mouseClicked(mouseX, mouseY, button);
		name.mouseClicked(mouseX, mouseY, button);
		int line = lastEdit!=null?-1: operatorList.getLineAt(fontRendererObj, mouseX, mouseY, operators.size());
		if(line>=0)
		{
			mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1));
			setOperator(line);
			updateInstruction();
		}
	}
	@Override
	public void handleMouseInput()
	{
		super.handleMouseInput();
		int wheel = Mouse.getEventDWheel();
		if(wheel!=0)
			operatorList.scroll(wheel);
	}
	@Override
	protected void keyTyped(char typed, int key)
	{
		if(key!=Keyboard.KEY_ESCAPE && name.isFocused())
		{
			String before = name.getText();
			name.textboxKeyTyped(typed, key);
			if(!before.equals(name.getText()))
				updateInstruction();
			return;
		}
		int mouseX = Mouse.getX()*width/mc.displayWidth, mouseY = height-Mouse.getY()*height/mc.displayHeight-1;
		for(Object button : buttonList)
			if(button instanceof RegisterButton && ((RegisterButton)button).isHovered(mouseX, mouseY))
			{
				if(((RegisterButton)button).type(typed))
					updateInstruction();
				else
					super.keyTyped(typed, key);
				return;
			}
		super.keyTyped(typed, key);
	}

	@Override
	protected void drawBackground()
	{
		int mouseX = Mouse.getX()*width/mc.displayWidth, mouseY = height-Mouse.getY()*height/mc.displayHeight-1;
		name.drawTextBox();
		operatorList.draw(fontRendererObj, operators, lastEdit!=null?-1: mouseX, mouseY, this::drawSprite);
		GL11.glColor4f(1, 1, 1, 1);
		bindTexture();
	}
	private void drawLabel(String key, int x, int y)
	{
		drawCenteredString(fontRendererObj, StatCollector.translateToLocal(Lib.GUI_CONFIG+"circuit_table."+key), x, y, LIGHT_GRAY);
	}
	@Override
	protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY)
	{
		drawLabel("operator", 76, 4);
		drawLabel("inputs", 130, 8);
		drawLabel("outputs", 130, 42);
		for(int i=0; i<TileEntityCircuitTable.SLOT_TYPES.length; i++)
		{
			int amount = 0;
			int colour = LIGHT_GRAY;
			if(instruction!=null && lastEdit==null)
			{
				amount = TileEntityCircuitTable.getIngredientAmount(instruction, i);
				ItemStack stack = machine.getStackInSlot(i);
				colour = (stack==null?0: stack.stackSize)>=amount?GREEN: RED;
			}
			fontRendererObj.drawStringWithShadow("x "+amount, 30, 18+20*i, colour);
		}
	}
	@Override
	protected void addTooltip(int mouseX, int mouseY, List<String> tooltip)
	{
		String gray = EnumChatFormatting.GRAY.toString();
		for(int i=0; i<=TileEntityCircuitTable.EDIT_SLOT; i++)
		{
			Slot slot = inventorySlots.getSlot(i);
			if(!slot.getHasStack() && isMouseIn(mouseX, mouseY, slot.xDisplayPosition, slot.yDisplayPosition, 16, 16))
				tooltip.add(gray+StatCollector.translateToLocal(Lib.CANON_DESC+"info.circuit_table.slot."+(i==TileEntityCircuitTable.EDIT_SLOT?"edit": TileEntityCircuitTable.SLOT_TYPES[i])));
		}
		ItemStack held = mc.thePlayer.inventory.getItemStack();
		if(held!=null && held.getItem() instanceof ItemLogicCircuitBoard && isMouseIn(mouseX, mouseY, 52, 7, 48, 63))
			tooltip.add(gray+StatCollector.translateToLocal(Lib.CANON_DESC+"info.circuit_table.copy"));
		for(Object button : buttonList)
			if(button instanceof RegisterButton && ((RegisterButton)button).isHovered(mouseX, mouseY))
				tooltip.add(((RegisterButton)button).getRegister().getDescription());
	}
}
