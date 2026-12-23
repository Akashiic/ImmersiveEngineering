package blusunrize.immersiveengineering.common.blocks.wooden;

import blusunrize.immersiveengineering.common.util.network.MessageStatus;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.world.World;
import blusunrize.immersiveengineering.common.blocks.devices.BlockDevice;
import blusunrize.immersiveengineering.common.blocks.devices.Placement;
import blusunrize.immersiveengineering.common.util.Lib;

public class BlockCrate extends BlockDevice
{
	public BlockCrate(String name, String canonId, float hardness, float resistance)
	{
		super(name, canonId, Material.wood, soundTypeWood, hardness, resistance, ItemBlockCrate.class, TileEntityWoodenCrate::new, Placement.NORTH);
		setSolid();
		setComparator();
	}
	@Override
	public void onBlockClicked(World world, int x, int y, int z, EntityPlayer player)
	{
		TileEntity tile = world.getTileEntity(x, y, z);
		if(!world.isRemote && tile instanceof TileEntityWoodenCrate && !((TileEntityWoodenCrate)tile).isSealed())
			MessageStatus.show(player, new ChatComponentTranslation(Lib.CANON_CHAT_WARNING+"crate_unsealed"));
	}
}
