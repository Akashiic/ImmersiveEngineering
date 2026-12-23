package blusunrize.immersiveengineering.common;

import net.minecraft.util.ResourceLocation;
import java.util.UUID;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.relauncher.Side;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;
import blusunrize.immersiveengineering.api.excavator.ExcavatorHandler;
import blusunrize.immersiveengineering.api.excavator.MineralVein;
import blusunrize.immersiveengineering.api.shader.ShaderRegistry;

public class IESaveData extends WorldSavedData
{
	//	private static HashMap<Integer, IESaveData> INSTANCE = new HashMap<Integer, IESaveData>();
	private static IESaveData INSTANCE;
	public static final String dataName = "ImmersiveEngineering-SaveData";

	public IESaveData(String s)
	{
		super(s);
	}

	@Override
	public void readFromNBT(NBTTagCompound nbt)
	{
		ExcavatorHandler.clear();
		NBTTagList dimensions = nbt.getTagList("mineralVeins", 10);
		for(int i=0; i<dimensions.tagCount(); i++)
		{
			NBTTagCompound dimension = dimensions.getCompoundTagAt(i);
			NBTTagList veins = dimension.getTagList("veins", 10);
			for(int j=0; j<veins.tagCount(); j++)
				ExcavatorHandler.addVein(dimension.getInteger("dimension"), MineralVein.readFromNBT(veins.getCompoundTagAt(j)));
		}

		ShaderRegistry.receivedShaders.clear();
		ShaderRegistry.playerTotalWeight.clear();
		NBTTagList receivedShaderList = nbt.getTagList("receivedShaderList", 10);
		for(int i=0; i<receivedShaderList.tagCount(); i++)
		{
			NBTTagCompound tag = receivedShaderList.getCompoundTagAt(i);
			UUID player;
			try{
				player = UUID.fromString(tag.getString("player"));
			}catch(IllegalArgumentException e){
				//Old saves have the names of players
				continue;
			}
			NBTTagList playerReceived = tag.getTagList("received", 8);
			for(int j=0; j<playerReceived.tagCount(); j++)
				ShaderRegistry.receivedShaders.put(player, new ResourceLocation(playerReceived.getStringTagAt(j)));
			ShaderRegistry.recalculatePlayerTotalWeight(player);
		}
	}

	@Override
	public void writeToNBT(NBTTagCompound nbt)
	{
		NBTTagList dimensions = new NBTTagList();
		for(int dimension : ExcavatorHandler.getDimensions())
		{
			NBTTagList veins = new NBTTagList();
			for(MineralVein vein : ExcavatorHandler.getVeins(dimension))
				veins.appendTag(vein.writeToNBT());
			NBTTagCompound tag = new NBTTagCompound();
			tag.setInteger("dimension", dimension);
			tag.setTag("veins", veins);
			dimensions.appendTag(tag);
		}
		nbt.setTag("mineralVeins", dimensions);

		NBTTagList receivedShaderList = new NBTTagList();
		for(UUID player : ShaderRegistry.receivedShaders.keySet())
		{
			NBTTagCompound tag = new NBTTagCompound();
			tag.setString("player", player.toString());
			NBTTagList playerReceived = new NBTTagList();
			for(ResourceLocation shader : ShaderRegistry.receivedShaders.get(player))
				playerReceived.appendTag(new NBTTagString(shader.toString()));
			tag.setTag("received", playerReceived);
			receivedShaderList.appendTag(tag);
		}
		nbt.setTag("receivedShaderList", receivedShaderList);
	}


	/** Before any chunk of a new world is made, because those come with veins */
	public static void load(World world)
	{
		ExcavatorHandler.clear();
		ShaderRegistry.receivedShaders.clear();
		ShaderRegistry.playerTotalWeight.clear();
		IESaveData data = (IESaveData)world.loadItemData(IESaveData.class, dataName);
		if(data==null)
		{
			data = new IESaveData(dataName);
			world.setItemData(dataName, data);
		}
		INSTANCE = data;
		ExcavatorHandler.markDirty = () -> setDirty(0);
	}
	public static void setDirty(int dimension)
	{
		//		if(FMLCommonHandler.instance().getEffectiveSide()==Side.SERVER && INSTANCE.get(dimension)!=null)
		//		{
		//			INSTANCE.get(dimension).markDirty();
		//		}
		if(FMLCommonHandler.instance().getEffectiveSide()==Side.SERVER && INSTANCE!=null)
			INSTANCE.markDirty();
	}

}
