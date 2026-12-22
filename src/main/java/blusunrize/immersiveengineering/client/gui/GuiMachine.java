package blusunrize.immersiveengineering.client.gui;

import java.util.Locale;
import net.minecraftforge.common.util.ForgeDirection;
import blusunrize.immersiveengineering.common.util.RedstoneChannels;
import java.util.function.IntSupplier;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import cofh.api.energy.IEnergyStorage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidTank;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.common.blocks.TileEntityIEBase;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.FurnaceHandler;
import blusunrize.immersiveengineering.common.fluids.FluidPotion;
import blusunrize.immersiveengineering.common.gui.ContainerMachine;
import blusunrize.immersiveengineering.common.gui.IGuiState;
import blusunrize.immersiveengineering.common.util.Lib;
import blusunrize.immersiveengineering.common.util.network.MessageTileSync;

/** The GUI of a machine with its tanks and energy */
public abstract class GuiMachine<T extends TileEntityIEBase & IGuiState> extends GuiContainer
{
	protected static final int ORANGE = 0xf78034;

	protected final T machine;
	private final ResourceLocation texture;
	private final List<Area> areas = new ArrayList<Area>();

	/** @param name how the canonical texture is called */
	protected GuiMachine(ContainerMachine<T> container, String name)
	{
		super(container);
		this.machine = container.machine;
		this.texture = getTexture(name);
	}
	protected static ResourceLocation getTexture(String name)
	{
		return new ResourceLocation("immersiveengineering", "textures/gui/"+name+".png");
	}

	/** A part of the GUI that shows something of the machine and explains it to the mouse */
	protected abstract class Area
	{
		final int x;
		final int y;
		final int width;
		final int height;

		protected Area(int x, int y, int width, int height)
		{
			this.x = x;
			this.y = y;
			this.width = width;
			this.height = height;
		}
		protected abstract void draw(int x, int y);
		protected abstract void addTooltip(List<String> tooltip);
	}
	protected void add(Area area)
	{
		areas.add(area);
	}
	/** @param overlay the name of the glass, which is drawn around the middle of the tank */
	protected void addTank(final IFluidTank tank, int x, int y, int width, int height, final String overlay, final int overlayWidth, final int overlayHeight)
	{
		add(new Area(x, y, width, height)
		{
			@Override
			protected void draw(int x, int y)
			{
				FluidStack fluid = tank.getFluid();
				if(fluid!=null&&fluid.getFluid()!=null)
				{
					int level = (int)(height*(fluid.amount/(float)tank.getCapacity()));
					ClientUtils.drawRepeatedFluidIcon(fluid, x, y+height-level, width, level);
					GL11.glColor4f(1, 1, 1, 1);
				}
				drawSprite(overlay, x+(width-overlayWidth)/2, y+(height-overlayHeight)/2, overlayWidth, overlayHeight);
			}
			@Override
			protected void addTooltip(List<String> tooltip)
			{
				addFluidTooltip(tank.getFluid(), tank.getCapacity(), tooltip);
			}
		});
	}
	protected void addEnergy(final IEnergyStorage energy, int x, int y)
	{
		add(new Area(x, y, 7, 46)
		{
			@Override
			protected void draw(int x, int y)
			{
				int stored = (int)(height*(energy.getEnergyStored()/(float)energy.getMaxEnergyStored()));
				drawGradientRect(x, y+height-stored, x+width, y+height, 0xffb51500, 0xff600b00);
				GL11.glColor4f(1, 1, 1, 1);
			}
			@Override
			protected void addTooltip(List<String> tooltip)
			{
				tooltip.add(energy.getEnergyStored()+"/"+energy.getMaxEnergyStored()+" RF");
			}
		});
	}
	/** @param capacity 0 if it is not known, less if the amount doesn't matter */
	public static void addFluidTooltip(FluidStack fluid, int capacity, List<String> tooltip)
	{
		boolean empty = fluid==null||fluid.getFluid()==null;
		int amount = empty?0: fluid.amount;
		tooltip.add(empty?StatCollector.translateToLocal("gui.ImmersiveEngineering.empty"): fluid.getFluid().getRarity(fluid).rarityColor+fluid.getLocalizedName());
		if(FluidPotion.isPotion(fluid))
			FluidPotion.addTooltip(FluidPotion.getPotion(fluid), tooltip);
		if(!empty&&ClientUtils.mc().gameSettings.advancedItemTooltips)
			if(!isShiftKeyDown())
				tooltip.add(StatCollector.translateToLocal(Lib.DESC_INFO+"holdShiftForInfo"));
			else
			{
				tooltip.add(EnumChatFormatting.DARK_GRAY+"Fluid Registry: "+fluid.getFluid().getName());
				tooltip.add(EnumChatFormatting.DARK_GRAY+"Density: "+fluid.getFluid().getDensity(fluid));
				tooltip.add(EnumChatFormatting.DARK_GRAY+"Temperature: "+fluid.getFluid().getTemperature(fluid));
				tooltip.add(EnumChatFormatting.DARK_GRAY+"Viscosity: "+fluid.getFluid().getViscosity(fluid));
			}
		if(capacity>=0)
			tooltip.add(EnumChatFormatting.GRAY.toString()+amount+(capacity>0?"/"+capacity: "")+"mB");
	}

