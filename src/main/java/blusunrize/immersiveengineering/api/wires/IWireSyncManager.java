package blusunrize.immersiveengineering.api.wires;

public interface IWireSyncManager
{
	void onConnectionAdded(Connection connection);
	void onConnectionRemoved(Connection connection);
	void onConnectionEndpointsChanged(Connection connection);
}
