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
	private static final byte SAMPLE = 5;
	private static final byte TREASURE = 4;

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
	/** Marks a vein that is not known from a sample. What it is has to be told in another way */
	public static void addTreasure(ItemStack map, int x, int z, World world)
	{
		NBTTagCompound marks = map.hasTagCompound()?map.getTagCompound().getCompoundTag(TAG): new NBTTagCompound();
		NBTTagCompound mark = new NBTTagCompound();
		mark.setInteger("x", x);
		mark.setInteger("z", z);
		marks.setTag("ie:coresample_treasure", mark);
		map.setTagInfo(TAG, marks);
		refresh(map, world);
	}
	/** @return the marks that the item remembers, or null */
	public static NBTTagCompound getMarks(ItemStack map)
	{
		return map.hasTagCompound() && map.getTagCompound().hasKey(TAG)?map.getTagCompound().getCompoundTag(TAG): null;
	}
	public static boolean isMark(MapData.MapCoord mark)
	{
		return mark.iconSize==SAMPLE || mark.iconSize==TREASURE;
	}
	/** @return the place on the map in half pixels from its middle */
	public static byte toMap(int position, int centre, int scale)
	{
		return (byte)((position+.5-centre)/(1<<scale)*2+.5);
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
		byte icon = mark.hasKey("minerals")?SAMPLE: TREASURE;
		data.playersVisibleOnMap.put(key, data.new MapCoord(icon, toMap(mark.getInteger("x"), data.xCenter, data.scale), toMap(mark.getInteger("z"), data.zCenter, data.scale), (byte)8));
		return true;
	}
}