	protected void bindTexture()
	{
		mc.getTextureManager().bindTexture(texture);
	}
	protected void drawSprite(String name, int x, int y, int width, int height)
	{
		drawSprite(name, x, y, 0, 0, width, height, width, height);
	}
	/** Draws a part of a texture of the given size */
	protected void drawSprite(String name, int x, int y, int u, int v, int width, int height, int fullWidth, int fullHeight)
	{
		mc.getTextureManager().bindTexture(getTexture("sprites/"+name));
		GL11.glEnable(GL11.GL_BLEND);
		func_146110_a(x, y, u, v, width, height, fullWidth, fullHeight);
		bindTexture();
	}
	protected void drawStack(ItemStack stack, int x, int y, String amount)
	{
		RenderHelper.enableGUIStandardItemLighting();
		GL11.glEnable(GL12.GL_RESCALE_NORMAL);
		FontRenderer font = stack.getItem().getFontRenderer(stack);
		if(font==null)
			font = fontRendererObj;
		itemRender.renderItemAndEffectIntoGUI(font, mc.getTextureManager(), stack, x, y);
		itemRender.renderItemOverlayIntoGUI(font, mc.getTextureManager(), stack, x, y, amount);
		RenderHelper.disableStandardItemLighting();
		GL11.glColor4f(1, 1, 1, 1);
	}
	/** Makes a slot look like it could not be used */
	protected static void shade(int x, int y)
	{
		shade(x, y, 0x77444444);
	}
	protected static void shade(int x, int y, int colour)
	{
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glDisable(GL11.GL_DEPTH_TEST);
		drawRect(x, y, x+16, y+16, colour);
		GL11.glEnable(GL11.GL_DEPTH_TEST);
		GL11.glColor4f(1, 1, 1, 1);
	}
	protected class SpriteButton extends GuiButton
	{
		private final Supplier<String> sprite;
		private final Supplier<String> hovered;

		protected SpriteButton(int id, int x, int y, int width, int height, Supplier<String> sprite, Supplier<String> hovered)
		{
			super(id, guiLeft+x, guiTop+y, width, height, "");
			this.sprite = sprite;
			this.hovered = hovered;
		}
		@Override
		public void drawButton(Minecraft mc, int mouseX, int mouseY)
		{
			boolean isHovered = mouseX>=xPosition&&mouseY>=yPosition&&mouseX<xPosition+width&&mouseY<yPosition+height;
			GL11.glColor4f(1, 1, 1, 1);
			drawSprite((isHovered?hovered: sprite).get(), xPosition, yPosition, width, height);
		}
	}
	/** Shows one of the 16 colours */
	protected class ColourButton extends SpriteButton
	{
		private final IntSupplier colour;

