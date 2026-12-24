package blusunrize.immersiveengineering.common.gui;

import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import blusunrize.immersiveengineering.api.shader.IShaderEquipableItem;
import blusunrize.immersiveengineering.api.shader.IShaderItem;
import blusunrize.immersiveengineering.api.shader.ShaderRegistry;

/** Shows the shader of a tool as an item, of which the tool only keeps the name */
public class ShaderInventory extends InventoryBasic
{
	private final Container container;
	private final ItemStack tool;
	private boolean loaded;

	public ShaderInventory(Container container, ItemStack tool)
	{
		super("Shader", false, 1);
		this.container = container;
		this.tool = tool;
		ResourceLocation shader = ((IShaderEquipableItem)tool.getItem()).getShader(tool);
		if(shader!=null)
			setInventorySlotContents(0, ShaderRegistry.makeShaderStack(shader));
		loaded = true;
	}

	@Override
	public void markDirty()
	{
		super.markDirty();
		if(!loaded)
			return;
		ItemStack shader = getStackInSlot(0);
		((IShaderEquipableItem)tool.getItem()).setShader(tool, shader!=null&&shader.getItem() instanceof IShaderItem?((IShaderItem)shader.getItem()).getShaderName(shader): null);
		container.onCraftMatrixChanged(this);
	}
}
