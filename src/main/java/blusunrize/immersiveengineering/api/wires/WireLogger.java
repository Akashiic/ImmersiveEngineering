package blusunrize.immersiveengineering.api.wires;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class WireLogger
{
	public static final Logger logger = LogManager.getLogger("ImmersiveEngineering-Wires");
	/** Whether everything that happens to the networks is logged; the "enableWireLogger" option */
	public static boolean enabled = false;

	public static void info(String message, Object... args)
	{
		if(enabled)
			logger.info(message, args);
	}
}
