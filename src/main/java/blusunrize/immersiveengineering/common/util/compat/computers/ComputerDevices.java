package blusunrize.immersiveengineering.common.util.compat.computers;

import blusunrize.immersiveengineering.common.blocks.stone.CoreSample;
import static blusunrize.immersiveengineering.common.util.compat.computers.ComputerDevice.Parameter.FLAG;
import static blusunrize.immersiveengineering.common.util.compat.computers.ComputerDevice.Parameter.INDEX;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Function;

import blusunrize.immersiveengineering.api.crafting.BlueprintCraftingRecipe;
import blusunrize.immersiveengineering.api.excavator.ExcavatorHandler;
import blusunrize.immersiveengineering.common.blocks.connectors.TileEntityEnergyMeter;
import blusunrize.immersiveengineering.common.blocks.connectors.TileEntityFloodlight;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityArcFurnace;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityAssembler;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityAutoWorkbench;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityBottlingMachine;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityCapacitor;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityCrusher;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityDieselGenerator;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityExcavator;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityExtractor;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityFermenter;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityMixer;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityRefinery;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntitySampleDrill;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntitySawmill;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntitySilo;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntitySqueezer;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityTeslaCoil;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.RedstoneControl;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.TileEntityMachine;
import blusunrize.immersiveengineering.common.items.ItemEngineersBlueprint;
import blusunrize.immersiveengineering.common.util.Utils;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;

/** All blocks that computers can control. Machines connect where they take their redstone signal. */
public class ComputerDevices
{
	private static final String[] CAPACITORS = {"lv", "mv", "hv"};
	private static final List<ComputerDevice<?>> ALL = new ArrayList<ComputerDevice<?>>();

