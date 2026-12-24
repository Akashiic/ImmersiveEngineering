package blusunrize.immersiveengineering.common.items;

import blusunrize.immersiveengineering.common.util.MineableBlocks;
import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;

/** What turns in the sawmill and in the buzzsaw */
public class ItemSawblade extends ItemIEBase
{
	private final float speed;
	private final float damage;

	public ItemSawblade(String name, int durability, float speed, float damage)
	{
		super(name, 1);
		this.speed = speed;
		this.damage = damage;
		this.setMaxDamage(durability);
		this.setNoRepair();
	}

	/** @return the name of the texture that it has in the buzzsaw */
	public String getTexture()
	{
		return "immersiveengineering:item/"+itemName+"_blade";
	}
	/** @return how fast the buzzsaw is with it */
	public float getSpeed()
	{
		return speed;
	}
	/** @return how much the buzzsaw hurts with it */
	public float getDamage()
	{
		return damage;
	}
	/** @return by how much a block damages it */
	public int getDamageFromBlock(boolean effective)
	{
		return effective?1: 3;
	}
	public boolean canFellTrees()
	{
		return true;
	}
	/** @return whether blocks are taken as they are */
	public boolean hasSilkTouch()
	{
		return false;
	}
	public boolean isEffective(Block block, int meta)
	{
		return MineableBlocks.isForAxe(block, meta);
	}
	public String getToolClass()
	{
		return "axe";
	}
	/** Grinds off the bark or rust of blocks */
	public boolean canStrip()
	{
		return false;
	}

	@Override
	public int getItemEnchantability(ItemStack stack)
	{
		return 0;
	}
	@Override
	public boolean isBookEnchantable(ItemStack stack, ItemStack book)
	{
		return false;
	}

	/** Cuts out stone, ore and glass */
	public static class Rockcutter extends ItemSawblade
	{
		public Rockcutter(String name, int durability, float speed, float damage)
		{
			super(name, durability, speed, damage);
		}

		@Override
		public boolean canFellTrees()
		{
			return false;
		}
		@Override
		public boolean hasSilkTouch()
		{
			return true;
		}
		@Override
		public boolean isEffective(Block block, int meta)
		{
			return MineableBlocks.isForRockcutter(block, meta);
		}
		@Override
		public String getToolClass()
		{
			return "pickaxe";
		}
	}

	/** Cuts metal */
	public static class GrindingDisk extends Rockcutter
	{
		public GrindingDisk(String name, int durability, float speed, float damage)
		{
			super(name, durability, speed, damage);
		}

		@Override
		public int getDamageFromBlock(boolean effective)
		{
			return effective?1: 10;
		}
		@Override
		public boolean isEffective(Block block, int meta)
		{
			return MineableBlocks.isForGrindingDisk(block, meta);
		}
		@Override
		public boolean canStrip()
		{
			return true;
		}
	}
}
