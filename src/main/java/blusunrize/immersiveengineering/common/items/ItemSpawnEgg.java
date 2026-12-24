package blusunrize.immersiveengineering.common.items;

import blusunrize.immersiveengineering.common.entities.illager.EntityBulwark;
import blusunrize.immersiveengineering.common.entities.illager.EntityCommando;
import blusunrize.immersiveengineering.common.entities.illager.EntityFusilier;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.BlockDispenser;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.Facing;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

import java.util.function.Function;

/** Eggs for the engineers among the illagers; the eggs of the game only know entities with a global id */
public class ItemSpawnEgg extends ItemIEBase
{
	private enum Kind
	{
		FUSILIER(EntityFusilier::new, 0x959b9b, 0xaf6766),
		COMMANDO(EntityCommando::new, 0x293a1e, 0x959b9b),
		BULWARK(EntityBulwark::new, 0x959b9b, 0xc75538);

		private final Function<World, EntityLiving> creator;
		private final int shell;
		private final int spots;

		Kind(Function<World, EntityLiving> creator, int shell, int spots)
		{
			this.creator = creator;
			this.shell = shell;
			this.spots = spots;
		}
		static Kind get(ItemStack stack)
		{
			return values()[Math.min(stack.getItemDamage(), values().length-1)];
		}
	}

	private IIcon spots;

	public ItemSpawnEgg()
	{
		super("spawnEgg", 64, "fusilier", "commando", "bulwark");
		BlockDispenser.dispenseBehaviorRegistry.putObject(this, new BehaviorDefaultDispenseItem()
		{
			@Override
			protected ItemStack dispenseStack(IBlockSource source, ItemStack stack)
			{
				EnumFacing side = BlockDispenser.func_149937_b(source.getBlockMetadata());
				spawn(source.getWorld(), stack, source.getX()+side.getFrontOffsetX(), source.getYInt()+.2, source.getZ()+side.getFrontOffsetZ());
				stack.splitStack(1);
				return stack;
			}
		});
	}

	private static void spawn(World world, ItemStack egg, double x, double y, double z)
	{
		EntityLiving entity = Kind.get(egg).creator.apply(world);
		entity.setLocationAndAngles(x, y, z, MathHelper.wrapAngleTo180_float(world.rand.nextFloat()*360), 0);
		entity.rotationYawHead = entity.renderYawOffset = entity.rotationYaw;
		entity.onSpawnWithEgg(null);
		if(egg.hasDisplayName())
			entity.setCustomNameTag(egg.getDisplayName());
		world.spawnEntityInWorld(entity);
		entity.playLivingSound();
	}

	@Override
	public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ)
	{
		if(world.isRemote)
			return true;
		//Fences are higher than their block
		double raised = side==1&&world.getBlock(x, y, z).getRenderType()==11?.5: 0;
		x += Facing.offsetsXForSide[side];
		y += Facing.offsetsYForSide[side];
		z += Facing.offsetsZForSide[side];
		spawn(world, stack, x+.5, y+raised, z+.5);
		if(!player.capabilities.isCreativeMode)
			stack.stackSize--;
		return true;
	}
	@Override
	public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player)
	{
		if(world.isRemote)
			return stack;
		MovingObjectPosition target = getMovingObjectPositionFromPlayer(world, player, true);
		if(target!=null&&target.typeOfHit==MovingObjectPosition.MovingObjectType.BLOCK
				&&world.getBlock(target.blockX, target.blockY, target.blockZ).getMaterial().isLiquid()
				&&world.canMineBlock(player, target.blockX, target.blockY, target.blockZ)
				&&player.canPlayerEdit(target.blockX, target.blockY, target.blockZ, target.sideHit, stack))
		{
			spawn(world, stack, target.blockX+.5, target.blockY, target.blockZ+.5);
			if(!player.capabilities.isCreativeMode)
				stack.stackSize--;
		}
		return stack;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerIcons(IIconRegister register)
	{
		icons[0] = icons[1] = icons[2] = register.registerIcon("spawn_egg");
		spots = register.registerIcon("spawn_egg_overlay");
	}
	@Override
	@SideOnly(Side.CLIENT)
	public boolean requiresMultipleRenderPasses()
	{
		return true;
	}
	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIconFromDamageForRenderPass(int meta, int pass)
	{
		return pass==0?icons[0]: spots;
	}
	@Override
	@SideOnly(Side.CLIENT)
	public int getColorFromItemStack(ItemStack stack, int pass)
	{
		return pass==0?Kind.get(stack).shell: Kind.get(stack).spots;
	}
}
