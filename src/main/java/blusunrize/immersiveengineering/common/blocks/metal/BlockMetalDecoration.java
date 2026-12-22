package blusunrize.immersiveengineering.common.blocks.metal;

import static net.minecraftforge.common.util.ForgeDirection.DOWN;
import static net.minecraftforge.common.util.ForgeDirection.UP;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import blusunrize.immersiveengineering.common.blocks.shaped.BlockIEFenceGate;
import blusunrize.immersiveengineering.client.render.BlockRenderMetalDecoration;
import blusunrize.immersiveengineering.common.blocks.BlockIEBase;
import blusunrize.immersiveengineering.common.blocks.BlockIEScaffolding;
import blusunrize.immersiveengineering.common.util.Utils;
import cpw.mods.fml.common.Optional;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@Optional.Interface(iface = "blusunrize.aquatweaks.api.IAquaConnectable", modid = "AquaTweaks")
public class BlockMetalDecoration extends BlockIEBase implements blusunrize.aquatweaks.api.IAquaConnectable
{
	public static final int META_fence=0;
	public static final int META_scaffolding=1;
	public static final int META_structuralArm=3;
	public static final int META_radiator=4;
	public static final int META_heavyEngineering=5;
	public static final int META_generator=6;
	public static final int META_lightEngineering=7;
	public static final int META_connectorStructural=8;
	public static final int META_sheetMetal=10;

	public static final int META_scaffolding2=11;
	public static final int META_aluminiumFence=12;
	public static final int META_aluminiumScaffolding=13;
	public static final int META_aluminiumScaffolding2=14;
	public static final int META_aluminiumStructuralArm=15;

	public BlockMetalDecoration()
	{
		super("metalDecoration", Material.iron,3, ItemBlockMetalDecorations.class, "fence","scaffolding","lantern","structuralArm",
				"radiator","heavyEngineering","generator","lightEngineering",
				"connectorStructural","wallMount","sheetMetal",
				"scaffolding2","aluminiumFence","aluminiumScaffolding","aluminiumScaffolding2","aluminiumStructuralArm");
		setStrength(3, 15);
		setMetaStrength(META_sheetMetal, 2, 2);
		setMetaToolNotRequired(META_sheetMetal);
		this.setMetaLightOpacity(META_radiator, 255);
		this.setMetaLightOpacity(META_heavyEngineering, 255);
		this.setMetaLightOpacity(META_generator, 255);
		this.setMetaLightOpacity(META_lightEngineering, 255);
		this.setMetaLightOpacity(META_sheetMetal, 255);
	}

	@Override
	public boolean isOpaqueCube()
	{
		return false;
	}
	@Override
	public boolean renderAsNormalBlock()
	{
		return false;
	}
	@Override
	public int getRenderType()
	{
		return BlockRenderMetalDecoration.renderID;
	}

