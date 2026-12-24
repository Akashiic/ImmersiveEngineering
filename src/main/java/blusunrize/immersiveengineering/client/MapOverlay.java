package blusunrize.immersiveengineering.client;

import blusunrize.immersiveengineering.api.excavator.MineralMix;
import blusunrize.immersiveengineering.common.blocks.stone.MapSamples;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.storage.MapData;
import net.minecraftforge.common.util.Constants.NBT;

import java.util.Set;

/** Names the minerals of the core sample that is looked at on a map in a frame */
public class MapOverlay
{
	@SuppressWarnings("unchecked")
	public static void draw(MovingObjectPosition target, ScaledResolution resolution)
	{
		if(target==null || !(target.entityHit instanceof EntityItemFrame))
			return;
		EntityItemFrame frame = (EntityItemFrame)target.entityHit;
		ItemStack map = frame.getDisplayedItem();
		if(map==null || map.getItem()!=Items.filled_map)
			return;
		NBTTagCompound marks = MapSamples.getMarks(map);
		MapData data = Items.filled_map.getMapData(map, frame.worldObj);
		if(marks==null || data==null)
			return;

		double x = target.hitVec.xCoord-frame.field_146063_b, z = target.hitVec.zCoord-frame.field_146062_d;
		double cursorH = 128*(frame.hangingDirection==0?x: frame.hangingDirection==1?z: frame.hangingDirection==2?1-x: 1-z);
		double cursorV = 128*(1-(target.hitVec.yCoord-frame.field_146064_c));
		int quarters = frame.getRotation()&3;

		NBTTagList minerals = null;
		double nearest = 10;
		for(String key : (Set<String>)marks.func_150296_c())
		{
			NBTTagCompound mark = marks.getCompoundTag(key);
			if(!mark.hasKey("minerals"))
				continue;
			double h = MapSamples.toMap(mark.getInteger("x"), data.xCenter, data.scale)/2d, v = MapSamples.toMap(mark.getInteger("z"), data.zCenter, data.scale)/2d;
			for(int i = 0; i<quarters; i++)
			{
				double previous = h;
				h = -v;
				v = previous;
			}
			double dh = cursorH-h-64, dv = cursorV-v-64;
			if(dh*dh+dv*dv<nearest)
			{
				nearest = dh*dh+dv*dv;
				minerals = mark.getTagList("minerals", NBT.TAG_STRING);
			}
		}
		if(minerals==null)
			return;
		FontRenderer font = ClientUtils.font();
		for(int i = 0; i<minerals.tagCount(); i++)
			font.drawStringWithShadow(MineralMix.getLocalizedName(minerals.getStringTagAt(i)), resolution.getScaledWidth()/2+8, resolution.getScaledHeight()/2+8+i*font.FONT_HEIGHT, 0xffffff);
	}
}
