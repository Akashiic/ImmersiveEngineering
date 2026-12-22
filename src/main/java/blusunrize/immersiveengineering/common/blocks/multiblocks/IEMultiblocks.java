package blusunrize.immersiveengineering.common.blocks.multiblocks;

import blusunrize.immersiveengineering.common.blocks.multiblocks.shapes.RadioTowerShapes;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityRadioTower;
import blusunrize.immersiveengineering.common.blocks.connectors.FeedthroughMultiblock;
import blusunrize.immersiveengineering.common.blocks.multiblocks.shapes.ChunkLoaderShapes;
import blusunrize.immersiveengineering.common.blocks.multiblocks.shapes.ShelfShapes;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityChunkLoader;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityShelf;
import java.util.ArrayList;
import java.util.List;

import blusunrize.immersiveengineering.api.MultiblockHandler;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityArcFurnace;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityAssembler;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityAutoWorkbench;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityBottlingMachine;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityBucketWheel;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityCrusher;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityDieselGenerator;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityExcavator;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityFermenter;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityLightningRod;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityMetalPress;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityMixer;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityRefinery;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntitySawmill;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntitySheetmetalTank;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntitySilo;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntitySqueezer;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.BlockMachine;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Cell;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.MultiblockTemplate;
import blusunrize.immersiveengineering.common.blocks.multiblocks.shapes.AdvBlastFurnaceShapes;
import blusunrize.immersiveengineering.common.blocks.multiblocks.shapes.ArcFurnaceShapes;
import blusunrize.immersiveengineering.common.blocks.multiblocks.shapes.AssemblerShapes;
import blusunrize.immersiveengineering.common.blocks.multiblocks.shapes.AutoWorkbenchShapes;
import blusunrize.immersiveengineering.common.blocks.multiblocks.shapes.BottlingMachineShapes;
import blusunrize.immersiveengineering.common.blocks.multiblocks.shapes.BucketWheelShapes;
import blusunrize.immersiveengineering.common.blocks.multiblocks.shapes.CrusherShapes;
import blusunrize.immersiveengineering.common.blocks.multiblocks.shapes.DieselGeneratorShapes;
import blusunrize.immersiveengineering.common.blocks.multiblocks.shapes.ExcavatorShapes;
import blusunrize.immersiveengineering.common.blocks.multiblocks.shapes.FermenterShapes;
import blusunrize.immersiveengineering.common.blocks.multiblocks.shapes.LightningRodShapes;
import blusunrize.immersiveengineering.common.blocks.multiblocks.shapes.MetalPressShapes;
import blusunrize.immersiveengineering.common.blocks.multiblocks.shapes.MixerShapes;
import blusunrize.immersiveengineering.common.blocks.multiblocks.shapes.RefineryShapes;
import blusunrize.immersiveengineering.common.blocks.multiblocks.shapes.SawmillShapes;
import blusunrize.immersiveengineering.common.blocks.multiblocks.shapes.SiloTankShapes;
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

	public static final MultiblockTemplate MIXER = add(new MultiblockTemplate("IE:Mixer", "mixer", new Cell(1, 1, 1), new Cell(1, 1, 1), new Cell(3, 3, 3), 12, TileEntityMixer::new)
			.shapes(new MixerShapes()));
	public static final MultiblockTemplate SAWMILL = add(new MultiblockTemplate("IE:Sawmill", "sawmill", new Cell(2, 1, 1), new Cell(2, 0, 2), new Cell(5, 3, 3), 12, TileEntitySawmill::new)
			.shapes(new SawmillShapes()));
	public static final MultiblockTemplate SHELF = add(new MultiblockTemplate("IE:Shelf", "shelf", new Cell(0, 0, 0), new Cell(1, 1, 1), new Cell(4, 4, 2), 13, TileEntityShelf::new)
			.notMirrored().shapes(new ShelfShapes()));
	public static final MultiblockTemplate CHUNK_LOADER = add(new MultiblockTemplate("IE:ChunkLoader", "chunk_loader", new Cell(1, 2, 1), new Cell(1, 1, 2), new Cell(3, 5, 3), 12, TileEntityChunkLoader::new)
			.shapes(new ChunkLoaderShapes()));
	public static final MultiblockTemplate RADIO_TOWER = add(new MultiblockTemplate("IE:RadioTower", "radio_tower", new Cell(2, 8, 2), new Cell(2, 1, 5), new Cell(5, 19, 6), 5, TileEntityRadioTower::new)
			.shapes(new RadioTowerShapes()));
	public static final MultiblockTemplate ARC_FURNACE = add(new MultiblockTemplate("IE:ArcFurnace", "arcfurnace", new Cell(2, 1, 2), new Cell(2, 0, 4), new Cell(5, 5, 5), 12, TileEntityArcFurnace::new)
			.shapes(new ArcFurnaceShapes()).achievement(() -> IEAchievements.mbArcFurnace));
	public static final MultiblockTemplate BUCKET_WHEEL = add(new MultiblockTemplate("IE:BucketWheel", "bucket_wheel", new Cell(3, 3, 0), new Cell(3, 3, 0), new Cell(7, 7, 1), 12, TileEntityBucketWheel::new)
			.notMirrored().shapes(new BucketWheelShapes()));
	public static final MultiblockTemplate EXCAVATOR = add(new ExcavatorMultiblock()
			.shapes(new ExcavatorShapes()).achievement(() -> IEAchievements.mbExcavator));
	/** Both of them, only for the manual */
	public static final MultiblockTemplate EXCAVATOR_DEMO = new ExcavatorMultiblock.WithWheel();

	private static final String SHEETMETAL = "c:sheetmetals";
	public static final MultiblockTemplate SHEETMETAL_TANK = add(new MultiblockTemplate("IE:SheetmetalTank", "sheetmetal_tank", new Cell(1, 0, 1), new Cell(1, 1, 2), new Cell(3, 5, 3), 12, TileEntitySheetmetalTank::new)
			.notMirrored().allowAnyOf(SHEETMETAL).shapes(new SiloTankShapes(4, false)));
	public static final MultiblockTemplate SILO = add(new MultiblockTemplate("IE:Silo", "silo", new Cell(1, 0, 1), new Cell(1, 1, 2), new Cell(3, 7, 3), 10, TileEntitySilo::new)
			.notMirrored().allowAnyOf(SHEETMETAL).shapes(new SiloTankShapes(6, true)).achievement(() -> IEAchievements.mbSilo));
	public static final MultiblockTemplate LIGHTNING_ROD = add(new MultiblockTemplate("IE:LightningRod", "lightning_rod", new Cell(1, 1, 1), new Cell(1, 1, 2), new Cell(3, 3, 3), 12, TileEntityLightningRod::new)
			.notMirrored().shapes(new LightningRodShapes()));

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
		BlockMachine.metal("mixer", MIXER);
		IEContent.registerTile(TileEntityMixer.class);
		BlockMachine.metal("sawmill", SAWMILL);
		IEContent.registerTile(TileEntitySawmill.class);
		BlockMachine.metal("shelf", SHELF).showing("shelf");
		IEContent.registerTile(TileEntityShelf.class);
		BlockMachine.metal("chunk_loader", CHUNK_LOADER).translucent().showing("base,glass,amethyst");
		IEContent.registerTile(TileEntityChunkLoader.class);
		BlockMachine.metal("radio_tower", RADIO_TOWER);
		IEContent.registerTile(TileEntityRadioTower.class);
		BlockMachine.metal("diesel_generator", DIESEL_GENERATOR);
		IEContent.registerTile(TileEntityDieselGenerator.class);
		BlockMachine.metal("arc_furnace", ARC_FURNACE);
		IEContent.registerTile(TileEntityArcFurnace.class);
		BlockMachine.metal("bucket_wheel", BUCKET_WHEEL);
		IEContent.registerTile(TileEntityBucketWheel.class);
		BlockMachine.metal("excavator", EXCAVATOR);
		IEContent.registerTile(TileEntityExcavator.class);
		BlockMachine.metal("tank", SHEETMETAL_TANK);
		IEContent.registerTile(TileEntitySheetmetalTank.class);
		BlockMachine.metal("silo", SILO);
		IEContent.registerTile(TileEntitySilo.class);
		BlockMachine.metal("lightning_rod", LIGHTNING_ROD);
		IEContent.registerTile(TileEntityLightningRod.class);
	}
	public static void register()
	{
		for(MultiblockTemplate template : ALL)
			MultiblockHandler.registerMultiblock(template);
		MultiblockHandler.registerMultiblock(new FeedthroughMultiblock());
	}
}
