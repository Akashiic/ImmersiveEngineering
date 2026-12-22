package blusunrize.immersiveengineering.common.blocks.stone;

import java.util.ArrayList;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.oredict.OreDictionary;
import blusunrize.immersiveengineering.common.blocks.BlockIECubes;

/** Ores drop their raw metal, more of it with Fortune */
public class BlockIEOre extends BlockIECubes
{
	private final String[] drops;

	/** @param drops the ore dictionary name of the raw metal, for each metadata */
	public BlockIEOre(String name, String[] drops, Cube... cubes)
	{
		super(name, Material.rock, Block.soundTypeStone, cubes);
		this.drops = drops;
	}

	@Override
	public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int meta, int fortune)
	{
		ArrayList<ItemStack> ret = new ArrayList<ItemStack>();
		ArrayList<ItemStack> raw = OreDictionary.getOres(drops[meta]);
		if(raw.isEmpty())
			ret.add(new ItemStack(this, 1, meta));
		else
		{
			ItemStack stack = raw.get(0).copy();
			if(stack.getItemDamage()==OreDictionary.WILDCARD_VALUE)
				stack.setItemDamage(0);
			stack.stackSize = fortune>0?Math.max(1, world.rand.nextInt(fortune+2)): 1;
			ret.add(stack);
		}
		return ret;
	}
}
