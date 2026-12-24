package blusunrize.immersiveengineering.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import org.lwjgl.opengl.GL11;
import blusunrize.immersiveengineering.api.crafting.BlueprintCraftingRecipe;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityAutoWorkbench;
import blusunrize.immersiveengineering.common.gui.ContainerAutoWorkbench;
import blusunrize.immersiveengineering.common.items.ItemEngineersBlueprint;

public class GuiAutoWorkbench extends GuiMachine<TileEntityAutoWorkbench>
{
	private ItemStack blueprint;

	public GuiAutoWorkbench(InventoryPlayer player, TileEntityAutoWorkbench machine)
	{
		super(new ContainerAutoWorkbench(player, machine), "auto_workbench");
		ySize = 184;
		addEnergy(machine.energyStorage, 80, 36);
	}

	@Override
	@SuppressWarnings("unchecked")
	public void initGui()
	{
		super.initGui();
		buttonList.clear();
		blueprint = inventorySlots.getSlot(0).getStack();
		if(blueprint==null)
			return;
		BlueprintCraftingRecipe[] recipes = ItemEngineersBlueprint.getRecipes(blueprint);
		int x = guiLeft+121;
		int y = guiTop+(recipes.length>6?59-(recipes.length-3)/3*18: recipes.length>3?59: 68);
		for(int i=0; i<recipes.length; i++)
			if(recipes[i].output!=null)
				buttonList.add(new RecipeButton(i, x+i%3*18, y+i/3*18, recipes[i].output.copy()));
	}
	@Override
	public void updateScreen()
	{
		super.updateScreen();
		if(!ItemStack.areItemStacksEqual(blueprint, inventorySlots.getSlot(0).getStack()))
			initGui();
	}
	@Override
	protected void actionPerformed(GuiButton button)
	{
		machine.selectedRecipe = button.id==machine.selectedRecipe?-1: button.id;
		NBTTagCompound message = new NBTTagCompound();
		message.setInteger("recipe", machine.selectedRecipe);
		sendToServer(message);
	}

	private class RecipeButton extends GuiButton
	{
		private final ItemStack stack;

		private RecipeButton(int id, int x, int y, ItemStack stack)
		{
			super(id, x, y, 18, 18, "");
			this.stack = stack;
		}
		@Override
		public void drawButton(Minecraft mc, int mouseX, int mouseY)
		{
			boolean active = id==machine.selectedRecipe;
			GL11.glColor4f(1, 1, 1, 1);
			drawSprite(active?"hud/square_in": "hud/square_out", xPosition, yPosition, width, height);
			drawStack(stack, xPosition+1, yPosition+1, null);
			if(!active)
				shade(xPosition+1, yPosition+1);
		}
	}
}
