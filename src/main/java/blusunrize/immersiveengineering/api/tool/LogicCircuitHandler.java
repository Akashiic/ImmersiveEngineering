package blusunrize.immersiveengineering.api.tool;

import java.util.Arrays;
import java.util.Locale;
import java.util.function.Predicate;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import blusunrize.immersiveengineering.common.util.Lib;
import blusunrize.immersiveengineering.common.util.RedstoneChannels;

/** What logic circuits can do */
public class LogicCircuitHandler
{
	public enum LogicCircuitOperator
	{
		SET(1, args -> args[0], 0),
		NOT(1, args -> !args[0], 1),
		OR(2, args -> args[0]|args[1], 3),
		AND(2, args -> args[0]&args[1], 2),
		XOR(2, args -> args[0]^args[1], 4),
		NOR(2, args -> !(args[0]|args[1]), 4),
		NAND(2, args -> !(args[0]&args[1]), 1),
		XNOR(2, args -> args[0]==args[1], 5),
		IMPLY(2, args -> !args[0]|args[1], 2),
		NIMPLY(2, args -> args[0]&!args[1], 3);

		private final int argumentCount;
		private final Predicate<boolean[]> operator;
		private final int complexity;

		LogicCircuitOperator(int argumentCount, Predicate<boolean[]> operator, int complexity)
		{
			this.argumentCount = argumentCount;
			this.operator = operator;
			this.complexity = complexity;
		}
		public int getArgumentCount()
		{
			return argumentCount;
		}
		/** Decides how many components it takes */
		public int getComplexity()
		{
			return complexity;
		}
		public boolean apply(boolean[] args)
		{
			return operator.test(args);
		}
		public String getDescription()
		{
			return StatCollector.translateToLocal(Lib.CANON_DESC+"info.operator."+name().toLowerCase(Locale.ENGLISH));
		}
	}

	/** The colours of the redstone channels, and the registers that stay inside of a logic unit */
	public enum LogicCircuitRegister
	{
		WHITE, ORANGE, MAGENTA, LIGHT_BLUE, YELLOW, LIME, PINK, GRAY,
		LIGHT_GRAY, CYAN, PURPLE, BLUE, BROWN, GREEN, RED, BLACK,
		R0, R1, R2, R3, R4, R5, R6, R7;

		public static final int COLOURS = 16;

		public boolean isColour()
		{
			return ordinal()<COLOURS;
		}
		public String getDescription()
		{
			return isColour()?RedstoneChannels.getName(ordinal()): StatCollector.translateToLocalFormatted(Lib.CANON_DESC+"info.register", ordinal()-COLOURS);
		}
	}

	/** One operation on some registers, whose result goes into another */
	public static final class LogicCircuitInstruction
	{
		private final LogicCircuitOperator operator;
		private final LogicCircuitRegister output;
		private final LogicCircuitRegister[] inputs;

		public LogicCircuitInstruction(LogicCircuitOperator operator, LogicCircuitRegister output, LogicCircuitRegister[] inputs)
		{
			if(operator.getArgumentCount()!=inputs.length)
				throw new IllegalArgumentException("Logic inputs must match the argument count of the operator");
			this.operator = operator;
			this.output = output;
			this.inputs = inputs;
		}
		public LogicCircuitOperator getOperator()
		{
			return operator;
		}
		public LogicCircuitRegister getOutput()
		{
			return output;
		}
		public LogicCircuitRegister[] getInputs()
		{
			return inputs;
		}

		public void apply(ILogicCircuitHandler handler)
		{
			boolean[] values = new boolean[inputs.length];
			for(int i=0; i<inputs.length; i++)
				values[i] = handler.getLogicCircuitRegister(inputs[i]);
			handler.setLogicCircuitRegister(output, operator.apply(values));
		}

		public String getFormattedString()
		{
			StringBuilder text = new StringBuilder(EnumChatFormatting.RESET+output.getDescription());
			text.append(EnumChatFormatting.GRAY).append(" = ").append(operator.getDescription());
			for(int i=0; i<inputs.length; i++)
				text.append(EnumChatFormatting.GRAY).append(i==0?": ": ", ").append(EnumChatFormatting.RESET).append(inputs[i].getDescription());
			return text.toString();
		}

		public NBTTagCompound serialize()
		{
			NBTTagCompound nbt = new NBTTagCompound();
			nbt.setString("operator", operator.name());
			nbt.setString("output", output.name());
			NBTTagList list = new NBTTagList();
			for(LogicCircuitRegister input : inputs)
				list.appendTag(new NBTTagString(input.name()));
			nbt.setTag("inputs", list);
			return nbt;
		}
		/** @return null if there is none, or one that can not work */
		public static LogicCircuitInstruction deserialize(NBTTagCompound nbt)
		{
			if(nbt==null || !nbt.hasKey("operator"))
				return null;
			try
			{
				NBTTagList list = nbt.getTagList("inputs", 8);
				LogicCircuitRegister[] inputs = new LogicCircuitRegister[list.tagCount()];
				for(int i=0; i<inputs.length; i++)
					inputs[i] = LogicCircuitRegister.valueOf(list.getStringTagAt(i));
				return new LogicCircuitInstruction(LogicCircuitOperator.valueOf(nbt.getString("operator")), LogicCircuitRegister.valueOf(nbt.getString("output")), inputs);
			} catch(IllegalArgumentException e)
			{
				return null;
			}
		}

		@Override
		public boolean equals(Object other)
		{
			if(!(other instanceof LogicCircuitInstruction))
				return false;
			LogicCircuitInstruction that = (LogicCircuitInstruction)other;
			return operator==that.operator && output==that.output && Arrays.equals(inputs, that.inputs);
		}
		@Override
		public int hashCode()
		{
			return 31*(31*operator.hashCode()+output.hashCode())+Arrays.hashCode(inputs);
		}
	}

	public interface ILogicCircuitHandler
	{
		boolean getLogicCircuitRegister(LogicCircuitRegister register);
		void setLogicCircuitRegister(LogicCircuitRegister register, boolean state);
	}
}