	static
	{
		machine("crusher", TileEntityCrusher.class, tile -> tile.redstone)
				.addEnergy(tile -> tile.energyStorage)
				.add("isRunning", (tile, arguments) -> tile.active)
				.add("getInputQueueElement", (tile, arguments) -> {
					int index = (Integer)arguments[0];
					int size = tile.processor.getQueueSize();
					if(index<0||index>=size)
						throw new IllegalArgumentException("Invalid index, queue contains "+size+" elements");
					return tile.processor.getQueue().get(index).inputItems.get(0);
				}, INDEX)
				.add("getQueueSize", (tile, arguments) -> tile.processor.getQueueSize());
		machine("arc_furnace", TileEntityArcFurnace.class, tile -> tile.redstone)
				.addSlots("Electrode", tile -> tile.inventory.stacks, TileEntityArcFurnace.FIRST_ELECTRODE, 3)
				.addSlots("Output", tile -> tile.inventory.stacks, TileEntityArcFurnace.FIRST_OUTPUT, 6)
				.addSlots("Input", tile -> tile.inventory.stacks, 0, 12)
				.addSlots("Additive", tile -> tile.inventory.stacks, TileEntityArcFurnace.FIRST_ADDITIVE, 4)
				.addEnergy(tile -> tile.energyStorage)
				.add("isRunning", (tile, arguments) -> tile.active)
				.add("getSlag", (tile, arguments) -> tile.inventory.stacks[TileEntityArcFurnace.SLAG]);
		machine("bottling_machine", TileEntityBottlingMachine.class, tile -> tile.redstone)
				.addEnergy(tile -> tile.energyStorage)
				.addTank("", tile -> tile.tank)
				.add("isRunning", (tile, arguments) -> tile.active);
		machine("diesel_generator", TileEntityDieselGenerator.class, tile -> tile.redstone)
				.addTank("", tile -> tile.tank)
				.add("isRunning", (tile, arguments) -> tile.active);
		//Canonical programs know it by this name
		machine("exavator", TileEntityExcavator.class, tile -> tile.redstone)
				.addEnergy(tile -> tile.energyStorage)
				.add("isRunning", (tile, arguments) -> tile.active);
		extractor("fermenter", TileEntityFermenter.class);
		extractor("squeezer", TileEntitySqueezer.class);
		machine("mixer", TileEntityMixer.class, tile -> tile.redstone)
				.addEnergy(tile -> tile.energyStorage)
				.addSlots("Input", tile -> tile.inventory.stacks, 0, TileEntityMixer.SLOTS)
				.add("getFluid", (tile, arguments) -> {
					int index = (Integer)arguments[0];
					if(index<0||index>=tile.tank.getFluidTypes())
						throw new IllegalArgumentException("Tank currently contains "+tile.tank.getFluidTypes()+" fluids!");
					return tile.tank.getFluidAt(index);
				}, INDEX)
				.add("getCapacity", (tile, arguments) -> tile.tank.getCapacity())
				.add("getNumFluids", (tile, arguments) -> tile.tank.getFluidTypes())
				.add("isRunning", (tile, arguments) -> tile.active);
		//The canonical one also has canisters for the inputs, which the machine does not
		machine("refinery", TileEntityRefinery.class, tile -> tile.redstone)
				.addEnergy(tile -> tile.energyStorage)
				.addTank("LeftInput", tile -> tile.tanks[0])
				.addTank("RightInput", tile -> tile.tanks[1])
				.addTank("Output", tile -> tile.tanks[2])
				.add("getEmptyOutputCanisters", (tile, arguments) -> tile.inventory.stacks[TileEntityRefinery.EMPTY_CONTAINER_SLOT])
				.add("getFilledOutputCanisters", (tile, arguments) -> tile.inventory.stacks[TileEntityRefinery.FILLED_CONTAINER_SLOT])
				.add("isRunning", (tile, arguments) -> tile.active);
		ComputerDevice<TileEntityAssembler> assembler = machine("assembler", TileEntityAssembler.class, tile -> tile.redstone)
				.addEnergy(tile -> tile.energyStorage)
				.addSlots("Input", tile -> tile.inventory.stacks, 0, 18)
				.addSlots("Buffer", tile -> tile.inventory.stacks, 18, 3)
				.add("isValidRecipe", (tile, arguments) -> tile.patterns[checkPattern(arguments[0])].getOutput()!=null, INDEX)
				.add("getRecipeInputStack", (tile, arguments) -> {
					int slot = (Integer)arguments[1];
					if(slot<0||slot>=9)
						throw new IllegalArgumentException("Recipe input stacks are 1-9");
					return tile.patterns[checkPattern(arguments[0])].inv[slot];
				}, INDEX, INDEX);
		for(int i = 0; i < 3; i++)
		{
			int tank = i;
			assembler.addTank("Tank"+(i+1), tile -> tile.tanks[tank]);
		}
		machine("auto_workbench", TileEntityAutoWorkbench.class, tile -> tile.redstone)
				.addEnergy(tile -> tile.energyStorage)
				.add("isRunning", (tile, arguments) -> tile.active)
				.add("selectRecipe", (tile, arguments) -> {
					int selected = (Integer)arguments[0];
					int available = getRecipes(tile).size();
					if(selected<0||selected>=available)
						throw new IllegalArgumentException("Only "+available+" recipes are available");
					select(tile, selected);
					return null;
				}, INDEX)
				.add("unselectRecipe", (tile, arguments) -> {
					select(tile, -1);
					return null;
				})
				.add("getAvailableRecipes", (tile, arguments) -> ComputerDevice.map(getRecipes(tile), recipe -> recipe.output))
				.add("getSelectedRecipe", (tile, arguments) -> tile.selectedRecipe+1);
		machine("silo", TileEntitySilo.class, tile -> tile.redstone)
				.add("getContents", (tile, arguments) -> tile.identStack==null?null: Utils.copyStackWithAmount(tile.identStack, tile.storageAmount));
		machine("sawmill", TileEntitySawmill.class, tile -> tile.redstone)
				.addEnergy(tile -> tile.energyStorage)
				.add("getSawblade", (tile, arguments) -> tile.sawblade)
				.add("isRunning", (tile, arguments) -> tile.state!=TileEntitySawmill.State.NOT_RUNNING);

		for(int i = 0; i < CAPACITORS.length; i++)
		{
			int kind = i;
			add(new ComputerDevice<TileEntityCapacitor>("capacitor_"+CAPACITORS[i], TileEntityCapacitor.class, tile -> tile.getKind()==kind))
					.addEnergy(TileEntityCapacitor::getEnergyStorage);
		}
		add(new ComputerDevice<TileEntityFloodlight>("floodlight", TileEntityFloodlight.class, tile -> true))
				.onAttach(TileEntityFloodlight::setComputerAttached)
				.add("isActive", (tile, arguments) -> tile.isActive())
				.add("setEnabled", (tile, arguments) -> {
					tile.computerOn = (Boolean)arguments[0];
					return null;
				}, FLAG)
				.add("canTurn", (tile, arguments) -> tile.canTurn())
				.add("turnAroundXZ", (tile, arguments) -> checkTurned(tile.turnX((Boolean)arguments[0])), FLAG)
				.add("turnAroundY", (tile, arguments) -> checkTurned(tile.turnY((Boolean)arguments[0])), FLAG)
				.add("getMaxEnergyStored", (tile, arguments) -> tile.getMaxStorage())
				.add("getEnergyStored", (tile, arguments) -> tile.energyStorage)
				.addPause("waitUntilTurnable", tile -> tile.canTurn()?0: tile.getTurnCooldown(), "floodlight_turnable");
		add(new ComputerDevice<TileEntityEnergyMeter>("current_transformer", TileEntityEnergyMeter.class, tile -> tile.dummy==0))
				.add("getAveragePower", (tile, arguments) -> tile.getAveragePower());
		add(new ComputerDevice<TileEntitySampleDrill>("sample_drill", TileEntitySampleDrill.class, tile -> tile.dummy==0))
				.addEnergy(tile -> tile.energyStorage)
				.add("getSampleProgress", (tile, arguments) -> tile.getSampleProgress())
				.add("isSamplingFinished", (tile, arguments) -> tile.isSamplingFinished())
				.add("getVeinNames", (tile, arguments) -> ComputerDevice.map(getVeins(tile), vein -> vein.mineral))
				.add("getVeinIntegrities", (tile, arguments) -> ComputerDevice.map(getVeins(tile), vein -> ExcavatorHandler.mineralVeinYield-vein.depletion))
				.add("getVeinWeights", (tile, arguments) -> ComputerDevice.map(getVeins(tile), vein -> vein.share))
				.add("getVeinSaturations", (tile, arguments) -> ComputerDevice.map(getVeins(tile), vein -> vein.saturation))
				.add("reset", (tile, arguments) -> {
					tile.reset();
					return null;
				});
		add(new ComputerDevice<TileEntityTeslaCoil>("tesla_coil", TileEntityTeslaCoil.class, tile -> true, TileEntityTeslaCoil::getMain))
				.add("isActive", (tile, arguments) -> tile.canRun())
				.add("setRSMode", (tile, arguments) -> {
					tile.redstoneInverted = (Boolean)arguments[0];
					tile.markDirty();
					return null;
				}, FLAG)
				.add("setPowerMode", (tile, arguments) -> {
					if(tile.canRun())
						throw new IllegalStateException("Can't switch power mode on an active coil");
					//The canonical coil does the opposite of what was asked for
					tile.lowPower = !(Boolean)arguments[0];
					tile.markDirty();
					return null;
				}, FLAG);
	}

