package blusunrize.immersiveengineering.common.items;

import java.util.List;
import java.util.Locale;
import java.util.Random;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.world.World;
import net.minecraftforge.common.ChestGenHooks;
import blusunrize.immersiveengineering.api.shader.IShaderItem;
import blusunrize.immersiveengineering.api.shader.ShaderCase;
import blusunrize.immersiveengineering.api.shader.ShaderRegistry;
import blusunrize.immersiveengineering.api.shader.ShaderRegistry.ShaderRegistryEntry;
import blusunrize.immersiveengineering.api.shader.impl.ShaderCaseBanner;
import blusunrize.immersiveengineering.api.shader.impl.ShaderCaseItem;
import blusunrize.immersiveengineering.common.blocks.cloth.BlockShaderBanner;
import blusunrize.immersiveengineering.common.util.ItemNBTHelper;
import blusunrize.immersiveengineering.common.util.Lib;

public class ItemShader extends ItemIEBase implements IShaderItem
{
	public ItemShader()
	{
		super("shader", 1);
		icons = new IIcon[4];
	}

	@Override
	public ResourceLocation getShaderName(ItemStack stack)
	{
		String name = ItemNBTHelper.getString(stack, "shader_name");
		return name.isEmpty()?null: new ResourceLocation(name);
	}
	private ShaderRegistryEntry getEntry(ItemStack stack)
	{
		return ShaderRegistry.shaderRegistry.get(getShaderName(stack));
	}
	public static String getTranslatedName(ResourceLocation shader)
	{
		return StatCollector.translateToLocal("item."+shader.getResourceDomain()+".shader.name."+shader.getResourcePath());
	}

	/** Banners become shader banners, but the shader is kept */
	@Override
	public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ)
	{
		return getEntry(stack)!=null&&getEntry(stack).getCase(ShaderCaseBanner.TYPE)!=null&&BlockShaderBanner.applyShader(world, x, y, z, getShaderName(stack));
	}

	@Override
	@SideOnly(Side.CLIENT)
	@SuppressWarnings({"unchecked", "rawtypes"})
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean adv)
	{
		EnumRarity rarity = getRarity(stack);
		String key = Lib.CANON_DESC+"info.shader.rarity."+rarity.name().toLowerCase(Locale.US);
		list.add(StatCollector.translateToLocal(Lib.CANON_DESC+"info.shader.level").trim()+" "+rarity.rarityColor+(StatCollector.canTranslate(key)?StatCollector.translateToLocal(key): rarity.rarityName));
		String applyTo = StatCollector.translateToLocal(Lib.CANON_DESC+"info.shader.applyTo");
		if(!GuiScreen.isShiftKeyDown())
			list.add(applyTo+" "+StatCollector.translateToLocal(Lib.CANON_DESC+"info.holdShift"));
		else
		{
			list.add(applyTo);
			if(getEntry(stack)!=null)
				for(ShaderCase shaderCase : getEntry(stack).getCases())
					if(!(shaderCase instanceof ShaderCaseItem))
						list.add(EnumChatFormatting.DARK_GRAY+" "+StatCollector.translateToLocal(Lib.CANON_DESC+"info.shader."+shaderCase.getShaderType()));
		}
	}
	@Override
	public String getItemStackDisplayName(ItemStack stack)
	{
		ResourceLocation name = getShaderName(stack);
		return super.getItemStackDisplayName(stack)+(name==null?"": ": "+getTranslatedName(name));
	}
	@Override
	public EnumRarity getRarity(ItemStack stack)
	{
		ShaderRegistryEntry entry = getEntry(stack);
		return entry==null?EnumRarity.common: entry.getRarity();
	}

	@Override
	public WeightedRandomChestContent getChestGenBase(ChestGenHooks chest, Random random, WeightedRandomChestContent original)
	{
		List<ResourceLocation> shaders = ShaderRegistry.chestLootShaders;
		original.theItemId.setTagCompound(ShaderRegistry.makeShaderStack(shaders.get(random.nextInt(shaders.size()))).getTagCompound());
		return original;
	}
	@Override
	@SideOnly(Side.CLIENT)
	@SuppressWarnings({"unchecked", "rawtypes"})
	public void getSubItems(Item item, CreativeTabs tab, List list)
	{
		for(ResourceLocation name : ShaderRegistry.shaderRegistry.keySet())
			list.add(ShaderRegistry.makeShaderStack(name));
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerIcons(IIconRegister ir)
	{
		for(int i = 0; i < 3; i++)
			icons[i] = ir.registerIcon("immersiveengineering:shader_"+i);
		icons[3] = ir.registerIcon("immersiveengineering:shader_slot");
	}
	@Override
	public IIcon getIconFromDamageForRenderPass(int meta, int pass)
	{
		return icons[pass];
	}
	@Override
	public boolean requiresMultipleRenderPasses()
	{
		return true;
	}
	@Override
	public int getRenderPasses(int metadata)
	{
		return 3;
	}
	@Override
	public int getColorFromItemStack(ItemStack stack, int pass)
	{
		ShaderCase shaderCase = getEntry(stack)==null?null: getEntry(stack).getCase(ShaderCaseItem.TYPE);
		return shaderCase!=null&&pass < shaderCase.getLayers().length?shaderCase.getLayers()[pass].getColour(): 0xffffffff;
	}
}
