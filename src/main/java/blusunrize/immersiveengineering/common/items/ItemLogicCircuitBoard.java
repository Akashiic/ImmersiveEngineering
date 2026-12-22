package blusunrize.immersiveengineering.common.items;

import java.util.List;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import blusunrize.immersiveengineering.api.tool.LogicCircuitHandler.LogicCircuitInstruction;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.util.ItemNBTHelper;

/** Holds one instruction for a logic unit */
public class ItemLogicCircuitBoard extends ItemIEBase
{
	private static final String INSTRUCTION = "instruction";

	public ItemLogicCircuitBoard()
	{
		super("logicCircuit", 1);
	}
	@Override
	@SideOnly(Side.CLIENT)
	public void registerIcons(IIconRegister ir)
	{
		icons[0] = ir.registerIcon("immersiveengineering:logic_circuit");
	}
	@Override
	@SuppressWarnings("unchecked")
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advInfo)
	{
		LogicCircuitInstruction instruction = getInstruction(stack);
		if(instruction!=null)
			list.add(instruction.getFormattedString());
	}

	/** @return null if there is none on it, or if it is something else */
	public static LogicCircuitInstruction getInstruction(ItemStack stack)
	{
		return stack==null || !(stack.getItem() instanceof ItemLogicCircuitBoard) || !ItemNBTHelper.hasKey(stack, INSTRUCTION)?null:
				LogicCircuitInstruction.deserialize(ItemNBTHelper.getTagCompound(stack, INSTRUCTION));
	}
	public static ItemStack create(LogicCircuitInstruction instruction)
	{
		ItemStack stack = new ItemStack(IEContent.itemLogicCircuit);
		ItemNBTHelper.setTagCompound(stack, INSTRUCTION, instruction.serialize());
		return stack;
	}
}
