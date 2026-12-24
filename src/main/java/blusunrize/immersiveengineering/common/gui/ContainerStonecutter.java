package blusunrize.immersiveengineering.common.gui;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

import blusunrize.immersiveengineering.api.crafting.StonecuttingRecipe;
import blusunrize.immersiveengineering.common.util.ModernSound;
import blusunrize.immersiveengineering.common.util.compat.EtFuturumWorkstations;

/** The stonecutter of Et Futurum has no use of its own */
public class ContainerStonecutter extends Container
{
	private static final int INPUT = 0, OUTPUT = 1, OWN_SLOTS = 2;

	private final World world;
	private final int x;
	private final int y;
	private final int z;

	private final InventoryBasic input = new InventoryBasic("", false, 1)
	{
		@Override
		public void markDirty()
		{
			super.markDirty();
			onCraftMatrixChanged(this);
		}
	};
	private final InventoryBasic output = new InventoryBasic("", false, 1);
	private ItemStack lastInput;
	private List<StonecuttingRecipe> recipes = new ArrayList<StonecuttingRecipe>();
	private int selected = -1;
	private int sentSelected = -1;
	private long lastSound = -1;

	public ContainerStonecutter(InventoryPlayer player, World world, int x, int y, int z)
	{
		this.world = world;
		this.x = x;
		this.y = y;
		this.z = z;
		addSlotToContainer(new Slot(input, 0, 20, 33));
		addSlotToContainer(new Slot(output, 0, 143, 33)
		{
			@Override
			public boolean isItemValid(ItemStack stack)
			{
				return false;
			}
			@Override
			public void onPickupFromSlot(EntityPlayer player, ItemStack stack)
			{
				stack.onCrafting(player.worldObj, player, stack.stackSize);
				if(input.getStackInSlot(0)!=null)
					input.decrStackSize(0, 1);
				updateOutput();
				if(lastSound!=world.getTotalWorldTime())
				{
					lastSound = world.getTotalWorldTime();
					ModernSound.STONECUTTER_TAKE.play(world, x+.5, y+.5, z+.5, 1, 1);
				}
				super.onPickupFromSlot(player, stack);
			}
		});
		for(int i = 0; i < 27; i++)
			addSlotToContainer(new Slot(player, i+9, 8+i%9*18, 84+i/9*18));
		for(int i = 0; i < 9; i++)
			addSlotToContainer(new Slot(player, i, 8+i*18, 142));
	}

	public List<StonecuttingRecipe> getRecipes()
	{
		return recipes;
	}
	/** @return the index of the recipe, or -1 */
	public int getSelected()
	{
		return selected;
	}

	@Override
	public boolean canInteractWith(EntityPlayer player)
	{
		return EtFuturumWorkstations.isStonecutter(world.getBlock(x, y, z))&&player.getDistanceSq(x+.5, y+.5, z+.5) <= 64;
	}
	@Override
	public void onCraftMatrixChanged(IInventory changed)
	{
		ItemStack stack = input.getStackInSlot(0);
		if(stack==null?lastInput!=null: lastInput==null||!stack.isItemEqual(lastInput))
		{
			lastInput = ItemStack.copyItemStack(stack);
			recipes = StonecuttingRecipe.findRecipes(stack);
			selected = -1;
			updateOutput();
		}
		else if(stack==null)
			updateOutput();
	}
	private void updateOutput()
	{
		boolean makes = selected >= 0&&selected < recipes.size()&&input.getStackInSlot(0)!=null;
		output.setInventorySlotContents(0, makes?recipes.get(selected).output.copy(): null);
	}

	/** Selects a recipe */
	@Override
	public boolean enchantItem(EntityPlayer player, int id)
	{
		if(id < 0||id >= recipes.size())
			return false;
		selected = id;
		updateOutput();
		detectAndSendChanges();
		return true;
	}
	@Override
	public void addCraftingToCrafters(ICrafting crafter)
	{
		super.addCraftingToCrafters(crafter);
		crafter.sendProgressBarUpdate(this, 0, selected);
	}
	@Override
	public void detectAndSendChanges()
	{
		super.detectAndSendChanges();
		if(selected!=sentSelected)
			for(Object crafter : crafters)
				((ICrafting)crafter).sendProgressBarUpdate(this, 0, selected);
		sentSelected = selected;
	}
	@Override
	@SideOnly(Side.CLIENT)
	public void updateProgressBar(int id, int value)
	{
		selected = value;
	}

	@Override
	public boolean func_94530_a(ItemStack stack, Slot slot)
	{
		return slot.inventory!=output&&super.func_94530_a(stack, slot);
	}
	@Override
	public ItemStack transferStackInSlot(EntityPlayer player, int index)
	{
		Slot slot = (Slot)inventorySlots.get(index);
		if(slot==null||!slot.getHasStack())
			return null;
		ItemStack stack = slot.getStack();
		ItemStack before = stack.copy();
		int hotbar = OWN_SLOTS+27, end = OWN_SLOTS+36;
		boolean moved;
		if(index==OUTPUT)
			moved = mergeItemStack(stack, OWN_SLOTS, end, true);
		else if(index==INPUT)
			moved = mergeItemStack(stack, OWN_SLOTS, end, false);
		else if(!StonecuttingRecipe.findRecipes(stack).isEmpty())
			moved = mergeItemStack(stack, INPUT, INPUT+1, false);
		else if(index < hotbar)
			moved = mergeItemStack(stack, hotbar, end, false);
		else
			moved = mergeItemStack(stack, OWN_SLOTS, hotbar, false);
		if(!moved)
			return null;
		if(index==OUTPUT)
			slot.onSlotChange(stack, before);
		if(stack.stackSize==0)
			slot.putStack(null);
		slot.onSlotChanged();
		if(stack.stackSize==before.stackSize)
			return null;
		slot.onPickupFromSlot(player, before);
		detectAndSendChanges();
		return before;
	}
	@Override
	public void onContainerClosed(EntityPlayer player)
	{
		super.onContainerClosed(player);
		ItemStack rest = input.getStackInSlotOnClosing(0);
		if(!world.isRemote&&rest!=null)
			player.dropPlayerItemWithRandomChoice(rest, false);
	}
}
