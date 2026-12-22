package blusunrize.immersiveengineering.common.blocks.multiblocks;

import java.util.ArrayList;
import java.util.List;

import blusunrize.immersiveengineering.api.MultiblockHandler;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityAssembler;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityAutoWorkbench;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityBottlingMachine;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityCrusher;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityDieselGenerator;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityFermenter;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityMetalPress;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityRefinery;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntitySqueezer;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.BlockMachine;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Cell;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.MultiblockTemplate;
import blusunrize.immersiveengineering.common.blocks.multiblocks.shapes.AdvBlastFurnaceShapes;
import blusunrize.immersiveengineering.common.blocks.multiblocks.shapes.AssemblerShapes;
import blusunrize.immersiveengineering.common.blocks.multiblocks.shapes.AutoWorkbenchShapes;
import blusunrize.immersiveengineering.common.blocks.multiblocks.shapes.BottlingMachineShapes;
import blusunrize.immersiveengineering.common.blocks.multiblocks.shapes.CrusherShapes;
import blusunrize.immersiveengineering.common.blocks.multiblocks.shapes.DieselGeneratorShapes;
import blusunrize.immersiveengineering.common.blocks.multiblocks.shapes.FermenterShapes;
import blusunrize.immersiveengineering.common.blocks.multiblocks.shapes.MetalPressShapes;
import blusunrize.immersiveengineering.common.blocks.multiblocks.shapes.RefineryShapes;
import blusunrize.immersiveengineering.common.blocks.multiblocks.shapes.SqueezerShapes;
import blusunrize.immersiveengineering.common.blocks.stone.TileEntityAlloySmelter;
import blusunrize.immersiveengineering.common.blocks.stone.TileEntityBlastFurnace;
import blusunrize.immersiveengineering.common.blocks.stone.TileEntityBlastFurnaceAdvanced;
import blusunrize.immersiveengineering.common.blocks.stone.TileEntityCokeOven;
import blusunrize.immersiveengineering.common.util.IEAchievements;

/** All multiblocks with their blocks */
public class IEMultiblocks
{
	private static final List<MultiblockTemplate> ALL = new ArrayList<MultiblockTemplate>();

	public static final MultiblockTemplate CRUSHER = add(new MultiblockTemplate("IE:Crusher", "crusher", new Cell(2, 1, 1), new Cell(2, 1, 2), new Cell(5, 3, 3), 12, TileEntityCrusher::new)
			.shapes(new CrusherShapes()).achievement(() -> IEAchievements.mbCrusher));

	public static final MultiblockTemplate COKE_OVEN = add(new MultiblockTemplate("IE:CokeOven", "coke_oven", new Cell(1, 1, 1), new Cell(1, 1, 2), new Cell(3, 3, 3), 16, TileEntityCokeOven::new)
			.notMirrored());
	public static final MultiblockTemplate BLAST_FURNACE = add(new MultiblockTemplate("IE:BlastFurnace", "blast_furnace", new Cell(1, 1, 1), new Cell(1, 1, 2), new Cell(3, 3, 3), 16, TileEntityBlastFurnace::new)
			.notMirrored().achievement(() -> IEAchievements.blastfurnace));
	public static final MultiblockTemplate ADVANCED_BLAST_FURNACE = add(new MultiblockTemplate("IE:BlastFurnaceAdvanced", "improved_blast_furnace", new Cell(1, 1, 1), new Cell(1, 1, 2), new Cell(3, 4, 3), 14, TileEntityBlastFurnaceAdvanced::new)
			.notMirrored().turnedAround().shapes(new AdvBlastFurnaceShapes()).achievement(() -> IEAchievements.mbImprovedBlastFurnace));
	public static final MultiblockTemplate ALLOY_SMELTER = add(new MultiblockTemplate("IE:AlloySmelter", "alloy_smelter", new Cell(0, 0, 1), new Cell(1, 1, 1), new Cell(2, 2, 2), 20, TileEntityAlloySmelter::new)
			.notMirrored());

	public static final MultiblockTemplate METAL_PRESS = add(new MultiblockTemplate("IE:MetalPress", "metal_press", new Cell(1, 1, 0), new Cell(1, 1, 0), new Cell(3, 3, 1), 16, TileEntityMetalPress::new)
			.shapes(new MetalPressShapes()));
	public static final MultiblockTemplate BOTTLING_MACHINE = add(new MultiblockTemplate("IE:BottlingMachine", "bottling_machine", new Cell(1, 1, 0), new Cell(1, 1, 1), new Cell(3, 3, 2), 16, TileEntityBottlingMachine::new)
			.shapes(new BottlingMachineShapes()));

