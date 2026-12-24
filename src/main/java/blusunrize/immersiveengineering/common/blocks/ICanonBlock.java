package blusunrize.immersiveengineering.common.blocks;

import net.minecraft.item.ItemStack;
import net.minecraft.world.IBlockAccess;

/**
 * A block that looks like the canonical one, through the states and models that tools/parity/bake_models.py took over.<br>
 * A look is written as <code>block[property=value,...]{part,...}@x,y,z</code>. The parts are the groups of an OBJ model to show; all, if left out.
 * The position chooses one block of a model that is larger than that.<br>
 * <code>~px,py,pz,x,y,z,pitch,yaw,roll</code> after a look moves the point p of the model to x, y, z and turns the model around it.
 * <code>^angle</code> after a look with the property "facing" turns the model around the axis to that side.<br>
 * Looks can be joined by a <code>+</code>.
 */
public interface ICanonBlock
{
	/** The look of the block at a position, or null for none */
	String getLook(IBlockAccess world, int x, int y, int z);
	/** The look of the item, or null if it is a flat icon. Without properties, it is the canonical model of the item. */
	String getItemLook(int damage);
	/** For looks that depend on more than the damage. The stack can be null. */
	default String getItemLook(ItemStack stack, int damage)
	{
		return getItemLook(damage);
	}
	/** The colour of the quads with a tint index, or of a part of an OBJ model if the index is -1 */
	int getTint(IBlockAccess world, int x, int y, int z, int index, String part);
	int getItemTint(ItemStack stack, int damage, int index, String part);
}
