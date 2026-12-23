package blusunrize.immersiveengineering.common.blocks.multiblocks.machine;

import blusunrize.immersiveengineering.common.util.IEAchievements;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.World;
import blusunrize.immersiveengineering.api.MultiblockHandler.IMultiblock;
import blusunrize.immersiveengineering.client.render.MachineRenderer;
import blusunrize.immersiveengineering.common.crafting.canon.CanonNames;

/** A multiblock that is built like the canonical structure file, see tools/parity/bake_structures.py */
public class MultiblockTemplate implements IMultiblock
{
	private static final String LETTERS = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";

	private final String uniqueName;
	private final String structureName;
	public final Cell size;
	/** The block that thinks for the machine */
	public final Cell master;
	/** The block to be hit */
	public final Cell trigger;
	private final float manualScale;
	private final Supplier<? extends TileEntityMachine> tileFactory;

	private boolean mirrorable = true;
	private boolean turnedAround;
	private boolean memorizing;
	private String freeTag;
	private Shape.Getter shapes = Shape.FULL;
	private final Shape[] shapeCache;

	private BlockMachine block;
	private ExpectedBlock[] blocks;
	private ItemStack[][][] manualStructure;
	private ItemStack[] materials;

	/**
	 * @param uniqueName    how the hammer knows it
	 * @param structureName the canonical structure file
	 */
	public MultiblockTemplate(String uniqueName, String structureName, Cell master, Cell trigger, Cell size, float manualScale, Supplier<? extends TileEntityMachine> tileFactory)
	{
		this.uniqueName = uniqueName;
		this.structureName = structureName;
		this.master = master;
		this.trigger = trigger;
		this.size = size;
		this.manualScale = manualScale;
		this.tileFactory = tileFactory;
		this.shapeCache = new Shape[size.x*size.y*size.z*16];
	}
	public MultiblockTemplate notMirrored()
	{
		this.mirrorable = false;
		return this;
	}
	/** The front of the machine is on the far side of the block that was hit */
	public MultiblockTemplate turnedAround()
	{
		this.turnedAround = true;
		return this;
	}
	/** Where a block of this tag is needed, any other of it does as well; the multiblock returns the same ones when it is taken apart */
	public MultiblockTemplate allowAnyOf(String tag)
	{
		this.freeTag = tag;
		this.memorizing = true;
		return this;
	}
	public MultiblockTemplate shapes(Shape.Getter shapes)
	{
		this.shapes = shapes;
		return this;
	}

	void setBlock(BlockMachine block)
	{
		this.block = block;
	}
	@Override
	public String getDisplayName()
	{
		return block==null?uniqueName: block.getLocalizedName();
	}
	public BlockMachine getBlock()
	{
		return block;
	}
	public boolean isMirrorable()
	{
		return mirrorable;
	}
	TileEntityMachine createTile()
	{
		return tileFactory.get();
	}

	public int indexOf(Cell cell)
	{
		return (cell.y*size.z+cell.z)*size.x+cell.x;
	}
	public Cell cellAt(int index)
	{
		return new Cell(index%size.x, index/size.x/size.z, index/size.x%size.z);
	}
	public int getBlockCount()
	{
		return size.x*size.y*size.z;
	}
	/** @return null for air */
	public ExpectedBlock getExpected(int index)
	{
		if(blocks==null)
			blocks = read();
		return index<0||index>=blocks.length?null: blocks[index];
	}

	private ExpectedBlock[] read()
	{
		JsonObject json = CanonNames.read("structures/"+structureName);
		JsonArray palette = json.getAsJsonArray("palette");
		ExpectedBlock[] kinds = new ExpectedBlock[palette.size()];
		for(int i=0; i<kinds.length; i++)
			kinds[i] = new ExpectedBlock(palette.get(i).getAsJsonObject(), freeTag);
		ExpectedBlock[] read = new ExpectedBlock[getBlockCount()];
		for(int i=0; i<read.length; i++)
		{
			Cell cell = cellAt(i);
			char letter = json.getAsJsonArray("layers").get(cell.y).getAsJsonArray().get(cell.z).getAsString().charAt(cell.x);
			if(letter!=' ')
				read[i] = kinds[LETTERS.indexOf(letter)];
		}
		return read;
	}

	Shape getShape(Cell cell, Orientation orientation, boolean selection)
	{
		int key = (indexOf(cell)*8+orientation.index())*2+(selection?1: 0);
		if(shapeCache[key]==null)
			shapeCache[key] = shapes.get(cell, selection).turned(orientation);
		return shapeCache[key];
	}

	@Override
	public boolean isBlockTrigger(Block b, int meta)
	{
		ExpectedBlock expected = getExpected(indexOf(trigger));
		return expected!=null&&expected.isSameKind(b, meta);
	}

	@Override
	public boolean createStructure(World world, int x, int y, int z, int side, EntityPlayer player)
	{
		if(side<2)
			return false;
		for(int i=0; i<(mirrorable?2: 1); i++)
		{
			Orientation orientation = Orientation.of(side^1, i==1);
			Cell origin = new Cell(x, y, z).minus(orientation.toWorld(trigger));
			if(!isComplete(world, origin, orientation))
				continue;
			if(!world.isRemote)
			{
				if(turnedAround)
				{
					Cell masterPlace = origin.plus(orientation.toWorld(master));
					orientation = Orientation.of(side, i==1);
					origin = masterPlace.minus(orientation.toWorld(master));
				}
				form(world, origin, orientation);
				if(player!=null)
					IEAchievements.onFormed(player, this);
			}
			return true;
		}
		return false;
	}

