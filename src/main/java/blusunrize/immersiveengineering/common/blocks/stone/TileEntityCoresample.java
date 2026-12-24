package blusunrize.immersiveengineering.common.blocks.stone;

import java.util.ArrayList;
import java.util.List;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MovingObjectPosition;
import blusunrize.immersiveengineering.common.blocks.IEBlockInterfaces.IBlockOverlayText;
import blusunrize.immersiveengineering.common.blocks.devices.TileEntityDevice;
import blusunrize.immersiveengineering.common.util.Lib;

/** A core sample on its stand */
public class TileEntityCoresample extends TileEntityDevice implements IBlockOverlayText
{
	private CoreSample sample = CoreSample.read(null);

	public CoreSample getSample()
	{
		return sample;
	}
	@Override
	public boolean canUpdate()
	{
		return false;
	}
	@Override
	public boolean canHammerRotate(EntityPlayer player, int side)
	{
		return true;
	}
	@Override
	public void addShape(List<AxisAlignedBB> boxes)
	{
		boxes.add(getFacing()<4?box(.28125, 0, 0, .71875, 1, 1): box(0, 0, .28125, 1, 1, .71875));
	}
	@Override
	public void onPlaced(int side, float hitX, float hitY, float hitZ, EntityLivingBase placer, ItemStack stack)
	{
		sample = CoreSample.get(stack);
	}
	@Override
	public ItemStack getDrop(EntityPlayer player)
	{
		return sample.toStack();
	}
	@Override
	public boolean activate(EntityPlayer player, int side, float hitX, float hitY, float hitZ)
	{
		ItemStack held = player.getCurrentEquippedItem();
		if(player.isSneaking())
		{
			if(!worldObj.isRemote)
			{
				worldObj.setBlockToAir(xCoord, yCoord, zCoord);
				worldObj.spawnEntityInWorld(new EntityItem(worldObj, player.posX, player.posY, player.posZ, sample.toStack()));
			}
			return true;
		}
		if(held==null || held.getItem()!=Items.filled_map)
			return false;
		if(!worldObj.isRemote)
		{
			String problem = MapSamples.toggle(held, sample, worldObj);
			if(problem!=null)
				player.addChatMessage(new ChatComponentTranslation(Lib.CANON_CHAT_INFO+"coresample."+problem));
		}
		return true;
	}
	@Override
	@SideOnly(Side.CLIENT)
	public String[] getOverlayText(EntityPlayer player, MovingObjectPosition mop, boolean hammer)
	{
		List<String> list = new ArrayList<String>();
		sample.addInfo(list, EnumChatFormatting.WHITE, worldObj, false, false);
		return list.toArray(new String[0]);
	}
	@Override
	@SideOnly(Side.CLIENT)
	public boolean useNixieFont(EntityPlayer player, MovingObjectPosition mop)
	{
		return false;
	}
	@Override
	public void readCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.readCustomNBT(nbt, descPacket);
		sample = CoreSample.read(nbt.getCompoundTag("coresample"));
	}
	@Override
	public void writeCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.writeCustomNBT(nbt, descPacket);
		nbt.setTag("coresample", sample.write());
	}
}
