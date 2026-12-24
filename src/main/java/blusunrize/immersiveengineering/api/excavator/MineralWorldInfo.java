package blusunrize.immersiveengineering.api.excavator;

import java.util.Collections;
import java.util.List;
import java.util.Random;

/** All veins below one column of blocks */
public class MineralWorldInfo
{
	public final List<MineralVein> veins;
	/** How much each vein counts here, in the same order */
	public final int[] weights;
	public final int totalWeight;

	MineralWorldInfo(List<MineralVein> veins, int[] weights)
	{
		this.veins = Collections.unmodifiableList(veins);
		this.weights = weights;
		int total = 0;
		for(int weight : weights)
			total += weight;
		this.totalWeight = total;
	}

	public MineralVein getRandomVein(Random random)
	{
		if(totalWeight==0)
			return null;
		int weight = random.nextInt(totalWeight);
		for(int i = 0; i<weights.length; i++)
			if((weight -= weights[i])<0)
				return veins.get(i);
		return null;
	}
}
