package blusunrize.immersiveengineering.common.villagers;

import java.util.Locale;

import blusunrize.immersiveengineering.common.Config;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.blocks.devices.TileEntityDevice;
import blusunrize.immersiveengineering.common.util.ModernSound;
import net.minecraft.block.Block;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.common.config.Configuration;

/** The professions of engineer villagers. Each has its own workstation */
public enum IEProfession
{
	ENGINEER(ModernSound.WORK_MASON.getName()),
	MACHINIST(ModernSound.WORK_TOOLSMITH.getName()),
	ELECTRICIAN("immersiveengineering:spark"),
	OUTFITTER(ModernSound.WORK_CARTOGRAPHER.getName()),
	GUNSMITH("immersiveengineering:revolver_reload");

	private static final int FIRST_ID = 512;

	public final String workSound;
	public final ResourceLocation texture;

	IEProfession(String workSound)
	{
		this.workSound = workSound;
		texture = new ResourceLocation("immersiveengineering", "textures/entity/villager/profession/"+getName()+".png");
	}

	public String getName()
	{
		return name().toLowerCase(Locale.US);
	}
	/** @return the villager ID in this game */
	public int getId()
	{
		return Config.getInt("villager_"+getName());
	}

	public static void readConfig(Configuration config)
	{
		for(IEProfession profession : values())
		{
			String title = profession.name().charAt(0)+profession.getName().substring(1);
			Config.setInt("villager_"+profession.getName(), config.get("general", "Villager ID: "+title, FIRST_ID+profession.ordinal(),
					"The villager ID for the "+title+" Villager. Change if it conflicts").getInt());
		}
	}

	/** @return the profession of this villager, or null if it has another */
	public static IEProfession get(EntityVillager villager)
	{
		return get(villager.getProfession());
	}
	public static IEProfession get(int id)
	{
		if(id > 4)
			for(IEProfession profession : values())
				if(profession.getId()==id)
					return profession;
		return null;
	}

	private Block getWorkstation()
	{
		switch(this)
		{
			case ENGINEER:
				return IEContent.blockTurntable;
			case MACHINIST:
				return IEContent.blockCraftingTable;
			case ELECTRICIAN:
				return IEContent.blockCircuitTable;
			case OUTFITTER:
				return IEContent.blockShaderBanner;
			default:
				return IEContent.blockWorkbench;
		}
	}
	public boolean isWorkstation(World world, int x, int y, int z)
	{
		return this==getByWorkstation(world, x, y, z);
	}
	/** @return whose workstation is here, or null */
	public static IEProfession getByWorkstation(World world, int x, int y, int z)
	{
		Block block = world.getBlock(x, y, z);
		for(IEProfession profession : values())
			if(block==profession.getWorkstation()||profession==OUTFITTER&&block==IEContent.blockShaderBannerWall)
			{
				TileEntity tile = world.getTileEntity(x, y, z);
				return tile instanceof TileEntityDevice&&((TileEntityDevice)tile).dummy!=0?null: profession;
			}
		return null;
	}
}
