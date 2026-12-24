package blusunrize.immersiveengineering.common.items;

import blusunrize.immersiveengineering.api.tool.BulletHandler;
import blusunrize.immersiveengineering.api.tool.BulletHandler.IBullet;
import blusunrize.immersiveengineering.api.tool.BulletHandler.IBulletItem;
import blusunrize.immersiveengineering.common.items.bullets.IEBullets;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;

import java.util.List;

/** The cartridges of the {@link BulletHandler}, and what is left of them */
public class ItemBullet extends ItemIEBase implements IBulletItem
{
	public static final int EMPTY_CASING = 0;
	public static final int EMPTY_SHELL = 1;
	public static final int POTION = 10;
	public static final int FLARE = 11;
	public static final int FIREWORK = 12;
	private static final String[] BULLETS = {
			null, null, IEBullets.CASULL, IEBullets.ARMOR_PIERCING, IEBullets.BUCKSHOT, IEBullets.HIGH_EXPLOSIVE, IEBullets.DRAGONS_BREATH,
			IEBullets.HOMING, IEBullets.WOLFPACK, IEBullets.SILVER, IEBullets.POTION, IEBullets.FLARE, IEBullets.FIREWORK
	};
	private IIcon iconPotion;
	private IIcon iconFlare;

	public ItemBullet()
	{
		super("bullet", 64, "emptyCasing", "emptyShell", "casull", "armorPiercing", "buckshot", "HE", "dragonsbreath", "homing", "wolfpack", "silver", "potion", "flare", "firework");
		IEBullets.init();
		BulletHandler.emptyCasing = new ItemStack(this, 1, EMPTY_CASING);
		BulletHandler.emptyShell = new ItemStack(this, 1, EMPTY_SHELL);
		for(int meta = 0; meta < BULLETS.length; meta++)
			if(BULLETS[meta]!=null)
				BulletHandler.registerBulletStack(BULLETS[meta], new ItemStack(this, 1, meta));
	}

	@Override
	public IBullet getBullet(ItemStack stack)
	{
		int meta = stack.getItemDamage();
		return meta >= 0&&meta < BULLETS.length&&BULLETS[meta]!=null?BulletHandler.getBullet(BULLETS[meta]): null;
	}

	@Override
	@SideOnly(Side.CLIENT)
	@SuppressWarnings("unchecked")
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced)
	{
		IBullet bullet = getBullet(stack);
		if(bullet!=null)
			bullet.addTooltip(stack, player, list, advanced);
	}

	@Override
	public String getItemStackDisplayName(ItemStack stack)
	{
		IBullet bullet = getBullet(stack);
		if(bullet!=null)
		{
			String base = "item.immersiveengineering.bullet_"+BULLETS[stack.getItemDamage()];
			String key = bullet.getTranslationKey(stack, base);
			if(!key.equals(base)&&StatCollector.canTranslate(key))
				return StatCollector.translateToLocal(key);
		}
		return super.getItemStackDisplayName(stack);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerIcons(IIconRegister ir)
	{
		super.registerIcons(ir);
		this.iconPotion = ir.registerIcon("immersiveengineering:bullet_potion_layer");
		this.iconFlare = ir.registerIcon("immersiveengineering:bullet_flare_layer");
	}

	@Override
	@SideOnly(Side.CLIENT)
	public boolean requiresMultipleRenderPasses()
	{
		return true;
	}

	@Override
	public int getRenderPasses(int meta)
	{
		return meta==POTION||meta==FLARE?2: 1;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIconFromDamageForRenderPass(int meta, int pass)
	{
		if(pass==1)
			return meta==POTION?iconPotion: iconFlare;
		return getIconFromDamage(meta);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public int getColorFromItemStack(ItemStack stack, int pass)
	{
		IBullet bullet = getBullet(stack);
		return bullet!=null?bullet.getColour(stack, pass): 0xffffff;
	}
}