	@Override
	public int damageDropped(int meta)
	{
		return super.damageDropped(meta);
	}
	@Override
	public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int metadata, int fortune)
	{
		ArrayList<ItemStack> ret = super.getDrops(world, x, y, z, metadata, fortune);
		return ret;
	}

	@Override
	public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity ent)
	{
		if(BlockIEScaffolding.isScaffolding(world, x, y, z))
			BlockIEScaffolding.climb(ent);
	}

	@Override
	public boolean isSideSolid(IBlockAccess world, int x, int y, int z, ForgeDirection side)
	{
		int meta = world.getBlockMetadata(x, y, z);
		if(meta==META_fence||meta==META_aluminiumFence)
			return side==UP;
		if(BlockIEScaffolding.isScaffolding(world, x, y, z))
			return true;
		TileEntity te = world.getTileEntity(x, y, z);
		if(te instanceof TileEntityStructuralArm)
		{
			if(side==UP)
				return ((TileEntityStructuralArm)te).inverted;
			else if(side==DOWN)
				return !((TileEntityStructuralArm)te).inverted;
			else
				return ((TileEntityStructuralArm)te).facing==side.getOpposite().ordinal();
		}
		if(meta==META_radiator||meta==META_heavyEngineering||meta==META_generator||meta==META_lightEngineering||meta==META_sheetMetal)
			return true;
		return super.isSideSolid(world, x, y, z, side);
	}

	@Override
	public boolean shouldSideBeRendered(IBlockAccess world, int x, int y ,int z, int side)
	{
		int meta = world.getBlockMetadata(x+(side==4?1:side==5?-1:0),y+(side==0?1:side==1?-1:0),z+(side==2?1:side==3?-1:0));
		if(meta==META_scaffolding||meta==META_scaffolding2||meta==META_aluminiumScaffolding||meta==META_aluminiumScaffolding2)
		{
			if(BlockIEScaffolding.isScaffolding(world, x, y, z))
				return false;
		}
		if(meta==META_fence||meta==META_aluminiumFence)
			return true;
		return super.shouldSideBeRendered(world, x, y, z, side);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister iconRegister)
	{
		//Fence
		icons[META_fence][0] = iconRegister.registerIcon("immersiveengineering:storage_Steel");
		icons[META_fence][1] = iconRegister.registerIcon("immersiveengineering:storage_Steel");
		icons[META_fence][2] = iconRegister.registerIcon("immersiveengineering:storage_Steel");
		//Scaffolding
		icons[META_scaffolding][0] = iconRegister.registerIcon("immersiveengineering:metalDeco_scaffolding_top");
		icons[META_scaffolding][1] = iconRegister.registerIcon("immersiveengineering:metalDeco_scaffolding_top");
		icons[META_scaffolding][2] = iconRegister.registerIcon("immersiveengineering:metalDeco_scaffolding_side");
		//Lantern
		//Arm
		icons[META_structuralArm][0] = iconRegister.registerIcon("immersiveengineering:metalDeco_scaffolding_top");
		icons[META_structuralArm][1] = iconRegister.registerIcon("immersiveengineering:metalDeco_scaffolding_top");
		icons[META_structuralArm][2] = iconRegister.registerIcon("immersiveengineering:metalDeco_scaffolding_side");
		for(int i=0;i<3;i++)
		{
			icons[META_radiator][i] = iconRegister.registerIcon("immersiveengineering:metalDeco_radiator");
			icons[META_heavyEngineering][i] = iconRegister.registerIcon("immersiveengineering:metalDeco_engine");
			icons[META_generator][i] = iconRegister.registerIcon("immersiveengineering:metalDeco_generator");
			icons[META_lightEngineering][i] = iconRegister.registerIcon("immersiveengineering:metalDeco_electricMachine");
			icons[META_connectorStructural][i] = iconRegister.registerIcon("immersiveengineering:metalDeco_connectorStructural");
			icons[META_sheetMetal][i] = iconRegister.registerIcon("immersiveengineering:metalDeco_sheetMetal");
		}


		//Wood-covered Scaffolding
		icons[META_scaffolding2][0] = iconRegister.registerIcon("immersiveengineering:metalDeco_scaffolding_top");
		icons[META_scaffolding2][1] = iconRegister.registerIcon("immersiveengineering:metalDeco_scaffolding_top2");
		icons[META_scaffolding2][2] = iconRegister.registerIcon("immersiveengineering:metalDeco_scaffolding_side");
		//Alu Fence
		icons[META_aluminiumFence][0] = iconRegister.registerIcon("immersiveengineering:storage_Aluminum");
		icons[META_aluminiumFence][1] = iconRegister.registerIcon("immersiveengineering:storage_Aluminum");
		icons[META_aluminiumFence][2] = iconRegister.registerIcon("immersiveengineering:storage_Aluminum");
		//Alu Scaffolding
		icons[META_aluminiumScaffolding][0] = iconRegister.registerIcon("immersiveengineering:metalDeco_aluScaffolding_top");
		icons[META_aluminiumScaffolding][1] = iconRegister.registerIcon("immersiveengineering:metalDeco_aluScaffolding_top");
		icons[META_aluminiumScaffolding][2] = iconRegister.registerIcon("immersiveengineering:metalDeco_aluScaffolding_side");
		icons[META_aluminiumScaffolding2][0] = iconRegister.registerIcon("immersiveengineering:metalDeco_aluScaffolding_top");
		icons[META_aluminiumScaffolding2][1] = iconRegister.registerIcon("immersiveengineering:metalDeco_aluScaffolding_top2");
		icons[META_aluminiumScaffolding2][2] = iconRegister.registerIcon("immersiveengineering:metalDeco_aluScaffolding_side");
		//Alu Arm
		icons[META_aluminiumStructuralArm][0] = iconRegister.registerIcon("immersiveengineering:metalDeco_aluScaffolding_top");
		icons[META_aluminiumStructuralArm][1] = iconRegister.registerIcon("immersiveengineering:metalDeco_aluScaffolding_top");
		icons[META_aluminiumStructuralArm][2] = iconRegister.registerIcon("immersiveengineering:metalDeco_aluScaffolding_side");
	}

	@Override
	public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z)
	{
		TileEntity tileEntity = world.getTileEntity(x, y, z);
		if(world.getBlockMetadata(x, y, z)==META_fence||world.getBlockMetadata(x, y, z)==META_aluminiumFence)
			this.setBlockBounds(canConnectFenceTo(world,x-1,y,z, 4)?0:.375f,0,canConnectFenceTo(world,x,y,z-1, 2)?0:.375f, canConnectFenceTo(world,x+1,y,z, 5)?1:.625f,1,canConnectFenceTo(world,x,y,z+1, 3)?1:.625f);
		else if(tileEntity instanceof TileEntityConnectorStructural)
		{
			float length = .5f;
			switch(((TileEntityConnectorStructural)tileEntity).facing )
			{
			case 0://UP
				this.setBlockBounds(.25f,0,.25f,  .75f,length,.75f);
				break;
			case 1://DOWN
				this.setBlockBounds(.25f,1-length,.25f,  .75f,1,.75f);
				break;
			case 2://SOUTH
				this.setBlockBounds(.25f,.25f,0,  .75f,.75f,length);
				break;
			case 3://NORTH
				this.setBlockBounds(.25f,.25f,1-length,  .75f,.75f,1);
				break;
			case 4://EAST
				this.setBlockBounds(0,.25f,.25f,  length,.75f,.75f);
				break;
			case 5://WEST
				this.setBlockBounds(1-length,.25f,.25f,  1,.75f,.75f);
				break;
			}
		}
		else
			this.setBlockBounds(0,0,0,1,1,1);
	}
	public boolean canConnectFenceTo(IBlockAccess world, int x, int y, int z, int side)
	{
		return BlockIEFenceGate.isFenceConnectedTo(world, x, y, z, false, side);
	}

	@Override
	public void addCollisionBoxesToList(World world, int x, int y, int z, AxisAlignedBB aabb, List list, Entity ent)
	{
		TileEntity te = world.getTileEntity(x, y, z);
		if(!(te instanceof TileEntityStructuralArm))
		{
			super.addCollisionBoxesToList(world, x, y, z, aabb, list, ent);
			return;
		}
		for(AxisAlignedBB step : ((TileEntityStructuralArm)te).getSteps())
			if(step.offset(x, y, z).intersectsWith(aabb))
				list.add(step);
	}
	@Override
	public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor)
	{
		TileEntity te = world.getTileEntity(x, y, z);
		if(te instanceof TileEntityStructuralArm)
			((TileEntityStructuralArm)te).updateSlope();
	}
	@Override
	public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z)
	{
		if (world.getBlock(x, y, z) == this) {
			int meta = world.getBlockMetadata(x, y, z);
			if(meta==META_fence||meta==META_aluminiumFence)
				this.setBlockBounds(canConnectFenceTo(world, x - 1, y, z, 4) ? 0 : .375f, 0, canConnectFenceTo(world, x, y, z - 1, 2) ? 0 : .375f, canConnectFenceTo(world, x + 1, y, z, 5) ? 1 : .625f, 1.5f, canConnectFenceTo(world, x, y, z + 1, 3) ? 1 : .625f);
			else if(meta==META_scaffolding||meta==META_scaffolding2||meta==META_aluminiumScaffolding||meta==META_aluminiumScaffolding2)
				this.setBlockBounds(.0625f, 0, .0625f, .9375f, 1, .9375f);
			else
				this.setBlockBoundsBasedOnState(world, x, y, z);
		} else {
			this.setBlockBounds(0, 0, 0, 1, 1, 1);
		}
		return super.getCollisionBoundingBoxFromPool(world, x, y, z);
	}
	@Override
	public AxisAlignedBB getSelectedBoundingBoxFromPool(World world, int x, int y, int z)
	{
		this.setBlockBoundsBasedOnState(world,x,y,z);
		return super.getCollisionBoundingBoxFromPool(world, x, y, z);
	}

	@Override
	public boolean hasTileEntity(int meta)
	{
		return meta==META_structuralArm||meta==META_aluminiumStructuralArm||meta==META_connectorStructural;
	}
	@Override
	public TileEntity createNewTileEntity(World world, int meta)
	{
		if(meta==META_structuralArm||meta==META_aluminiumStructuralArm)
			return new TileEntityStructuralArm();
		if(meta==META_connectorStructural)
			return new TileEntityConnectorStructural();
		return null;
	}
	@Override
	public boolean allowHammerHarvest(int metadata)
	{
		return true;
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ)
	{
		TileEntity te = world.getTileEntity(x, y, z);
		if(te instanceof TileEntityConnectorStructural)
		{	
			if(Utils.isHammer(player.getCurrentEquippedItem()))
			{
				((TileEntityConnectorStructural)te).rotation += 22.5f;
				((TileEntityConnectorStructural)te).rotation %= 360;
				te.markDirty();
				world.markBlockForUpdate(x, y, z);
				return true;
			}
		}
		return false;
	}

	@Optional.Method(modid = "AquaTweaks")
	public boolean shouldRenderFluid(IBlockAccess world, int x, int y, int z)
	{
		int meta = world.getBlockMetadata(x, y, z);
		return meta==META_fence
				|| meta==META_connectorStructural
				|| meta==META_aluminiumFence;
	}

	@Optional.Method(modid = "AquaTweaks")
	public boolean canConnectTo(IBlockAccess world, int x, int y, int z, int side)
	{
		int meta = world.getBlockMetadata(x, y, z);
		return meta==META_fence
				|| meta==META_connectorStructural
				|| meta==META_aluminiumFence;
	}
}