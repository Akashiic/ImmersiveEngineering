package blusunrize.immersiveengineering.common.blocks.cloth;

import blusunrize.immersiveengineering.client.canon.CanonModels;
import blusunrize.immersiveengineering.api.shader.impl.ShaderCaseBalloon;
import blusunrize.immersiveengineering.api.shader.ShaderRegistry;
import blusunrize.immersiveengineering.api.shader.ShaderCase;
import net.minecraft.util.ResourceLocation;
import java.util.List;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.Vec3;
import blusunrize.immersiveengineering.api.shader.IShaderItem;
import blusunrize.immersiveengineering.api.wires.ConnectionPoint;
import blusunrize.immersiveengineering.api.wires.WireType;
import blusunrize.immersiveengineering.common.blocks.connectors.TileEntityWired;
import blusunrize.immersiveengineering.common.util.ItemNBTHelper;
import blusunrize.immersiveengineering.common.util.RedstoneChannels;
import blusunrize.immersiveengineering.common.util.Utils;

public class TileEntityBalloon extends TileEntityWired
{
	private static final String[] PARTS = {"base", "balloon0_0", "balloon0_1", "balloon1_0", "balloon1_1"};
	/** 0 has upright stripes, 1 has a band around it */
	private int style = 0;
	/** Channels of {@link RedstoneChannels}, or -1 for the plain cloth */
	private final int[] colours = {-1, -1};
	private ResourceLocation shader;

	@Override
	public boolean canUpdate()
	{
		return false;
	}
	@Override
	public void addShape(List<AxisAlignedBB> boxes)
	{
		boxes.add(box(.125, 0, .125, .875, .9375, .875));
	}
	@Override
	public String getLook(String canonId)
	{
		ShaderCase shaderCase = getShaderCase();
		if(shaderCase==null)
			return canonId+"[]";
		StringBuilder look = new StringBuilder();
		for(int i = 0; i<shaderCase.getLayers().length; i++)
		{
			look.append(i>0?"+": "").append(canonId).append("[]{");
			for(int j = 0; j<PARTS.length; j++)
				look.append(j>0?",": "").append(CanonModels.getPart(PARTS[j], shaderCase.getLayers()[i], null));
			look.append("}#").append(i);
		}
		return look.toString();
	}
	@Override
	public int getTint(String part)
	{
		int colour = -1;
		for(int i = 0; i<2; i++)
			if(style==0?part.startsWith("balloon"+i+"_"): part.endsWith("_"+i))
				colour = colours[i];
		return colour<0?0xffffff: RedstoneChannels.getColour(colour);
	}
	@Override
	public int getLight()
	{
		return 13;
	}
	@Override
	public boolean useHammer(EntityPlayer player, int side)
	{
		if(!worldObj.isRemote)
		{
			style = 1-style;
			markDirty();
			sendUpdate();
		}
		return true;
	}
	@Override
	public boolean activate(EntityPlayer player, int side, float hitX, float hitY, float hitZ)
	{
		ItemStack held = player.getCurrentEquippedItem();
		if(player.isSneaking())
		{
			if(!worldObj.isRemote)
			{
				ItemStack stack = new ItemStack(getBlockType());
				worldObj.setBlockToAir(xCoord, yCoord, zCoord);
				worldObj.spawnEntityInWorld(new EntityItem(worldObj, player.posX, player.posY, player.posZ, stack));
			}
			return true;
		}
		if(held!=null && held.getItem() instanceof IShaderItem)
		{
			shader = ((IShaderItem)held.getItem()).getShaderName(held);
			changed();
			return true;
		}
		int dye = Utils.getDye(held);
		int target = getTarget(side, hitX, hitY, hitZ);
		if(dye<0 || colours[target]==15-dye)
			return false;
		colours[target] = 15-dye;
		changed();
		return true;
	}
	/** @return which of the two colours is seen at this point */
	private int getTarget(int side, float hitX, float hitY, float hitZ)
	{
		boolean besideX = hitX<.375 || hitX>.625, besideZ = hitZ<.375 || hitZ>.625;
		boolean hit;
		if(side<2)
			hit = style==0 && besideX && besideZ;
		else if(style==0)
			hit = side<4?besideX: besideZ;
		else
			hit = hitY>.5625 && hitY<.75;
		return hit?1: 0;
	}
	private void changed()
	{
		if(!worldObj.isRemote)
		{
			markDirty();
			sendUpdate();
		}
	}
	/** @return the name of the shader on this, or null */
	public ResourceLocation getShader()
	{
		return shader;
	}
	private ShaderCase getShaderCase()
	{
		return shader==null?null: ShaderRegistry.getShader(shader, ShaderCaseBalloon.TYPE);
	}
	/** @return ARGB */
	public int getLayerColour(int layer)
	{
		ShaderCase shaderCase = getShaderCase();
		return shaderCase==null||layer>=shaderCase.getLayers().length?-1: shaderCase.getLayers()[layer].getColour();
	}
	@Override
	public boolean canConnectCable(WireType cableType, ConnectionPoint target, ChunkCoordinates offset)
	{
		return WireType.STRUCTURE_CATEGORY.equals(cableType.getCategory());
	}
	@Override
	public Vec3 getConnectionOffset(ConnectionPoint here, ConnectionPoint other, WireType type)
	{
		int dx = other.getX()-xCoord, dy = other.getY()-yCoord, dz = other.getZ()-zCoord;
		if(dy<0 && Math.sqrt(dx*dx+dz*dz)/-dy<2.5)
			return Vec3.createVectorHelper(.5, .09375, .5);
		if(Math.abs(dz)>Math.abs(dx))
			return Vec3.createVectorHelper(.5, .09375, dz>0?.78125: .21875);
		return Vec3.createVectorHelper(dx>0?.78125: .21875, .09375, .5);
	}
	@Override
	public void readCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.readCustomNBT(nbt, descPacket);
		style = nbt.getInteger("style");
		for(int i = 0; i<2; i++)
			colours[i] = nbt.hasKey("colour"+i)?nbt.getInteger("colour"+i): -1;
		shader = nbt.hasKey("shader")?new ResourceLocation(nbt.getString("shader")): null;
	}
	@Override
	public void writeCustomNBT(NBTTagCompound nbt, boolean descPacket)
	{
		super.writeCustomNBT(nbt, descPacket);
		nbt.setInteger("style", style);
		for(int i = 0; i<2; i++)
			nbt.setInteger("colour"+i, colours[i]);
		if(shader!=null)
			nbt.setString("shader", shader.toString());
	}
}
