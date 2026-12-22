package blusunrize.immersiveengineering.api.wires.localhandlers;

import blusunrize.immersiveengineering.api.tool.IElectricEquipment.ElectricSource;
import blusunrize.immersiveengineering.api.wires.Connection;
import blusunrize.immersiveengineering.api.wires.ConnectionPoint;
import blusunrize.immersiveengineering.api.wires.GlobalWireNetwork;
import blusunrize.immersiveengineering.api.wires.IImmersiveConnectable;
import blusunrize.immersiveengineering.api.wires.LocalWireNetwork;
import blusunrize.immersiveengineering.api.wires.WireCollisionData.CollisionInfo;
import blusunrize.immersiveengineering.api.wires.localhandlers.EnergyTransferHandler.EnergyConnector;
import blusunrize.immersiveengineering.api.wires.localhandlers.EnergyTransferHandler.IEnergyWire;
import blusunrize.immersiveengineering.api.wires.localhandlers.EnergyTransferHandler.Path;
import blusunrize.immersiveengineering.api.wires.utils.IElectricDamageSource;
import blusunrize.immersiveengineering.api.wires.utils.WireUtils;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

/** Hurts everything that touches a wire, if there is energy in the network */
public class WireDamageHandler extends LocalNetworkHandler implements ICollisionHandler
{
	public static final ResourceLocation ID = new ResourceLocation("immersiveengineering", "wire_damage");
	private static final double KNOCKBACK_PER_DAMAGE = 10;
	/** Set by the mod */
	public static WireDamageGetter wireDamage;

	public WireDamageHandler(LocalWireNetwork net, GlobalWireNetwork global)
	{
		super(net, global);
	}

	@Override
	public void onCollided(EntityLivingBase entity, ChunkCoordinates pos, CollisionInfo info)
	{
		EnergyTransferHandler energy = localNet.getHandler(EnergyTransferHandler.ID, EnergyTransferHandler.class);
		if(!(info.connection.type instanceof IShockingWire) || energy==null)
			return;
		IShockingWire wire = (IShockingWire)info.connection.type;
		double radius = wire.getDamageRadius();
		AxisAlignedBB box = entity.boundingBox.expand(radius, radius, radius).offset(-pos.posX, -pos.posY, -pos.posZ);
		if(!WireUtils.intersects(box, info.intersectA, info.intersectB))
			return;

		Map<ConnectionPoint, Path> paths = null;
		Map<EnergyConnector, Path> available = new HashMap<EnergyConnector, Path>();
		int total = 0;
		for(Entry<ConnectionPoint, EnergyConnector> source : energy.getSources().entrySet())
		{
			int amount = source.getValue().getAvailableEnergy();
			if(amount<=0)
				continue;
			if(paths==null)
				paths = energy.getPathsFromSource(info.connection.getEndA());
			Path path = paths.get(source.getKey());
			if(path!=null)
			{
				available.put(source.getValue(), path);
				total += amount*(1-path.loss);
			}
		}
		float maxDamage = wire.getDamageAmount(entity, info.connection, Math.min(total, wire.getTransferRate()));
		if(available.isEmpty() || maxDamage<=0)
			return;
		IElectricDamageSource damage = wireDamage.make(maxDamage, wire.getElectricSource());
		if(!damage.apply(entity))
			return;
		Vec3 look = entity.getLookVec();
		knockback(entity, damage.getDamage()/KNOCKBACK_PER_DAMAGE, look.xCoord, look.zCoord);
		double factor = damage.getDamage()/maxDamage;
		for(Entry<EnergyConnector, Path> source : available.entrySet())
		{
			double used = source.getKey().getAvailableEnergy()*factor;
			source.getKey().extractEnergy(MathHelper.ceiling_double_int(used));
			for(Connection connection : source.getValue().conns)
				energy.addTransferred(connection, used);
		}
	}
	private static void knockback(EntityLivingBase entity, double strength, double x, double z)
	{
		double length = Math.sqrt(x*x+z*z);
		if(length<1e-4)
			length = Double.POSITIVE_INFINITY;
		entity.isAirBorne = true;
		entity.velocityChanged = true;
		entity.motionX = entity.motionX/2-x/length*strength;
		entity.motionZ = entity.motionZ/2-z/length*strength;
		if(entity.onGround)
			entity.motionY = Math.min(.4, entity.motionY/2+strength);
	}

	@Override
	public LocalNetworkHandler merge(LocalNetworkHandler other)
	{
		return this;
	}
	@Override
	public void onConnectorLoaded(ConnectionPoint point, IImmersiveConnectable connector)
	{
	}
	@Override
	public void onConnectorUnloaded(ChunkCoordinates pos, IImmersiveConnectable connector)
	{
	}
	@Override
	public void onConnectorRemoved(ChunkCoordinates pos, IImmersiveConnectable connector)
	{
	}
	@Override
	public void onConnectionAdded(Connection connection)
	{
	}
	@Override
	public void onConnectionRemoved(Connection connection)
	{
	}

	public interface IShockingWire extends IEnergyWire
	{
		/** @return how near to this wire entities are hurt. Must be less than .3 */
		double getDamageRadius();
		ElectricSource getElectricSource();
		float getDamageAmount(Entity entity, Connection connection, int energy);
	}
	public interface WireDamageGetter
	{
		IElectricDamageSource make(float amount, ElectricSource source);
	}
}
