package blusunrize.immersiveengineering.common.blocks;

import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Full blocks without a function, one {@link Cube} per metadata */
public class BlockIECubes extends BlockIEBase
{
	protected final Cube[] cubes;
	private boolean opaque = true;
	private boolean translucent = false;

	public BlockIECubes(String name, Material material, SoundType sound, Cube... cubes)
	{
		this(name, material, sound, ItemBlockIEBase.class, cubes);
	}

	public BlockIECubes(String name, Material material, SoundType sound, Class<? extends ItemBlockIEBase> itemBlock, Cube... cubes)
	{
		super(name, material, 6, itemBlock, names(cubes));
		this.cubes = cubes;
		this.setStepSound(sound);
		for(int i=0; i<cubes.length; i++)
			apply(i, cubes[i]);
	}

	/** Gives a metadata the strength, looks and tool of a cube */
	protected void apply(int meta, Cube cube)
	{
		setMetaStrength(meta, cube.hardness, cube.resistance);
		if(meta<subNames.length)
		{
			setMetaLightOpacity(meta, 255);
			if(cube.variants>0)
				setMetaVariants(meta, cube.textures[0], cube.variants);
		}
		if(cube.tool!=null)
			setHarvestLevel(cube.tool, cube.level, meta);
		if(cube.noToolNeeded)
			setMetaToolNotRequired(meta);
	}

	private static String[] names(Cube[] cubes)
	{
		String[] names = new String[cubes.length];
		for(int i=0; i<names.length; i++)
			names[i] = cubes[i].name;
		return names;
	}

	/** For blocks that can be seen through */
	public BlockIECubes setGlass(boolean translucent)
	{
		this.opaque = false;
		this.translucent = translucent;
		for(int i=0; i<subNames.length; i++)
			setMetaLightOpacity(i, 0);
		//Block's constructor asked before this field was set
		this.lightOpacity = 0;
		return this;
	}

	@Override
	public boolean isOpaqueCube()
	{
		return opaque;
	}
	@Override
	public boolean renderAsNormalBlock()
	{
		return opaque;
	}
	@Override
	@SideOnly(Side.CLIENT)
	public int getRenderBlockPass()
	{
		return translucent?1: 0;
	}
	@Override
	protected boolean canSilkHarvest()
	{
		return true;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister iconRegister)
	{
		registerVariants(iconRegister);
		for(int i=0; i<cubes.length && i<icons.length; i++)
			if(cubes[i].variants==0)
				for(int side=0; side<6; side++)
					icons[i][side] = iconRegister.registerIcon(cubes[i].getTexture(side));
	}

	@Override
	public boolean hasTileEntity(int meta)
	{
		return false;
	}
	@Override
	public TileEntity createNewTileEntity(World world, int meta)
	{
		return null;
	}
	@Override
	public boolean allowHammerHarvest(int meta)
	{
		return false;
	}

	/** A cube with the properties it has in the canonical mod */
	public static class Cube
	{
		final String name;
		final float hardness;
		final float resistance;
		final String[] textures;
		int variants;
		String tool = "pickaxe";
		int level = 0;
		boolean noToolNeeded;

		/**
		 * @param resistance the final explosion resistance
		 * @param textures   one for all sides; or end, side; or bottom, top, side
		 */
		public Cube(String name, float hardness, float resistance, String... textures)
		{
			this.name = name;
			this.hardness = hardness;
			this.resistance = resistance;
			this.textures = textures;
		}

		/** The texture is the start of the name of several, to be chosen by position */
		public Cube variants(int amount)
		{
			this.variants = amount;
			return this;
		}
		public Cube tool(String tool, int level)
		{
			this.tool = tool;
			this.level = level;
			return this;
		}
		public Cube noToolNeeded()
		{
			this.noToolNeeded = true;
			return this;
		}

		public String getTexture(int side)
		{
			String texture = side<2&&textures.length==3?textures[side]: side<2?textures[0]: textures[textures.length-1];
			return texture.indexOf(':')<0?"immersiveengineering:"+texture: texture;
		}
	}
}
