package blusunrize.immersiveengineering.common.items;

import net.minecraft.block.Block;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.World;
import blusunrize.immersiveengineering.api.TargetingInfo;
import blusunrize.immersiveengineering.api.wires.Connection;
import blusunrize.immersiveengineering.api.wires.GlobalWireNetwork;
import blusunrize.immersiveengineering.api.wires.IImmersiveConnectable;
import blusunrize.immersiveengineering.api.wires.utils.WireUtils;
import blusunrize.immersiveengineering.common.Config;
import blusunrize.immersiveengineering.common.util.Lib;

public class ItemWirecutter extends ItemWearingTool
{
	public ItemWirecutter()
	{
		super("wirecutter", Lib.TOOL_WIRECUTTER, Config.getInt("cutterDurabiliy"));
	}

	@Override
	public boolean onBlockDestroyed(ItemStack stack, World world, Block block, int x, int y, int z, EntityLivingBase living)
	{
		stack.damageItem(1, living);
		return true;
	}

	@Override
	public boolean onItemUseFirst(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ)
	{
		return !world.isRemote && cutWires(stack, player, world, world.getTileEntity(x, y, z), new TargetingInfo(side, hitX, hitY, hitZ));
	}
	@Override
	public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player)
	{
		if(!world.isRemote)
			cutWire(stack, player, world);
		return stack;
	}

	/** Unlike other wear, enchantments don't help here */
	private static void damageCutter(ItemStack stack, EntityPlayer player)
	{
		if(player.capabilities.isCreativeMode)
			return;
		if(stack.getItemDamage()<stack.getMaxDamage())
			stack.setItemDamage(stack.getItemDamage()+1);
		else
		{
			player.renderBrokenItemStack(stack);
			stack.stackSize = 0;
			player.destroyCurrentEquippedItem();
		}
	}
	/** All wires of a connector, or else the one that is looked at */
	private static boolean cutWires(ItemStack stack, EntityPlayer player, World world, TileEntity tile, TargetingInfo target)
	{
		if(!(tile instanceof IImmersiveConnectable))
			return cutWire(stack, player, world);
		ChunkCoordinates master = ((IImmersiveConnectable)tile).getConnectionMaster(null, target);
		tile = world.getTileEntity(master.posX, master.posY, master.posZ);
		if(!(tile instanceof IImmersiveConnectable))
			return false;
		boolean[] cut = {false};
		GlobalWireNetwork.getNetwork(world).removeAllConnectionsAt((IImmersiveConnectable)tile, wire -> {
			dropCoil(world, player, wire);
			cut[0] = true;
		});
		if(cut[0])
			damageCutter(stack, player);
		return true;
	}
	private static boolean cutWire(ItemStack stack, EntityPlayer player, World world)
	{
		double reach = player instanceof EntityPlayerMP?((EntityPlayerMP)player).theItemInWorldManager.getBlockReachDistance(): 5;
		Connection wire = WireUtils.getTargetConnection(world, player, null, reach);
		if(wire==null)
			return false;
		GlobalWireNetwork.getNetwork(world).removeConnection(wire);
		dropCoil(world, player, wire);
		damageCutter(stack, player);
		return true;
	}
	private static void dropCoil(World world, EntityPlayer player, Connection wire)
	{
		ItemStack coil = wire.type.getWireCoil(wire);
		if(coil!=null && world.getGameRules().getGameRuleBooleanValue("doTileDrops"))
			world.spawnEntityInWorld(new EntityItem(world, player.posX, player.posY, player.posZ, coil));
	}
}
