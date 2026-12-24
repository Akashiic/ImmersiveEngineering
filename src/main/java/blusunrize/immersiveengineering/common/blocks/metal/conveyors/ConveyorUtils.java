package blusunrize.immersiveengineering.common.blocks.metal.conveyors;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import blusunrize.immersiveengineering.common.util.inventory.Inventories;
import cpw.mods.fml.relauncher.ReflectionHelper;

/** What conveyors and chutes do with entities */
public class ConveyorUtils
{
	/** Keeps the server from kicking players that something carries through the air */
	public static void resetFloating(Entity entity)
	{
		if(entity instanceof EntityPlayerMP && ((EntityPlayerMP)entity).playerNetServerHandler!=null)
			ReflectionHelper.setPrivateValue(NetHandlerPlayServer.class, ((EntityPlayerMP)entity).playerNetServerHandler, 0, "floatingTickCount", "field_147365_f");
	}
	/** @param y where the feet go */
	public static void move(Entity entity, double x, double y, double z)
	{
		entity.setPosition(x, y+entity.yOffset-entity.ySize, z);
	}
	/** Gives an item another minute before it disappears */
	public static void keepAlive(EntityItem item)
	{
		item.age = Math.min(item.age, item.lifespan-60*20);
	}
	/** Puts an item that lies in the world into an inventory, as far as it fits */
	public static void insert(World world, int x, int y, int z, ForgeDirection side, EntityItem entity)
	{
		IInventory inventory = Inventories.at(world, x, y, z);
		ItemStack stack = entity.getEntityItem();
		if(inventory==null || stack==null)
			return;
		ItemStack rest = Inventories.insert(inventory, stack, side.ordinal(), false);
		if(rest==null || rest.stackSize<=0)
			entity.setDead();
		else if(rest.stackSize<stack.stackSize)
			entity.setEntityItemStack(rest);
	}
	/** @return whether nothing gets into a block from below */
	public static boolean isClosedBelow(World world, int x, int y, int z)
	{
		if(world.isAirBlock(x, y, z))
			return false;
		if(world.isSideSolid(x, y, z, ForgeDirection.DOWN, false))
			return true;
		for(AxisAlignedBB box : getCollision(world, x, y, z, AxisAlignedBB.getBoundingBox(0, 0, 0, 1, 1, 1)))
			if(box.minY<=y && box.minX<=x && box.minZ<=z && box.maxX>=x+1 && box.maxZ>=z+1)
				return true;
		return false;
	}
	/** @param part from 0 to 1 */
	public static List<AxisAlignedBB> getCollision(World world, int x, int y, int z, AxisAlignedBB part)
	{
		List<AxisAlignedBB> boxes = new ArrayList<AxisAlignedBB>();
		world.getBlock(x, y, z).addCollisionBoxesToList(world, x, y, z, part.getOffsetBoundingBox(x, y, z), boxes, null);
		return boxes;
	}
}