	private static <T extends TileEntity> ComputerDevice<T> add(ComputerDevice<T> device)
	{
		ALL.add(device);
		return device;
	}
	private static <T extends TileEntityMachine> ComputerDevice<T> machine(String name, Class<T> type, Function<T, RedstoneControl> getRedstone)
	{
		ComputerDevice<T> device = add(new ComputerDevice<T>(name, type,
				tile -> tile.getCell().isAnyOf(getRedstone.apply(tile).cells), tile -> type.cast(tile.master())));
		device.onAttach((tile, attached) -> {
			if(attached)
				getRedstone.apply(tile).attachComputer();
			else
				getRedstone.apply(tile).detachComputer();
		});
		if(type!=TileEntityAssembler.class)
		{
			device.add("getEnabled", (tile, arguments) -> getRedstone.apply(tile).isComputerEnabled());
			device.add("setEnabled", (tile, arguments) -> {
				getRedstone.apply(tile).setComputerEnabled((Boolean)arguments[0]);
				return null;
			}, FLAG);
		}
		return device;
	}
	private static <T extends TileEntityExtractor<?>> void extractor(String name, Class<T> type)
	{
		machine(name, type, tile -> tile.redstone)
				.addEnergy(tile -> tile.energyStorage)
				.addTank("", tile -> tile.tank)
				.addSlots("Input", tile -> tile.inventory.stacks, 0, TileEntityExtractor.NUM_INPUT_SLOTS)
				.add("getEmptyCanisters", (tile, arguments) -> tile.inventory.stacks[TileEntityExtractor.EMPTY_CONTAINER_SLOT])
				.add("getFilledCanisters", (tile, arguments) -> tile.inventory.stacks[TileEntityExtractor.FILLED_CONTAINER_SLOT])
				.add("isRunning", (tile, arguments) -> tile.active);
	}

	private static int checkPattern(Object argument)
	{
		int pattern = (Integer)argument;
		if(pattern<0||pattern>=3)
			throw new IllegalArgumentException("Only recipes 1-3 are available");
		return pattern;
	}
	private static List<BlueprintCraftingRecipe> getRecipes(TileEntityAutoWorkbench tile)
	{
		ItemStack blueprint = tile.inventory.stacks[TileEntityAutoWorkbench.BLUEPRINT_SLOT];
		return blueprint==null?new ArrayList<BlueprintCraftingRecipe>(): Arrays.asList(ItemEngineersBlueprint.getRecipes(blueprint));
	}
	private static void select(TileEntityAutoWorkbench tile, int recipe)
	{
		tile.selectedRecipe = recipe;
		tile.markDirty();
	}
	/** @return null before the sample is taken */
	private static List<CoreSample.Vein> getVeins(TileEntitySampleDrill tile)
	{
		CoreSample sample = tile.getSample();
		return sample==null?null: sample.veins;
	}
	private static Object checkTurned(boolean turned)
	{
		if(!turned)
			throw new IllegalStateException("The floodlight can't turn again yet.");
		return null;
	}

	/** @return null if computers can do nothing with this */
	public static ComputerDevice<?> get(TileEntity tile)
	{
		for(ComputerDevice<?> device : ALL)
			if(device.fits(tile))
				return device;
		return null;
	}
}
