package blusunrize.immersiveengineering.common.items;

import blusunrize.immersiveengineering.common.Config;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.blocks.devices.ItemBlockDevice;
import blusunrize.immersiveengineering.common.util.ItemNBTHelper;
import cofh.api.energy.IEnergyContainerItem;
import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;

/** Can be charged like a tool, and gives its energy to a powerpack */
public class ItemBlockCapacitor extends ItemBlockDevice implements IEnergyContainerItem
{
	private static final String ENERGY = "energyStored";

	public ItemBlockCapacitor(Block block)
	{
		super(block);
	}

	private boolean isCreative()
	{
		return field_150939_a==IEContent.blockCapacitorCreative;
	}
	@Override
	public int receiveEnergy(ItemStack container, int maxReceive, boolean simulate)
	{
		if(isCreative())
			return 0;
		int stored = getEnergyStored(container);
		int accepted = Math.max(0, Math.min(maxReceive, getMaxEnergyStored(container)-stored));
		if(!simulate&&accepted > 0)
			ItemNBTHelper.setInt(container, ENERGY, stored+accepted);
		return accepted;
	}
	@Override
	public int extractEnergy(ItemStack container, int maxExtract, boolean simulate)
	{
		if(isCreative())
			return maxExtract;
		int stored = getEnergyStored(container);
		int extracted = Math.max(0, Math.min(maxExtract, stored));
		if(!simulate&&extracted > 0)
			ItemNBTHelper.setInt(container, ENERGY, stored-extracted);
		return extracted;
	}
	@Override
	public int getEnergyStored(ItemStack container)
	{
		return isCreative()?Integer.MAX_VALUE: ItemNBTHelper.getInt(container, ENERGY);
	}
	@Override
	public int getMaxEnergyStored(ItemStack container)
	{
		return isCreative()?Integer.MAX_VALUE: Config.getInt(field_150939_a==IEContent.blockCapacitorLV?"capacitorLV_storage":
				field_150939_a==IEContent.blockCapacitorMV?"capacitorMV_storage": "capacitorHV_storage");
	}
}
