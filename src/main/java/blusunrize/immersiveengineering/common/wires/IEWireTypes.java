package blusunrize.immersiveengineering.common.wires;

import blusunrize.immersiveengineering.api.tool.IElectricEquipment.ElectricSource;
import blusunrize.immersiveengineering.api.wires.Connection;
import blusunrize.immersiveengineering.api.wires.WireType;
import blusunrize.immersiveengineering.api.wires.localhandlers.EnergyTransferHandler;
import blusunrize.immersiveengineering.api.wires.localhandlers.EnergyTransferHandler.IEnergyWire;
import blusunrize.immersiveengineering.api.wires.localhandlers.LocalNetworkHandler;
import blusunrize.immersiveengineering.api.wires.localhandlers.WireDamageHandler;
import blusunrize.immersiveengineering.api.wires.localhandlers.WireDamageHandler.IShockingWire;
import blusunrize.immersiveengineering.api.wires.redstone.RedstoneNetworkHandler;
import blusunrize.immersiveengineering.common.Config;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.util.IEDamageSources;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import java.util.Collection;
import java.util.Collections;

/** The wires of IE. Their order is that of the coils and of the lists in the config */
public class IEWireTypes
{
	private static final double[] RENDER_DIAMETER = {.03125, .03125, .0625, .0625, .0625, .03125};
	private static final String[] NAMES = {"COPPER", "ELECTRUM", "STEEL", "STRUCTURE_ROPE", "STRUCTURE_STEEL", "REDSTONE", "COPPER_INS", "ELECTRUM_INS"};
	private static final String[] CATEGORIES = {WireType.LV_CATEGORY, WireType.MV_CATEGORY, WireType.HV_CATEGORY, WireType.STRUCTURE_CATEGORY,
			WireType.STRUCTURE_CATEGORY, WireType.REDSTONE_CATEGORY, WireType.LV_CATEGORY, WireType.MV_CATEGORY};

	public static void register()
	{
		LocalNetworkHandler.register(EnergyTransferHandler.ID, EnergyTransferHandler::new);
		LocalNetworkHandler.register(RedstoneNetworkHandler.ID, RedstoneNetworkHandler::new);
		LocalNetworkHandler.register(WireDamageHandler.ID, WireDamageHandler::new);
		WireDamageHandler.wireDamage = IEDamageSources::causeWireDamage;

		WireType.COPPER = new ShockingWire(0, .05, 2);
		WireType.ELECTRUM = new ShockingWire(1, .1, 5);
		WireType.STEEL = new ShockingWire(2, .3, 15);
		WireType.STRUCTURE_ROPE = new BasicWire(3);
		WireType.STRUCTURE_STEEL = new BasicWire(4);
		WireType.REDSTONE = new BasicWire(5);
		WireType.COPPER_INSULATED = new EnergyWire(6, 0);
		WireType.ELECTRUM_INSULATED = new EnergyWire(7, 1);
		WireType.INTERNAL_CONNECTION = new InternalConnection();
	}

	private static class BasicWire extends WireType
	{
		final int index;

		BasicWire(int index)
		{
			this.index = index;
		}

		@Override
		public String getUniqueName()
		{
			return NAMES[index];
		}
		@Override
		public int getColour(Connection connection)
		{
			return Config.getIntArray("cableColouration")[index];
		}
		@Override
		public double getSlack()
		{
			return 1.005;
		}
		@Override
		public int getMaxLength()
		{
			return Config.getIntArray("cableLength")[index];
		}
		@Override
		public ItemStack getWireCoil(Connection con)
		{
			return new ItemStack(IEContent.itemWireCoil, 1, index);
		}
		@Override
		public double getRenderDiameter()
		{
			return RENDER_DIAMETER[index%6];
		}
		@Override
		public String getCategory()
		{
			return CATEGORIES[index];
		}
		@Override
		public Collection<ResourceLocation> getRequestedHandlers()
		{
			return Collections.emptyList();
		}
	}

	private static class EnergyWire extends BasicWire implements IEnergyWire
	{
		private final int voltage;

		EnergyWire(int index, int voltage)
		{
			super(index);
			this.voltage = voltage;
		}

		@Override
		public int getTransferRate()
		{
			return Config.getIntArray("cableTransferRate")[voltage];
		}
		@Override
		public double getBasicLossRate(Connection connection)
		{
			return Config.getDoubleArray("cableLossRatio")[voltage]*connection.getLength()/getMaxLength();
		}
	}

	private static class ShockingWire extends EnergyWire implements IShockingWire
	{
		private final double radius;
		private final float damage;
		private final ElectricSource source;

		ShockingWire(int voltage, double radius, float damage)
		{
			super(voltage, voltage);
			this.radius = radius;
			this.damage = damage;
			this.source = new ElectricSource(.5f*(1+voltage));
		}

		@Override
		public double getDamageRadius()
		{
			return radius;
		}
		@Override
		public ElectricSource getElectricSource()
		{
			return source;
		}
		@Override
		public float getDamageAmount(Entity entity, Connection connection, int energy)
		{
			return damage*energy/getTransferRate()*8;
		}
		@Override
		public Collection<ResourceLocation> getRequestedHandlers()
		{
			return Collections.singleton(WireDamageHandler.ID);
		}
	}

	private static class InternalConnection extends WireType
	{
		@Override
		public String getUniqueName()
		{
			return "INTERNAL";
		}
		@Override
		public int getColour(Connection connection)
		{
			return 0;
		}
		@Override
		public double getSlack()
		{
			return 1.001;
		}
		@Override
		public int getMaxLength()
		{
			return 0;
		}
		@Override
		public ItemStack getWireCoil(Connection con)
		{
			return null;
		}
		@Override
		public double getRenderDiameter()
		{
			return 0;
		}
		@Override
		public String getCategory()
		{
			return "INTERNAL";
		}
		@Override
		public Collection<ResourceLocation> getRequestedHandlers()
		{
			return Collections.emptyList();
		}
	}
}