	public static final MultiblockTemplate AUTO_WORKBENCH = add(new MultiblockTemplate("IE:AutoWorkbench", "auto_workbench", new Cell(1, 1, 1), new Cell(1, 1, 2), new Cell(3, 2, 3), 13, TileEntityAutoWorkbench::new)
			.shapes(new AutoWorkbenchShapes()));
	public static final MultiblockTemplate ASSEMBLER = add(new MultiblockTemplate("IE:Assembler", "assembler", new Cell(1, 1, 1), new Cell(1, 1, 2), new Cell(3, 3, 3), 13, TileEntityAssembler::new)
			.notMirrored().shapes(new AssemblerShapes()));

	public static final MultiblockTemplate SQUEEZER = add(new MultiblockTemplate("IE:Squeezer", "squeezer", new Cell(1, 1, 1), new Cell(1, 1, 1), new Cell(3, 3, 3), 12, TileEntitySqueezer::new)
			.shapes(new SqueezerShapes()));
	public static final MultiblockTemplate FERMENTER = add(new MultiblockTemplate("IE:Fermenter", "fermenter", new Cell(1, 1, 1), new Cell(1, 1, 1), new Cell(3, 3, 3), 12, TileEntityFermenter::new)
			.shapes(new FermenterShapes()));
	public static final MultiblockTemplate REFINERY = add(new MultiblockTemplate("IE:Refinery", "refinery", new Cell(2, 1, 2), new Cell(2, 1, 2), new Cell(5, 3, 3), 13, TileEntityRefinery::new)
			.shapes(new RefineryShapes()));
	public static final MultiblockTemplate DIESEL_GENERATOR = add(new MultiblockTemplate("IE:DieselGenerator", "diesel_generator", new Cell(1, 1, 2), new Cell(1, 1, 4), new Cell(3, 3, 5), 12, TileEntityDieselGenerator::new)
			.shapes(new DieselGeneratorShapes()).achievement(() -> IEAchievements.mbDieselGen));

	private static MultiblockTemplate add(MultiblockTemplate template)
	{
		ALL.add(template);
		return template;
	}

	/** Has to run while blocks are registered */
	public static void addBlocks()
	{
		BlockMachine.stone("coke_oven", COKE_OVEN, true);
		BlockMachine.stone("blast_furnace", BLAST_FURNACE, true);
		BlockMachine.stone("advanced_blast_furnace", ADVANCED_BLAST_FURNACE, false);
		BlockMachine.stone("alloy_smelter", ALLOY_SMELTER, true);
		IEContent.registerTile(TileEntityCokeOven.class);
		IEContent.registerTile(TileEntityBlastFurnace.class);
		IEContent.registerTile(TileEntityBlastFurnaceAdvanced.class);
		IEContent.registerTile(TileEntityAlloySmelter.class);
		BlockMachine.metal("crusher", CRUSHER);
		IEContent.registerTile(TileEntityCrusher.class);
		BlockMachine.metal("metal_press", METAL_PRESS);
		IEContent.registerTile(TileEntityMetalPress.class);
		BlockMachine.metal("bottling_machine", BOTTLING_MACHINE);
		IEContent.registerTile(TileEntityBottlingMachine.class);
		BlockMachine.metal("auto_workbench", AUTO_WORKBENCH);
		IEContent.registerTile(TileEntityAutoWorkbench.class);
		BlockMachine.metal("assembler", ASSEMBLER);
		IEContent.registerTile(TileEntityAssembler.class);
		BlockMachine.metal("squeezer", SQUEEZER);
		IEContent.registerTile(TileEntitySqueezer.class);
		BlockMachine.metal("fermenter", FERMENTER);
		IEContent.registerTile(TileEntityFermenter.class);
		BlockMachine.metal("refinery", REFINERY);
		IEContent.registerTile(TileEntityRefinery.class);
		BlockMachine.metal("diesel_generator", DIESEL_GENERATOR);
		IEContent.registerTile(TileEntityDieselGenerator.class);
	}
	public static void register()
	{
		for(MultiblockTemplate template : ALL)
			MultiblockHandler.registerMultiblock(template);
	}
}
