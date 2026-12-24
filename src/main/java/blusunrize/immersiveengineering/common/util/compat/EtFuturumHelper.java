package blusunrize.immersiveengineering.common.util.compat;

import blusunrize.immersiveengineering.common.items.BannerPattern;
import java.util.Random;
import java.lang.reflect.Field;

import org.apache.logging.log4j.Level;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import blusunrize.immersiveengineering.common.Config;
import blusunrize.immersiveengineering.common.util.IELogger;
import cpw.mods.fml.common.Loader;

public class EtFuturumHelper extends IECompatModule
{
	/** Potions that leave a cloud */
	public static boolean isLingeringPotion(ItemStack potion)
	{
		String name = potion==null?"": potion.getItem().getClass().getName();
		return name.startsWith("ganymedes01.etfuturum")&&name.endsWith("LingeringPotion");
	}

	static Class c_EntityLingeringEffect;
	public static void createLingeringPotionEffect(World world, double x, double y, double z, ItemStack potion, EntityLivingBase thrower)
	{
		if(!Loader.isModLoaded("etfuturum"))
			return;
		try{
			if(c_EntityLingeringEffect==null)
				c_EntityLingeringEffect = Class.forName("ganymedes01.etfuturum.entities.EntityLingeringEffect");
			if(c_EntityLingeringEffect!=null)
			{
				Entity ent = (Entity)c_EntityLingeringEffect.getConstructor(World.class).newInstance(world);
				Field f = c_EntityLingeringEffect.getDeclaredField("thrower");
				f.setAccessible(true);
				f.set(ent, thrower);
				
				f = c_EntityLingeringEffect.getDeclaredField("stack");
				f.setAccessible(true);
				f.set(ent, potion);
				
				ent.setPosition(x, y, z);
				world.spawnEntityInWorld(ent);
			}
		}catch(Exception e){
		}

	}
	
	/** @return whether there was a log with bark, which is off now */
	public static boolean stripLog(World world, int x, int y, int z)
	{
		if(!Loader.isModLoaded("etfuturum"))
			return false;
		Block block = world.getBlock(x, y, z);
		int meta = world.getBlockMetadata(x, y, z);
		try{
			//The upper two bits say how the log lies
			Object stripped = Class.forName("ganymedes01.etfuturum.api.StrippedLogRegistry").getMethod("getLog", Block.class, int.class).invoke(null, block, meta&3);
			if(stripped==null)
				return false;
			Block log = (Block)stripped.getClass().getMethod("getObject").invoke(stripped);
			int logMeta = (Integer)stripped.getClass().getMethod("getMeta").invoke(stripped);
			return world.isRemote||world.setBlock(x, y, z, log, logMeta|meta&12, 3);
		}catch(Exception e){
			return false;
		}
	}

	/** Gives copper a chance to weather */
	public static void weatherCopper(World world, int x, int y, int z)
	{
		if(world.isRemote||!Loader.isModLoaded("etfuturum"))
			return;
		Block block = world.getBlock(x, y, z);
		try{
			Class<?> degradable = Class.forName("ganymedes01.etfuturum.blocks.IDegradable");
			if(degradable.isInstance(block))
				degradable.getMethod("tickDegradation", World.class, int.class, int.class, int.class, Random.class).invoke(block, world, x, y, z, world.rand);
		}catch(Exception e){
			IELogger.error("Copper could not be weathered: "+e);
		}
	}

	/** Makes Et Futurum's deepslate replace an ore with its deepslate version */
	public static void addDeepslateOre(Block ore, int oreMeta, Block deepslateOre, int deepslateMeta)
	{
		try{
			Class.forName("ganymedes01.etfuturum.api.DeepslateOreRegistry").getMethod("addOre", Block.class, int.class, Block.class, int.class)
					.invoke(null, ore, oreMeta, deepslateOre, deepslateMeta);
		}catch(Exception e){
			IELogger.log(Level.WARN, "Et Futurum has no registry for deepslate ores: "+e);
		}
	}

	@Override
	public void preInit()
	{
	}
	@Override
	public void init()
	{
		Config.setBoolean("etfuturumBullets", true);
		BannerPattern.register();
		try{
			c_EntityLingeringEffect = Class.forName("ganymedes01.etfuturum.entities.EntityLingeringEffect");
		}catch(Exception e){
			e.printStackTrace();
		}
	}
	@Override
	public void postInit()
	{
	}
}