		protected ColourButton(int id, int x, int y, int size, String sprite, IntSupplier colour)
		{
			super(id, x, y, size, size, () -> sprite, () -> sprite);
			this.colour = colour;
		}
		@Override
		public void drawButton(Minecraft mc, int mouseX, int mouseY)
		{
			super.drawButton(mc, mouseX, mouseY);
			drawRect(xPosition+2, yPosition+2, xPosition+width-2, yPosition+height-2, 0xff000000|RedstoneChannels.getColour(colour.getAsInt()));
			GL11.glColor4f(1, 1, 1, 1);
		}
	}
	protected boolean isMouseIn(int mouseX, int mouseY, int x, int y, int width, int height)
	{
		return mouseX>=guiLeft+x&&mouseX<guiLeft+x+width&&mouseY>=guiTop+y&&mouseY<guiTop+y+height;
	}

	/** For all furnaces, at the same place but for the arrow */
	protected void drawFlameAndArrow(FurnaceHandler<?> furnace, int arrowX)
	{
		mc.getTextureManager().bindTexture(getTexture("blast_furnace"));
		int height = (int)(12*furnace.getFlame());
		if(height>0)
			drawTexturedModalRect(guiLeft+56, guiTop+49-height, 179, 13-height, 9, height);
		int width = (int)(22*furnace.getProgress());
		if(width>0)
			drawTexturedModalRect(guiLeft+arrowX, guiTop+35, 177, 14, width, 16);
		bindTexture();
	}

	protected void drawMainTexture()
	{
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, Math.min(xSize, getTextureWidth()), ySize);
	}
	/** The first letters of the sides, for sorters */
	protected void drawSideNames()
	{
		for(ForgeDirection side : ForgeDirection.VALID_DIRECTIONS)
		{
			String name = StatCollector.translateToLocal(Lib.CANON_DESC+"info.blockSide."+side.name().toLowerCase(Locale.ROOT)).substring(0, 1);
			fontRendererObj.drawStringWithShadow(name, guiLeft+30+side.ordinal()/2*58-fontRendererObj.getStringWidth(name)/2, guiTop+44+side.ordinal()%2*76, 0xaacccccc);
		}
		GL11.glColor4f(1, 1, 1, 1);
		bindTexture();
	}
	/** Between the background and the tanks */
	protected void drawBackground()
	{
	}
	protected void addTooltip(int mouseX, int mouseY, List<String> tooltip)
	{
	}
	protected void sendToServer(NBTTagCompound message)
	{
		ImmersiveEngineering.packetHandler.sendToServer(new MessageTileSync(machine, message));
	}

	@Override
	protected final void drawGuiContainerBackgroundLayer(float partial, int mouseX, int mouseY)
	{
		GL11.glColor4f(1, 1, 1, 1);
		GL11.glEnable(GL11.GL_BLEND);
		bindTexture();
		drawMainTexture();
		drawBackground();
		for(Area area : areas)
			area.draw(guiLeft+area.x, guiTop+area.y);
	}
	protected int getInventoryLabelY()
	{
		return ySize-91;
	}
	/** Some GUIs are wider than the main part of their texture */
	protected int getTextureWidth()
	{
		return xSize;
	}
	@Override
	protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY)
	{
		fontRendererObj.drawStringWithShadow(StatCollector.translateToLocal("container.inventory"), 8, getInventoryLabelY(), ORANGE);
	}
	@Override
	public void drawScreen(int mouseX, int mouseY, float partial)
	{
		super.drawScreen(mouseX, mouseY, partial);
		List<String> tooltip = new ArrayList<String>();
		for(Area area : areas)
			if(isMouseIn(mouseX, mouseY, area.x, area.y, area.width, area.height))
				area.addTooltip(tooltip);
		addTooltip(mouseX, mouseY, tooltip);
		if(!tooltip.isEmpty())
		{
			drawHoveringText(tooltip, mouseX, mouseY, fontRendererObj);
			RenderHelper.enableGUIStandardItemLighting();
		}
	}
}
