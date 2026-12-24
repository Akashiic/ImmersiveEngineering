package blusunrize.lib.manual;

import net.minecraft.item.ItemStack;

import java.util.Objects;

/** How an entry names a recipe: by its name, by its result, or with a drawing of its own */
public final class ManualRecipeRef
{
	private final ItemStack output;
	private final PositionedItemStack[] layout;
	private final String recipeName;

	private ManualRecipeRef(ItemStack output, PositionedItemStack[] layout, String recipeName)
	{
		this.output = output;
		this.layout = layout;
		this.recipeName = recipeName;
	}
	public ManualRecipeRef(ItemStack output)
	{
		this(Objects.requireNonNull(output), null, null);
	}
	public ManualRecipeRef(PositionedItemStack[] layout)
	{
		this(null, Objects.requireNonNull(layout), null);
	}
	public ManualRecipeRef(String recipeName)
	{
		this(null, null, Objects.requireNonNull(recipeName));
	}

	public boolean isLayout()
	{
		return layout!=null;
	}
	public PositionedItemStack[] getLayout()
	{
		return layout;
	}
	public boolean isResult()
	{
		return output!=null;
	}
	public ItemStack getResult()
	{
		return output;
	}
	public boolean isRecipeName()
	{
		return recipeName!=null;
	}
	public String getRecipeName()
	{
		return recipeName;
	}
}
