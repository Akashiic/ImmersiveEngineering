package blusunrize.immersiveengineering.api.wires.localhandlers;

import net.minecraft.util.ResourceLocation;

import java.util.Collection;

/** Something in a wire network that makes the network do something, for example transfer energy */
public interface ILocalHandlerProvider
{
	/** @return the ids of the {@link LocalNetworkHandler}s that have to run while this is in the network */
	Collection<ResourceLocation> getRequestedHandlers();
}
