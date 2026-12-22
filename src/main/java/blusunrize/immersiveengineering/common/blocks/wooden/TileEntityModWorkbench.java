package blusunrize.immersiveengineering.common.blocks.wooden;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagByte;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagFloat;
import net.minecraft.util.AxisAlignedBB;
import blusunrize.immersiveengineering.api.tool.IConfigurableTool;
import blusunrize.immersiveengineering.common.blocks.devices.TileEntityInventoryDevice;
import blusunrize.immersiveengineering.common.gui.ContainerModWorkbench;

/** Holds a tool or blueprint, and items to work with */
public class TileEntityModWorkbench extends TileEntityInventoryDevice
{
	public static final int INPUTS = 6;
	private static final int[] NO_SLOTS = {};

	public TileEntityModWorkbench()
	{
		super(1+INPUTS);
	}
	public ItemStack getTool()
	{
		return inventory.stacks[0];
	}
	@Override
	public boolean canUpdate()
	{
		return false;
	}
	@Override
	public int[] getAccessibleSlotsFromSide(int side)
	{
		return NO_SLOTS;
	}
	@Override
	protected void onInventoryChanged()
	{
		sendUpdate();
	}
	@Override
	public boolean canHammerRotate(EntityPlayer player, int side)
	{
		return false;
	}
	@Override
	public boolean activate(EntityPlayer player, int side, float hitX, float hitY, float hitZ)
	{
		return openGui(player);
	}
	@Override
	public Container createContainer(InventoryPlayer player)
	{
		return new ContainerModWorkbench(player, this);
	}
	@Override
	public void receiveMessageFromClient(NBTTagCompound message)
	{
		if(applyConfig(getTool(), message))
			markDirty();
	}
	/** @return whether the item has settings */
	public static boolean applyConfig(ItemStack stack, NBTTagCompound message)
	{
		if(stack==null || !(stack.getItem() instanceof IConfigurableTool))
			return false;
		IConfigurableTool tool = (IConfigurableTool)stack.getItem();
		for(Object key : message.func_150296_c())
		{
			NBTBase tag = message.getTag((String)key);
			if(tag instanceof NBTTagByte)
				tool.applyConfigOption(stack, (String)key, ((NBTTagByte)tag).func_150290_f()!=0);
			else if(tag instanceof NBTTagFloat)
				tool.applyConfigOption(stack, (String)key, ((NBTTagFloat)tag).func_150288_h());
		}
		return true;
	}
	@Override
	@SideOnly(Side.CLIENT)
	public AxisAlignedBB getRenderBoundingBox()
	{
		return AxisAlignedBB.getBoundingBox(xCoord-1, yCoord, zCoord-1, xCoord+2, yCoord+2, zCoord+2);
	}
}
