package blusunrize.immersiveengineering.common.blocks.shaped;

import java.util.ArrayList;
import java.util.List;

import blusunrize.immersiveengineering.common.IEContent;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockPottedHemp extends BlockIEShaped
{
	public BlockPottedHemp()
	{
		super("pottedHemp", "potted_hemp", Material.circuits, soundTypeStone, 0, 0);
		this.setMetaToolNotRequired(0);
		this.setCreativeTab(null);
	}

	@Override
	protected void addShape(IBlockAccess world, int x, int y, int z, int meta, boolean collision, List<AxisAlignedBB> boxes)
	{
		boxes.add(box(.3125, 0, .3125, .6875, .375, .6875));
	}
	@Override
	protected String getProperties(IBlockAccess world, int x, int y, int z, int meta)
	{
		return "";
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ)
	{
		ItemStack held = player.getCurrentEquippedItem();
		if(held!=null && held.getItem()==IEContent.itemSeeds)
			return true;
		if(!world.isRemote)
		{
			ItemStack seed = new ItemStack(IEContent.itemSeeds);
			if(held==null)
				player.setCurrentItemOrArmor(0, seed);
			else if(!player.inventory.addItemStackToInventory(seed))
				player.dropPlayerItemWithRandomChoice(seed, false);
			world.setBlock(x, y, z, Blocks.flower_pot, 0, 3);
		}
		return true;
	}
	@Override
	public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int meta, int fortune)
	{
		ArrayList<ItemStack> drops = new ArrayList<ItemStack>();
		drops.add(new ItemStack(Items.flower_pot));
		drops.add(new ItemStack(IEContent.itemSeeds));
		return drops;
	}
	@Override
	public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z, EntityPlayer player)
	{
		return new ItemStack(IEContent.itemSeeds);
	}
	@Override
	public int getMobilityFlag()
	{
		return 1;
	}
}
