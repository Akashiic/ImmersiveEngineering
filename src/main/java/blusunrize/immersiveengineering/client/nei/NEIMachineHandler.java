package blusunrize.immersiveengineering.client.nei;

import java.awt.Point;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Predicate;

import codechicken.lib.gui.GuiDraw;
import codechicken.nei.NEIClientConfig;
import codechicken.nei.PositionedStack;
import codechicken.nei.guihook.GuiContainerManager;
import codechicken.nei.recipe.GuiCraftingRecipe;
import codechicken.nei.recipe.GuiRecipe;
import codechicken.nei.recipe.GuiUsageRecipe;
import codechicken.nei.recipe.TemplateRecipeHandler;
import cpw.mods.fml.relauncher.ReflectionHelper;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraftforge.fluids.FluidContainerRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidContainerItem;
import org.lwjgl.opengl.GL11;
import static codechicken.lib.gui.GuiDraw.changeTexture;
import static codechicken.lib.gui.GuiDraw.drawTexturedModalRect;
import blusunrize.immersiveengineering.api.crafting.IngredientStack;
import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.client.gui.GuiMachine;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.MultiblockTemplate;

/** Shows the recipes of a machine the way the canonical JEI categories do */
public abstract class NEIMachineHandler<R> extends TemplateRecipeHandler
{
	/** Shows all recipes of the handlers in the results */
	public static final String ALL_RECIPES = "ieRecipes";
	private static final int WIDTH = 166;

	private final String title;
	private final String identifier;
	/** Of the picture behind the slots */
	protected final int width;
	protected final int height;

	/** @param title the key of the text, or "block.immersiveengineering." and the id of the machine */
	protected NEIMachineHandler(String title, String identifier, int width, int height)
	{
		this.title = title;
		this.identifier = identifier;
		this.width = width;
		this.height = height;
	}
	protected abstract Iterable<R> getRecipes();
	/** Places what goes in and comes out */
	protected abstract void addSlots(R recipe, Layout layout);
	/** Everything that is not a slot; 0, 0 is the corner of the picture */
	protected void draw(R recipe)
	{
	}

	private static class Tank
	{
		private final FluidStack fluid;
		private final int capacity;
		private final int x;
		private final int y;
		private final int width;
		private final int height;
		private final boolean output;

		private Tank(FluidStack fluid, int capacity, int x, int y, int width, int height, boolean output)
		{
			this.fluid = fluid;
			this.capacity = capacity;
			this.x = x;
			this.y = y;
			this.width = width;
			this.height = height;
			this.output = output;
		}
	}
	/** The content of the page of one recipe */
	public class Layout extends CachedRecipe
	{
		private final R recipe;
		private final List<PositionedStack> inputs = new ArrayList<PositionedStack>();
		private final List<PositionedStack> outputs = new ArrayList<PositionedStack>();
		private final List<PositionedStack> framed = new ArrayList<PositionedStack>();
		private final List<Tank> tanks = new ArrayList<Tank>();
		private final Map<PositionedStack, Integer> amounts = new HashMap<PositionedStack, Integer>();
		private int batch = 1;

		private Layout(R recipe)
		{
			this.recipe = recipe;
			addSlots(recipe, this);
		}
		private PositionedStack add(List<PositionedStack> list, Object content, int x, int y)
		{
			if(content instanceof IngredientStack)
				content = ((IngredientStack)content).getSizedStackList();
			if(content==null||content instanceof Collection&&((Collection<?>)content).isEmpty())
				return null;
			PositionedStack stack = new PositionedStack(content, getLeft()+x, y);
			stack.setMaxSize(64);
			list.add(stack);
			amounts.put(stack, stack.item.stackSize);
			return stack;
		}
		/** @param content one or several stacks, or an ingredient */
		public PositionedStack input(Object content, int x, int y)
		{
			return add(inputs, content, x, y);
		}
		public PositionedStack output(ItemStack content, int x, int y)
		{
			return add(outputs, content, x, y);
		}
		/** Draws a slot behind it */
		public void frame(PositionedStack stack)
		{
			if(stack!=null)
				framed.add(stack);
		}
		public void inputTank(FluidStack fluid, int capacity, int x, int y, int width, int height)
		{
			if(fluid!=null)
				tanks.add(new Tank(fluid, capacity, x, y, width, height, false));
		}
		public void outputTank(FluidStack fluid, int capacity, int x, int y, int width, int height)
		{
			if(fluid!=null)
				tanks.add(new Tank(fluid, capacity, x, y, width, height, true));
		}
		/** The input takes this many at once, and gives the output for each of them */
		public void batch(int size)
		{
			this.batch = size;
		}

