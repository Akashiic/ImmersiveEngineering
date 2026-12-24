package blusunrize.immersiveengineering.common;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;

import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraftforge.common.ChestGenHooks;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.RecipeSorter;
import net.minecraftforge.oredict.RecipeSorter.Category;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.oredict.ShapelessOreRecipe;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.api.ApiUtils;
import blusunrize.immersiveengineering.api.IEApi;
import blusunrize.immersiveengineering.api.crafting.ArcFurnaceRecipe;
import blusunrize.immersiveengineering.api.crafting.BlueprintCraftingRecipe;
import blusunrize.immersiveengineering.api.crafting.CrusherRecipe;
import blusunrize.immersiveengineering.api.crafting.MetalPressRecipe;
import blusunrize.immersiveengineering.common.blocks.metal.BlockMetalDecoration;
import blusunrize.immersiveengineering.common.blocks.metal.BlockMetalDecoration2;
import blusunrize.immersiveengineering.common.blocks.shaped.BlockStripCurtain;
import blusunrize.immersiveengineering.common.crafting.RecipeColouring;
import blusunrize.immersiveengineering.common.crafting.RecipeJerrycan;
import blusunrize.immersiveengineering.common.crafting.RecipeShaderBags;
import blusunrize.immersiveengineering.common.util.Utils;
import blusunrize.immersiveengineering.common.util.compat.NetherOresHelper;

public class IERecipes
{

	public static void initCraftingRecipes()
	{
		//The rest comes from the canonical files. These are the vanilla recipes of newer versions that belong to our items here
		ItemStack copperBlock = new ItemStack(IEContent.blockStorage, 1, 0);
		ItemStack copperSlab = new ItemStack(IEContent.blockStorageSlabs, 1, 0);
		addTwoWayStorageRecipe(new ItemStack(Items.iron_ingot), new ItemStack(IEContent.itemMetal, 1, 21));
		addOredictRecipe(copperBlock, "III", "III", "III", 'I', "ingotCopper");
		addOredictRecipe(Utils.copyStackWithAmount(copperSlab, 6), "III", 'I', copperBlock);
		addOredictRecipe(copperBlock, "I", "I", 'I', copperSlab);
		GameRegistry.addRecipe(new RecipeShaderBags());

		// The order gives the damage values of the blueprints
		for(String category : new String[]{"bullet", "specialBullet", "components", "molds", "warning_sign", "bannerpatterns", "automatons"})
			BlueprintCraftingRecipe.addCategory(category);
	}
	public static ShapedOreRecipe addOredictRecipe(ItemStack output, Object... recipe)
	{
		ShapedOreRecipe sor = new ShapedOreRecipe(output, recipe);
		GameRegistry.addRecipe(sor);
		return sor;
	}
	public static void addShapelessOredictRecipe(ItemStack output, Object... recipe)
	{
		GameRegistry.addRecipe(new ShapelessOreRecipe(output, recipe));
	}
	public static void addTwoWayStorageRecipe(ItemStack storage, ItemStack component)
	{
		addOredictRecipe(storage, "III","III","III", 'I',component);
		addShapelessOredictRecipe(Utils.copyStackWithAmount(component,9), storage);
	}


