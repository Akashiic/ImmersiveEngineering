package blusunrize.immersiveengineering.common.items;

import blusunrize.immersiveengineering.common.entities.EntityRobotWolf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class ItemRobotWolf extends ItemIEBase
{
	public ItemRobotWolf()
	{
		super("robotWolf", 1);
	}

	@Override
	public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ)
	{
		if(world.isRemote)
			return true;
		if(world.getBlock(x, y, z).getCollisionBoundingBoxFromPool(world, x, y, z)!=null)
		{
			ForgeDirection dir = ForgeDirection.getOrientation(side);
			x += dir.offsetX;
			y += dir.offsetY;
			z += dir.offsetZ;
		}
		EntityRobotWolf wolf = new EntityRobotWolf(world);
		wolf.setLocationAndAngles(x+.5, y, z+.5, world.rand.nextFloat()*360, 0);
		wolf.rotationYawHead = wolf.renderYawOffset = wolf.rotationYaw;
		wolf.setOwner(player);
		if(stack.hasDisplayName())
			wolf.setCustomNameTag(stack.getDisplayName());
		world.spawnEntityInWorld(wolf);
		stack.stackSize--;
		return true;
	}
}
