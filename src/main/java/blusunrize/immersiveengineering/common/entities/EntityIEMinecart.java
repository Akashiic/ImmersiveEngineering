package blusunrize.immersiveengineering.common.entities;

import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.blocks.devices.TileEntityDevice;

/** A cart with one of our blocks, which works like the block does */
public abstract class EntityIEMinecart<T extends TileEntityDevice> extends EntityMinecart
{
	private T contents;
	protected EntityIEMinecart(World world)
	{
		super(world);
		reset();
	}
	private void reset()
	{
		contents = createContents();
		contents.blockType = func_145817_o();
		contents.blockMetadata = 0;
	}
	public T getContents()
	{
		return contents;
	}
	protected abstract T createContents();
	/** The number of its item */
	protected abstract int getItemMeta();
	protected abstract void writeToItem(ItemStack stack);
	public abstract void readFromItem(ItemStack stack);

	/** Only for vanilla, which does not have to know more */
	@Override
	public int getMinecartType()
	{
		return 1;
	}
	@Override
	public int getDefaultDisplayTileOffset()
	{
		return 6;
	}
	@Override
	public ItemStack getCartItem()
	{
		return new ItemStack(IEContent.itemMinecart, 1, getItemMeta());
	}
	@Override
	public void killMinecart(DamageSource source)
	{
		setDead();
		if(!worldObj.getGameRules().getGameRuleBooleanValue("doMobLoot"))
			return;
		ItemStack stack = getCartItem();
		writeToItem(stack);
		if(hasCustomInventoryName())
			stack.setStackDisplayName(func_95999_t());
		entityDropItem(stack, 0);
	}
	@Override
	protected void writeEntityToNBT(NBTTagCompound nbt)
	{
		super.writeEntityToNBT(nbt);
		NBTTagCompound tag = new NBTTagCompound();
		contents.writeCustomNBT(tag, false);
		nbt.setTag("contents", tag);
	}
	@Override
	protected void readEntityFromNBT(NBTTagCompound nbt)
	{
		super.readEntityFromNBT(nbt);
		reset();
		contents.readCustomNBT(nbt.getCompoundTag("contents"), false);
	}
}