	public static HashMap<String, ItemStack> oreOutputModifier = new HashMap<String, ItemStack>();
	public static HashMap<String, Object[]> oreOutputSecondaries = new HashMap<String, Object[]>();
	public static ArrayList<String> hammerCrushingList = new ArrayList<String>();
	public static void initCrusherRecipes()
	{
		oreOutputModifier.put("Iron", new ItemStack(IEContent.itemMetal,2,8));
		oreOutputSecondaries.put("Iron", new Object[]{new ItemStack(IEContent.itemMetal,1,14),.1f});

		oreOutputModifier.put("Gold", new ItemStack(IEContent.itemMetal,2,9));
		oreOutputSecondaries.put("Gold", new Object[]{"crystalCinnabar",.05f});

		oreOutputModifier.put("Copper", new ItemStack(IEContent.itemMetal,2,10));
		oreOutputSecondaries.put("Copper", new Object[]{new ItemStack(IEContent.itemMetal,1,9),.1f});

		oreOutputModifier.put("Aluminum", new ItemStack(IEContent.itemMetal,2,11));
		oreOutputModifier.put("Aluminium", new ItemStack(IEContent.itemMetal,2,11));

		oreOutputModifier.put("Lead", new ItemStack(IEContent.itemMetal,2,12));
		oreOutputSecondaries.put("Lead", new Object[]{new ItemStack(IEContent.itemMetal,1,13),.1f});

		oreOutputModifier.put("Silver", new ItemStack(IEContent.itemMetal,2,13));
		oreOutputSecondaries.put("Silver", new Object[]{new ItemStack(IEContent.itemMetal,1,12),.1f});

		oreOutputModifier.put("Nickel", new ItemStack(IEContent.itemMetal,2,14));
		oreOutputSecondaries.put("Nickel", new Object[]{"dustPlatinum",.1f});

		oreOutputModifier.put("Lapis", new ItemStack(Items.dye,9,4));
		oreOutputModifier.put("Diamond", new ItemStack(Items.diamond,2));
		oreOutputModifier.put("Redstone", new ItemStack(Items.redstone,6));
		oreOutputSecondaries.put("Redstone", new Object[]{"crystalCinnabar",.25f});
		oreOutputModifier.put("Emerald", new ItemStack(Items.emerald,2));
		oreOutputModifier.put("Quartz", new ItemStack(Items.quartz,3));
		oreOutputSecondaries.put("Quartz", new Object[]{"dustSulfur",.15f});
		oreOutputModifier.put("Coal", new ItemStack(Items.coal,4));

		oreOutputSecondaries.put("Platinum", new Object[]{"dustNickel",.1f});
		oreOutputSecondaries.put("Tungsten", new Object[]{"dustManganese",.1f});
		oreOutputSecondaries.put("Uranium", new Object[]{"dustLead",.1f});
		oreOutputSecondaries.put("Yellorium", new Object[]{"dustLead",.1f});
		oreOutputSecondaries.put("Plutonium", new Object[]{"dustUranium",.1f});
		Item item = GameRegistry.findItem("IC2", "itemOreIridium");
		oreOutputSecondaries.put("Osmium", new Object[]{item,.01f});
		oreOutputSecondaries.put("Iridium", new Object[]{"dustPlatium",.1f});
		oreOutputSecondaries.put("FzDarkIron", new Object[]{"dustIron",.1f});
		item = GameRegistry.findItem("Railcraft", "firestone.raw");
		if(item!=null)
			oreOutputModifier.put("Firestone", new ItemStack(item));
		oreOutputSecondaries.put("Nikolite", new Object[]{Items.diamond,.025f});

	}
	public static void postInitCrusherAndArcRecipes()
	{
		final boolean allowHammerCrushing = !Config.getBoolean("disableHammerCrushing");
		for(String name : OreDictionary.getOreNames())
			if(ApiUtils.isExistingOreName(name))
				if(name.startsWith("ore"))
				{
					String ore = name.substring("ore".length());
					ItemStack out = oreOutputModifier.get(ore);
					if(out==null)
					{
						ArrayList<ItemStack> gems = OreDictionary.getOres("gem"+ore);
						if(!gems.isEmpty())
							out = Utils.copyStackWithAmount(IEApi.getPreferredOreStack("gem"+ore), 2);
						else
						{
							ArrayList<ItemStack> dusts = OreDictionary.getOres("dust"+ore);
							if(!dusts.isEmpty())
							{
								ItemStack preferredDust = IEApi.getPreferredOreStack("dust"+ore);
								out = Utils.copyStackWithAmount(preferredDust, 2);
							}
						}
					}
					if(out!=null)
					{
						Object[] secondaries = oreOutputSecondaries.get(ore);
						Object s = secondaries!=null&&secondaries.length>1?secondaries[0]: null;
						Float f = secondaries!=null&&secondaries.length>1&&secondaries[1] instanceof Float?(Float)secondaries[1]: 0;
						addOreProcessingRecipe(out, ore, 6000, true, s, f);
						if(allowHammerCrushing&&ApiUtils.isExistingOreName("ingot"+ore)&&!hammerCrushingList.contains(ore))
						{
							addShapelessOredictRecipe(Utils.copyStackWithAmount(out, 1), name,new ItemStack(IEContent.itemHammer, 1, OreDictionary.WILDCARD_VALUE));
							hammerCrushingList.add(ore);
						}
					}
					out = arcOutputModifier.get(ore);
					if(out==null)
					{
						ArrayList<ItemStack> ingots = OreDictionary.getOres("ingot"+ore);
						if(!ingots.isEmpty())
							out = Utils.copyStackWithAmount(IEApi.getPreferredOreStack("ingot"+ore),2);
					}
					if(out!=null && !arcBlacklist.contains(ore))
						addArcOreSmelting(out, ore);
				}
				else if(name.startsWith("gem"))
				{
					String ore = name.substring("gem".length());
					ArrayList<ItemStack> dusts = OreDictionary.getOres("dust"+ore);
					if(!dusts.isEmpty())
						addCrusherRecipe(IEApi.getPreferredOreStack("dust"+ore), "gem"+ore, 6000, null,0);
				}
				else if(name.startsWith("dust"))
				{
					String ore = name.substring("dust".length());
					ItemStack out = arcOutputModifier.get(ore);
					if(out==null)
					{
						ArrayList<ItemStack> ingots = OreDictionary.getOres("ingot"+ore);
						if(!ingots.isEmpty())
							out = IEApi.getPreferredOreStack("ingot"+ore);
					}
					else
						out = Utils.copyStackWithAmount(out, out.stackSize/2);
					if(out!=null && !arcBlacklist.contains(ore) && !isArcSmeltable(name))
						addArcRecipe(out, "dust"+ore, 100,512, null);

					if(OreDictionary.doesOreNameExist("ingot"+ore))
						addCrusherRecipe(IEApi.getPreferredOreStack("dust"+ore), "ingot"+ore, 3600, null,0);
				}
				else if(name.startsWith("plate"))
				{
					String ore = name.substring("plate".length());
					if(ApiUtils.isExistingOreName("ingot"+ore))
					{
						if(!isPressable("ingot"+ore, 0))
							MetalPressRecipe.addRecipe(IEApi.getPreferredOreStack(name), "ingot"+ore, new ItemStack(IEContent.itemMold,1,0), 2400);
					}
				}
				else if(name.startsWith("gear"))
				{
					String ore = name.substring("gear".length());
					if(ApiUtils.isExistingOreName("ingot"+ore))
					{
						if(!isPressable("ingot"+ore, 1))
							MetalPressRecipe.addRecipe(IEApi.getPreferredOreStack(name), "ingot"+ore, new ItemStack(IEContent.itemMold,1,1), 2400).setInputSize(4);
					}
				}
				else if(name.startsWith("stick")||name.startsWith("rod"))
				{
					String ore = name.startsWith("stick")?name.substring("stick".length()):name.substring("rod".length());
					if(ApiUtils.isExistingOreName("ingot"+ore))
					{
						if(!isPressable("ingot"+ore, 2))
							MetalPressRecipe.addRecipe(Utils.copyStackWithAmount(IEApi.getPreferredOreStack(name),2), "ingot"+ore, new ItemStack(IEContent.itemMold,1,2), 2400);
					}
				}
		RecipeSorter.register(ImmersiveEngineering.MODID.toLowerCase()+":ShaderBags", RecipeShaderBags.class, Category.SHAPELESS, "after:forge:shapedore");
		Config.setBoolean("crushingOreRecipe", !hammerCrushingList.isEmpty());
	}

