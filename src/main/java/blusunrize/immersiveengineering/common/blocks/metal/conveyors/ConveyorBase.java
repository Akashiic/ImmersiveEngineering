package blusunrize.immersiveengineering.common.blocks.metal.conveyors;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.common.util.ForgeDirection;
import blusunrize.immersiveengineering.api.tool.conveyor.ConveyorDirection;
import blusunrize.immersiveengineering.api.tool.conveyor.ConveyorHandler;
import blusunrize.immersiveengineering.api.tool.conveyor.ConveyorWall;
import blusunrize.immersiveengineering.api.tool.conveyor.IConveyorBelt;
import blusunrize.immersiveengineering.api.tool.conveyor.IConveyorTile;
import blusunrize.immersiveengineering.common.crafting.canon.CanonNames;

/** With slopes, colours and covers */
public abstract class ConveyorBase implements IConveyorBelt
{
	/** Which blocks can be a cover */
	public static final List<Predicate<ItemStack>> VALID_COVERS = new ArrayList<Predicate<ItemStack>>();
	static
	{
		VALID_COVERS.add(stack -> CanonNames.instance().tagContains("immersiveengineering:scaffoldings/aluminum", stack));
		VALID_COVERS.add(stack -> CanonNames.instance().tagContains("immersiveengineering:scaffoldings/steel", stack));
		VALID_COVERS.add(stack -> isSame(stack, CanonNames.instance().item("immersiveengineering:treated_scaffold")));
		VALID_COVERS.add(stack -> CanonNames.instance().tagContains("c:glass_blocks", stack));
	}

	private final TileEntity tile;
	private ConveyorDirection direction = ConveyorDirection.HORIZONTAL;
	private int dyeColour = -1;
	private ItemStack cover = null;
	protected final EntityCollisionTracker collisionTracker = new EntityCollisionTracker(10);

	protected ConveyorBase(TileEntity tile)
	{
		this.tile = tile;
	}
	private static boolean isSame(ItemStack a, ItemStack b)
	{
		return a==null?b==null: b!=null && a.getItem()==b.getItem() && a.getItemDamage()==b.getItemDamage();
	}
	@Override
	public TileEntity getTile()
	{
		return tile;
	}
	@Override
	public ForgeDirection getFacing()
	{
		return tile instanceof IConveyorTile && tile.hasWorldObj()?((IConveyorTile)tile).getConveyorFacing(): ForgeDirection.NORTH;
	}
	@Override
	public ConveyorDirection getConveyorDirection()
	{
		return direction;
	}
	@Override
	public boolean changeConveyorDirection()
	{
		if(!tile.getWorldObj().isRemote)
			direction = ConveyorDirection.values()[(direction.ordinal()+1)%3];
		return true;
	}
	@Override
	public boolean setConveyorDirection(ConveyorDirection direction)
	{
		this.direction = direction;
		return true;
	}
	@Override
	public boolean isActive()
	{
		return true;
	}
	protected final boolean isPowered()
	{
		return tile instanceof TileEntityConveyorBelt && ((TileEntityConveyorBelt)tile).hasRedstoneSignal();
	}
	@Override
	public int getDyeColour()
	{
		return dyeColour;
	}
	@Override
	public boolean setDyeColour(int colour)
	{
		if(dyeColour==colour)
			return false;
		dyeColour = colour;
		return true;
	}

	@Override
	public void onEntityCollision(Entity entity)
	{
		collisionTracker.onEntityCollided(entity);
		IConveyorBelt.super.onEntityCollision(entity);
		keepCovered(entity);
	}
	/** Items under a cover can't be picked up */
	protected void keepCovered(Entity entity)
	{
		if(cover!=null && entity instanceof EntityItem)
			((EntityItem)entity).delayBeforeCanPickup = 10;
	}
	@Override
	public boolean isBlocked()
	{
		return collisionTracker.count(tile.getWorldObj().getTotalWorldTime())>2;
	}
	@Override
	public void onItemDeployed(EntityItem entity)
	{
		IConveyorBelt.super.onItemDeployed(entity);
		keepCovered(entity);
	}

