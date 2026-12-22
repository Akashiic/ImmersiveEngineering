package blusunrize.immersiveengineering.common.blocks.multiblocks;

import java.util.ArrayList;
import java.util.List;

import blusunrize.immersiveengineering.api.MultiblockHandler;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityCrusher;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.BlockMachine;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Cell;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.MultiblockTemplate;
import blusunrize.immersiveengineering.common.blocks.multiblocks.shapes.AdvBlastFurnaceShapes;
import blusunrize.immersiveengineering.common.blocks.multiblocks.shapes.CrusherShapes;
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
	}
	public static void register()
	{
		for(MultiblockTemplate template : ALL)
			MultiblockHandler.registerMultiblock(template);
	}
}