	public static CrusherRecipe addCrusherRecipe(ItemStack output, Object input, int energy, Object... secondary)
	{
		CrusherRecipe r = new CrusherRecipe(output, input, energy);
		if(r.input==null||r.output==null||isCrushable(r.input))
			return r;
		CrusherRecipe.recipeList.add(r);
		if(secondary!=null && secondary.length>0)
			r.addToSecondaryOutput(secondary);
		return r;
	}
	/** @return whether every stack of the input already has a recipe */
	private static boolean isCrushable(Object input)
	{
		if(input instanceof ItemStack)
			return CrusherRecipe.findRecipe((ItemStack)input)!=null;
		for(ItemStack stack : (List<ItemStack>)input)
			if(CrusherRecipe.findRecipe(stack)==null)
				return false;
		return true;
	}
	private static boolean isPressable(String oreName, int mold)
	{
		for(ItemStack stack : OreDictionary.getOres(oreName))
			if(MetalPressRecipe.findRecipe(new ItemStack(IEContent.itemMold,1,mold), stack, false)==null)
				return false;
		return true;
	}
	private static boolean isArcSmeltable(String oreName)
	{
		for(ItemStack stack : OreDictionary.getOres(oreName))
			if(ArcFurnaceRecipe.findRecipe(stack, new ItemStack[0])==null)
				return false;
		return true;
	}
	public static void addOreProcessingRecipe(ItemStack output, String ore, int energy, boolean ingot, Object secondary, float secChance)
	{
		if(ingot && ApiUtils.isExistingOreName("ingot"+ore))
			addCrusherRecipe(Utils.copyStackWithAmount(output, output.stackSize/2), "ingot"+ore, (int)(energy*.6f));
		if(ApiUtils.isExistingOreName("ore"+ore))
			addCrusherRecipe(output, "ore"+ore, energy, secondary,secChance);
		if(ApiUtils.isExistingOreName("oreNether"+ore))
			addCrusherRecipe(Utils.copyStackWithAmount(output, NetherOresHelper.getCrushingResult(ore)), "oreNether"+ore, energy, secondary,secChance,Blocks.netherrack,.15f);

		//YAY GregTech!
		if(ApiUtils.isExistingOreName("oreNetherrack"+ore))
			addCrusherRecipe(output, "oreNetherrack"+ore, energy, secondary,secChance, new ItemStack(Blocks.netherrack),.15f);
		if(ApiUtils.isExistingOreName("oreEndstone"+ore))
			addCrusherRecipe(output, "oreEndstone"+ore, energy, secondary,secChance, "dustEndstone",.5f);
		if(ApiUtils.isExistingOreName("oreBlackgranite"+ore))
			addCrusherRecipe(output, "oreBlackgranite"+ore, energy, secondary,secChance, "dustGraniteBlack",.5f);
		if(ApiUtils.isExistingOreName("oreRedgranite"+ore))
			addCrusherRecipe(output, "oreRedgranite"+ore, energy, secondary,secChance, "dustGraniteBlack",.5f);
	}
	public static void addOreDictCrusherRecipe(String ore, Object secondary, float chance)
	{
		if(!ApiUtils.isExistingOreName("dust"+ore))
			return;
		ItemStack dust = IEApi.getPreferredOreStack("dust"+ore);
		if(dust==null)
			return;
		if(ApiUtils.isExistingOreName("ore"+ore))
			addCrusherRecipe(Utils.copyStackWithAmount(dust, 2), "ore"+ore, 6000, secondary,chance);
		if(ApiUtils.isExistingOreName("ingot"+ore))
			addCrusherRecipe(Utils.copyStackWithAmount(dust, 1), "ingot"+ore, 3600);
		if(ApiUtils.isExistingOreName("oreNether"+ore))
			addCrusherRecipe(Utils.copyStackWithAmount(dust, NetherOresHelper.getCrushingResult(ore)), "oreNether"+ore, 6000, secondary,chance,Blocks.netherrack,.15f);

		//YAY GregTech!
		if(ApiUtils.isExistingOreName("oreNetherrack"+ore))
			addCrusherRecipe(Utils.copyStackWithAmount(dust, 2), "oreNetherrack"+ore, 6000, secondary,chance, new ItemStack(Blocks.netherrack),.15f);
		if(ApiUtils.isExistingOreName("oreEndstone"+ore))
			addCrusherRecipe(Utils.copyStackWithAmount(dust, 2), "oreEndstone"+ore, 6000, secondary,chance, "dustEndstone",.5f);
		if(ApiUtils.isExistingOreName("oreBlackgranite"+ore))
			addCrusherRecipe(Utils.copyStackWithAmount(dust, 2), "oreBlackgranite"+ore, 6000, secondary,chance, "dustGraniteBlack",.5f);
		if(ApiUtils.isExistingOreName("oreRedgranite"+ore))
			addCrusherRecipe(Utils.copyStackWithAmount(dust, 2), "oreRedgranite"+ore, 6000, secondary,chance, "dustGraniteRed",.5f);
	}
	public static CrusherRecipe addItemToOreDictCrusherRecipe(String oreName, int outSize, Object input, int energy)
	{
		if(!ApiUtils.isExistingOreName(oreName))
			return null;
		ItemStack out = IEApi.getPreferredOreStack(oreName);
		if(out==null)
			return null;
		return CrusherRecipe.addRecipe(Utils.copyStackWithAmount(out, outSize), input, energy);
	}


