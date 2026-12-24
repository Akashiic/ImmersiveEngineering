package blusunrize.immersiveengineering.common.blocks.metal.conveyors;

import java.util.List;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.StatCollector;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraft.util.IIcon;
import blusunrize.immersiveengineering.api.tool.conveyor.ConveyorHandler;
import blusunrize.immersiveengineering.api.tool.conveyor.ConveyorType;
import blusunrize.immersiveengineering.client.canon.CanonModels;
import blusunrize.immersiveengineering.common.blocks.devices.BlockDevice;
import blusunrize.immersiveengineering.common.blocks.devices.ItemBlockDevice;
import blusunrize.immersiveengineering.common.blocks.devices.Placement;
import blusunrize.immersiveengineering.common.crafting.canon.CanonNames;

/** One for each type of conveyor. Items keep the cover in their NBT. */
public class BlockConveyor extends BlockDevice
{
	public final ConveyorType type;

	public BlockConveyor(ConveyorType type)
	{
		super("conveyor"+Character.toUpperCase(type.getName().charAt(0))+type.getName().substring(1), "conveyor_"+type.getName(), Material.iron, soundTypeMetal, 3, 15,
				ItemConveyor.class, () -> new TileEntityConveyorBelt(type), Placement.QUADRANT);
		this.type = type;
		setGlass();
		ConveyorHandler.blocks.put(type, this);
	}

	/** The one below is left out so that chests under a conveyor can still be opened */
	@Override
	public boolean isSideSolid(IBlockAccess world, int x, int y, int z, ForgeDirection side)
	{
		return side!=ForgeDirection.DOWN && super.isSideSolid(world, x, y, z, side);
	}
	static void writeCover(NBTTagCompound nbt, ItemStack cover)
	{
		if(cover==null)
			return;
		nbt.setString("cover", Block.blockRegistry.getNameForObject(Block.getBlockFromItem(cover.getItem())));
		nbt.setInteger("coverMeta", cover.getItemDamage());
	}
	static ItemStack readCover(NBTTagCompound nbt)
	{
		Block block = nbt.hasKey("cover")?Block.getBlockFromName(nbt.getString("cover")): null;
		return block==null || Item.getItemFromBlock(block)==null?null: new ItemStack(block, 1, nbt.getInteger("coverMeta"));
	}
	public static void setCover(ItemStack conveyor, ItemStack cover)
	{
		if(cover==null)
			return;
		if(!conveyor.hasTagCompound())
			conveyor.setTagCompound(new NBTTagCompound());
		writeCover(conveyor.getTagCompound(), cover);
	}
	/** @return the cover of an item, or null */
	public static ItemStack getCover(ItemStack conveyor)
	{
		return conveyor!=null && conveyor.hasTagCompound()?readCover(conveyor.getTagCompound()): null;
	}

	@Override
	@SideOnly(Side.CLIENT)
	@SuppressWarnings("unchecked")
	public void getSubBlocks(Item item, CreativeTabs tab, List list)
	{
		list.add(new ItemStack(item));
		ItemStack cover = type.acceptsCovers?CanonNames.instance().item("immersiveengineering:steel_scaffolding_standard"): null;
		if(cover==null)
			return;
		ItemStack covered = new ItemStack(item);
		setCover(covered, cover);
		list.add(covered);
	}
	@Override
	public String getItemLook(int damage)
	{
		return getItemLook(null, damage);
	}
	@Override
	public String getItemLook(ItemStack stack, int damage)
	{
		return "conveyor:"+type.getName()+"["+ConveyorBase.getCoverLook(getCover(stack))+"]";
	}
	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(int side, int meta)
	{
		return CanonModels.getIcon(getItemLook(meta));
	}

	public static class ItemConveyor extends ItemBlockDevice
	{
		public ItemConveyor(Block block)
		{
			super(block);
		}
		@Override
		@SuppressWarnings("unchecked")
		public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advInfo)
		{
			super.addInformation(stack, player, list, advInfo);
			String key = "block.immersiveengineering.conveyor_"+((BlockConveyor)field_150939_a).type.getName()+".flavour";
			if(StatCollector.canTranslate(key))
				list.add(StatCollector.translateToLocal(key));
		}
	}
}
