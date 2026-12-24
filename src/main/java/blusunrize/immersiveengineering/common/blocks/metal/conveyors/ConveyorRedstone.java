package blusunrize.immersiveengineering.common.blocks.metal.conveyors;

import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.common.util.ForgeDirection;
import blusunrize.immersiveengineering.api.tool.conveyor.ConveyorDirection;
import blusunrize.immersiveengineering.api.tool.conveyor.ConveyorType;
import blusunrize.immersiveengineering.api.tool.conveyor.ConveyorWall;
import blusunrize.immersiveengineering.common.util.Utils;

/** Stops with a redstone signal */
public class ConveyorRedstone extends ConveyorBase
{
	public static final ConveyorType TYPE = new ConveyorType("immersiveengineering:redstone", false, true, false, ConveyorRedstone::new);

	private boolean panelRight = true;

	public ConveyorRedstone(TileEntity tile)
	{
		super(tile);
	}
	@Override
	public ConveyorType getType()
	{
		return TYPE;
	}
	@Override
	public boolean changeConveyorDirection()
	{
		return false;
	}
	@Override
	public boolean setConveyorDirection(ConveyorDirection direction)
	{
		return false;
	}
	@Override
	public boolean isActive()
	{
		return !isPowered();
	}
	@Override
	public boolean onUsed(EntityPlayer player, ItemStack held, int side, float hitX, float hitY, float hitZ)
	{
		if(super.onUsed(player, held, side, hitX, hitY, hitZ))
			return true;
		if(!Utils.isHammer(held) || !player.isSneaking())
			return false;
		if(!player.worldObj.isRemote)
			panelRight = !panelRight;
		return true;
	}
	@Override
	public void addShape(List<AxisAlignedBB> boxes)
	{
		addCollision(boxes);
		//The panel of a conveyor to the north, with the panel to the right
		double x0 = 13/16., x1 = 1, z0 = 5/16., z1 = 14.5/16;
		ForgeDirection facing = panelRight?getFacing(): getFacing().getOpposite();
		switch(facing)
		{
			case SOUTH:
				boxes.add(AxisAlignedBB.getBoundingBox(1-x1, .125, 1-z1, 1-x0, 1, 1-z0));
				break;
			case WEST:
				boxes.add(AxisAlignedBB.getBoundingBox(z0, .125, 1-x1, z1, 1, 1-x0));
				break;
			case EAST:
				boxes.add(AxisAlignedBB.getBoundingBox(1-z1, .125, x0, 1-z0, 1, x1));
				break;
			default:
				boxes.add(AxisAlignedBB.getBoundingBox(x0, .125, z0, x1, 1, z1));
		}
	}
	@Override
	public NBTTagCompound writeConveyorNBT()
	{
		NBTTagCompound nbt = super.writeConveyorNBT();
		nbt.setBoolean("panelRight", panelRight);
		return nbt;
	}
	@Override
	public void readConveyorNBT(NBTTagCompound nbt)
	{
		super.readConveyorNBT(nbt);
		panelRight = nbt.getBoolean("panelRight");
	}
	@Override
	protected boolean showsWall(ConveyorWall wall)
	{
		return panelRight==(wall==ConveyorWall.RIGHT) || super.showsWall(wall);
	}
	@Override
	protected String getMoreLook()
	{
		return ",panel="+(panelRight?"right": "left");
	}
}
