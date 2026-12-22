package blusunrize.immersiveengineering.common.items;

import net.minecraft.block.BlockDispenser;
import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemDye;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

/** Makes plants grow the way bone meal does */
public class ItemFertilizer extends ItemIEBase
{
	private static final int BONEMEAL_PARTICLES = 2005;

	public ItemFertilizer()
	{
		super("fertilizer", 64);
		BlockDispenser.dispenseBehaviorRegistry.putObject(this, new BehaviorDefaultDispenseItem()
		{
			@Override
			protected ItemStack dispenseStack(IBlockSource source, ItemStack stack)
			{
				EnumFacing facing = BlockDispenser.func_149937_b(source.getBlockMetadata());
				int x = source.getXInt()+facing.getFrontOffsetX();
				int y = source.getYInt()+facing.getFrontOffsetY();
				int z = source.getZInt()+facing.getFrontOffsetZ();
				if(ItemDye.func_150919_a(stack, source.getWorld(), x, y, z))
					source.getWorld().playAuxSFX(BONEMEAL_PARTICLES, x, y, z, 0);
				return stack;
			}
		});
	}

	@Override
	public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ)
	{
		if(!player.canPlayerEdit(x, y, z, side, stack)||!ItemDye.applyBonemeal(stack, world, x, y, z, player))
			return false;
		if(!world.isRemote)
			world.playAuxSFX(BONEMEAL_PARTICLES, x, y, z, 0);
		return true;
	}
}
