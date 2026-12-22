package blusunrize.immersiveengineering.common.gui;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;

/** A block with a GUI that shows more than items */
public interface IGuiState
{
	boolean canBeUsedBy(EntityPlayer player);
	/** What the client has to know while the GUI is open, besides the items */
	void writeGui(NBTTagCompound nbt);
	void readGui(NBTTagCompound nbt);
}
