package blusunrize.immersiveengineering.common.gui;

import blusunrize.immersiveengineering.api.shader.ShaderRegistry;
import java.util.List;
import java.util.function.Predicate;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidContainerRegistry;
import net.minecraftforge.oredict.OreDictionary;
import blusunrize.immersiveengineering.api.crafting.ArcFurnaceRecipe;
import blusunrize.immersiveengineering.api.crafting.BlastFurnaceRecipe;
import blusunrize.immersiveengineering.api.crafting.BlueprintCraftingRecipe;
import blusunrize.immersiveengineering.api.shader.IShaderEquipableItem;
import blusunrize.immersiveengineering.api.shader.IShaderItem;
import blusunrize.immersiveengineering.api.tool.BulletHandler.IBulletItem;
import blusunrize.immersiveengineering.api.tool.IConfigurableTool;
import blusunrize.immersiveengineering.api.tool.IDrillHead;
import blusunrize.immersiveengineering.api.tool.IUpgrade;
import blusunrize.immersiveengineering.api.tool.IUpgradeableTool;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.items.ItemBuzzsaw;
import blusunrize.immersiveengineering.common.items.ItemEngineersBlueprint;
import blusunrize.immersiveengineering.common.util.IEAchievements;

public abstract class IESlot extends Slot
{
	final Container container;
	public IESlot(Container container, IInventory inv, int id, int x, int y)
	{
		super(inv, id, x, y);
		this.container=container;
	}

	@Override
	public boolean isItemValid(ItemStack itemStack)
	{
		return true;
	}

