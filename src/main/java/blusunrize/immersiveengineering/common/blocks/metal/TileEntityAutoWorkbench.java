package blusunrize.immersiveengineering.common.blocks.metal;

import blusunrize.immersiveengineering.api.tool.MachineInterfaceHandler;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.MachineChecks;
import blusunrize.immersiveengineering.api.tool.MachineInterfaceHandler.MachineCheck;
import java.util.List;

import cofh.api.energy.IEnergyStorage;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import blusunrize.immersiveengineering.api.crafting.BlueprintCraftingRecipe;
import blusunrize.immersiveengineering.common.blocks.multiblocks.IEMultiblocks;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.AveragingEnergyStorage;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Cell;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Face;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.ItemPort;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.MultiblockTemplate;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.RedstoneControl;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.SlotInventory;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.TileEntityMachine;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.process.MachineProcessor;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.process.ProcessContext;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.process.ProcessInWorld;
import blusunrize.immersiveengineering.common.gui.ContainerAutoWorkbench;
import blusunrize.immersiveengineering.common.gui.ContainerMachine;
import blusunrize.immersiveengineering.common.items.ItemEngineersBlueprint;
import blusunrize.immersiveengineering.common.util.Lib;

public class TileEntityAutoWorkbench extends TileEntityMachine implements ProcessContext<BlueprintCraftingRecipe>
{
	public static final int BLUEPRINT_SLOT = 0;
	public static final int FIRST_INPUT_SLOT = 1;
	public static final int NUM_INPUT_SLOTS = 16;
	private static final Cell INPUT = new Cell(0, 1, 2);
	private static final Cell REDSTONE = new Cell(1, 0, 2);
	private static final Cell DRILL = new Cell(1, 0, 0);
	private static final Cell PRESS = new Cell(2, 1, 1);

	public final AveragingEnergyStorage energyStorage = new AveragingEnergyStorage(32000);
	public final SlotInventory inventory = new SlotInventory(this, FIRST_INPUT_SLOT+NUM_INPUT_SLOTS)
	{
		@Override
		public void markDirty()
		{
			super.markDirty();
			//The blueprint can be seen
			if(worldObj!=null&&!worldObj.isRemote&&!ItemStack.areItemStacksEqual(lastBlueprint, stacks[BLUEPRINT_SLOT]))
			{
				lastBlueprint = stacks[BLUEPRINT_SLOT]==null?null: stacks[BLUEPRINT_SLOT].copy();
				sync();
			}
		}
	}.filter(BLUEPRINT_SLOT, BLUEPRINT_SLOT, stack -> stack.getItem() instanceof ItemEngineersBlueprint);
	public final MachineProcessor<BlueprintCraftingRecipe, ProcessInWorld<BlueprintCraftingRecipe>> processor = new MachineProcessor<BlueprintCraftingRecipe, ProcessInWorld<BlueprintCraftingRecipe>>(
			this, 3, .4375f, 3, ProcessInWorld::new, BlueprintCraftingRecipe::findById).onQueueChange(this::sync);
	private final ItemPort input = ItemPort.Slots.input(inventory, FIRST_INPUT_SLOT, NUM_INPUT_SLOTS);
	public final RedstoneControl redstone = new RedstoneControl(this, REDSTONE);
	private ItemStack lastBlueprint;
	/** The place in the list of its category, or -1 */
	public int selectedRecipe = -1;
	public boolean active;

	@Override
	public MultiblockTemplate getTemplate()
	{
		return IEMultiblocks.AUTO_WORKBENCH;
	}
	public BlueprintCraftingRecipe getSelectedRecipe()
	{
		ItemStack blueprint = inventory.stacks[BLUEPRINT_SLOT];
		if(blueprint==null||selectedRecipe<0)
			return null;
		BlueprintCraftingRecipe[] recipes = ItemEngineersBlueprint.getRecipes(blueprint);
		return selectedRecipe<recipes.length?recipes[selectedRecipe]: null;
	}

