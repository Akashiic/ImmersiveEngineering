package blusunrize.lib.manual.links;

import blusunrize.lib.manual.ManualEntry;
import blusunrize.lib.manual.ManualInstance;
import blusunrize.lib.manual.ManualUtils;
import com.google.common.collect.ImmutableList;
import net.minecraft.util.EnumChatFormatting;

import java.util.ArrayList;
import java.util.List;

/** Text that leads to a page of this or another entry */
public class Link
{
	public static final String FORMAT = EnumChatFormatting.ITALIC.toString()+EnumChatFormatting.UNDERLINE;

	private final List<String> parts;
	private final String target;
	private final String targetAnchor;
	private final int targetOffset;

	/** @param targetInEntry the anchor to go to; "+n" after it goes to the nth page from there */
	public Link(String text, String target, String targetInEntry, ManualInstance manual)
	{
		List<String> parts = new ArrayList<String>();
		//The whitespace stays at the end of the words
		for(String part : text.split("(?<= )"))
			parts.add(FORMAT+part);
		int last = parts.size()-1;
		parts.set(last, parts.get(last)+EnumChatFormatting.RESET);
		this.parts = ImmutableList.copyOf(parts);
		this.target = ManualUtils.THIS.equals(target)?null: ManualUtils.getLocationForManual(target, manual);
		int plus = targetInEntry.indexOf('+');
		targetAnchor = plus<0?targetInEntry: targetInEntry.substring(0, plus);
		targetOffset = plus<0?0: Integer.parseInt(targetInEntry.substring(plus+1));
	}

	public List<String> getParts()
	{
		return parts;
	}
	public String getTarget(ManualEntry fromEntry)
	{
		return target==null?fromEntry.getLocation(): target;
	}
	public String getTargetAnchor()
	{
		return targetAnchor;
	}
	public int getTargetOffset()
	{
		return targetOffset;
	}
}
