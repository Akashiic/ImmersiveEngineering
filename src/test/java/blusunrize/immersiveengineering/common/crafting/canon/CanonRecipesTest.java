package blusunrize.immersiveengineering.common.crafting.canon;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;

import org.junit.Test;

import com.google.gson.JsonObject;

public class CanonRecipesTest
{
	@Test
	public void tagsBecomeOreNames()
	{
		assertEquals(Collections.singletonList("ore:ingotCopper"), CanonNames.oreEntries("c:ingots/copper"));
		assertEquals(Collections.singletonList("ore:dustHOPGraphite"), CanonNames.oreEntries("c:dusts/hop_graphite"));
		assertEquals(Collections.singletonList("ore:blockRawIron"), CanonNames.oreEntries("c:storage_blocks/raw_iron"));
		assertEquals(Arrays.asList("ore:plateAluminum", "ore:plateAluminium"), CanonNames.oreEntries("c:plates/aluminum"));
		assertTrue(CanonNames.oreEntries("c:something_else").isEmpty());
	}

	@Test
	public void patternsTurn()
	{
		assertArrayEquals(new String[]{"sgs", "cbc", "sgs"}, CanonShapedRecipe.turnQuarter(new String[]{"scs", "gbg", "scs"}));
		assertArrayEquals(new String[]{"cf"}, CanonShapedRecipe.turnQuarter(new String[]{"f", "c"}));
		assertArrayEquals(new String[]{"rir", "ici", "rir"}, CanonShapedRecipe.turnEighth(new String[]{"iri", "rcr", "iri"}));
	}

	@Test
	public void bundledFilesAreReadable()
	{
		JsonObject crusher = CanonRecipes.read("recipes/crusher");
		assertTrue(crusher.has("crusher/ore_iron"));
		assertTrue(CanonRecipes.read("names").getAsJsonObject("items").has("immersiveengineering:hammer"));
	}
}
