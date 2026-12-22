package k4unl.minecraft.Hydraulicraft.api;

import k4unl.minecraft.Hydraulicraft.api.recipes.IRecipeHandler;

/**
 * Compile-only signatures of the HydCraft API that IE's optional compat module calls. They are never packaged: at
 * runtime the real mod provides these classes. They replace the HydCraft jar, which no Maven repository hosts.
 */
public class HCApi
{
	public interface IHCApi
	{
		ITrolleyRegistrar getTrolleyRegistrar();

		IRecipeHandler getRecipeHandler();
	}

	public static IHCApi getInstance()
	{
		throw new AssertionError("compile-only stub");
	}
}
