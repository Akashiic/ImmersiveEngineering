package blusunrize.immersiveengineering.common.items;

import java.util.List;

import blusunrize.immersiveengineering.api.shader.IShaderEquipableItem;
import blusunrize.immersiveengineering.api.tool.ChemthrowerHandler;
import blusunrize.immersiveengineering.api.tool.IScrollwheel;
import blusunrize.immersiveengineering.api.tool.ITool;
import blusunrize.immersiveengineering.common.Config;
import blusunrize.immersiveengineering.common.entities.EntityChemthrowerShot;
import blusunrize.immersiveengineering.common.gui.IESlot;
import blusunrize.immersiveengineering.common.util.ItemNBTHelper;
import blusunrize.immersiveengineering.common.util.Lib;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.EnumAction;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidContainerItem;

public class ItemChemthrower extends ItemUpgradeableTool implements IShaderEquipableItem, IFluidContainerItem, ITool, IScrollwheel
{
	private static final int CAPACITY = 2000;
	/** Only the first one is filled and used. The others come with an upgrade. */
	private static final String[] TANKS = {"fluid", "fluid1", "fluid2"};
	private static final int SHADER_SLOT = 3;

	public ItemChemthrower()
	{
		super("chemthrower", 1, "CHEMTHROWER");
	}

