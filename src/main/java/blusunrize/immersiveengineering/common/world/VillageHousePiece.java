package blusunrize.immersiveengineering.common.world;

import java.util.List;
import java.util.Random;

import blusunrize.immersiveengineering.common.villagers.IEProfession;
import cpw.mods.fml.common.registry.VillagerRegistry.IVillageCreationHandler;
import net.minecraft.block.Block;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.IInventory;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureComponent;
import net.minecraft.world.gen.structure.StructureVillagePieces;
import net.minecraft.world.gen.structure.StructureVillagePieces.PieceWeight;
import net.minecraft.world.gen.structure.StructureVillagePieces.Start;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeDictionary.Type;
import net.minecraftforge.common.ChestGenHooks;

/** Places the canonical houses of the engineers in villages */
public class VillageHousePiece extends StructureVillagePieces.Village
{
	public static final String CRATE = "ieVillageCrates";
	private String style = "plains";
	private IEProfession profession = IEProfession.ENGINEER;
	private boolean settled;

	public VillageHousePiece()
	{
	}
	private VillageHousePiece(Start start, int type, String style, IEProfession profession, StructureBoundingBox box, int side)
	{
		super(start, type);
		this.style = style;
		this.profession = profession;
		this.coordBaseMode = side;
		this.boundingBox = box;
	}

	private static VillageHouse getHouse(String style, IEProfession profession)
	{
		return VillageHouse.get(style+"_"+profession.getName());
	}
	/** @return the name of the canonical village type for a biome */
	public static String getStyle(BiomeGenBase biome)
	{
		if(biome==null)
			return "plains";
		if(BiomeDictionary.isBiomeOfType(biome, Type.SNOWY))
			return "snowy";
		if(BiomeDictionary.isBiomeOfType(biome, Type.SAVANNA))
			return "savanna";
		if(BiomeDictionary.isBiomeOfType(biome, Type.SANDY)&&BiomeDictionary.isBiomeOfType(biome, Type.DRY))
			return "desert";
		if(BiomeDictionary.isBiomeOfType(biome, Type.CONIFEROUS))
			return "taiga";
		return "plains";
	}

	@Override
	protected void func_143012_a(NBTTagCompound nbt)
	{
		super.func_143012_a(nbt);
		nbt.setString("style", style);
		nbt.setString("profession", profession.getName());
		nbt.setBoolean("settled", settled);
	}
	@Override
	protected void func_143011_b(NBTTagCompound nbt)
	{
		super.func_143011_b(nbt);
		style = nbt.getString("style");
		settled = nbt.getBoolean("settled");
		for(IEProfession p : IEProfession.values())
			if(p.getName().equals(nbt.getString("profession")))
				profession = p;
	}

	@Override
	public boolean addComponentParts(final World world, final Random random, final StructureBoundingBox box)
	{
		VillageHouse house = getHouse(style, profession);
		if(field_143015_k < 0)
		{
			field_143015_k = getAverageGroundLevel(world, box);
			if(field_143015_k < 0)
				return true;
			boundingBox.offset(0, field_143015_k-house.entranceHeight-boundingBox.minY, 0);
		}
		final int minX = boundingBox.minX, minY = boundingBox.minY, minZ = boundingBox.minZ;
		int turns = house.getTurns(coordBaseMode);
		house.build(world, minX, minY, minZ, turns, random, new VillageHouse.Builder()
		{
			@Override
			public boolean canBuild(int x, int y, int z)
			{
				return box.isVecInside(x, y, z);
			}
			@Override
			public void fillCrate(IInventory crate)
			{
				ChestGenHooks hooks = ChestGenHooks.getInfo(CRATE);
				WeightedRandomChestContent.generateChestContents(random, hooks.getItems(random), crate, hooks.getCount(random));
			}
		});
		for(int x = minX; x <= boundingBox.maxX; x++)
			for(int z = minZ; z <= boundingBox.maxZ; z++)
				if(box.isVecInside(x, minY, z))
				{
					for(int y = boundingBox.maxY+1; y < 255&&!world.isAirBlock(x, y, z); y++)
						world.setBlock(x, y, z, Blocks.air, 0, 2);
					if(house.hasFloor(x-minX, z-minZ, turns))
						addFoundation(world, x, minY-1, z);
				}
		int[] home = house.getHome(turns);
		int x = minX+home[0], y = minY+home[1], z = minZ+home[2];
		if(!settled&&box.isVecInside(x, y, z))
		{
			settled = true;
			EntityVillager villager = new EntityVillager(world, profession.getId());
			villager.setLocationAndAngles(x+.5, y, z+.5, 0, 0);
			world.spawnEntityInWorld(villager);
		}
		return true;
	}
	private void addFoundation(World world, int x, int y, int z)
	{
		boolean desert = style.equals("desert");
		Block fill = desert?Blocks.sandstone: Blocks.dirt;
		for(; y > 1; y--)
		{
			Block block = world.getBlock(x, y, z);
			if(!block.isAir(world, x, y, z)&&!block.getMaterial().isLiquid()&&!block.isReplaceable(world, x, y, z))
				break;
			world.setBlock(x, y, z, fill, 0, 2);
		}
	}

	public static class CreationHandler implements IVillageCreationHandler
	{
		@Override
		@SuppressWarnings("rawtypes")
		public Object buildComponent(PieceWeight weight, Start start, List pieces, Random random, int x, int y, int z, int side, int type)
		{
			String style = getStyle(start.biome);
			IEProfession profession = IEProfession.values()[random.nextInt(IEProfession.values().length)];
			VillageHouse house = getHouse(style, profession);
			StructureBoundingBox box = StructureBoundingBox.getComponentToAddBoundingBox(x, y, z, 0, 0, 0, house.getFrontSize(), house.height, house.getDepth(), side);
			if(!canVillageGoDeeper(box)||StructureComponent.findIntersecting(pieces, box)!=null)
				return null;
			return new VillageHousePiece(start, type, style, profession, box, side);
		}
		@Override
		public PieceWeight getVillagePieceWeight(Random random, int size)
		{
			return new PieceWeight(VillageHousePiece.class, 15, MathHelper.getRandomIntegerInRange(random, size, 1+size));
		}
		@Override
		public Class<?> getComponentClass()
		{
			return VillageHousePiece.class;
		}
	}
}
