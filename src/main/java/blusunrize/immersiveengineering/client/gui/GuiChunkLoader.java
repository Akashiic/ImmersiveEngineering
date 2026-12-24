package blusunrize.immersiveengineering.client.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityChunkLoader;
import blusunrize.immersiveengineering.common.gui.ContainerChunkLoader;

public class GuiChunkLoader extends GuiMachine<TileEntityChunkLoader>
{
	private static final int SLOT_X = 124;
	private static final int SLOT_Y = 94;

	private GuiTextList list;
	private int[] lastTiles;
	/** The places of the tiles by the name of their block */
	private final Map<String, List<Vec3>> tiles = new TreeMap<String, List<Vec3>>();
	private final List<String> lines = new ArrayList<String>();

	public GuiChunkLoader(InventoryPlayer player, TileEntityChunkLoader machine)
	{
		super(new ContainerChunkLoader(player, machine), "chunk_loader");
		this.ySize = 241;
		addEnergy(machine.energyStorage, 157, 96);
	}
	@Override
	public void initGui()
	{
		super.initGui();
		list = new GuiTextList(guiLeft+6, guiTop+52, 100, 86, 6, 0x918d85, 0xada9a1);
	}

	private void updateLines()
	{
		if(machine.nearbyTiles==lastTiles)
			return;
		lastTiles = machine.nearbyTiles;
		tiles.clear();
		lines.clear();
		for(int i=0; i+4<lastTiles.length; i += 5)
		{
			Item item = Item.getItemById(lastTiles[i]);
			String name = item==null?null: new ItemStack(item, 1, lastTiles[i+1]).getDisplayName();
			if(name==null)
				continue;
			if(!tiles.containsKey(name))
				tiles.put(name, new ArrayList<Vec3>());
			tiles.get(name).add(Vec3.createVectorHelper(lastTiles[i+2], lastTiles[i+3], lastTiles[i+4]));
		}
		for(Map.Entry<String, List<Vec3>> entry : tiles.entrySet())
			lines.add(entry.getValue().size()+"x "+entry.getKey());
	}
	@Override
	protected void drawBackground()
	{
		int height = Math.min(16, 16*machine.refreshTimer/(60*20));
		drawTexturedModalRect(guiLeft+141, guiTop+94+16-height, 176, 75+16-height, 2, height);
		updateLines();
		int mouseX = Mouse.getX()*width/mc.displayWidth;
		int mouseY = this.height-Mouse.getY()*this.height/mc.displayHeight-1;
		list.draw(fontRendererObj, lines, mouseX, mouseY, this::drawSprite);
		GL11.glColor4f(1, 1, 1, 1);
		bindTexture();
	}
	@Override
	protected void mouseClicked(int mouseX, int mouseY, int button)
	{
		super.mouseClicked(mouseX, mouseY, button);
		int line = button==0?list.getLineAt(fontRendererObj, mouseX, mouseY, lines.size()): -1;
		if(line<0)
			return;
		mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1));
		machine.showTiles(new ArrayList<List<Vec3>>(tiles.values()).get(line));
	}
	@Override
	public void handleMouseInput()
	{
		super.handleMouseInput();
		list.scroll(Mouse.getEventDWheel());
	}
	@Override
	protected void addTooltip(int mouseX, int mouseY, List<String> tooltip)
	{
		if(machine.inventory.stacks[0]==null&&isMouseIn(mouseX, mouseY, SLOT_X, SLOT_Y, 16, 16))
			tooltip.add(new ItemStack(Items.paper).getDisplayName());
	}
}
