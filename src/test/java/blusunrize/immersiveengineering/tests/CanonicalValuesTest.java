package blusunrize.immersiveengineering.tests;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.BeforeClass;
import org.junit.Test;

import blusunrize.immersiveengineering.api.energy.ImmersiveNetHandler.AbstractConnection;
import blusunrize.immersiveengineering.api.energy.ImmersiveNetHandler.Connection;
import blusunrize.immersiveengineering.api.energy.WireType;
import blusunrize.immersiveengineering.common.util.IEDamageSources;
import net.minecraft.util.ChunkCoordinates;

/** Values checked against the canonical 1.21.1 formulas. */
public class CanonicalValuesTest
{
	private static final ChunkCoordinates POS = new ChunkCoordinates(0, 0, 0);

	@BeforeClass
	public static void wires()
	{
		WireType.cableLossRatio = new double[]{.0125, .003, .0008, 1, 1};
		WireType.cableLength = new int[]{16, 16, 32, 32, 32};
	}

	private static AbstractConnection path(WireType type, int segments, int length)
	{
		Connection[] sub = new Connection[segments];
		for(int i = 0; i < segments; i++)
			sub[i] = new Connection(POS, POS, type, length);
		return new AbstractConnection(POS, POS, type, segments*length, sub);
	}

	@Test
	public void lossIsProportionalToLength()
	{
		assertEquals(.0125, path(WireType.COPPER, 1, 16).getAverageLossRate(), 1e-6);
		assertEquals(.00625, path(WireType.COPPER, 1, 8).getAverageLossRate(), 1e-6);
		assertEquals(.0008, path(WireType.STEEL, 1, 32).getAverageLossRate(), 1e-6);
	}

	@Test
	public void lossCompoundsAndNeverReachesEverything()
	{
		assertEquals(1-Math.pow(1-.0125, 10), path(WireType.COPPER, 10, 16).getAverageLossRate(), 1e-6);
		assertTrue(path(WireType.COPPER, 200, 16).getAverageLossRate() < 1);
	}

	@Test
	public void lossDoesNotDependOnThroughput()
	{
		AbstractConnection path = path(WireType.ELECTRUM, 3, 16);
		assertEquals(path.getPreciseLossRate(1, 1024), path.getPreciseLossRate(1024, 1024), 0);
	}

	@Test
	public void projectilesCountAsProjectiles()
	{
		assertTrue(IEDamageSources.causeCasullDamage(null, null).isProjectile());
		assertTrue(IEDamageSources.causePiercingDamage(null, null).isUnblockable());
		assertTrue(IEDamageSources.causeRailgunDamage(null, null).isProjectile());
	}
}
