package blusunrize.immersiveengineering.common.blocks.metal;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.common.blocks.IEBlockInterfaces.IBlockOverlayText;
import blusunrize.immersiveengineering.common.blocks.multiblocks.IEMultiblocks;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Cell;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.Face;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.ItemPort;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.MultiblockTemplate;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.SlotInventory;
import blusunrize.immersiveengineering.common.blocks.multiblocks.machine.TileEntityMachine;
import blusunrize.immersiveengineering.common.gui.ContainerShelf;
import blusunrize.immersiveengineering.common.util.Lib;
import blusunrize.immersiveengineering.common.util.Utils;
import blusunrize.immersiveengineering.common.util.inventory.CrateVariant;

/** Keeps crates and gives access to what is in them. The items of all crates are in one inventory while they stand here. */
public class TileEntityShelf extends TileEntityMachine implements IBlockOverlayText
{
	public static final int CRATES = 24;

	private final ItemStack[] crates = new ItemStack[CRATES];
	/** 27 slots for each crate */
	public final SlotInventory contents = new SlotInventory(this, CRATES*CrateVariant.SLOTS)
	{
		@Override
		public boolean isItemValidForSlot(int slot, ItemStack stack)
		{
			return crates[slot/CrateVariant.SLOTS]!=null&&CrateVariant.canHold(stack);
		}
	};
	private final Map<String, ItemPort> ports = new HashMap<String, ItemPort>();

	@Override
	public MultiblockTemplate getTemplate()
	{
		return IEMultiblocks.SHELF;
	}

	public static int getCrateIndex(Cell cell)
	{
		return (cell.y-1)*8+cell.x*2+cell.z;
	}
	/** @return the four crates of one side at the height of a block, from the left to the right for someone who stands in front of that block */
	public static int[] getCratesOfSide(Cell cell, boolean backside)
	{
		int first = (cell.y-1)*8+(backside?1-cell.z: cell.z);
		return cell.z>0?new int[]{first, first+2, first+4, first+6}: new int[]{first+6, first+4, first+2, first};
	}
	/** @return null if there is none. What is in it is in {@link #contents}. */
	public ItemStack getCrate(int index)
	{
		return crates[index];
	}

	private ItemStack getFilledCrate(int index)
	{
		if(crates[index]==null)
			return null;
		ItemStack crate = crates[index].copy();
		CrateVariant variant = CrateVariant.of(crate);
		if(variant!=null)
		{
			int first = index*CrateVariant.SLOTS;
			variant.setContents(crate, Arrays.copyOfRange(contents.stacks, first, first+CrateVariant.SLOTS));
		}
		return crate;
	}
	private void putFilledCrate(int index, ItemStack crate)
	{
		CrateVariant variant = CrateVariant.of(crate);
		crates[index] = variant==null?null: crate.copy();
		ItemStack[] items = new ItemStack[CrateVariant.SLOTS];
		if(variant!=null)
		{
			items = variant.getContents(crate);
			variant.setContents(crates[index], new ItemStack[CrateVariant.SLOTS]);
		}
		System.arraycopy(items, 0, contents.stacks, index*CrateVariant.SLOTS, CrateVariant.SLOTS);
	}

	@Override
	protected boolean onClick(EntityPlayer player, Cell cell, Face side, float hitX, float hitY, float hitZ)
	{
		if(cell.y<1)
			return false;
		if(worldObj.isRemote)
			return true;
		int index = getCrateIndex(cell);
		ItemStack held = player.getCurrentEquippedItem();
		if(player.isSneaking()&&held==null&&crates[index]!=null)
		{
			player.setCurrentItemOrArmor(0, getFilledCrate(index));
			putFilledCrate(index, null);
		}
		else if(CrateVariant.of(held)!=null&&crates[index]==null)
		{
			putFilledCrate(index, Utils.copyStackWithAmount(held, 1));
			held.stackSize--;
			if(held.stackSize<=0)
				player.setCurrentItemOrArmor(0, null);
		}
		else
		{
			Cell clicked = toWorld(cell);
			player.openGui(ImmersiveEngineering.instance, Lib.GUIID_Shelf, worldObj, clicked.x, clicked.y, clicked.z);
			return true;
		}
		player.inventoryContainer.detectAndSendChanges();
		markDirty();
		sync();
		return true;
	}
	@Override
	protected Container createContainer(InventoryPlayer player, Cell clicked)
	{
		return clicked.y<1?null: new ContainerShelf(player, this, clicked);
	}
	@Override
	public void receiveMessageFromClient(EntityPlayer player, NBTTagCompound message)
	{
		//Only this player turns the shelf around
		if(player!=null&&player.openContainer instanceof ContainerShelf&&((ContainerShelf)player.openContainer).machine==this)
			((ContainerShelf)player.openContainer).setBackside(message.getBoolean("backside"));
	}

