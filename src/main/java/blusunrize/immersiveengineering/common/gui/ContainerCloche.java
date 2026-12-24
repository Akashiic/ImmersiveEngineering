package blusunrize.immersiveengineering.common.gui;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import blusunrize.immersiveengineering.api.crafting.ClocheFertilizer;
import blusunrize.immersiveengineering.api.crafting.ClocheRecipe;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityCloche;
import blusunrize.immersiveengineering.common.crafting.canon.CanonNames;
import blusunrize.immersiveengineering.common.util.IEAchievements;

public class ContainerCloche extends ContainerMachine<TileEntityCloche>
{
	public ContainerCloche(InventoryPlayer player, final TileEntityCloche cloche)
	{
		super(cloche);
		addSlotToContainer(new IESlot.Restricted(this, cloche, TileEntityCloche.SOIL, 62, 54, stack -> ClocheRecipe.isValidCombination(cloche.getStackInSlot(TileEntityCloche.SEED), stack))
		{
			@Override
			public int getSlotStackLimit()
			{
				return 1;
			}
		});
		addSlotToContainer(new IESlot.Restricted(this, cloche, TileEntityCloche.SEED, 62, 34, stack -> ClocheRecipe.isValidCombination(stack, cloche.getStackInSlot(TileEntityCloche.SOIL)))
		{
			@Override
			public int getSlotStackLimit()
			{
				return 1;
			}
		});
		addSlotToContainer(new IESlot.Restricted(this, cloche, TileEntityCloche.FERTILIZER, 8, 59, ClocheFertilizer::isValid));
		for(int i=0; i<4; i++)
			addSlotToContainer(new IESlot.Output(this, cloche, TileEntityCloche.OUTPUT+i, 116+i%2*18, 34+i/2*18)
			{
				@Override
				public void onPickupFromSlot(EntityPlayer player, ItemStack stack)
				{
					super.onPickupFromSlot(player, stack);
					ItemStack chorus = CanonNames.instance().item("minecraft:chorus_fruit");
					if(chorus!=null&&stack.getItem()==chorus.getItem())
						IEAchievements.unlock(player, "main/chorus_cloche");
				}
			});
		addPlayerSlots(player, 8, 85);
	}
}
