package blusunrize.immersiveengineering.client.gui;

import java.util.List;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.StatCollector;
import org.lwjgl.opengl.GL11;
import static blusunrize.immersiveengineering.common.gui.ContainerShelf.COLUMN_WIDTH;
import static blusunrize.immersiveengineering.common.gui.ContainerShelf.CRATE_SEGMENT;
import static blusunrize.immersiveengineering.common.gui.ContainerShelf.INVENTORY_SEGMENT;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityShelf;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Cell;
import blusunrize.immersiveengineering.common.gui.ContainerShelf;
import blusunrize.immersiveengineering.common.util.Lib;
import blusunrize.immersiveengineering.common.util.inventory.CrateVariant;

public class GuiShelf extends GuiMachine<TileEntityShelf>
{
	private static final int INVENTORY_X = COLUMN_WIDTH/2;
	private static final int INVENTORY_Y = 2*CRATE_SEGMENT;
	private static final int BUTTON_X = INVENTORY_X+COLUMN_WIDTH+2;

	private final ContainerShelf container;

	public GuiShelf(InventoryPlayer player, TileEntityShelf machine, Cell clicked)
	{
		super(new ContainerShelf(player, machine, clicked), "shelf");
		this.container = (ContainerShelf)inventorySlots;
		this.xSize = 2*COLUMN_WIDTH;
		this.ySize = INVENTORY_Y+INVENTORY_SEGMENT;
	}
	@Override
	@SuppressWarnings("unchecked")
	public void initGui()
	{
		super.initGui();
		buttonList.clear();
		buttonList.add(new SpriteButton(0, BUTTON_X, INVENTORY_Y, 16, 16, () -> "shelf/swap", () -> "shelf/swap"));
	}
	@Override
	protected void actionPerformed(GuiButton button)
	{
		container.setBackside(!container.isBackside());
		NBTTagCompound message = new NBTTagCompound();
		message.setBoolean("backside", container.isBackside());
		sendToServer(message);
	}
	@Override
	public void drawScreen(int mouseX, int mouseY, float partial)
	{
		for(Object slot : container.inventorySlots)
			if(slot instanceof ContainerShelf.CrateSlot)
				((ContainerShelf.CrateSlot)slot).updatePlace();
		super.drawScreen(mouseX, mouseY, partial);
	}

	@Override
	protected void drawMainTexture()
	{
		int[] crates = container.getShownCrates();
		for(int i=0; i<crates.length; i++)
		{
			CrateVariant variant = CrateVariant.of(machine.getCrate(crates[i]));
			if(variant==null)
				continue;
			boolean coloured = variant.colour!=-1;
			if(coloured)
				GL11.glColor4f((variant.colour>>16&255)/255f, (variant.colour>>8&255)/255f, (variant.colour&255)/255f, 1);
			drawTexturedModalRect(guiLeft+i%2*COLUMN_WIDTH, guiTop+i/2*CRATE_SEGMENT, 0, INVENTORY_SEGMENT+(coloured?CRATE_SEGMENT: 0), COLUMN_WIDTH, CRATE_SEGMENT);
			GL11.glColor4f(1, 1, 1, 1);
		}
		drawTexturedModalRect(guiLeft+INVENTORY_X, guiTop+INVENTORY_Y, 0, 0, COLUMN_WIDTH, INVENTORY_SEGMENT);
	}
	@Override
	protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY)
	{
		int[] crates = container.getShownCrates();
		for(int i=0; i<crates.length; i++)
		{
			ItemStack crate = machine.getCrate(crates[i]);
			if(crate!=null)
				fontRendererObj.drawString(crate.getDisplayName(), 8+i%2*COLUMN_WIDTH, 3+i/2*CRATE_SEGMENT, ORANGE);
		}
		fontRendererObj.drawString(StatCollector.translateToLocal("container.inventory"), INVENTORY_X+8, INVENTORY_Y+3, ORANGE);
	}
	@Override
	protected void addTooltip(int mouseX, int mouseY, List<String> tooltip)
	{
		if(isMouseIn(mouseX, mouseY, BUTTON_X, INVENTORY_Y, 16, 16)&&mc.thePlayer.inventory.getItemStack()==null)
			tooltip.add(StatCollector.translateToLocal(Lib.GUI_CONFIG+"shelf.swap"));
	}
}
