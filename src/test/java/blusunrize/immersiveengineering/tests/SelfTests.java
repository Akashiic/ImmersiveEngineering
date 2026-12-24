package blusunrize.immersiveengineering.tests;

import org.junit.Test;

/** Lets {@code gradlew test} run the standalone self-tests. */
public class SelfTests
{
	@Test
	public void mixerFoundation()
	{
		MixerM1SelfTest.main(new String[0]);
	}

	@Test
	public void concreteAgeData()
	{
		ConcreteAgeDataSelfTest.main(new String[0]);
	}
}
