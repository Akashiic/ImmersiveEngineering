package blusunrize.immersiveengineering.common.items;

import java.util.List;

import net.minecraft.block.BlockDispenser;
import net.minecraft.block.BlockRailBase;
import net.minecraft.block.material.Material;
import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.IBehaviorDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;
import blusunrize.immersiveengineering.common.blocks.devices.ItemBlockDevice;
import blusunrize.immersiveengineering.common.entities.EntityIEMinecart;
import blusunrize.immersiveengineering.common.entities.EntityMinecartBarrel;
import blusunrize.immersiveengineering.common.entities.EntityMinecartCrate;

/** The carts with our blocks */
public class ItemIEMinecart extends ItemIEBase
{
	private static final IBehaviorDispenseItem DISPENSER_BEHAVIOUR = new BehaviorDefaultDispenseItem()
	{
		private final BehaviorDefaultDispenseItem otherwise = new BehaviorDefaultDispenseItem();
		@Override
		public ItemStack dispenseStack(IBlockSource source, ItemStack stack)
		{
			EnumFacing facing = BlockDispenser.func_149937_b(source.getBlockMetadata());
			World world = source.getWorld();
			int x = source.getXInt()+facing.getFrontOffsetX(), y = source.getYInt()+facing.getFrontOffsetY(), z = source.getZInt()+facing.getFrontOffsetZ();
			double offset = 0;
			if(!BlockRailBase.func_150051_a(world.getBlock(x, y, z)))
			{
				if(world.getBlock(x, y, z).getMaterial()!=Material.air || !BlockRailBase.func_150051_a(world.getBlock(x, y-1, z)))
					return otherwise.dispense(source, stack);
				offset = -1;
			}
			place(world, source.getX()+facing.getFrontOffsetX()*1.125, source.getY()+facing.getFrontOffsetY()*1.125+offset, source.getZ()+facing.getFrontOffsetZ()*1.125, stack);
			stack.splitStack(1);
			return stack;
		}
		@Override
		protected void playDispenseSound(IBlockSource source)
		{
			source.getWorld().playAuxSFX(1000, source.getXInt(), source.getYInt(), source.getZInt(), 0);
		}
	};
	public ItemIEMinecart()
	{
		super("minecart", 1, "woodencrate", "reinforcedcrate", "woodenbarrel", "metalbarrel");
		BlockDispenser.dispenseBehaviorRegistry.putObject(this, DISPENSER_BEHAVIOUR);
	}
	private static EntityIEMinecart<?> create(World world, int meta)
	{
		switch(meta)
		{
			case 0:
				return new EntityMinecartCrate(world);
			case 1:
				return new EntityMinecartCrate.Reinforced(world);
			case 2:
				return new EntityMinecartBarrel(world);
			default:
				return new EntityMinecartBarrel.Metal(world);
		}
	}
	private static void place(World world, double x, double y, double z, ItemStack stack)
	{
		EntityIEMinecart<?> cart = create(world, stack.getItemDamage());
		cart.setPosition(x, y, z);
		cart.prevPosX = x;
		cart.prevPosY = y;
		cart.prevPosZ = z;
		if(stack.hasDisplayName())
			cart.setMinecartName(stack.getDisplayName());
		cart.readFromItem(stack);
		world.spawnEntityInWorld(cart);
	}
	@Override
	public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ)
	{
		if(!BlockRailBase.func_150051_a(world.getBlock(x, y, z)))
			return false;
		if(!world.isRemote)
			place(world, x+.5, y+.5, z+.5, stack);
		stack.stackSize--;
		return true;
	}
	@Override
	@SuppressWarnings("unchecked")
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advInfo)
	{
		ItemBlockDevice.addContents(stack, list);
	}
}
