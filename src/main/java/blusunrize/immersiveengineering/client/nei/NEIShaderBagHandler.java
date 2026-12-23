package blusunrize.immersiveengineering.client.nei;

import java.awt.Rectangle;
import java.util.Collections;
import java.util.List;

import blusunrize.immersiveengineering.api.shader.ShaderRegistry;
import blusunrize.immersiveengineering.common.IEContent;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;

public class NEIShaderBagHandler extends TemplateRecipeHandler
{
	public class CachedShaderBagRecipe extends CachedRecipe
	{
		PositionedStack input;
		PositionedStack output;
		public CachedShaderBagRecipe(EnumRarity bag, EnumRarity lower)
		{
			ItemStack result = ShaderRegistry.makeShaderBag(lower);
			result.stackSize = 2;
			input = new PositionedStack(ShaderRegistry.makeShaderBag(bag), 25,6);
			output = new PositionedStack(result, 119,24);
		}
		@Override
		public List<PositionedStack> getIngredients()
		{
			return Collections.singletonList(input);
		}
		@Override
		public PositionedStack getIngredient()
		{
			return null;
		}
		@Override
		public PositionedStack getResult()
		{
			return output;
		}
	}

	@Override
	public void loadTransferRects()
	{
		transferRects.add(new RecipeTransferRect(new Rectangle(84,23, 24,18), "ieShaderBag"));
	}
	@Override
	public void loadCraftingRecipes(String outputId, Object... results)
	{
		if(outputId == getOverlayIdentifier())
			addRecipes(null, null);
		else
			super.loadCraftingRecipes(outputId, results);
	}
	@Override
	public String getRecipeName()
	{
		return StatCollector.translateToLocal("item.ImmersiveEngineering.shaderBag.name");
	}
	@Override
	public String getGuiTexture()
	{
		return "textures/gui/container/crafting_table.png";
	}
	@Override
	public String getOverlayIdentifier()
	{
		return "ieShaderBag";
	}
	@Override
	public int recipiesPerPage()
	{
		return 2;
	}
	@Override
	public void loadCraftingRecipes(ItemStack result)
	{
		if(result!=null && IEContent.itemShaderBag.equals(result.getItem()))
			addRecipes(null, result.getRarity());
	}
	@Override
	public void loadUsageRecipes(ItemStack ingredient)
	{
		if(ingredient!=null && IEContent.itemShaderBag.equals(ingredient.getItem()))
			addRecipes(ingredient.getRarity(), null);
	}
	/** @param bag and lower: rarities, or null for all */
	private void addRecipes(EnumRarity bag, EnumRarity lower)
	{
		for(EnumRarity rarity : ShaderRegistry.sortedRarityMap)
		{
			EnumRarity next = ShaderRegistry.getLowerRarity(rarity);
			if(next!=null && (bag==null||bag==rarity) && (lower==null||lower==next))
				arecipes.add(new CachedShaderBagRecipe(rarity, next));
		}
	}
	@Override
	public void drawBackground(int recipe)
	{
		super.drawBackground(recipe);
	}

}