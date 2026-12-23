package blusunrize.immersiveengineering.api.energy;

/** For redstone sources that tell a voltmeter more than the level they give */
public interface IVoltmeterOverride
{
	/** @return pairs of a channel (0 for white to 15 for black) and its level, or null to have the level measured as usual */
	int[][] overrideVoltmeterRead();
}