	@Override
	@SuppressWarnings({"unchecked", "rawtypes"})
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced)
	{
		ItemStack shader = getShaderItem(stack);
		if(shader!=null)
			list.add(EnumChatFormatting.DARK_GRAY+shader.getDisplayName());
		for(int i = 0; i < (hasMultitank(stack)?TANKS.length: 1); i++)
		{
			FluidStack fluid = getFluid(stack, i);
			if(fluid==null)
				list.add(StatCollector.translateToLocal(Lib.CANON_DESC+"flavour.drill.empty"));
			else
			{
				EnumRarity rarity = fluid.getFluid().getRarity(fluid);
				EnumChatFormatting colour = i > 0||rarity==EnumRarity.common?EnumChatFormatting.GRAY: rarity.rarityColor;
				list.add(colour+fluid.getLocalizedName()+EnumChatFormatting.GRAY+": "+fluid.amount+"/"+getCapacity(stack)+"mB");
			}
		}
	}
	@Override
	@SideOnly(Side.CLIENT)
	public boolean isFull3D()
	{
		return true;
	}
	@Override
	public EnumAction getItemUseAction(ItemStack stack)
	{
		return EnumAction.none;
	}
	@Override
	public int getMaxItemUseDuration(ItemStack stack)
	{
		return 72000;
	}

	public static boolean isIgniteEnabled(ItemStack stack)
	{
		return ItemNBTHelper.getBoolean(stack, "ignite");
	}
	private boolean hasMultitank(ItemStack stack)
	{
		return getUpgrades(stack).getBoolean("multitank");
	}

	@Override
	public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player)
	{
		if(!player.isSneaking())
			player.setItemInUse(stack, getMaxItemUseDuration(stack));
		else if(!world.isRemote)
			ItemNBTHelper.setBoolean(stack, "ignite", !isIgniteEnabled(stack));
		return stack;
	}
	@Override
	public void onUsingTick(ItemStack stack, EntityPlayer player, int count)
	{
		FluidStack fluid = getFluid(stack);
		int duration = getMaxItemUseDuration(stack)-count;
		if(fluid==null||fluid.amount < duration*Config.getInt("chemthrower_consumption"))
		{
			player.stopUsingItem();
			return;
		}
		World world = player.worldObj;
		Vec3 look = player.getLookVec();
		boolean gas = fluid.getFluid().isGaseous(fluid)||ChemthrowerHandler.isGas(fluid.getFluid());
		float scatter = gas?.25f: .15f;
		float range = gas?.5f: 1;
		if(getUpgrades(stack).getBoolean("focus"))
		{
			range += .25f;
			scatter = .025f;
		}
		boolean ignite = ChemthrowerHandler.isFlammable(fluid.getFluid())&&isIgniteEnabled(stack);
		for(int i = 0; i < 8; i++)
		{
			Vec3 way = look.addVector(itemRand.nextGaussian()*scatter, itemRand.nextGaussian()*scatter, itemRand.nextGaussian()*scatter);
			if(!world.isRemote)
			{
				EntityChemthrowerShot shot = new EntityChemthrowerShot(world, player, way.xCoord*.25, way.yCoord*.25, way.zCoord*.25, fluid.getFluid());
				shot.setFluidTag(fluid.tag);
				shot.motionX = player.motionX+way.xCoord*range;
				shot.motionY = player.motionY+way.yCoord*range;
				shot.motionZ = player.motionZ+way.zCoord*range;
				if(ignite)
					shot.setFire(10);
				world.spawnEntityInWorld(shot);
			}
			if(!player.onGround)
			{
				player.motionX -= way.xCoord*.0025*range;
				player.motionY -= way.yCoord*.0025*range;
				player.motionZ -= way.zCoord*.0025*range;
			}
		}
		if(count%4==0)
		{
			if(ignite)
				player.playSound("immersiveengineering:spray_fire", .5f, 1.5f);
			else
				player.playSound("immersiveengineering:spray", .5f, .75f);
		}
	}
	@Override
	public void onPlayerStoppedUsing(ItemStack stack, World world, EntityPlayer player, int timeLeft)
	{
		drain(stack, (getMaxItemUseDuration(stack)-timeLeft)*Config.getInt("chemthrower_consumption"), true);
	}

	@Override
	public void onScrollwheel(ItemStack stack, EntityPlayer player, boolean forward)
	{
		if(!hasMultitank(stack))
			return;
		FluidStack[] fluids = new FluidStack[TANKS.length];
		for(int i = 0; i < fluids.length; i++)
			fluids[i] = getFluid(stack, i);
		for(int i = 0; i < fluids.length; i++)
			setFluid(stack, (i+(forward?1: fluids.length-1))%fluids.length, fluids[i]);
	}

	private static FluidStack getFluid(ItemStack stack, int tank)
	{
		return ItemNBTHelper.getFluidStack(stack, TANKS[tank]);
	}
	private static void setFluid(ItemStack stack, int tank, FluidStack fluid)
	{
		if(fluid==null||fluid.amount <= 0)
			ItemNBTHelper.remove(stack, TANKS[tank]);
		else
			ItemNBTHelper.setFluidStack(stack, TANKS[tank], fluid);
	}
	@Override
	public FluidStack getFluid(ItemStack container)
	{
		return getFluid(container, 0);
	}
	@Override
	public int getCapacity(ItemStack container)
	{
		return CAPACITY+getUpgrades(container).getInteger("capacity");
	}
	@Override
	public int fill(ItemStack container, FluidStack resource, boolean doFill)
	{
		FluidStack fluid = getFluid(container);
		if(resource==null||fluid!=null&&!fluid.isFluidEqual(resource))
			return 0;
		int present = fluid==null?0: fluid.amount;
		int accepted = Math.min(getCapacity(container)-present, resource.amount);
		if(accepted <= 0)
			return 0;
		if(doFill)
			setFluid(container, 0, new FluidStack(resource, present+accepted));
		return accepted;
	}
	@Override
	public FluidStack drain(ItemStack container, int maxDrain, boolean doDrain)
	{
		FluidStack fluid = getFluid(container);
		if(fluid==null)
			return null;
		int drained = Math.min(maxDrain, fluid.amount);
		if(doDrain)
			setFluid(container, 0, new FluidStack(fluid, fluid.amount-drained));
		return new FluidStack(fluid, drained);
	}

	@Override
	public void setShaderItem(ItemStack stack, ItemStack shader)
	{
		ItemStack[] contained = getContainedItems(stack);
		contained[SHADER_SLOT] = shader;
		setContainedItems(stack, contained);
	}
	@Override
	public ItemStack getShaderItem(ItemStack stack)
	{
		return getContainedItems(stack)[SHADER_SLOT];
	}
	@Override
	public String getShaderType()
	{
		return "chemthrower";
	}

	@Override
	public boolean canModify(ItemStack stack)
	{
		return true;
	}
	@Override
	public Slot[] getWorkbenchSlots(Container container, ItemStack stack, IInventory invItem)
	{
		return new Slot[]{
				new IESlot.Upgrades(container, invItem, 0, 80, 32, "CHEMTHROWER", stack, true),
				new IESlot.Upgrades(container, invItem, 1, 100, 32, "CHEMTHROWER", stack, true),
				new IESlot.Shader(container, invItem, SHADER_SLOT, 130, 32, stack)
		};
	}
	@Override
	public int getInternalSlots(ItemStack stack)
	{
		return SHADER_SLOT+1;
	}
	@Override
	public boolean isTool(ItemStack item)
	{
		return true;
	}
	@Override
	public void finishUpgradeRecalculation(ItemStack stack)
	{
		int capacity = getCapacity(stack);
		for(int i = 0; i < TANKS.length; i++)
		{
			FluidStack fluid = getFluid(stack, i);
			if(fluid!=null&&fluid.amount > capacity)
				setFluid(stack, i, new FluidStack(fluid, capacity));
		}
	}
}