		private int getBatch()
		{
			return batch<=1?1: 1+(int)(System.currentTimeMillis()/1000%100000)%batch;
		}
		private void update()
		{
			if(batch<=1)
				return;
			for(PositionedStack stack : inputs)
				stack.item.stackSize = getBatch();
			for(PositionedStack stack : outputs)
				stack.item.stackSize = amounts.get(stack)*getBatch();
		}
		@Override
		public List<PositionedStack> getIngredients()
		{
			List<PositionedStack> cycled = getCycledIngredients(cycleticks/20, inputs);
			update();
			return cycled;
		}
		@Override
		public PositionedStack getResult()
		{
			update();
			return outputs.isEmpty()?null: outputs.get(0);
		}
		@Override
		public List<PositionedStack> getOtherStacks()
		{
			return outputs.size()<2?new ArrayList<PositionedStack>(): outputs.subList(1, outputs.size());
		}
	}

	private int getLeft()
	{
		return (WIDTH-width)/2;
	}

	//Drawing

	/** Shows a part of a texture behind the slots */
	protected void drawPicture(String name, int u, int v)
	{
		bindGui(name);
		drawTexturedModalRect(0, 0, u, v, width, height);
	}
	protected static void bindGui(String name)
	{
		GL11.glColor4f(1, 1, 1, 1);
		changeTexture("immersiveengineering:textures/gui/"+name+".png");
	}
	/** Burns down from the top. The texture has to be bound. */
	protected void drawFlame(int x, int y, int ticks)
	{
		int gone = 14*(cycleticks%ticks)/ticks;
		drawTexturedModalRect(x, y+gone, 177, gone, 14, 14-gone);
	}
	/** Grows to the right */
	protected void drawArrow(int x, int y, int ticks)
	{
		drawTexturedModalRect(x, y, 176, 14, 24*(cycleticks%ticks)/ticks, 17);
	}
	protected static void drawText(String text, int x, int y)
	{
		ClientUtils.font().drawString(text, x, y, 0x777777, false);
		GL11.glColor4f(1, 1, 1, 1);
	}
	protected static String formatNumber(double number)
	{
		return new DecimalFormat("#.##", DecimalFormatSymbols.getInstance(Locale.ENGLISH)).format(number);
	}
	protected static String getSeconds(double ticks)
	{
		return StatCollector.translateToLocalFormatted("desc.immersiveengineering.info.seconds", formatNumber(ticks/20));
	}
	protected static String formatChance(double chance)
	{
		return new DecimalFormat("0.##", DecimalFormatSymbols.getInstance(Locale.ENGLISH)).format(chance*100)+"%";
	}
	protected static void drawMachine(MultiblockTemplate template, int x, int y, float scale)
	{
		GL11.glPushMatrix();
		GL11.glTranslatef(x, y, 0);
		GL11.glScalef(scale, scale, 1);
		GuiContainerManager.drawItem(0, 0, new ItemStack(template.getBlock()));
		GL11.glPopMatrix();
		GL11.glColor4f(1, 1, 1, 1);
	}

	@SuppressWarnings("unchecked")
	private Layout getLayout(int recipe)
	{
		return (Layout)arecipes.get(recipe);
	}
	@Override
	public final void drawBackground(int index)
	{
		Layout layout = getLayout(index);
		GL11.glPushMatrix();
		GL11.glTranslatef(getLeft(), 0, 0);
		GL11.glColor4f(1, 1, 1, 1);
		GL11.glDisable(GL11.GL_LIGHTING);
		drawPicture();
		for(PositionedStack stack : layout.framed)
			ClientUtils.drawSlot(stack.relx-getLeft(), stack.rely, 16, 16);
		for(Tank tank : layout.tanks)
		{
			int amount = tank.fluid.amount*layout.getBatch();
			int level = Math.max(1, Math.min(tank.height, (int)(tank.height*(amount/(float)tank.capacity))));
			ClientUtils.drawRepeatedFluidIcon(tank.fluid, tank.x, tank.y+tank.height-level, tank.width, level);
			GL11.glColor4f(1, 1, 1, 1);
			drawTankOverlay(tank.x, tank.y);
		}
		GL11.glColor4f(1, 1, 1, 1);
		draw(layout.recipe);
		GL11.glPopMatrix();
	}
	protected void drawPicture()
	{
	}
	/** The glass of a tank */
	protected void drawTankOverlay(int x, int y)
	{
	}
	@Override
	public void drawForeground(int recipe)
	{
	}

	//Finding recipes

