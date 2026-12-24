package blusunrize.immersiveengineering.client;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.util.StatCollector;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.common.items.VoltmeterReading;
import blusunrize.immersiveengineering.common.util.Lib;
import blusunrize.immersiveengineering.common.util.RedstoneChannels;
import blusunrize.immersiveengineering.common.util.Utils;
import blusunrize.immersiveengineering.common.util.compat.GregTechHelper;
import blusunrize.immersiveengineering.common.util.network.MessageVoltmeter;

/** Energy and redstone of what is looked at while holding a voltmeter */
public class VoltmeterOverlay
{
	private static long lastRequest;

	/** Asks the server for new values from time to time. @return the current ones, or null */
	public static VoltmeterReading measure(EntityPlayer player, MovingObjectPosition target)
	{
		if(target==null || target.typeOfHit==MovingObjectType.MISS)
			return null;
		boolean entity = target.typeOfHit==MovingObjectType.ENTITY;
		int x = entity?target.entityHit.getEntityId(): target.blockX, y = entity?VoltmeterReading.ENTITY: target.blockY, z = entity?-1: target.blockZ;
		VoltmeterReading latest = VoltmeterReading.latest;
		boolean matches = latest.isAt(x, y, z);
		long now = player.worldObj.getTotalWorldTime();
		if((!matches || Math.abs(now-latest.time)>20) && Math.abs(now-lastRequest)>=2)
		{
			lastRequest = now;
			ImmersiveEngineering.packetHandler.sendToServer(new MessageVoltmeter(x, y, z));
		}
		return matches?latest: null;
	}

	static void draw(EntityPlayer player, MovingObjectPosition target, ScaledResolution resolution)
	{
		VoltmeterReading reading = measure(player, target);
		if(reading==null)
			return;
		List<String> text = new ArrayList<String>();
		if(reading.energy!=null)
			text.add(translate("energyStored", Utils.toScientificNotation(reading.energy[0], "0##", 100000)+" / "+Utils.toScientificNotation(reading.energy[1], "0##", 100000)));
		else if(Lib.GREG && target.typeOfHit==MovingObjectType.BLOCK)
		{
			TileEntity tile = player.worldObj.getTileEntity(target.blockX, target.blockY, target.blockZ);
			String stored = GregTechHelper.gregtech_isValidEnergyOutput(tile)?GregTechHelper.gregtech_getEnergyStored(tile): null;
			if(stored!=null)
				text.add(translate("energyStored", stored));
		}
		if(reading.redstone!=null)
			if(reading.redstone.length==1 && reading.redstone[0][0]<0)
				text.add(translate("redstone_level", reading.redstone[0][1]));
			else if(reading.redstone.length>0)
			{
				text.add(translate("redstone_level", ""));
				for(int[] level : reading.redstone)
					text.add((level[1]<10?"  ": "")+translate("redstone_level_on_channel", level[1], RedstoneChannels.getName(level[0])));
			}
		BlockOverlays.drawText(text.toArray(new String[0]), resolution);
	}
	private static String translate(String key, Object... values)
	{
		return StatCollector.translateToLocalFormatted(Lib.CANON_DESC+"info."+key, values);
	}
}
