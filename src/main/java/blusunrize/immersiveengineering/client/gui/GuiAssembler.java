package blusunrize.immersiveengineering.client.gui;

import java.util.List;
import java.util.function.Supplier;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import org.lwjgl.opengl.GL11;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityAssembler;
import blusunrize.immersiveengineering.common.gui.ContainerAssembler;
import blusunrize.immersiveengineering.common.util.Lib;

public class GuiAssembler extends GuiMachine<TileEntityAssembler>
{
	public GuiAssembler(InventoryPlayer player, TileEntityAssembler machine)
	{
		super(new ContainerAssembler(player, machine), "assembler");
		xSize = 230;
		ySize = 218;
		addTank(machine.tanks[0], 204, 13, 16, 46, "assembler/tank_overlay", 20, 50);
		addTank(machine.tanks[1], 182, 70, 16, 46, "assembler/tank_overlay", 20, 50);
		addTank(machine.tanks[2], 204, 70, 16, 46, "assembler/tank_overlay", 20, 50);
		addEnergy(machine.energyStorage, 187, 13);
	}
	public TileEntityAssembler getMachine()
	{
		return machine;
	}

	@Override
	@SuppressWarnings("unchecked")
	public void initGui()
	{
		super.initGui();
		buttonList.clear();
		for(int i=0; i<TileEntityAssembler.NUM_PATTERNS; i++)
			buttonList.add(new SpriteButton(i, 11+i*59, 67, 10, 10, () -> "assembler/clear", () -> "assembler/clear_hovered"));
		Supplier<String> recursive = () -> machine.recursiveIngredients?"assembler/recursive": "assembler/no_recursive";
		buttonList.add(new SpriteButton(3, 162, 69, 16, 16, recursive, recursive));
	}
	@Override
	protected void actionPerformed(GuiButton button)
	{
		NBTTagCompound message = new NBTTagCompound();
		message.setInteger("buttonID", button.id);
		sendToServer(message);
	}

	/** @return what a pattern makes, while nothing waits in the slot */
	private ItemStack getShownOutput(int pattern)
	{
		return machine.inventory.stacks[18+pattern]==null?machine.patterns[pattern].getOutput(): null;
	}
	@Override
	protected void drawBackground()
	{
		for(int i=0; i<TileEntityAssembler.NUM_PATTERNS; i++)
		{
			ItemStack output = getShownOutput(i);
			if(output==null)
				continue;
			drawStack(output, guiLeft+27+i*58, guiTop+64, EnumChatFormatting.GRAY.toString()+output.stackSize);
			shade(guiLeft+27+i*58, guiTop+64);
			GL11.glEnable(GL11.GL_BLEND);
			bindTexture();
		}
	}
	@Override
	@SuppressWarnings("unchecked")
	protected void addTooltip(int mouseX, int mouseY, List<String> tooltip)
	{
		if(isMouseIn(mouseX, mouseY, 162, 69, 16, 16))
			tooltip.add(StatCollector.translateToLocal(Lib.GUI_CONFIG+"assembler."+(machine.recursiveIngredients?"recursiveIngredients": "nonRecursiveIngredients")));
		for(int i=0; i<TileEntityAssembler.NUM_PATTERNS; i++)
		{
			if(isMouseIn(mouseX, mouseY, 11+i*59, 67, 10, 10))
				tooltip.add(StatCollector.translateToLocal(Lib.GUI_CONFIG+"assembler.clearRecipe"));
			ItemStack output = getShownOutput(i);
			if(output!=null&&isMouseIn(mouseX, mouseY, 27+i*58, 64, 16, 16))
				tooltip.addAll(output.getTooltip(mc.thePlayer, false));
		}
	}
	@Override
	protected int getInventoryLabelY()
	{
		return 127;
	}
}
