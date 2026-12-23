package blusunrize.immersiveengineering.common.blocks.stone;

import java.util.Set;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.world.World;
import net.minecraft.world.storage.MapData;

/** Marks on a map for the places of core samples. The item remembers them, because the map forgets its marks when the world is closed */
public final class MapSamples
{
	private static final String TAG = "coresampleMap";
	/** The red marker that points down */
	private static final byte ICON = 5;

	private MapSamples()
	{
	}

	/** @return why the map can not show this sample, as the end of a language key, or null if it was marked or unmarked */
	static String toggle(ItemStack map, CoreSample sample, World world)
	{
		MapData data = Items.filled_map.getMapData(map, world);
		if(data==null)
			return null;
		if(data.dimension!=sample.dimension)
			return "mapDimension";
		NBTTagCompound marks = map.hasTagCompound()?map.getTagCompound().getCompoundTag(TAG): new NBTTagCompound();
		String key = "ie:coresample_"+sample.x+"_"+sample.z;
		if(marks.hasKey(key))
		{
			marks.removeTag(key);
			data.playersVisibleOnMap.remove(key);
		}
		else
		{
			NBTTagCompound mark = new NBTTagCompound();
			mark.setInteger("x", sample.x);
			mark.setInteger("z", sample.z);
			NBTTagList minerals = new NBTTagList();
			for(CoreSample.Vein vein : sample.veins)
				minerals.appendTag(new NBTTagString(vein.mineral));
			mark.setTag("minerals", minerals);
			if(!draw(data, key, mark))
				return "mapFail";
			marks.setTag(key, mark);
		}
		map.setTagInfo(TAG, marks);
		return null;
	}
	/** Gives the map the marks of its item */
	@SuppressWarnings("unchecked")
	public static void refresh(ItemStack map, World world)
	{
		if(map==null || map.getItem()!=Items.filled_map || !map.hasTagCompound() || !map.getTagCompound().hasKey(TAG))
			return;
		MapData data = Items.filled_map.getMapData(map, world);
		NBTTagCompound marks = map.getTagCompound().getCompoundTag(TAG);
		if(data!=null)
			for(String key : (Set<String>)marks.func_150296_c())
				if(!data.playersVisibleOnMap.containsKey(key))
					draw(data, key, marks.getCompoundTag(key));
	}
	@SuppressWarnings("unchecked")
	private static boolean draw(MapData data, String key, NBTTagCompound mark)
	{
		int scale = 1<<data.scale;
		double x = (mark.getInteger("x")+.5-data.xCenter)/scale, z = (mark.getInteger("z")+.5-data.zCenter)/scale;
		if(Math.abs(x)>63 || Math.abs(z)>63)
			return false;
		data.playersVisibleOnMap.put(key, data.new MapCoord(ICON, (byte)(x*2+.5), (byte)(z*2+.5), (byte)8));
		return true;
	}
}
