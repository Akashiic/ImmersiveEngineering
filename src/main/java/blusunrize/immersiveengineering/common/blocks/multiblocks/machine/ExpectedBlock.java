package blusunrize.immersiveengineering.common.blocks.multiblocks.machine;

import java.util.ArrayList;
import java.util.List;

import com.google.gson.JsonObject;

import cpw.mods.fml.common.registry.GameData;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.oredict.OreDictionary;
import blusunrize.immersiveengineering.common.blocks.TileEntityIESlab;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityConveyorBelt;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityFluidPump;
import blusunrize.immersiveengineering.common.blocks.shaped.BlockWindow;
import blusunrize.immersiveengineering.common.crafting.canon.CanonNames;
import blusunrize.immersiveengineering.common.util.IELogger;

/** A block that a multiblock is built from, with the way it has to lie */
public class ExpectedBlock
{
	private static final String[] SIDES = {"down", "up", "north", "south", "west", "east"};

	public final Block block;
	public final int damage;
	private final List<ItemStack> alternatives = new ArrayList<ItemStack>();
	/** The side it faces when the front of the multiblock is in the north, or -1 */
	private final int facing;
	private final boolean upperHalf;
	private final boolean slave;

	ExpectedBlock(JsonObject json, String anyOfTag)
	{
		String name = json.get("block").getAsString();
		CanonNames names = CanonNames.instance();
		ItemStack stack = names.item(name);
		if(stack==null)
			stack = names.standIn(name);
		Block found = name.startsWith("minecraft:")?GameData.getBlockRegistry().getObject(name.substring("minecraft:".length())): null;
		if(found==null||found==Blocks.air)
			found = stack==null?Blocks.air: Block.getBlockFromItem(stack.getItem());
		if(found==Blocks.air)
			IELogger.error("There is no "+name+" for a multiblock");
		block = found;
		damage = stack==null?0: stack.getItemDamage();
		String tag = json.has("tag")?json.get("tag").getAsString(): null;
		if(tag!=null)
			alternatives.addAll(names.tag(tag));
		if(anyOfTag!=null&&names.tagContains(anyOfTag, new ItemStack(block, 1, damage)))
			alternatives.addAll(names.tag(anyOfTag));
		int side = -1;
		for(int i=0; i<6; i++)
			if(json.has("facing")&&SIDES[i].equals(json.get("facing").getAsString()))
				side = i;
		facing = side;
		upperHalf = json.has("half")&&json.get("half").getAsString().equals("top");
		slave = json.has("slave");
	}

	/** Whether a block could be this one, however it lies */
	public boolean isSameKind(Block block, int meta)
	{
		if(block==this.block&&(meta==damage||hasDirectionAsMeta()))
			return true;
		for(ItemStack stack : alternatives)
			if(Block.getBlockFromItem(stack.getItem())==block&&(stack.getItemDamage()==meta||stack.getItemDamage()==OreDictionary.WILDCARD_VALUE))
				return true;
		return false;
	}
	/** Whether the metadata says something about the place instead of the kind */
	private boolean hasDirectionAsMeta()
	{
		return block==Blocks.daylight_detector||block==Blocks.piston||block==Blocks.hopper||block instanceof BlockWindow;
	}

	public boolean matches(World world, int x, int y, int z, Orientation orientation)
	{
		Block here = world.getBlock(x, y, z);
		int meta = world.getBlockMetadata(x, y, z);
		if(!isSameKind(here, meta))
			return false;
		int side = facing<0?-1: orientation.turn(facing);
		if(here==Blocks.piston)
			return meta==side;
		if(here instanceof BlockWindow)
			return meta>>1==side>>1;
		TileEntity tile = world.getTileEntity(x, y, z);
		if(tile instanceof TileEntityIESlab)
			return ((TileEntityIESlab)tile).slabType==(upperHalf?1: 0);
		if(tile instanceof TileEntityConveyorBelt)
			return ((TileEntityConveyorBelt)tile).facing==side;
		if(tile instanceof TileEntityFluidPump)
			return ((TileEntityFluidPump)tile).dummy==slave;
		return true;
	}

	/** Puts it into the world. A stack takes the place of the usual kind, if there is one. */
	public void place(World world, int x, int y, int z, Orientation orientation, ItemStack instead)
	{
		Block placed = instead==null?block: Block.getBlockFromItem(instead.getItem());
		int side = facing<0?-1: orientation.turn(facing);
		int meta = instead!=null?instead.getItemDamage(): hasDirectionAsMeta()&&side>=0?side: damage;
		world.setBlock(x, y, z, placed, meta, 3);
		TileEntity tile = world.getTileEntity(x, y, z);
		if(tile instanceof TileEntityIESlab)
			((TileEntityIESlab)tile).slabType = upperHalf?1: 0;
		else if(tile instanceof TileEntityConveyorBelt)
			((TileEntityConveyorBelt)tile).facing = side;
		else if(tile instanceof TileEntityFluidPump)
			((TileEntityFluidPump)tile).dummy = slave;
		else
			return;
		tile.markDirty();
		world.markBlockForUpdate(x, y, z);
	}

	/** One of it, for the player and the manual */
	public ItemStack getStack()
	{
		if(block==Blocks.cauldron)
			return new ItemStack(net.minecraft.init.Items.cauldron);
		return new ItemStack(block, 1, damage);
	}
	/** What the manual draws */
	public ItemStack getBlockStack()
	{
		return new ItemStack(block, 1, damage);
	}
	/** Whether it comes with the block below */
	public boolean isUpperPart()
	{
		return slave;
	}
}