	@Override
	public void loadTransferRects()
	{
	}
	@Override
	public String getRecipeName()
	{
		return StatCollector.translateToLocal(title);
	}
	@Override
	public String getGuiTexture()
	{
		return "immersiveengineering:textures/gui/blast_furnace.png";
	}
	/** NEI has old entries for the names of some of the classes */
	@Override
	public String getHandlerId()
	{
		return identifier;
	}
	@Override
	public String getOverlayIdentifier()
	{
		return identifier;
	}
	@Override
	public int recipiesPerPage()
	{
		return height<=65?2: 1;
	}
	private void load(boolean output, Predicate<PositionedStack> items, FluidStack fluid)
	{
		for(R recipe : getRecipes())
		{
			if(recipe==null)
				continue;
			Layout layout = new Layout(recipe);
			boolean found = fluid==null&&items==null;
			if(items!=null)
				for(PositionedStack stack : output?layout.outputs: layout.inputs)
					found |= items.test(stack);
			if(fluid!=null)
				for(Tank tank : layout.tanks)
					found |= tank.output==output&&tank.fluid.isFluidEqual(fluid);
			if(found)
				arecipes.add(layout);
		}
	}
	private static FluidStack getFluid(ItemStack stack)
	{
		FluidStack fluid = FluidContainerRegistry.getFluidForFilledItem(stack);
		if(fluid==null&&stack!=null&&stack.getItem() instanceof IFluidContainerItem)
			fluid = ((IFluidContainerItem)stack.getItem()).getFluid(stack);
		return fluid!=null&&fluid.getFluid()!=null?fluid: null;
	}
	@Override
	public void loadCraftingRecipes(String outputId, Object... results)
	{
		if(outputId.equals(identifier)||outputId.equals(ALL_RECIPES)&&Arrays.asList(results).contains(identifier))
			load(true, null, null);
		else if(outputId.equals("liquid")&&results.length>0&&results[0] instanceof FluidStack)
			load(true, null, (FluidStack)results[0]);
		else
			super.loadCraftingRecipes(outputId, results);
	}
	@Override
	public void loadCraftingRecipes(ItemStack result)
	{
		if(result!=null)
			load(true, stack -> stack.contains(result), getFluid(result));
	}
	@Override
	public void loadUsageRecipes(String inputId, Object... ingredients)
	{
		if(inputId.equals("liquid")&&ingredients.length>0&&ingredients[0] instanceof FluidStack)
			load(false, null, (FluidStack)ingredients[0]);
		else
			super.loadUsageRecipes(inputId, ingredients);
	}
	@Override
	public void loadUsageRecipes(ItemStack ingredient)
	{
		if(ingredient==null)
			return;
		if(isMachine(ingredient))
			load(false, null, null);
		else
			load(false, stack -> stack.contains(ingredient), getFluid(ingredient));
	}
	/** Whether all recipes shall be shown for this item */
	protected boolean isMachine(ItemStack stack)
	{
		return false;
	}

	//The mouse

	/** @param mouseX from the corner of the picture */
	protected void addTooltip(R recipe, int mouseX, int mouseY, List<String> tooltip)
	{
	}
	/** @return where it is from the corner of the picture */
	private Point getMouse(GuiRecipe<?> gui, int index)
	{
		Point mouse = GuiDraw.getMousePosition();
		Point offset = gui.getRecipePosition(index);
		return new Point(mouse.x-(gui.width-176)/2-offset.x-getLeft(),
				mouse.y-ReflectionHelper.<Integer, GuiContainer>getPrivateValue(GuiContainer.class, gui, "guiTop", "field_147009_r")-offset.y);
	}
	/** @return the tank under the mouse, or null */
	private Tank getTank(GuiRecipe<?> gui, int index)
	{
		Point mouse = getMouse(gui, index);
		int x = mouse.x, y = mouse.y;
		for(Tank tank : getLayout(index).tanks)
			if(x>=tank.x&&x<tank.x+tank.width&&y>=tank.y&&y<tank.y+tank.height)
				return tank;
		return null;
	}
	@Override
	public List<String> handleTooltip(GuiRecipe<?> gui, List<String> tooltip, int index)
	{
		Tank tank = getTank(gui, index);
		if(tank!=null)
		{
			FluidStack fluid = tank.fluid.copy();
			fluid.amount *= getLayout(index).getBatch();
			GuiMachine.addFluidTooltip(fluid, 0, tooltip);
		}
		Point mouse = getMouse(gui, index);
		addTooltip(getLayout(index).recipe, mouse.x, mouse.y, tooltip);
		return super.handleTooltip(gui, tooltip, index);
	}
	@Override
	public List<String> handleItemTooltip(GuiRecipe<?> gui, ItemStack stack, List<String> tooltip, int index)
	{
		Layout layout = getLayout(index);
		if(layout.batch>1&&stack!=null&&layout.inputs.get(0).contains(stack))
			tooltip.add(EnumChatFormatting.GOLD+StatCollector.translateToLocalFormatted("desc.immersiveengineering.info.batched", layout.batch));
		return super.handleItemTooltip(gui, stack, tooltip, index);
	}
	private boolean open(Tank tank, boolean usage)
	{
		return tank!=null&&(usage?GuiUsageRecipe.openRecipeGui("liquid", tank.fluid): GuiCraftingRecipe.openRecipeGui("liquid", tank.fluid));
	}
	@Override
	public boolean mouseClicked(GuiRecipe<?> gui, int button, int index)
	{
		return button<2&&open(getTank(gui, index), button==1)||super.mouseClicked(gui, button, index);
	}
	@Override
	public boolean keyTyped(GuiRecipe<?> gui, char character, int key, int index)
	{
		boolean usage = key==NEIClientConfig.getKeyBinding("gui.usage");
		if((usage||key==NEIClientConfig.getKeyBinding("gui.recipe"))&&open(getTank(gui, index), usage))
			return true;
		return super.keyTyped(gui, character, key, index);
	}
}
