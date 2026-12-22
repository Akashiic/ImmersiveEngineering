package blusunrize.immersiveengineering.api.wires.redstone;

import blusunrize.immersiveengineering.api.wires.ConnectionPoint;
import blusunrize.immersiveengineering.api.wires.IImmersiveConnectable;

public interface IRedstoneConnector extends IImmersiveConnectable
{
	/**
	 * Called whenever the redstone network is changed in some way (both adding/removing connectors and changes in RS values).
	 */
	void onChange(ConnectionPoint point, RedstoneNetworkHandler handler);

	/**
	 * Called when the redstone network updates its RS input values.
	 * As a general rule only stronger signals should override weaker signals, so you should never decrease the value of
	 * a channel in this method.
	 *
	 * @param signals the values of the RS channels up to this point. Modify this array to change output values.
	 */
	void updateInput(byte[] signals, ConnectionPoint point);
}
