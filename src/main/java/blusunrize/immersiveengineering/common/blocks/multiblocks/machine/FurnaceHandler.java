package blusunrize.immersiveengineering.common.blocks.multiblocks.machine;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

/** Burns fuel to turn the input slots of a machine into what its recipe gives */
public class FurnaceHandler<R>
{
	/** The machine around it */
	public interface Environment<R>
	{
		SlotInventory getInventory();
		/** @return the recipe for the items in the input slots, whether or not there is space for what it gives, or null */
		R getRecipeForInput();
		int getProcessTime(R recipe);
		/** How much of the item in this input slot is used up */
		int getInputAmount(R recipe, int inputSlot);
		/** @return null if nothing goes there */
		ItemStack getOutput(R recipe, int outputSlot);
		int getBurnTime(ItemStack fuel);
		default int getProcessSpeed()
		{
			return 1;
		}
		default void turnOff()
		{
		}
	}

	private final Environment<R> environment;
	private final int fuelSlot;
	private final int[] inputSlots;
	private final int[] outputSlots;
	private int process;
	private int processMax;
	private int burnTime;
	private int lastBurnTime;

	public FurnaceHandler(Environment<R> environment, int fuelSlot, int[] inputSlots, int[] outputSlots)
	{
		this.environment = environment;
		this.fuelSlot = fuelSlot;
		this.inputSlots = inputSlots;
		this.outputSlots = outputSlots;
	}

	/** @return whether it works */
	public boolean tick()
	{
		SlotInventory inventory = environment.getInventory();
		boolean active = false;
		if(burnTime>0)
		{
			int speed = process>0?environment.getProcessSpeed(): 1;
			burnTime -= speed;
			if(process>0)
			{
				R recipe = isAnyInputEmpty()?null: getRecipe();
				if(isAnyInputEmpty()||recipe!=null&&environment.getProcessTime(recipe)!=processMax)
				{
					process = 0;
					processMax = 0;
				}
				else
				{
					process -= speed;
					speed = 0;
					active = true;
				}
				inventory.markDirty();
			}
			if(process<=0)
			{
				if(processMax>0)
				{
					finish();
					processMax = 0;
					burnTime -= process;
				}
				R recipe = getRecipe();
				if(recipe!=null)
				{
					processMax = environment.getProcessTime(recipe);
					process = processMax-speed;
					active = true;
				}
			}
		}
		if(burnTime<=0&&getRecipe()!=null)
		{
			ItemStack fuel = inventory.stacks[fuelSlot];
			int time = fuel==null?0: environment.getBurnTime(fuel);
			if(time>0)
			{
				lastBurnTime = time;
				burnTime += time;
				if(fuel.stackSize==1&&fuel.getItem().hasContainerItem(fuel))
					inventory.setInventorySlotContents(fuelSlot, fuel.getItem().getContainerItem(fuel));
				else
					inventory.decrStackSize(fuelSlot, 1);
			}
		}
		if(!active)
			environment.turnOff();
		return active;
	}

	private boolean isAnyInputEmpty()
	{
		for(int slot : inputSlots)
			if(environment.getInventory().stacks[slot]==null)
				return true;
		return false;
	}
	/** @return null if there is none or no space for what it gives */
	private R getRecipe()
	{
		R recipe = environment.getRecipeForInput();
		if(recipe!=null)
			for(int slot : outputSlots)
			{
				ItemStack here = environment.getInventory().stacks[slot];
				if(here==null)
					continue;
				ItemStack output = environment.getOutput(recipe, slot);
				if(output==null||output.getItem()!=here.getItem()||output.getItemDamage()!=here.getItemDamage()||here.stackSize+output.stackSize>Math.min(64, here.getMaxStackSize()))
					return null;
			}
		return recipe;
	}
	private void finish()
	{
		R recipe = getRecipe();
		if(recipe==null)
			return;
		SlotInventory inventory = environment.getInventory();
		int[] amounts = new int[inputSlots.length];
		for(int i=0; i<amounts.length; i++)
			amounts[i] = environment.getInputAmount(recipe, inputSlots[i]);
		for(int i=0; i<amounts.length; i++)
			inventory.decrStackSize(inputSlots[i], amounts[i]);
		for(int slot : outputSlots)
		{
			ItemStack output = environment.getOutput(recipe, slot);
			if(output==null)
				continue;
			output = output.copy();
			if(inventory.stacks[slot]!=null)
				output.stackSize += inventory.stacks[slot].stackSize;
			inventory.setInventorySlotContents(slot, output);
		}
	}

	/** @return how much of the fuel is left, from 0 to 1 */
	public float getFlame()
	{
		return lastBurnTime<=0?0: Math.max(0, burnTime/(float)lastBurnTime);
	}
	/** @return how much of the recipe is done, from 0 to 1 */
	public float getProgress()
	{
		return processMax<=0?0: 1-process/(float)processMax;
	}

	public NBTTagCompound save()
	{
		NBTTagCompound nbt = new NBTTagCompound();
		nbt.setInteger("process", process);
		nbt.setInteger("processMax", processMax);
		nbt.setInteger("burnTime", burnTime);
		nbt.setInteger("lastBurnTime", lastBurnTime);
		return nbt;
	}
	public void load(NBTTagCompound nbt)
	{
		process = nbt.getInteger("process");
		processMax = nbt.getInteger("processMax");
		burnTime = nbt.getInteger("burnTime");
		lastBurnTime = nbt.getInteger("lastBurnTime");
	}
}
