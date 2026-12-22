package blusunrize.immersiveengineering.common.wires;

import java.util.List;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.StatCollector;
import net.minecraft.world.WorldProvider;
import net.minecraftforge.common.DimensionManager;
import blusunrize.immersiveengineering.api.TargetingInfo;
import blusunrize.immersiveengineering.api.wires.ConnectionPoint;
import blusunrize.immersiveengineering.common.util.ItemNBTHelper;
import blusunrize.immersiveengineering.common.util.Lib;

/** The point that an item was used on first */
public class WireLink
{
	private static final String KEY = "wireLink";

	public final ConnectionPoint point;
	public final int dimension;
	/** From the connector to the block that was clicked */
	public final ChunkCoordinates offset;
	public final TargetingInfo target;

	public WireLink(ConnectionPoint point, int dimension, ChunkCoordinates offset, TargetingInfo target)
	{
		this.point = point;
		this.dimension = dimension;
		this.offset = offset;
		this.target = target;
	}

	public void writeTo(ItemStack stack)
	{
		NBTTagCompound nbt = new NBTTagCompound();
		nbt.setIntArray("point", new int[]{point.getX(), point.getY(), point.getZ(), point.index});
		nbt.setInteger("dimension", dimension);
		nbt.setIntArray("offset", new int[]{offset.posX, offset.posY, offset.posZ});
		target.writeToNBT(nbt);
		ItemNBTHelper.getTag(stack).setTag(KEY, nbt);
	}
	public static WireLink get(ItemStack stack)
	{
		if(stack.getTagCompound()==null || !stack.getTagCompound().hasKey(KEY))
			return null;
		NBTTagCompound nbt = stack.getTagCompound().getCompoundTag(KEY);
		int[] point = nbt.getIntArray("point"), offset = nbt.getIntArray("offset");
		if(point.length<4 || offset.length<3)
			return null;
		return new WireLink(new ConnectionPoint(point[0], point[1], point[2], point[3]), nbt.getInteger("dimension"), new ChunkCoordinates(offset[0], offset[1], offset[2]), TargetingInfo.readFromNBT(nbt));
	}
	/** Forgets the link, so that the item can be used again */
	public static WireLink take(ItemStack stack)
	{
		WireLink link = get(stack);
		if(link!=null)
		{
			stack.getTagCompound().removeTag(KEY);
			if(stack.getTagCompound().hasNoTags())
				stack.setTagCompound(null);
		}
		return link;
	}
	@SuppressWarnings("unchecked")
	public static void addInformation(ItemStack stack, List list)
	{
		WireLink link = get(stack);
		if(link!=null)
		{
			WorldProvider provider = DimensionManager.getProvider(link.dimension);
			String name = provider==null?Integer.toString(link.dimension): provider.getDimensionName();
			list.add(StatCollector.translateToLocalFormatted(Lib.DESC_INFO+"attachedToDim", link.point.getX(), link.point.getY(), link.point.getZ(), name));
		}
	}
}
