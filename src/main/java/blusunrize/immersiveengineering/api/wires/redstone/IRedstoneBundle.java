package blusunrize.immersiveengineering.api.wires.redstone;

/** A tile that a bundled redstone connector can be attached to */
public interface IRedstoneBundle
{
	/**
	 * @param side the side of this tile that the connector is on
	 * @return whether there are cables on that side
	 */
	boolean canConnectBundle(int side);
	/**
	 * Called whenever the signals of the network change
	 *
	 * @param signals what all other connectors of the network send, for each of the 16 colours from white to black
	 */
	void onBundleChange(byte[] signals, int side);
	/**
	 * Adds what this tile sends. Stronger signals must not be made weaker.
	 */
	void updateBundleInput(byte[] signals, int side);
	/** @return whether the signals of this tile changed since the last call */
	boolean pollBundleDirty(int side);
}
