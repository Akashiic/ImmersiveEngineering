package blusunrize.immersiveengineering.api.tool;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

/**
 * @author BluSunrize - 25.12.2015
 *
 * A handler for IZoomTool fucntionality, allowing items to function as providers for zooming in
 */
public class ZoomHandler
{
	public static float fovZoom = 1;
	public static boolean isZooming = false;

	/** @return the index of the step that is closest to the current zoom */
	public static int getCurrentZoomStep(float[] steps)
	{
		int closest = -1;
		for(int i = 0; i < steps.length; i++)
			if(closest==-1||Math.abs(steps[i]-fovZoom) < Math.abs(steps[closest]-fovZoom))
				closest = i;
		return closest;
	}

	/**
	 * @author BluSunrize - 25.12.2015
	 *
	 * An interface to be implemented by items to allow zooming in
	 */
	public interface IZoomTool
	{

		/**
		 * @return whether this item is valid for zooming in
		 */
		public boolean canZoom(ItemStack stack, EntityPlayer player);
		/**
		 * @return the different steps of zoom the item has, sorted from low to high
		 */
		public float[] getZoomSteps(ItemStack stack, EntityPlayer player);
	}
}
