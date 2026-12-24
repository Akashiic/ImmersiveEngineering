package blusunrize.immersiveengineering.common.blocks.metal;

import java.util.List;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.blocks.devices.TileEntityInventoryDevice;
import blusunrize.immersiveengineering.common.gui.ContainerToolbox;
import blusunrize.immersiveengineering.common.items.ItemToolbox;
import blusunrize.immersiveengineering.common.util.inventory.CrateVariant;

/** A toolbox that stands on the ground, or the content of one that is held */
public class TileEntityToolbox extends TileEntityInventoryDevice
{
	public static final int SLOTS = 23;
	/** All that the item had, but for its content */
	private NBTTagCompound itemTag;

	public TileEntityToolbox()
	{
		super(SLOTS);
		inventory.filter(0, SLOTS-1, CrateVariant::canHold);
	}
	@Override
	public boolean canUpdate()
	{
		return false;
	}
	@Override
	public void addShape(List<AxisAlignedBB> boxes)
	{
		boxes.add(turn(box(.125, 0, .25, .875, .625, .75), getFacing()));
	}
	@Override
	public boolean canHammerRotate(EntityPlayer player, int side)
	{
		return false;
	}
	@Override
	public boolean activate(EntityPlayer player, int side, float hitX, float hitY, float hitZ)
	{
		if(!player.isSneaking())
			return openGui(player);
		if(!worldObj.isRemote)
		{
			EntityItem item = new EntityItem(worldObj, player.posX, player.posY, player.posZ, getDrop(player));
			item.motionX = item.motionY = item.motionZ = 0;
			worldObj.setBlockToAir(xCoord, yCoord, zCoord);
			worldObj.spawnEntityInWorld(item);
		}
		return true;
	}
	@Override
	public String getInventoryName()
	{
		return IEContent.itemToolbox.getUnlocalizedName()+".name";
	}
	@Override
	public Container createContainer(InventoryPlayer player)
	{
		return new ContainerToolbox(player, this, false);
	}

	public void load(ItemStack stack)
	{
		ItemStack[] contents = ((ItemToolbox)stack.getItem()).getContainedItems(stack);
		System.arraycopy(contents, 0, inventory.stacks, 0, SLOTS);
	}
	public void save(ItemStack stack)
	{
		((ItemToolbox)stack.getItem()).setContainedItems(stack, inventory.stacks);
	}
	@Override
	public ItemStack getDrop(EntityPlayer player)
	{
		ItemStack stack = new ItemStack(IEContent.itemToolbox);
		if(itemTag!=null)
			stack.setTagCompound((NBTTagCompound)itemTag.copy());
		save(stack);
		return stack;
	}
	@Override
	public void onPlaced(int side, float hitX, float hitY, float hitZ, EntityLivingBase placer, ItemStack stack)
	{
		if(!(stack.getItem() instanceof ItemToolbox))
			return;
		load(stack);
		if(stack.hasTagCompound())
		{
			itemTag = (NBTTagCompound)stack.getTagCompound().copy();
			itemTag.removeTag("Inv");
		}
	}
	/** The items stay in it */
	@Override
	public void onBroken()
	{
	}

	@Override
	public void readCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		if(!descPacket)
			super.readCustomNBT(nbt, false);
		itemTag = nbt.hasKey("itemTag")?nbt.getCompoundTag("itemTag"): null;
	}
	@Override
	public void writeCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		if(!descPacket)
			super.writeCustomNBT(nbt, false);
		if(itemTag!=null)
			nbt.setTag("itemTag", itemTag);
	}
}
