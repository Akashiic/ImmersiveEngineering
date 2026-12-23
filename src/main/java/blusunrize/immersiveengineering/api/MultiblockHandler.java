package blusunrize.immersiveengineering.api;

import net.minecraft.util.ChunkCoordinates;
import java.util.ArrayList;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * @author BluSunrize - 27.04.2015
 * <br>
 * The handler for IE multiblocks. TO handle custom structures, create a class implementing IMultiblock and register it
 */
public class MultiblockHandler
{
	static ArrayList<IMultiblock> multiblocks = new ArrayList<IMultiblock>();

	public static void registerMultiblock(IMultiblock multiblock)
	{
		multiblocks.add(multiblock);
	}
	public static ArrayList<IMultiblock> getMultiblocks()
	{
		return multiblocks;
	}


	public static interface IMultiblock
	{
		/**
		 * returns name of the Multiblock. This is used for the interdiction NBT system on the hammer, so this name /must/ be unique.
		 */
		public String getUniqueName();

		/** What players call it */
		default String getDisplayName()
		{
			return getUniqueName();
		}
		
		/**
		 * Check whether the given block can be used to trigger the structure creation of the multiblock.<br>
		 * Basically, a less resource-intensive preliminary check to avoid checking every structure.
		 */
		public boolean isBlockTrigger(Block b, int meta);

		/**
		 * This method checks the structure and sets the new one.
		 * @return if the structure was valid and transformed
		 */
		public boolean createStructure(World world, int x, int y, int z, int side, EntityPlayer player);

		/**
		 * A three-dimensional array (height, length, width) of the structure to be rendered in the Engineers Manual
		 */
		public ItemStack[][][] getStructureManual();
		
		/**
		 * An array of ItemStacks that summarizes the total amount of materials needed for the structure. Will be rendered in the Engineer's Manual
		 */
		public ItemStack[] getTotalMaterials();
		
		/** The name that entries of the manual use for it */
		default String getManualName()
		{
			return getUniqueName();
		}
		/** Puts the unformed structure into a world that holds nothing else, with its first corner at 0, 0, 0. The front is in the north */
		default void placeForManual(World world)
		{
			ItemStack[][][] structure = getStructureManual();
			for(int y = 0; y<structure.length; y++)
				for(int z = 0; z<structure[y].length; z++)
					for(int x = 0; x<structure[y][z].length; x++)
						if(structure[y][z][x]!=null)
							world.setBlock(x, y, z, Block.getBlockFromItem(structure[y][z][x].getItem()), structure[y][z][x].getItemDamage(), 0);
		}
		/** @return the block to hit with the hammer in the structure for the manual, or null */
		default ChunkCoordinates getTriggerForManual()
		{
			return null;
		}

		/**
		 * returns the scale modifier to be applied when rendering the structure in the IE manual
		 */
		public float getManualScale();
		
		/**
		 * returns true to add a button that will switch between the assembly of multiblocks and the finished render
		 */
		@SideOnly(Side.CLIENT)
		public boolean canRenderFormedStructure();
		/**
		 * use this function to render the complete multiblock
		 */
		@SideOnly(Side.CLIENT)
		public void renderFormedStructure();
	}
}