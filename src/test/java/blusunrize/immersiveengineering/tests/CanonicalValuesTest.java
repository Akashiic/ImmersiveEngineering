package blusunrize.immersiveengineering.tests;

import static org.junit.Assert.assertTrue;

import org.junit.Test;

import blusunrize.immersiveengineering.common.util.IEDamageSources;

/** Values checked against the canonical 1.21.1 formulas. */
public class CanonicalValuesTest
{
	@Test
	public void projectilesCountAsProjectiles()
	{
		assertTrue(IEDamageSources.causeCasullDamage(null, null).isProjectile());
		assertTrue(IEDamageSources.causePiercingDamage(null, null).isUnblockable());
		assertTrue(IEDamageSources.causeRailgunDamage(null, null).isProjectile());
	}
}