	@Override
	protected ItemPort getItemPort(Cell cell, Face side)
	{
		if(cell.y<1||side==null||side==Face.DOWN)
			return null;
		if(side==Face.UP?cell.y!=3: side==Face.LEFT?cell.x!=3: side==Face.RIGHT?cell.x!=0: side==Face.FRONT?cell.z!=0: cell.z!=1)
			return null;
		String key = cell+" "+side;
		if(!ports.containsKey(key))
		{
			int[] behind = new int[side==Face.UP?3: side==Face.FRONT||side==Face.BACK?2: 4];
			for(int i=0; i<behind.length; i++)
			{
				behind[i] = getCrateIndex(cell);
				cell = cell.minus(side.step);
			}
			ports.put(key, new CratePort(behind));
		}
		return ports.get(key);
	}
	/** What is in some crates that stand behind each other */
	private class CratePort extends ItemPort
	{
		private final ItemPort all = new ItemPort.Slots(contents, 0, contents.getSizeInventory(), true, true);
		private final int[] behind;

		CratePort(int[] behind)
		{
			this.behind = behind;
		}
		private int find(int slot)
		{
			return behind[slot/CrateVariant.SLOTS]*CrateVariant.SLOTS+slot%CrateVariant.SLOTS;
		}
		@Override
		public int size()
		{
			return behind.length*CrateVariant.SLOTS;
		}
		@Override
		public ItemStack get(int slot)
		{
			return all.get(find(slot));
		}
		@Override
		public ItemStack insert(int slot, ItemStack stack, boolean simulate)
		{
			return all.insert(find(slot), stack, simulate);
		}
		@Override
		public ItemStack extract(int slot, int amount, boolean simulate)
		{
			return all.extract(find(slot), amount, simulate);
		}
		@Override
		public void set(int slot, ItemStack stack)
		{
			if(stack==null||crates[behind[slot/CrateVariant.SLOTS]]!=null)
				all.set(find(slot), stack);
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	protected String getVisibleParts(Cell cell, int renderPass)
	{
		StringBuilder parts = new StringBuilder("shelf");
		//A crate stands out into the blocks below and beside it
		for(int y=Math.max(1, cell.y); y<=Math.min(3, cell.y+1); y++)
			for(int x=Math.max(0, cell.x-1); x<=Math.min(3, cell.x+1); x++)
			{
				int index = getCrateIndex(new Cell(x, y, cell.z));
				CrateVariant variant = CrateVariant.of(crates[index]);
				if(variant!=null)
					parts.append(",crate_").append(index).append('=').append(variant.texture);
			}
		return parts.toString();
	}
	@Override
	public String[] getOverlayText(EntityPlayer player, MovingObjectPosition mop, boolean hammer)
	{
		TileEntityMachine master = master();
		if(master==null||getCell().y<1)
			return null;
		ItemStack crate = ((TileEntityShelf)master).crates[getCrateIndex(getCell())];
		return crate==null?null: new String[]{crate.getDisplayName()};
	}
	@Override
	public boolean useNixieFont(EntityPlayer player, MovingObjectPosition mop)
	{
		return false;
	}

	@Override
	protected void addDrops(List<ItemStack> drops)
	{
		for(int i=0; i<CRATES; i++)
			if(crates[i]!=null)
				drops.add(getFilledCrate(i));
	}
	@Override
	protected void save(NBTTagCompound nbt)
	{
		ItemStack[] filled = new ItemStack[CRATES];
		for(int i=0; i<CRATES; i++)
			filled[i] = getFilledCrate(i);
		nbt.setTag("crates", Utils.writeInventory(filled));
	}
	@Override
	protected void load(NBTTagCompound nbt)
	{
		ItemStack[] filled = Utils.readInventory(nbt.getTagList("crates", 10), CRATES);
		for(int i=0; i<CRATES; i++)
			putFilledCrate(i, filled[i]);
	}
	@Override
	protected void writeSync(NBTTagCompound nbt)
	{
		nbt.setTag("crates", Utils.writeInventory(crates));
	}
	@Override
	protected void readSync(NBTTagCompound nbt)
	{
		ItemStack[] now = Utils.readInventory(nbt.getTagList("crates", 10), CRATES);
		System.arraycopy(now, 0, crates, 0, CRATES);
		if(worldObj!=null)
		{
			AxisAlignedBB box = getBox();
			worldObj.markBlockRangeForRenderUpdate((int)box.minX, (int)box.minY, (int)box.minZ, (int)box.maxX, (int)box.maxY, (int)box.maxZ);
		}
	}
}
