package blusunrize.immersiveengineering.client.gui;

import net.minecraft.nbt.NBTTagCompound;
import blusunrize.immersiveengineering.common.blocks.connectors.TileEntitySiren;
import blusunrize.immersiveengineering.common.util.Lib;

public class GuiSiren extends GuiTile<TileEntitySiren>
{
	public GuiSiren(TileEntitySiren tile)
	{
		super(tile, 118, 120);
	}

	@Override
	protected void addButtons()
	{
		addColours(4, 22, () -> tile.channel, "redstone_color", colour -> configure("channel", colour));
		String[] sounds = new String[TileEntitySiren.SOUNDS.length];
		for(int i=0; i<sounds.length; i++)
			sounds[i] = translate(Lib.GUI_CONFIG+"siren.sound."+TileEntitySiren.SOUNDS[i]);
		add(new SelectBox(64, 22, 50, sounds, () -> tile.sound, sound -> configure("sound", sound)));
	}
	private void configure(String key, int value)
	{
		NBTTagCompound message = new NBTTagCompound();
		message.setInteger(key, value);
		tile.receiveMessageFromClient(message);
		send(message);
	}
}