	/** Takes what the inventory allows in it */
	public static class Filtered extends IESlot
	{
		public Filtered(Container container, IInventory inv, int id, int x, int y)
		{
			super(container, inv, id, x, y);
		}
		@Override
		public boolean isItemValid(ItemStack itemStack)
		{
			return inventory.isItemValidForSlot(getSlotIndex(), itemStack);
		}
	}
	public static class Output extends IESlot
	{
		public Output(Container container, IInventory inv, int id, int x, int y)
		{
			super(container, inv, id, x, y);
		}
		@Override
		public boolean isItemValid(ItemStack itemStack)
		{
			return false;
		}
		@Override
		public void onPickupFromSlot(EntityPlayer player, ItemStack stack)
		{
			super.onPickupFromSlot(player, stack);
			if(player!=null && (this.container instanceof ContainerBlastFurnace || this.container instanceof ContainerArcFurnace) && OreDictionary.itemMatches(new ItemStack(IEContent.itemMetal,1,7), stack, true))
				player.triggerAchievement(IEAchievements.makeSteel);
		}
	}
	/** Takes only some items */
	public static class Restricted extends IESlot
	{
		private final Predicate<ItemStack> filter;
		public Restricted(Container container, IInventory inv, int id, int x, int y, Predicate<ItemStack> filter)
		{
			super(container, inv, id, x, y);
			this.filter = filter;
		}
		@Override
		public boolean isItemValid(ItemStack itemStack)
		{
			return itemStack!=null && filter.test(itemStack);
		}
	}
	public static class FluidContainer extends IESlot
	{
		boolean empty;
		public FluidContainer(Container container, IInventory inv, int id, int x, int y, boolean empty)
		{
			super(container, inv, id, x, y);
			this.empty=empty;
		}
		@Override
		public boolean isItemValid(ItemStack itemStack)
		{
			if(empty)
				return FluidContainerRegistry.isEmptyContainer(itemStack);
			else
				return FluidContainerRegistry.isFilledContainer(itemStack);
		}
	}
	public static class BlastFuel extends IESlot
	{
		public BlastFuel(Container container, IInventory inv, int id, int x, int y)
		{
			super(container, inv, id, x, y);
		}
		@Override
		public boolean isItemValid(ItemStack itemStack)
		{
			return BlastFurnaceRecipe.isValidBlastFuel(itemStack);
		}
	}
	public static class Bullet extends IESlot
	{
		int limit;
		public Bullet(Container container, IInventory inv, int id, int x, int y, int limit)
		{
			super(container, inv, id, x, y);
			this.limit=limit;
		}
		@Override
		public boolean isItemValid(ItemStack itemStack)
		{
			//			return true;
			return itemStack!=null && itemStack.getItem() instanceof IBulletItem;
			//itemStack!=null && itemStack.getItem().equals(IEContent.itemBullet);
		}
		@Override
		public int getSlotStackLimit()
		{
			return limit;
		}
	}
	public static class DrillHead extends IESlot
	{
		public DrillHead(Container container, IInventory inv, int id, int x, int y)
		{
			super(container, inv, id, x, y);
		}
		@Override
		public boolean isItemValid(ItemStack itemStack)
		{
			return itemStack!=null && itemStack.getItem() instanceof IDrillHead;
		}
		@Override
		public int getSlotStackLimit()
		{
			return 1;
		}
	}
	public static class Upgrades extends IESlot
	{
		ItemStack upgradeableTool;
		String type;
		boolean preventDoubles;
		public Upgrades(Container container, IInventory inv, int id, int x, int y, String type, ItemStack upgradeableTool, boolean preventDoubles)
		{
			super(container, inv, id, x, y);
			this.type = type;
			this.upgradeableTool = upgradeableTool;
			this.preventDoubles = preventDoubles;
		}
		private IUpgradeableTool getTool()
		{
			return (IUpgradeableTool)upgradeableTool.getItem();
		}
		@Override
		public boolean isItemValid(ItemStack itemStack)
		{
			if(itemStack==null || !(itemStack.getItem() instanceof IUpgrade))
				return false;
			if(preventDoubles)
				for(Slot slot : (List<Slot>)container.inventorySlots)
					if(slot!=this && slot instanceof IESlot.Upgrades && OreDictionary.itemMatches(slot.getStack(), itemStack, true))
						return false;
			IUpgrade upgrade = (IUpgrade)itemStack.getItem();
			return upgrade.getUpgradeTypes(itemStack).contains(type) && upgrade.canApplyUpgrades(upgradeableTool, itemStack);
		}
		@Override
		public int getSlotStackLimit()
		{
			return 64;
		}
		@Override
		public ItemStack getStack()
		{
			ItemStack stack = super.getStack();
			return stack==null?null: getTool().getUpgradeAfterRemoval(upgradeableTool, stack);
		}
		@Override
		public ItemStack decrStackSize(int amount)
		{
			ItemStack stack = super.decrStackSize(amount);
			return stack==null?null: getTool().getUpgradeAfterRemoval(upgradeableTool, stack);
		}
		@Override
		public void onPickupFromSlot(EntityPlayer player, ItemStack stack)
		{
			getTool().removeUpgrade(upgradeableTool, player, stack);
			super.onPickupFromSlot(player, stack);
			rebind();
		}
		@Override
		public void onSlotChanged()
		{
			super.onSlotChanged();
			rebind();
		}
		/** Upgrades can bring more slots with them */
		private void rebind()
		{
			if(container instanceof ToolContainer)
				((ToolContainer)container).rebindSlots();
		}
	}
	public static class Sawblade extends IESlot
	{
		public Sawblade(Container container, IInventory inv, int id, int x, int y)
		{
			super(container, inv, id, x, y);
		}
		@Override
		public boolean isItemValid(ItemStack itemStack)
		{
			return ItemBuzzsaw.isSawblade(itemStack);
		}
		@Override
		public int getSlotStackLimit()
		{
			return 1;
		}
	}
	public static class Shader extends IESlot
	{
		private final ItemStack tool;
		public Shader(Container container, IInventory inv, int id, int x, int y, ItemStack tool)
		{
			super(container, inv, id, x, y);
			this.tool = tool;
			if(FMLCommonHandler.instance().getEffectiveSide()==Side.CLIENT)
				this.setBackgroundIcon(IEContent.itemShader.icons[3]);
		}
		@Override
		public boolean isItemValid(ItemStack itemStack)
		{
			if(itemStack==null || !(itemStack.getItem() instanceof IShaderItem) || tool==null || !(tool.getItem() instanceof IShaderEquipableItem))
				return false;
			return ShaderRegistry.getShader(((IShaderItem)itemStack.getItem()).getShaderName(itemStack), ((IShaderEquipableItem)tool.getItem()).getShaderType())!=null;
		}
		@Override
		public int getSlotStackLimit()
		{
			return 1;
		}
	}
	/** A container whose slots depend on the tool in one of them */
	public interface ToolContainer
	{
		void rebindSlots();
	}
	/** For tools only */
	public static class Maintenance extends ModWorkbench
	{
		public Maintenance(Container container, IInventory inv, int id, int x, int y)
		{
			super(container, inv, id, x, y);
		}
		@Override
		public boolean isItemValid(ItemStack stack)
		{
			return stack!=null&&!(stack.getItem() instanceof ItemEngineersBlueprint)&&super.isItemValid(stack);
		}
	}
	/** Has to be in a {@link ToolContainer} */
	public static class ModWorkbench extends IESlot
	{
		public ModWorkbench(Container container, IInventory inv, int id, int x, int y)
		{
			super(container, inv, id, x, y);
		}
		@Override
		public boolean isItemValid(ItemStack itemStack)
		{
			if(itemStack==null)
				return false;
			if(itemStack.getItem() instanceof IUpgradeableTool)
				return ((IUpgradeableTool)itemStack.getItem()).canModify(itemStack);
			if(itemStack.getItem() instanceof IConfigurableTool)
				return ((IConfigurableTool)itemStack.getItem()).canConfigure(itemStack);
			return itemStack.getItem() instanceof ItemEngineersBlueprint;
		}
		@Override
		public int getSlotStackLimit()
		{
			return 1;
		}
		@Override
		public void onSlotChanged()
		{
			super.onSlotChanged();
			((ToolContainer)container).rebindSlots();
		}
		@Override
		public boolean canTakeStack(EntityPlayer player)
		{
			return getStack()==null || !(getStack().getItem() instanceof IUpgradeableTool) || ((IUpgradeableTool)getStack().getItem()).canTakeFromWorkbench(getStack());
		}
		@Override
		public void onPickupFromSlot(EntityPlayer player, ItemStack stack)
		{
			super.onPickupFromSlot(player, stack);
			if(stack!=null && stack.getItem() instanceof IUpgradeableTool)
				((IUpgradeableTool)stack.getItem()).removeFromWorkbench(player, stack);
		}
	}
	/** Fills up lists of slots that must have a certain length */
	public static class AlwaysEmpty extends IESlot
	{
		public AlwaysEmpty(Container container, int x, int y)
		{
			super(container, new InventoryBasic("", false, 1), 0, x, y);
		}
		@Override
		public boolean isItemValid(ItemStack itemStack)
		{
			return false;
		}
	}
	/** Only shows what a player clicked it with, see {@link ContainerMachine#slotClick} */
	public static class Ghost extends IESlot
	{
		private final int limit;
		public Ghost(Container container, IInventory inv, int id, int x, int y)
		{
			this(container, inv, id, x, y, 1);
		}
		public Ghost(Container container, IInventory inv, int id, int x, int y, int limit)
		{
			super(container, inv, id, x, y);
			this.limit = limit;
		}