	public static HashMap<String, ItemStack> arcOutputModifier = new HashMap<String, ItemStack>();
	public static HashSet<String> arcBlacklist = new HashSet<String>();
	public static void initArcSmeltingRecipes()
	{
		//Vanilla+IE Ores
		arcOutputModifier.put("Iron", new ItemStack(Items.iron_ingot,2));
		arcOutputModifier.put("Gold", new ItemStack(Items.gold_ingot,2));
		arcOutputModifier.put("Copper", new ItemStack(IEContent.itemMetal,2,0));
		arcOutputModifier.put("Aluminum", new ItemStack(IEContent.itemMetal,2,1));
		arcOutputModifier.put("Aluminium", new ItemStack(IEContent.itemMetal,2,1));
		arcOutputModifier.put("Lead", new ItemStack(IEContent.itemMetal,2,2));
		arcOutputModifier.put("Silver", new ItemStack(IEContent.itemMetal,2,3));
		arcOutputModifier.put("Nickel", new ItemStack(IEContent.itemMetal,2,4));
		//Alloys of other mods
		addOreDictAlloyingRecipe("ingotBlueAlloy",1, "Silver", 100,512, "dustNikolite","dustNikolite","dustNikolite","dustNikolite");
		addOreDictAlloyingRecipe("ingotRedAlloy",1, "Copper", 100,512, "dustRedstone","dustRedstone","dustRedstone","dustRedstone");

	}

