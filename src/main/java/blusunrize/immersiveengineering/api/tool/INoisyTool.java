package blusunrize.immersiveengineering.api.tool;

import net.minecraft.item.ItemStack;

/** A tool with a motor that can be heard while somebody holds it. All sounds are given by their full names. */
public interface INoisyTool
{
	String getIdleSound(ItemStack stack);
	String getBusySound(ItemStack stack);
	String getFadingSound(ItemStack stack);
	String getAttackSound(ItemStack stack);
	String getHarvestSound(ItemStack stack);

	/** @return whether the motor runs at all */
	boolean ableToMakeNoise(ItemStack stack);

	static boolean isAbleNoisyTool(ItemStack stack)
	{
		return stack!=null&&stack.getItem() instanceof INoisyTool&&((INoisyTool)stack.getItem()).ableToMakeNoise(stack);
	}

	/** @return whether the sounds go on when one stack takes the place of the other in the same hand */
	default boolean noisySameStack(ItemStack mainStack, ItemStack otherStack)
	{
		return otherStack!=null&&otherStack.getItem()==this
				&&getIdleSound(mainStack).equals(getIdleSound(otherStack))
				&&getBusySound(mainStack).equals(getBusySound(otherStack))
				&&getFadingSound(mainStack).equals(getFadingSound(otherStack))
				&&getAttackSound(mainStack).equals(getAttackSound(otherStack))
				&&getHarvestSound(mainStack).equals(getHarvestSound(otherStack));
	}
}
