package blusunrize.immersiveengineering.common.blocks.metal;

import java.util.Collections;
import java.util.List;
import java.util.function.Function;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import blusunrize.immersiveengineering.api.crafting.BottlingMachineRecipe;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.MachineFluids;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.process.ProcessContext;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.process.ProcessInWorld;

/** Either fills a container, or makes something out of the fluid and the items */
public class BottlingProcess extends ProcessInWorld<BottlingMachineRecipe>
{
	private static final BottlingMachineRecipe FILLING = new BottlingMachineRecipe(Collections.<ItemStack>emptyList(), Collections.emptyList(), null);
	private static final float TRANSFORMATION_POINT = .45f;

	private final TileEntityBottlingMachine machine;
	/** null if it follows a recipe */
	private ItemStack container;

	public BottlingProcess(TileEntityBottlingMachine machine, BottlingMachineRecipe recipe, ItemStack... inputs)
	{
		super(recipe, TRANSFORMATION_POINT, inputs);
		this.machine = machine;
	}
	public BottlingProcess(TileEntityBottlingMachine machine, ItemStack container)
	{
		super(FILLING, TRANSFORMATION_POINT, container);
		this.machine = machine;
		this.container = container.copy();
	}
	public BottlingProcess(TileEntityBottlingMachine machine, Function<String, BottlingMachineRecipe> recipes, NBTTagCompound nbt)
	{
		super(nbt.hasKey("container")?id -> FILLING: recipes, nbt);
		this.machine = machine;
		this.container = ItemStack.loadItemStackFromNBT(nbt.getCompoundTag("container"));
	}
	@Override
	public void save(NBTTagCompound nbt)
	{
		super.save(nbt);
		if(container!=null)
			nbt.setTag("container", container.writeToNBT(new NBTTagCompound()));
	}

	@Override
	public void doProcessTick(ProcessContext<BottlingMachineRecipe> context)
	{
		super.doProcessTick(context);
		float point = maxTicks*TRANSFORMATION_POINT;
		if(recipe==null||processTick<point||processTick>=point+1||machine.tank.getFluidAmount()<=0)
			return;
		if(container==null)
			machine.tank.drain(recipe.fluidInput.amount, true);
		else
		{
			container = MachineFluids.fill(machine.tank, container);
			//It waits below the tap until it is full
			if(!machine.allowPartialFill&&!MachineFluids.isFull(container))
				processTick--;
		}
	}

	@Override
	public List<ItemStack> getDisplayItems()
	{
		return container!=null?Collections.singletonList(container): super.getDisplayItems();
	}
	@Override
	protected List<ItemStack> getItemOutputs(ProcessContext<BottlingMachineRecipe> context)
	{
		return container!=null?Collections.singletonList(container): super.getItemOutputs(context);
	}
}