	@Override
	public ItemStack getCover()
	{
		return cover;
	}
	@Override
	public void setCover(ItemStack cover)
	{
		this.cover = cover;
	}
	private void dropCover(EntityPlayer player)
	{
		if(cover==null || !tile.getWorldObj().getGameRules().getGameRuleBooleanValue("doTileDrops"))
			return;
		EntityItem dropped = player.dropPlayerItemWithRandomChoice(cover.copy(), false);
		if(dropped!=null)
			dropped.delayBeforeCanPickup = 0;
	}
	/** Sneaking with an empty hand takes the cover off, and using another block swaps it */
	@Override
	public boolean onUsed(EntityPlayer player, ItemStack held, int side, float hitX, float hitY, float hitZ)
	{
		boolean remote = tile.getWorldObj().isRemote;
		if(held==null)
		{
			if(!player.isSneaking() || cover==null)
				return false;
			if(!remote)
			{
				dropCover(player);
				cover = null;
			}
			return true;
		}
		if(player.isSneaking() || Block.getBlockFromItem(held.getItem())==null || isSame(held, cover))
			return false;
		for(Predicate<ItemStack> valid : VALID_COVERS)
			if(valid.test(held))
			{
				if(!remote)
				{
					dropCover(player);
					cover = new ItemStack(held.getItem(), 1, held.getItemDamage());
					if(!player.capabilities.isCreativeMode && --held.stackSize<=0)
						player.setCurrentItemOrArmor(0, null);
				}
				return true;
			}
		return false;
	}

	@Override
	public void addShape(List<AxisAlignedBB> boxes)
	{
		if(cover==null)
			IConveyorBelt.super.addShape(boxes);
		else if(getConveyorDirection()==ConveyorDirection.HORIZONTAL)
			boxes.add(AxisAlignedBB.getBoundingBox(0, 0, 0, 1, 1, 1));
		else
			addSlopedCover(boxes, false);
	}
	@Override
	public void addCollision(List<AxisAlignedBB> boxes)
	{
		IConveyorBelt.super.addCollision(boxes);
		if(cover!=null)
			if(getConveyorDirection()==ConveyorDirection.HORIZONTAL)
				boxes.add(AxisAlignedBB.getBoundingBox(0, .75, 0, 1, 1, 1));
			else
				addSlopedCover(boxes, true);
	}
	private void addSlopedCover(List<AxisAlignedBB> boxes, boolean collision)
	{
		//The higher half and the lower half
		ForgeDirection high = getConveyorDirection()==ConveyorDirection.UP?getFacing(): getFacing().getOpposite();
		boxes.add(half(high, collision?1.75: .5, 2));
		boxes.add(half(high.getOpposite(), collision?1.25: 0, 1.5));
	}
	private static AxisAlignedBB half(ForgeDirection side, double minY, double maxY)
	{
		return AxisAlignedBB.getBoundingBox(side.offsetX>0?.5: 0, minY, side.offsetZ>0?.5: 0, side.offsetX<0?.5: 1, maxY, side.offsetZ<0?.5: 1);
	}

	@Override
	public NBTTagCompound writeConveyorNBT()
	{
		NBTTagCompound nbt = new NBTTagCompound();
		nbt.setInteger("direction", direction.ordinal());
		if(dyeColour>=0)
			nbt.setInteger("dyeColour", dyeColour);
		BlockConveyor.writeCover(nbt, cover);
		return nbt;
	}
	@Override
	public void readConveyorNBT(NBTTagCompound nbt)
	{
		direction = ConveyorDirection.values()[nbt.getInteger("direction")%3];
		dyeColour = nbt.hasKey("dyeColour")?nbt.getInteger("dyeColour")&15: -1;
		cover = BlockConveyor.readCover(nbt);
	}

	/** Whether to draw a wall */
	protected boolean showsWall(ConveyorWall wall)
	{
		if(getConveyorDirection()!=ConveyorDirection.HORIZONTAL)
			return true;
		ForgeDirection side = wall.getSide(getFacing());
		return ConveyorHandler.hasWall(tile.getWorldObj(), tile.xCoord+side.offsetX, tile.yCoord, tile.zCoord+side.offsetZ, side);
	}
	@Override
	public String getLook()
	{
		return "conveyor:"+getType().getName()+"[facing="+getFacing().ordinal()+",slope="+getConveyorDirection().getRise()+",active="+isActive()+",left="+showsWall(ConveyorWall.LEFT)
				+",right="+showsWall(ConveyorWall.RIGHT)+",dyed="+(dyeColour>=0)+getCoverLook(cover)+getMoreLook()+"]";
	}
	public static String getCoverLook(ItemStack cover)
	{
		return cover==null?"": ",cover="+getBlockLook(cover);
	}
	/** @return how looks name any block */
	public static String getBlockLook(ItemStack block)
	{
		return Block.blockRegistry.getNameForObject(Block.getBlockFromItem(block.getItem()))+"/"+block.getItemDamage();
	}
	/** More properties, each with a comma before it */
	protected String getMoreLook()
	{
		return "";
	}
}
