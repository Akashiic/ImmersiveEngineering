package blusunrize.immersiveengineering.common.blocks.metal.conveyors;

import blusunrize.immersiveengineering.common.util.network.MessageStatus;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import blusunrize.immersiveengineering.api.tool.conveyor.ConveyorDirection;
import blusunrize.immersiveengineering.api.tool.conveyor.ConveyorType;
import blusunrize.immersiveengineering.api.tool.conveyor.ConveyorWall;
import blusunrize.immersiveengineering.common.util.Lib;
import blusunrize.immersiveengineering.common.util.Utils;
import blusunrize.immersiveengineering.common.util.inventory.Inventories;

/** Takes items out of an inventory beside it, unless there is a redstone signal */
public class ConveyorExtract extends ConveyorBase
{
	public static final ConveyorType TYPE = new ConveyorType("immersiveengineering:extract", true, true, true, ConveyorExtract::new);
	private static final int[] AMOUNTS = {1, 2, 4, 8, 16};
	private static final double MAX_EXTENSION = .25;

	private int cooldown = -1;
	private int amountIndex = 0;
	/** How many quarter turns clockwise the side is from the facing, from 1 to 3 */
	private int turns = 2;
	/** Two of these can stand against each other */
	private static boolean measuring = false;

	public ConveyorExtract(TileEntity tile)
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
	public ForgeDirection getExtractDirection()
	{
		ForgeDirection side = getFacing();
		for(int i=0; i<turns; i++)
			side = side.getRotation(ForgeDirection.UP);
		return side;
	}
	private IInventory getInventory()
	{
		ForgeDirection side = getExtractDirection();
		return Inventories.at(getTile().getWorldObj(), getTile().xCoord+side.offsetX, getTile().yCoord, getTile().zCoord+side.offsetZ);
	}
	/** @return how far this reaches into the block of an inventory that is smaller than that */
	private double getExtension()
	{
		if(measuring || !getTile().hasWorldObj())
			return 0;
		measuring = true;
		try
		{
			if(getInventory()==null)
				return 0;
			ForgeDirection side = getExtractDirection();
			World world = getTile().getWorldObj();
			int x = getTile().xCoord+side.offsetX, y = getTile().yCoord, z = getTile().zCoord+side.offsetZ;
			Block block = world.getBlock(x, y, z);
			block.setBlockBoundsBasedOnState(world, x, y, z);
			double gap = side.offsetZ<0?1-block.getBlockBoundsMaxZ(): side.offsetZ>0?block.getBlockBoundsMinZ(): side.offsetX<0?1-block.getBlockBoundsMaxX(): block.getBlockBoundsMinX();
			return Math.max(0, Math.min(MAX_EXTENSION, gap));
		}
		finally
		{
			measuring = false;
		}
	}
	@Override
	public void tickServer()
	{
		if(cooldown>0)
			cooldown--;
		if(cooldown>0 || isPowered())
			return;
		IInventory inventory = getInventory();
		ItemStack taken = inventory==null?null: Inventories.extract(inventory, getExtractDirection().getOpposite().ordinal(), null, AMOUNTS[amountIndex], false);
		if(taken==null)
			return;
		TileEntityConveyorBelt.deploy(this, taken);
		cooldown = 20;
	}
	@Override
	public boolean onUsed(EntityPlayer player, ItemStack held, int side, float hitX, float hitY, float hitZ)
	{
		if(super.onUsed(player, held, side, hitX, hitY, hitZ))
			return true;
		boolean remote = player.worldObj.isRemote;
		if(Utils.isHammer(held) && player.isSneaking())
		{
			if(!remote)
				turns = turns%3+1;
			return true;
		}
		if(Utils.isScrewdriver(held))
		{
			if(!remote)
			{
				amountIndex = (amountIndex+1)%AMOUNTS.length;
				MessageStatus.show(player, new ChatComponentTranslation(Lib.CANON_CHAT_INFO+"conveyor.stacksize", AMOUNTS[amountIndex]));
			}
			return true;
		}
		return false;
	}
	@Override
	public void addShape(List<AxisAlignedBB> boxes)
	{
		super.addShape(boxes);
		double extension = getExtension();
		switch(getExtractDirection())
		{
			case NORTH:
				boxes.add(AxisAlignedBB.getBoundingBox(.0625, .125, -extension, .9375, .75, .375-extension));
				break;
			case SOUTH:
				boxes.add(AxisAlignedBB.getBoundingBox(.0625, .125, .625+extension, .9375, .75, 1+extension));
				break;
			case WEST:
				boxes.add(AxisAlignedBB.getBoundingBox(-extension, .125, .0625, .375-extension, .75, .9375));
				break;
			default:
				boxes.add(AxisAlignedBB.getBoundingBox(.625+extension, .125, .0625, 1+extension, .75, .9375));
		}
	}
	@Override
	public NBTTagCompound writeConveyorNBT()
	{
		NBTTagCompound nbt = super.writeConveyorNBT();
		nbt.setInteger("transferCooldown", cooldown);
		nbt.setInteger("extractionSizeIndex", amountIndex);
		nbt.setInteger("relativeExtractDir", turns);
		return nbt;
	}
	@Override
	public void readConveyorNBT(NBTTagCompound nbt)
	{
		super.readConveyorNBT(nbt);
		cooldown = nbt.getInteger("transferCooldown");
		amountIndex = Math.floorMod(nbt.getInteger("extractionSizeIndex"), AMOUNTS.length);
		turns = nbt.getInteger("relativeExtractDir");
		if(turns<1 || turns>3)
			turns = 2;
	}
	@Override
	protected boolean showsWall(ConveyorWall wall)
	{
		return wall.getSide(getFacing())!=getExtractDirection() && super.showsWall(wall);
	}
	@Override
	protected String getMoreLook()
	{
		return ",from="+getExtractDirection().ordinal()+",extension="+getExtension();
	}
}