	public static ArcFurnaceRecipe addArcRecipe(ItemStack output, Object input, int time, int energyPerTick, ItemStack slag, Object... additives)
	{
		return ArcFurnaceRecipe.addRecipe(output, input, slag, time, energyPerTick, additives);
	}
	public static void addArcOreSmelting(ItemStack output, String ore)
	{
		if(ApiUtils.isExistingOreName("ore"+ore)&&!isArcSmeltable("ore"+ore))
			addArcRecipe(output, "ore"+ore, 200,512, new ItemStack(IEContent.itemMaterial,1,13));
		if(ApiUtils.isExistingOreName("oreNether"+ore))
			addArcRecipe(Utils.copyStackWithAmount(output, NetherOresHelper.getCrushingResult(ore)), "oreNether"+ore, 200,512, new ItemStack(IEContent.itemMaterial,1,13));

		//YAY GregTech!
		if(ApiUtils.isExistingOreName("oreNetherrack"+ore))
			addArcRecipe(output, "oreNetherrack"+ore, 200,512, new ItemStack(IEContent.itemMaterial,1,13));
		if(ApiUtils.isExistingOreName("oreEndstone"+ore))
			addArcRecipe(output, "oreEndstone"+ore, 200,512, new ItemStack(IEContent.itemMaterial,1,13));
		if(ApiUtils.isExistingOreName("oreBlackgranite"+ore))
			addArcRecipe(output, "oreBlackgranite"+ore, 200,512, new ItemStack(IEContent.itemMaterial,1,13));
		if(ApiUtils.isExistingOreName("oreRedgranite"+ore))
			addArcRecipe(output, "oreRedgranite"+ore, 200,512, new ItemStack(IEContent.itemMaterial,1,13));
	}
	public static void addOreDictAlloyingRecipe(String outName, int outSize, String inputName, int time, int energyPerTick, Object... additives)
	{
		if(!ApiUtils.isExistingOreName(outName))
			return;
		ItemStack out = IEApi.getPreferredOreStack(outName);
		if(out==null)
			return;
		addOreDictAlloyingRecipe(Utils.copyStackWithAmount(out, outSize), inputName, time,energyPerTick, additives);
	}
	public static void addOreDictAlloyingRecipe(ItemStack out, String inputName, int time, int energyPerTick, Object... additives)
	{
		if(ApiUtils.isExistingOreName("ingot"+inputName))
			ArcFurnaceRecipe.addRecipe(out, "ingot"+inputName, null, time, energyPerTick, additives);
		if(ApiUtils.isExistingOreName("dust"+inputName))
			ArcFurnaceRecipe.addRecipe(out, "dust"+inputName, null, time, energyPerTick, additives);
	}
}
