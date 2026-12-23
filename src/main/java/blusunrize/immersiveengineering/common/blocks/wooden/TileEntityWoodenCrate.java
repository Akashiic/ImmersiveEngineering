package blusunrize.immersiveengineering.common.blocks.wooden;

import blusunrize.immersiveengineering.common.util.network.MessageStatus;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.ChatAllowedCharacters;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.MovingObjectPosition;
import blusunrize.immersiveengineering.common.blocks.IEBlockInterfaces.IBlockOverlayText;
import blusunrize.immersiveengineering.common.blocks.devices.TileEntityInventoryDevice;
import blusunrize.immersiveengineering.common.gui.ContainerCrate;
import blusunrize.immersiveengineering.common.util.Lib;
import blusunrize.immersiveengineering.common.util.inventory.CrateVariant;

/** Keeps its items when it is broken, but only after it was nailed shut with a hammer */
public class TileEntityWoodenCrate extends TileEntityInventoryDevice implements IBlockOverlayText
{
	public static final int HITS_TO_SEAL = 6;
	private static final int TICKS_BETWEEN_HITS = 10;
	private String customName;
	private NBTTagList enchantments;
	private int sealingProgress = 0;
	private long nextHit = 0;
	public TileEntityWoodenCrate()
	{
		super(CrateVariant.SLOTS);
		inventory.filter(0, CrateVariant.SLOTS-1, CrateVariant::canHold);
	}
	public boolean isSealed()
	{
		return sealingProgress>=HITS_TO_SEAL;
	}

	@Override
	public boolean canUpdate()
	{
		return false;
	}
	@Override
	public String getLook(String canonId)
	{
		return canonId;
	}
	@Override
	public boolean canHammerRotate(EntityPlayer player, int side)
	{
		return false;
	}
	@Override
	public boolean useHammer(EntityPlayer player, int side)
	{
		if(!player.isSneaking())
			return false;
		if(worldObj.isRemote || isSealed() || worldObj.getTotalWorldTime()<nextHit)
			return true;
		nextHit = worldObj.getTotalWorldTime()+TICKS_BETWEEN_HITS;
		if(++sealingProgress>=HITS_TO_SEAL)
			MessageStatus.show(player, new ChatComponentTranslation(Lib.CANON_CHAT_INFO+"crate_sealed"));
		worldObj.playSoundAtEntity(player, "mob.zombie.wood", 1, 1);
		markDirty();
		return true;
	}
	@Override
	public boolean activate(EntityPlayer player, int side, float hitX, float hitY, float hitZ)
	{
		return worldObj.isRemote || isSealed() || openGui(player);
	}
	@Override
	public Container createContainer(InventoryPlayer player)
	{
		return isSealed()?null: new ContainerCrate(player, this);
	}
	@Override
	public void receiveMessageFromClient(NBTTagCompound message)
	{
		if(!message.hasKey("name", 8))
			return;
		setCustomName(ChatAllowedCharacters.filerAllowedCharacters(message.getString("name")));
		markDirty();
		sendUpdate();
	}

	private void setCustomName(String name)
	{
		customName = name==null || name.isEmpty()?null: name.length()>ContainerCrate.MAX_NAME_LENGTH?name.substring(0, ContainerCrate.MAX_NAME_LENGTH): name;
	}
	@Override
	public String getInventoryName()
	{
		return customName!=null?customName: super.getInventoryName();
	}
	@Override
	public boolean hasCustomInventoryName()
	{
		return customName!=null;
	}
	@Override
	public String[] getOverlayText(EntityPlayer player, MovingObjectPosition mop, boolean hammer)
	{
		return customName==null?null: new String[]{customName};
	}
	@Override
	public boolean useNixieFont(EntityPlayer player, MovingObjectPosition mop)
	{
		return false;
	}
	@Override
	public int getComparatorSignal()
	{
		return inventory.getComparatorValue(0, CrateVariant.SLOTS);
	}

	@Override
	public ItemStack getDrop(EntityPlayer player)
	{
		ItemStack stack = new ItemStack(getBlockType());
		if(isSealed())
			writeContents(stack);
		if(enchantments!=null)
			stack.setTagInfo("ench", enchantments.copy());
		if(customName!=null)
			stack.setStackDisplayName(customName);
		return stack;
	}
	public void writeContents(ItemStack stack)
	{
		NBTTagList contents = inventory.save();
		if(contents.tagCount()>0)
			stack.setTagInfo("inventory", contents);
	}
	@Override
	public void onPlaced(int side, float hitX, float hitY, float hitZ, EntityLivingBase placer, ItemStack stack)
	{
		if(stack.hasDisplayName())
			setCustomName(stack.getDisplayName());
		readContents(stack);
	}
	public void readContents(ItemStack stack)
	{
		if(!stack.hasTagCompound())
			return;
		inventory.load(stack.getTagCompound().getTagList("inventory", 10));
		enchantments = stack.getEnchantmentTagList()==null?null: (NBTTagList)stack.getEnchantmentTagList().copy();
	}
	@Override
	public void onBroken()
	{
		if(!isSealed())
			super.onBroken();
	}

	@Override
	public void readCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		if(!descPacket)
			super.readCustomNBT(nbt, false);
		customName = nbt.hasKey("customName", 8)?nbt.getString("customName"): null;
		enchantments = nbt.hasKey("enchantments", 9)?nbt.getTagList("enchantments", 10): null;
		sealingProgress = nbt.getInteger("sealingProgress");
	}
	@Override
	public void writeCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		//The items are only sent to those who look into it
		if(!descPacket)
			super.writeCustomNBT(nbt, false);
		if(customName!=null)
			nbt.setString("customName", customName);
		if(enchantments!=null)
			nbt.setTag("enchantments", enchantments);
		nbt.setInteger("sealingProgress", sealingProgress);
	}
}
