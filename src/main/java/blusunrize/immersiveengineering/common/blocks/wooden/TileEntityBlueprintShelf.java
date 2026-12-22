package blusunrize.immersiveengineering.common.blocks.wooden;

import java.util.List;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import blusunrize.immersiveengineering.common.blocks.IEBlockInterfaces.IBlockOverlayText;
import blusunrize.immersiveengineering.common.blocks.devices.TileEntityInventoryDevice;
import blusunrize.immersiveengineering.common.blocks.shaped.BlockIEShaped;
import blusunrize.immersiveengineering.common.items.ItemEngineersBlueprint;
import blusunrize.immersiveengineering.common.util.Utils;

/** Shows up to nine blueprints and keeps them when it is broken */
public class TileEntityBlueprintShelf extends TileEntityInventoryDevice implements IBlockOverlayText
{
	public static final int SLOTS = 9;
	private static final int[] NO_SLOTS = {};

	public TileEntityBlueprintShelf()
	{
		super(SLOTS);
		inventory.stackLimit(1).filter(0, SLOTS-1, stack -> stack.getItem() instanceof ItemEngineersBlueprint);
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
	public void addShape(List<AxisAlignedBB> boxes)
	{
		double thin = .1875;
		int facing = getFacing();
		boxes.add(box(facing==4?thin: 0, 0, facing==2?thin: 0, facing==5?1-thin: 1, facing==1?1-thin: 1, facing==3?1-thin: 1));
	}
	@Override
	public String getLook(String canonId)
	{
		StringBuilder look = new StringBuilder(canonId).append("[facing=").append(BlockIEShaped.SIDES[getFacing()]);
		for(int i=0; i<SLOTS; i++)
			if(inventory.stacks[i]!=null)
				look.append(",blueprint_").append(i).append("=true");
		return look.append(']').toString();
	}

	private static int getSlot(int side, double hitX, double hitY, double hitZ)
	{
		double u = side==3?hitX: side==4?hitZ: side==5?1-hitZ: 1-hitX;
		double v = side==1?hitZ: hitY;
		return Math.max(0, Math.min(2, (int)Math.floor(u*3)))+(v<.33?6: v<.66?3: 0);
	}
	@Override
	public boolean activate(EntityPlayer player, int side, float hitX, float hitY, float hitZ)
	{
		int slot = getSlot(side, hitX, hitY, hitZ);
		ItemStack held = player.getCurrentEquippedItem(), stored = inventory.stacks[slot];
		if(stored==null && (held==null || !isItemValidForSlot(slot, held)))
			return false;
		if(worldObj.isRemote)
			return true;
		if(stored==null)
		{
			setInventorySlotContents(slot, Utils.copyStackWithAmount(held, 1));
			if(--held.stackSize<=0)
				player.destroyCurrentEquippedItem();
		}
		else
		{
			if(held==null)
				player.setCurrentItemOrArmor(0, stored);
			else
				player.entityDropItem(stored, 0);
			setInventorySlotContents(slot, null);
		}
		player.inventoryContainer.detectAndSendChanges();
		return true;
	}
	@Override
	protected void onInventoryChanged()
	{
		sendUpdate();
	}
	@Override
	public String[] getOverlayText(EntityPlayer player, MovingObjectPosition mop, boolean hammer)
	{
		if(mop==null || mop.hitVec==null)
			return null;
		ItemStack stored = inventory.stacks[getSlot(mop.sideHit, mop.hitVec.xCoord-mop.blockX, mop.hitVec.yCoord-mop.blockY, mop.hitVec.zCoord-mop.blockZ)];
		String name = stored==null?null: ItemEngineersBlueprint.getCategoryName(stored);
		return name==null?null: new String[]{name};
	}
	@Override
	public boolean useNixieFont(EntityPlayer player, MovingObjectPosition mop)
	{
		return false;
	}

	@Override
	public ItemStack getDrop(EntityPlayer player)
	{
		ItemStack stack = new ItemStack(getBlockType());
		NBTTagList contents = inventory.save();
		if(contents.tagCount()>0)
			stack.setTagInfo("inventory", contents);
		return stack;
	}
	@Override
	public void onPlaced(int side, float hitX, float hitY, float hitZ, EntityLivingBase placer, ItemStack stack)
	{
		if(stack.hasTagCompound())
			inventory.load(stack.getTagCompound().getTagList("inventory", 10));
	}
	@Override
	public void onBroken()
	{
	}
}