		@Override
		public void putStack(ItemStack itemStack)
		{
			super.putStack(itemStack);
		}
		@Override
		public boolean canTakeStack(EntityPlayer player)
		{
			return false;
		}
		@Override
		public int getSlotStackLimit()
		{
			return limit;
		}
	}
	public static class ItemDisplay extends IESlot
	{
		public ItemDisplay(Container container, IInventory inv, int id, int x, int y)
		{
			super(container, inv, id, x, y);
		}
		@Override
		public boolean isItemValid(ItemStack itemStack)
		{
			return false;
		}
		@Override
		public boolean canTakeStack(EntityPlayer player)
		{
			return false;
		}
	}

	/** For the materials in a workbench */
	public static class BlueprintInput extends IESlot
	{
		private final BlueprintInventory outputs;
		/** @param outputs null if there is no blueprint */
		public BlueprintInput(Container container, IInventory inv, BlueprintInventory outputs, int id, int x, int y)
		{
			super(container, inv, id, x, y);
			this.outputs = outputs;
		}
		@Override
		public void onSlotChanged()
		{
			if(outputs!=null)
				outputs.updateOutputs(inventory);
			super.onSlotChanged();
		}
	}
	public static class BlueprintOutput extends IESlot
	{
		public final BlueprintCraftingRecipe recipe;
		private final IInventory inputs;
		public BlueprintOutput(ContainerModWorkbench container, BlueprintInventory inv, IInventory inputs, int id, int x, int y, BlueprintCraftingRecipe recipe)
		{
			super(container, inv, id, x, y);
			this.inputs = inputs;
			this.recipe = recipe;
		}
		public boolean isOnPage()
		{
			return ((ContainerModWorkbench)container).isOnPage(getSlotIndex());
		}
		@Override
		public boolean isItemValid(ItemStack itemStack)
		{
			return false;
		}
		@Override
		public boolean canTakeStack(EntityPlayer player)
		{
			return isOnPage();
		}
		/**Determines whether to render slot-highlighting*/
		@Override
		@SideOnly(Side.CLIENT)
		public boolean func_111238_b()
		{
			return this.getHasStack() && isOnPage();
		}
		@Override
		public void onPickupFromSlot(EntityPlayer player, ItemStack stack)
		{
			((BlueprintInventory)inventory).reduceInputs(inputs, recipe);
			for(IEAchievements.AchievementIE achievement : IEAchievements.blueprintCraftingAchievements)
			{
				if(achievement.triggerItems!=null && achievement.triggerItems.length>0)
				{
					for(ItemStack trigger : achievement.triggerItems)
						if(OreDictionary.itemMatches(trigger, stack, true))
						{
							player.triggerAchievement(achievement);
							break;
						}
				}
				else if(OreDictionary.itemMatches(achievement.theItemStack, stack, true))
					player.triggerAchievement(achievement);
			}
			super.onPickupFromSlot(player, stack);
		}
	}

