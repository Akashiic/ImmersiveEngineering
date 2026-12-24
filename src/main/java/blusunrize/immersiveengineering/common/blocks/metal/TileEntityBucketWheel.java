package blusunrize.immersiveengineering.common.blocks.metal;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import blusunrize.immersiveengineering.common.Config;
import blusunrize.immersiveengineering.common.blocks.multiblocks.IEMultiblocks;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.MultiblockTemplate;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.TileEntityMachine;

public class TileEntityBucketWheel extends TileEntityMachine
{
	/** In degrees */
	public float rotation;
	/** What is in each of the buckets */
	public final ItemStack[] digStacks = new ItemStack[8];
	public boolean active;
	/** Whether the excavator is at the other side of the wheel */
	public boolean reverseRotation;

	@Override
	public MultiblockTemplate getTemplate()
	{
		return IEMultiblocks.BUCKET_WHEEL;
	}

	private void turn()
	{
		if(active)
			rotation = (rotation+(float)Config.getDouble("excavator_speed"))%360;
	}
	@Override
	protected void tickServer()
	{
		turn();
		if(active&&isTurn(20))
			sync();
	}
	@Override
	@SideOnly(Side.CLIENT)
	protected void tickClient()
	{
		turn();
	}

	@Override
	protected void save(NBTTagCompound nbt)
	{
		nbt.setFloat("rotation", rotation);
		NBTTagList stacks = new NBTTagList();
		for(ItemStack stack : digStacks)
			stacks.appendTag(stack==null?new NBTTagCompound(): stack.writeToNBT(new NBTTagCompound()));
		nbt.setTag("stacks", stacks);
		nbt.setBoolean("active", active);
		nbt.setBoolean("reverse", reverseRotation);
	}
	@Override
	protected void load(NBTTagCompound nbt)
	{
		rotation = nbt.getFloat("rotation");
		NBTTagList stacks = nbt.getTagList("stacks", 10);
		for(int i=0; i<digStacks.length; i++)
			digStacks[i] = ItemStack.loadItemStackFromNBT(stacks.getCompoundTagAt(i));
		active = nbt.getBoolean("active");
		reverseRotation = nbt.getBoolean("reverse");
	}
	@Override
	protected void writeSync(NBTTagCompound nbt)
	{
		save(nbt);
	}
	@Override
	protected void readSync(NBTTagCompound nbt)
	{
		load(nbt);
	}
	@Override
	protected void sync()
	{
		super.sync();
	}
}
