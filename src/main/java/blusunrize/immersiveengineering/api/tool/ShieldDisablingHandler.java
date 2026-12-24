package blusunrize.immersiveengineering.api.tool;

import net.minecraft.entity.EntityLivingBase;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

/** Knows how to keep entities from using their shields for a while, for weapons that break through them */
public class ShieldDisablingHandler
{
	private static final Map<Class<? extends EntityLivingBase>, Consumer<? extends EntityLivingBase>> disablingFunctions = new HashMap<>();

	public static <E extends EntityLivingBase> void registerDisablingFunction(Class<E> clazz, Consumer<E> function)
	{
		disablingFunctions.put(clazz, function);
	}

	@SuppressWarnings("unchecked")
	public static <E extends EntityLivingBase> void attemptDisabling(E target)
	{
		disablingFunctions.forEach((clazz, function) -> {
			if(clazz.isAssignableFrom(target.getClass()))
				((Consumer<E>)function).accept(target);
		});
	}
}
