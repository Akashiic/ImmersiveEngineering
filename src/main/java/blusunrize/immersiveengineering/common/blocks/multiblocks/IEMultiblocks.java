package blusunrize.immersiveengineering.common.blocks.multiblocks;

import java.util.ArrayList;
import java.util.List;

import blusunrize.immersiveengineering.api.MultiblockHandler;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityCrusher;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.BlockMachine;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Cell;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.MultiblockTemplate;
import blusunrize.immersiveengineering.common.blocks.multiblocks.shapes.CrusherShapes;
import blusunrize.immersiveengineering.common.util.IEAchievements;

/** All multiblocks with their blocks */
public class IEMultiblocks
{
	private static final List<MultiblockTemplate> ALL = new ArrayList<MultiblockTemplate>();

	public static final MultiblockTemplate CRUSHER = add(new MultiblockTemplate("IE:Crusher", "crusher", new Cell(2, 1, 1), new Cell(2, 1, 2), new Cell(5, 3, 3), 12, TileEntityCrusher::new)
			.shapes(new CrusherShapes()).achievement(() -> IEAchievements.mbCrusher));

	private static MultiblockTemplate add(MultiblockTemplate template)
	{
		ALL.add(template);
		return template;
	}

	/** Has to run while blocks are registered */
	public static void addBlocks()
	{
		BlockMachine.metal("crusher", CRUSHER);
		IEContent.registerTile(TileEntityCrusher.class);
	}
	public static void register()
	{
		for(MultiblockTemplate template : ALL)
			MultiblockHandler.registerMultiblock(template);
	}
}
