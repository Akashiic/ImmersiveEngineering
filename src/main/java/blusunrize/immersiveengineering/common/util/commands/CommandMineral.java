package blusunrize.immersiveengineering.common.util.commands;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import blusunrize.immersiveengineering.api.excavator.ExcavatorHandler;
import blusunrize.immersiveengineering.api.excavator.MineralMix;
import blusunrize.immersiveengineering.api.excavator.MineralVein;
import blusunrize.immersiveengineering.api.excavator.MineralWorldInfo;
import blusunrize.immersiveengineering.common.IESaveData;
import blusunrize.immersiveengineering.common.util.Lib;
import blusunrize.immersiveengineering.common.util.Utils;
import blusunrize.immersiveengineering.common.util.commands.CommandHandler.IESubCommand;

public class CommandMineral extends IESubCommand
{
	private static final String TEXT = "chat.immersiveengineering.command.mineral.";

	@Override
	public String getIdent()
	{
		return "mineral";
	}

	@Override
	public void perform(ICommandSender sender, String[] args)
	{
		String action = args.length>1?args[1]: "";
		if(action.equals("list"))
		{
			StringBuilder list = new StringBuilder();
			for(MineralMix mix : MineralMix.getAll())
				list.append(list.length()>0?", ": "").append(MineralMix.getPlainName(mix.id));
			sender.addChatMessage(new ChatComponentText(list.toString()));
		}
		else if(action.equals("get"))
		{
			int[] pos = getPosition(sender, args, 2);
			sendVeins(sender, pos[0], pos[1]);
		}
		else if(action.equals("put") && args.length>3)
		{
			MineralMix mix = MineralMix.find(args[2]);
			if(mix==null)
			{
				sender.addChatMessage(new ChatComponentTranslation(TEXT+"put.invalid_mineral", args[2]));
				return;
			}
			int radius = CommandBase.parseIntBounded(sender, args[3], 8, 64);
			int[] pos = getPosition(sender, args, 4);
			ExcavatorHandler.addVein(sender.getEntityWorld().provider.dimensionId, new MineralVein(pos[0], pos[1], mix.id, radius));
			IESaveData.setDirty(0);
			sender.addChatMessage(new ChatComponentTranslation(TEXT+"put.success", mix.id, radius, pos[0], pos[1]));
		}
		else if(action.equals("setDepletion") && args.length>2)
		{
			int depletion = CommandBase.parseIntBounded(sender, args[2], 0, Math.max(0, ExcavatorHandler.mineralVeinYield));
			int[] pos = getPosition(sender, args, 3);
			MineralWorldInfo info = ExcavatorHandler.getMineralWorldInfo(sender.getEntityWorld(), pos[0], pos[1]);
			if(info.veins.isEmpty())
			{
				sender.addChatMessage(new ChatComponentTranslation(TEXT+"set_depletion.no_mineral", pos[0], pos[1]));
				return;
			}
			for(MineralVein vein : info.veins)
				vein.setDepletion(depletion);
			IESaveData.setDirty(0);
			sender.addChatMessage(new ChatComponentTranslation(TEXT+"set_depletion.success", depletion));
		}
		else
			sender.addChatMessage(new ChatComponentText("/ie mineral list | get [x z] | put <mineral> <radius> [x z] | setDepletion <depletion> [x z]"));
	}
	private static void sendVeins(ICommandSender sender, int x, int z)
	{
		MineralWorldInfo info = ExcavatorHandler.getMineralWorldInfo(sender.getEntityWorld(), x, z);
		sender.addChatMessage(new ChatComponentTranslation(TEXT+(info.totalWeight==0?"get.none": "get"), x, z));
		for(int i = 0; i<info.veins.size() && info.totalWeight>0; i++)
		{
			MineralVein vein = info.veins.get(i);
			IChatComponent line = new ChatComponentText(" "+Utils.formatDouble(info.weights[i]*100d/info.totalWeight, "0.00")+"% ");
			sender.addChatMessage(gray(line.appendSibling(new ChatComponentTranslation(Lib.CANON_DESC+"info.mineral."+MineralMix.getPlainName(vein.mineral)))));
			sender.addChatMessage(gray(new ChatComponentText("  ").appendSibling(new ChatComponentTranslation(TEXT+"get.pos", vein.x, vein.z, vein.radius))));
			boolean endless = ExcavatorHandler.mineralVeinYield<=0;
			sender.addChatMessage(gray(new ChatComponentText("  ").appendSibling(endless?new ChatComponentTranslation(Lib.CANON_DESC+"info.coresample.infinite"):
					new ChatComponentTranslation(Lib.CANON_DESC+"info.coresample.yield", ExcavatorHandler.mineralVeinYield-vein.getDepletion()))));
		}
	}
	private static IChatComponent gray(IChatComponent text)
	{
		text.getChatStyle().setColor(EnumChatFormatting.GRAY);
		return text;
	}
	/** @return x and z from the arguments, or those of the sender */
	private static int[] getPosition(ICommandSender sender, String[] args, int first)
	{
		if(args.length<first+2)
			return new int[]{sender.getPlayerCoordinates().posX, sender.getPlayerCoordinates().posZ};
		return new int[]{CommandBase.parseInt(sender, args[first]), CommandBase.parseInt(sender, args[first+1])};
	}

	@Override
	public ArrayList<String> getSubCommands(String[] args)
	{
		List<String> options = new ArrayList<String>();
		if(args.length<2)
			Collections.addAll(options, "list", "get", "put", "setDepletion");
		else if(args.length==2 && args[0].equals("put"))
			for(MineralMix mix : MineralMix.getAll())
				options.add(MineralMix.getPlainName(mix.id));
		ArrayList<String> matching = new ArrayList<String>();
		for(String option : options)
			if(args.length==0 || option.toLowerCase(Locale.ENGLISH).startsWith(args[args.length-1].toLowerCase(Locale.ENGLISH)))
				matching.add(option);
		return matching;
	}
}