	@Override
	protected void tickServer()
	{
		boolean wasActive = active;
		active = processor.tick(this, redstone.isEnabled());
		if(active!=wasActive)
			sync();
		if(!isTurn(16)||!redstone.isEnabled())
			return;
		BlueprintCraftingRecipe recipe = getSelectedRecipe();
		if(recipe==null||recipe.output==null||!processor.add(new ProcessInWorld<BlueprintCraftingRecipe>(recipe, .78f), true, false))
			return;
		ItemStack[] query = new ItemStack[NUM_INPUT_SLOTS];
		for(int i=0; i<query.length; i++)
			query[i] = ItemStack.copyItemStack(inventory.stacks[i+FIRST_INPUT_SLOT]);
		if(recipe.getMaxCrafted(query)<=0)
			return;
		ItemStack[] taken = recipe.consumeInputsForAutomation(query, 1);
		if(taken==null)
			return;
		for(int i=0; i<query.length; i++)
			inventory.stacks[i+FIRST_INPUT_SLOT] = query[i];
		processor.add(new ProcessInWorld<BlueprintCraftingRecipe>(recipe, .78f, taken), false, false);
	}
	@Override
	protected void tickClient()
	{
		if(active)
			for(ProcessInWorld<BlueprintCraftingRecipe> process : processor.getQueue())
				switch(++process.processTick)
				{
				case 39:
					playSound("process_1", DRILL, .25f, 1);
					break;
				case 40:
				case 78:
					playSound("process_1_lift", DRILL, .64f, 1);
					break;
				case 136:
				case 163:
					playSound("process_2_lift", PRESS, 1, 1);
					break;
				case 144:
					playSound("process_2", PRESS, 1, 1);
					break;
				}
	}

	@Override
	protected IEnergyStorage getEnergyPort(Cell cell, Face side)
	{
		return cell.equals(INPUT)&&(side==null||side==Face.UP)?energyStorage: null;
	}
	@Override
	protected ItemPort getItemPort(Cell cell, Face side)
	{
		return cell.equals(INPUT)?input: null;
	}
	@Override
	protected MachineCheck<?>[] getChecks()
	{
		return MachineChecks.of(
				MachineChecks.active(() -> active),
				MachineChecks.items(MachineInterfaceHandler.ITEM_INPUT, inventory, FIRST_INPUT_SLOT, NUM_INPUT_SLOTS),
				MachineChecks.energy(energyStorage));
	}
	@Override
	protected RedstoneControl getRedstoneControl()
	{
		return redstone;
	}
	@Override
	protected Cell[] getComparatorCells()
	{
		return new Cell[]{REDSTONE};
	}
	@Override
	protected int getComparatorValue(Cell cell)
	{
		return inventory.getComparatorValue(FIRST_INPUT_SLOT, NUM_INPUT_SLOTS);
	}

	@Override
	protected int getGuiId()
	{
		return Lib.GUIID_AutoWorkbench;
	}
	@Override
	public ContainerMachine<?> createContainer(InventoryPlayer player)
	{
		return new ContainerAutoWorkbench(player, this);
	}
	@Override
	public void receiveMessageFromClient(NBTTagCompound message)
	{
		if(!message.hasKey("recipe"))
			return;
		selectedRecipe = Math.max(-1, message.getInteger("recipe"));
		markDirty();
		sync();
	}

	@Override
	public AveragingEnergyStorage getEnergy()
	{
		return energyStorage;
	}
	@Override
	public void outputItem(ItemStack stack)
	{
		output(stack, new Cell(3, 1, 1), Face.RIGHT);
	}
	@Override
	protected void addDrops(List<ItemStack> drops)
	{
		inventory.addDrops(drops);
	}

	@Override
	protected void save(NBTTagCompound nbt)
	{
		nbt.setTag("inventory", inventory.save());
		nbt.setInteger("selectedRecipe", selectedRecipe);
		nbt.setTag("processor", processor.save());
		redstone.save(nbt);
		writeGui(nbt);
	}
	@Override
	protected void load(NBTTagCompound nbt)
	{
		inventory.load(nbt.getTagList("inventory", 10));
		selectedRecipe = nbt.getInteger("selectedRecipe");
		processor.load(nbt.getTagList("processor", 10));
		redstone.load(nbt);
		readGui(nbt);
	}
	@Override
	protected void writeSync(NBTTagCompound nbt)
	{
		if(inventory.stacks[BLUEPRINT_SLOT]!=null)
			nbt.setTag("blueprint", inventory.stacks[BLUEPRINT_SLOT].writeToNBT(new NBTTagCompound()));
		nbt.setInteger("selectedRecipe", selectedRecipe);
		nbt.setTag("processor", processor.save());
		nbt.setBoolean("active", active);
	}
	@Override
	protected void readSync(NBTTagCompound nbt)
	{
		inventory.stacks[BLUEPRINT_SLOT] = ItemStack.loadItemStackFromNBT(nbt.getCompoundTag("blueprint"));
		selectedRecipe = nbt.getInteger("selectedRecipe");
		processor.load(nbt.getTagList("processor", 10));
		active = nbt.getBoolean("active");
	}
	@Override
	public void writeGui(NBTTagCompound nbt)
	{
		nbt.setTag("energy", energyStorage.save());
	}
	@Override
	public void readGui(NBTTagCompound nbt)
	{
		energyStorage.load(nbt.getCompoundTag("energy"));
	}
}
