package blusunrize.immersiveengineering.common.blocks.stone;

import java.util.List;

import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.Vec3;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import blusunrize.immersiveengineering.api.ApiUtils;
import blusunrize.immersiveengineering.api.crafting.CokeOvenRecipe;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.blocks.multiblocks.IEMultiblocks;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Cell;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Face;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.FluidPort;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.ItemPort;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.MachineFluids;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.MultiblockTemplate;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.SlotInventory;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.TileEntityMachine;
import blusunrize.immersiveengineering.common.gui.ContainerCokeOven;
import blusunrize.immersiveengineering.common.gui.ContainerMachine;
import blusunrize.immersiveengineering.common.util.Lib;
import blusunrize.immersiveengineering.common.util.Utils;

public class TileEntityCokeOven extends TileEntityMachine
{
	public final FluidTank tank = new FluidTank(12000);
	public final SlotInventory inventory = new SlotInventory(this, 4)
			.filter(0, 0, stack -> CokeOvenRecipe.findRecipe(stack)!=null)
			.filter(1, 1, stack -> false)
			.filter(2, 2, MachineFluids::isContainer)
			.filter(3, 3, stack -> false);
	private final ItemPort items = new ItemPort.Slots(inventory, 0, 4, true, true)
	{
		@Override
		public ItemStack extract(int slot, int amount, boolean simulate)
		{
			return slot==1||slot==3?super.extract(slot, amount, simulate): null;
		}
	};
	private final FluidPort fluids = FluidPort.output(tank);
	private int process;
	private int processMax;

	@Override
	public MultiblockTemplate getTemplate()
	{
		return IEMultiblocks.COKE_OVEN;
	}

	@Override
	protected void tickServer()
	{
		boolean active = looksActive();
		if(process>0)
		{
			CokeOvenRecipe recipe = getRecipe();
			if(recipe==null||recipe.time!=processMax)
			{
				process = 0;
				processMax = 0;
				active = false;
			}
			else
				process--;
			markDirty();
		}
		else
		{
			if(active)
			{
				CokeOvenRecipe recipe = getRecipe();
				if(recipe!=null)
					finish(recipe);
				processMax = 0;
				active = false;
			}
			CokeOvenRecipe recipe = getRecipe();
			if(recipe!=null)
			{
				process = recipe.time;
				processMax = process;
				active = true;
			}
		}
		MachineFluids.fillContainer(tank, inventory, 2, 3);
		if(active&&worldObj.rand.nextInt(24)==0)
		{
			Vec3 place = toWorld(1.5, 1.5, 1.5);
			worldObj.playSoundEffect(place.xCoord, place.yCoord, place.zCoord, "fire.fire", .5f+worldObj.rand.nextFloat()*.5f, worldObj.rand.nextFloat()*.7f+.3f);
		}
		setActiveLook(active);
	}
	/** @return null if there is none or no space for what it gives */
	private CokeOvenRecipe getRecipe()
	{
		ItemStack input = inventory.stacks[0], here = inventory.stacks[1];
		CokeOvenRecipe recipe = input==null?null: CokeOvenRecipe.findRecipe(input);
		if(recipe==null||tank.getFluidAmount()+recipe.creosoteOutput>tank.getCapacity())
			return null;
		return here==null||ItemPort.areSame(here, recipe.output)&&here.stackSize+recipe.output.stackSize<=Math.min(64, here.getMaxStackSize())?recipe: null;
	}
	/** Takes as much of a batch as there is, or as there is space for */
	private void finish(CokeOvenRecipe recipe)
	{
		ItemStack here = inventory.stacks[1];
		int itemSpace = Math.min(64, recipe.output.getMaxStackSize())-(here==null?0: here.stackSize);
		int amount = Math.min(ApiUtils.getInputSize(recipe.input), Math.min(inventory.stacks[0].stackSize, itemSpace/recipe.output.stackSize));
		if(recipe.creosoteOutput>0)
			amount = Math.min(amount, (tank.getCapacity()-tank.getFluidAmount())/recipe.creosoteOutput);
		inventory.decrStackSize(0, amount);
		inventory.setInventorySlotContents(1, Utils.copyStackWithAmount(recipe.output, amount*recipe.output.stackSize+(here==null?0: here.stackSize)));
		tank.fill(new FluidStack(IEContent.fluidCreosote, amount*recipe.creosoteOutput), true);
	}
	/** @return how much of the recipe is left, from 0 to 1 */
	public float getFlame()
	{
		return processMax<=0?0: process/(float)processMax;
	}

	@Override
	protected ItemPort getItemPort(Cell cell, Face side)
	{
		return items;
	}
	@Override
	protected FluidPort getFluidPort(Cell cell, Face side)
	{
		return fluids;
	}
	@Override
	protected int getGuiId()
	{
		return Lib.GUIID_CokeOven;
	}
	@Override
	public ContainerMachine<?> createContainer(InventoryPlayer player)
	{
		return new ContainerCokeOven(player, this);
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
		writeGui(nbt);
	}
	@Override
	protected void load(NBTTagCompound nbt)
	{
		inventory.load(nbt.getTagList("inventory", 10));
		readGui(nbt);
	}
	@Override
	public void writeGui(NBTTagCompound nbt)
	{
		nbt.setTag("tank", tank.writeToNBT(new NBTTagCompound()));
		nbt.setInteger("process", process);
		nbt.setInteger("processMax", processMax);
	}
	@Override
	public void readGui(NBTTagCompound nbt)
	{
		MachineFluids.load(tank, nbt.getCompoundTag("tank"));
		process = nbt.getInteger("process");
		processMax = nbt.getInteger("processMax");
	}
}
