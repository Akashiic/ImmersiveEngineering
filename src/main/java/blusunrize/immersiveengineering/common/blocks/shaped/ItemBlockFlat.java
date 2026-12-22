package blusunrize.immersiveengineering.common.blocks.shaped;

import blusunrize.immersiveengineering.common.blocks.ItemBlockIEBase;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;

/** The item of a block that is shown as a flat icon */
public class ItemBlockFlat extends ItemBlockIEBase
{
	public ItemBlockFlat(Block block)
	{
		super(block);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public int getSpriteNumber()
	{
		return 1;
	}
	@Override
	@SideOnly(Side.CLIENT)
	public void registerIcons(IIconRegister register)
	{
		this.itemIcon = register.registerIcon("immersiveengineering:"+((IFlatItem)field_150939_a).getFlatIcon());
	}
	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIconFromDamage(int damage)
	{
		return this.itemIcon;
	}

	public interface IFlatItem
	{
		/** A texture among the items */
		String getFlatIcon();
	}
}