	public static class ArcInput extends IESlot
	{
		public ArcInput(Container container, IInventory inv, int id, int x, int y)
		{
			super(container, inv, id, x, y);
		}
		@Override
		public boolean isItemValid(ItemStack itemStack)
		{
			return itemStack!=null && ArcFurnaceRecipe.isValidRecipeInput(itemStack);
		}
	}
	public static class ArcAdditive extends IESlot
	{
		public ArcAdditive(Container container, IInventory inv, int id, int x, int y)
		{
			super(container, inv, id, x, y);
		}
		@Override
		public boolean isItemValid(ItemStack itemStack)
		{
			return itemStack!=null && ArcFurnaceRecipe.isValidRecipeAdditive(itemStack);
		}
	}
	public static class ArcElectrode extends IESlot
	{
		public ArcElectrode(Container container, IInventory inv, int id, int x, int y)
		{
			super(container, inv, id, x, y);
		}
		@Override
		public boolean isItemValid(ItemStack itemStack)
		{
			return itemStack!=null && IEContent.itemGraphiteElectrode.equals(itemStack.getItem());
		}
		@Override
		public int getSlotStackLimit()
		{
			return 1;
		}
	}

	public static class ContainerCallback extends IESlot
	{
		public ContainerCallback(Container container, IInventory inv, int id, int x, int y)
		{
			super(container, inv, id, x, y);
		}
		@Override
		public boolean isItemValid(ItemStack itemStack)
		{
			if(this.container instanceof ICallbackContainer)
				return ((ICallbackContainer)this.container).canInsert(itemStack, slotNumber, this);
			return true;
		}
		@Override
		public boolean canTakeStack(EntityPlayer player)
		{
			if(this.container instanceof ICallbackContainer)
				return ((ICallbackContainer)this.container).canTake(this.getStack(), slotNumber, this);
			return true;
		}
	}
	public static interface ICallbackContainer
	{
		public boolean canInsert(ItemStack stack, int slotNumer, Slot slotObject);
		public boolean canTake(ItemStack stack, int slotNumer, Slot slotObject);
	}
}