	private boolean isComplete(World world, Cell origin, Orientation orientation)
	{
		for(int i=0; i<getBlockCount(); i++)
			if(getExpected(i)!=null)
			{
				Cell here = origin.plus(orientation.toWorld(cellAt(i)));
				if(!getExpected(i).matches(world, here.x, here.y, here.z, orientation))
					return false;
			}
		return true;
	}

	private void form(World world, Cell origin, Orientation orientation)
	{
		ItemStack[] memory = memorizing?new ItemStack[getBlockCount()]: null;
		List<ChunkCoordinates> places = new ArrayList<ChunkCoordinates>();
		for(int i=0; i<getBlockCount(); i++)
			if(getExpected(i)!=null)
			{
				Cell here = origin.plus(orientation.toWorld(cellAt(i)));
				if(memorizing)
					memory[i] = new ItemStack(world.getBlock(here.x, here.y, here.z), 1, world.getBlockMetadata(here.x, here.y, here.z));
				//Blocks of several parts leave the others alone if they don't find their tile when they go
				world.removeTileEntity(here.x, here.y, here.z);
				world.setBlock(here.x, here.y, here.z, Blocks.air, 0, 0);
				TileEntityMachine.nextIndex = i;
				try
				{
					world.setBlock(here.x, here.y, here.z, block, BlockMachine.getMeta(orientation, false), 2);
				} finally
				{
					TileEntityMachine.nextIndex = -1;
				}
				places.add(new ChunkCoordinates(here.x, here.y, here.z));
			}
		if(memorizing)
		{
			Cell here = origin.plus(orientation.toWorld(master));
			TileEntity tile = world.getTileEntity(here.x, here.y, here.z);
			if(tile instanceof TileEntityMachine)
				((TileEntityMachine)tile).setMemory(memory);
		}
		for(ChunkCoordinates place : places)
			world.notifyBlocksOfNeighborChange(place.posX, place.posY, place.posZ, block);
	}

	/** Takes everything apart but the block that is being broken */
	void disassemble(World world, Cell origin, Orientation orientation, ItemStack[] memory, Cell broken)
	{
		for(int i=0; i<getBlockCount(); i++)
			if(getExpected(i)!=null&&!cellAt(i).equals(broken))
			{
				Cell here = origin.plus(orientation.toWorld(cellAt(i)));
				TileEntity tile = world.getTileEntity(here.x, here.y, here.z);
				if(world.getBlock(here.x, here.y, here.z)!=block||!(tile instanceof TileEntityMachine))
					continue;
				((TileEntityMachine)tile).beingDisassembled = true;
				getExpected(i).place(world, here.x, here.y, here.z, orientation, memory==null?null: memory[i]);
			}
	}

	@Override
	public String getUniqueName()
	{
		return uniqueName;
	}

	@Override
	public ItemStack[][][] getStructureManual()
	{
		if(manualStructure==null)
		{
			manualStructure = new ItemStack[size.y][size.z][size.x];
			for(int i=0; i<getBlockCount(); i++)
				if(getExpected(i)!=null)
				{
					Cell cell = cellAt(i);
					manualStructure[cell.y][cell.z][cell.x] = getExpected(i).getBlockStack();
				}
		}
		return manualStructure;
	}
	@Override
	public ItemStack[] getTotalMaterials()
	{
		if(materials==null)
		{
			List<ItemStack> total = new ArrayList<ItemStack>();
			for(int i=0; i<getBlockCount(); i++)
				if(getExpected(i)!=null&&!getExpected(i).isUpperPart())
				{
					ItemStack stack = getExpected(i).getStack();
					for(ItemStack other : total)
						if(stack!=null&&ItemPort.areSame(other, stack))
						{
							other.stackSize++;
							stack = null;
						}
					if(stack!=null)
						total.add(stack);
				}
			materials = total.toArray(new ItemStack[total.size()]);
		}
		return materials;
	}
	@Override
	public String getManualName()
	{
		return "immersiveengineering:multiblocks/"+structureName;
	}
	@Override
	public void placeForManual(World world)
	{
		for(int i=0; i<getBlockCount(); i++)
			if(getExpected(i)!=null)
			{
				Cell cell = cellAt(i);
				getExpected(i).place(world, cell.x, cell.y, cell.z, Orientation.of(2, false), null);
			}
	}
	@Override
	public ChunkCoordinates getTriggerForManual()
	{
		return new ChunkCoordinates(trigger.x, trigger.y, trigger.z);
	}
	@Override
	public float getManualScale()
	{
		return manualScale;
	}
	@Override
	@SideOnly(Side.CLIENT)
	public boolean canRenderFormedStructure()
	{
		return true;
	}
	@Override
	@SideOnly(Side.CLIENT)
	public void renderFormedStructure()
	{
		MachineRenderer.renderInManual(this);
	}
}
