package blusunrize.immersiveengineering.common.blocks.shaped;

import blusunrize.immersiveengineering.ImmersiveEngineering;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class ItemIESign extends Item
{
	private final BlockIESign standing;
	private final BlockIESign wall;

	public ItemIESign(String name, BlockIESign standing, BlockIESign wall, String icon)
	{
		this.standing = standing;
		this.wall = wall;
		standing.setItem(this);
		wall.setItem(this);
		this.setMaxStackSize(16);
		this.setUnlocalizedName("ImmersiveEngineering."+name);
		this.setTextureName("immersiveengineering:"+icon);
		this.setCreativeTab(ImmersiveEngineering.creativeTab);
		GameRegistry.registerItem(this, name);
	}

	@Override
	public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ)
	{
		boolean hanging = standing.hanging;
		if(!world.getBlock(x, y, z).isReplaceable(world, x, y, z))
		{
			if(side==(hanging?1: 0) || !hanging&&!world.getBlock(x, y, z).getMaterial().isSolid())
				return false;
			ForgeDirection next = ForgeDirection.getOrientation(side);
			x += next.offsetX;
			y += next.offsetY;
			z += next.offsetZ;
		}
		else
			side = hanging?0: 1;
		if(!player.canPlayerEdit(x, y, z, side, stack) || !world.getBlock(x, y, z).isReplaceable(world, x, y, z))
			return false;
		boolean onWall = side>1;
		int turn = MathHelper.floor_double((player.rotationYaw+180)*16/360+.5)&15;
		int meta;
		if(hanging)
		{
			if(!onWall && !BlockIESign.canHangBelow(world, x, y+1, z))
				return false;
			//Beside a wall, the plank reaches to it; below a whole block, it hangs straight unless the player sneaks
			if(onWall)
				meta = side<4?(player.rotationYaw%360+360)%360<180?4: 5: ((player.rotationYaw+90)%360+360)%360<180?3: 2;
			else
				meta = player.isSneaking()||!world.getBlock(x, y+1, z).isSideSolid(world, x, y+1, z, ForgeDirection.DOWN)?turn: (turn+2)/4*4&15;
		}
		else
		{
			if(!onWall && !World.doesBlockHaveSolidTopSurface(world, x, y-1, z) && !world.getBlock(x, y-1, z).getMaterial().isSolid())
				return false;
			meta = onWall?side: turn;
		}
		if(world.isRemote)
			return true;
		world.setBlock(x, y, z, onWall?wall: standing, meta, 3);
		stack.stackSize--;
		TileEntity tile = world.getTileEntity(x, y, z);
		if(tile instanceof TileEntitySign)
			player.func_146100_a(tile);
		return true;
	}
}
