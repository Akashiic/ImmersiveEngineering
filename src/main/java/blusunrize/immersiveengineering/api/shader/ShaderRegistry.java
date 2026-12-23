package blusunrize.immersiveengineering.api.shader;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.function.Supplier;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import blusunrize.immersiveengineering.api.crafting.IngredientStack;
import blusunrize.immersiveengineering.api.shader.impl.ShaderCaseBalloon;
import blusunrize.immersiveengineering.api.shader.impl.ShaderCaseBanner;
import blusunrize.immersiveengineering.api.shader.impl.ShaderCaseBuzzsaw;
import blusunrize.immersiveengineering.api.shader.impl.ShaderCaseChemthrower;
import blusunrize.immersiveengineering.api.shader.impl.ShaderCaseDrill;
import blusunrize.immersiveengineering.api.shader.impl.ShaderCaseItem;
import blusunrize.immersiveengineering.api.shader.impl.ShaderCaseMinecart;
import blusunrize.immersiveengineering.api.shader.impl.ShaderCaseRailgun;
import blusunrize.immersiveengineering.api.shader.impl.ShaderCaseRevolver;
import blusunrize.immersiveengineering.api.shader.impl.ShaderCaseShield;

public class ShaderRegistry
{
	/** A map of shader name to ShaderRegistryEntry, which contains ShaderCases, rarity, weight and loot specifics */
	public static Map<ResourceLocation, ShaderRegistryEntry> shaderRegistry = new LinkedHashMap<>();
	/** A list of shader names that can generate in chests/crates. Names are added multiple times depending on their weight */
	public static List<ResourceLocation> chestLootShaders = new ArrayList<>();

	/** A map of EnumRarities to weight for grab bag distribution */
	public static Map<EnumRarity, Integer> rarityWeightMap = new HashMap<>();
	static
	{
		rarityWeightMap.put(EnumRarity.common, 9);
		rarityWeightMap.put(EnumRarity.uncommon, 7);
		rarityWeightMap.put(EnumRarity.rare, 5);
		rarityWeightMap.put(EnumRarity.epic, 3);
	}
	/** A list of EnumRarities sorted by their weight */
	public static List<EnumRarity> sortedRarityMap = new ArrayList<>();

	/** A map of players to received shaders. Saved with worlddata. Designed to prioritize shaders the player has not yet received */
	public static Multimap<UUID, ResourceLocation> receivedShaders = ArrayListMultimap.create();
	/** The map of EnumRarities to the total weight of all shaders of that rarity or rarer */
	public static Map<EnumRarity, Integer> totalWeight = new HashMap<>();
	/** The total weight in relation to the player. This takes into account shaders the player has gotten, which then result in less weight */
	public static Map<UUID, Map<EnumRarity, Integer>> playerTotalWeight = new HashMap<>();

	/** What the replication of a shader costs, times ten minus the weight of its rarity */
	public static String defaultReplicationCost = "dustSilver";
	/** Bounds that all layers with a texture get, see {@link ShaderLayer#setTextureBounds} */
	public static Map<ResourceLocation, double[]> defaultLayerBounds = new HashMap<>();

	/** Set by IE */
	public static Item itemShader;
	public static Item itemShaderBag;
	/** Items that the manual shows with each shader */
	public static List<ItemStack> itemExamples = new ArrayList<>();

	public static ShaderCase getShader(ResourceLocation name, ResourceLocation shaderType)
	{
		ShaderRegistryEntry entry = shaderRegistry.get(name);
		return entry==null?null: entry.getCase(shaderType);
	}

	/**
	 * Registers a shader for everything that IE has
	 *
	 * @param overlayType       the number of the pattern in the secondary colour
	 * @param additionalTexture the end of the names of the textures of one more layer, a whole name with ':', or null
	 * @param loot              whether crates in villages can hold it
	 * @param bags              whether shader bags can hold it
	 */
	public static ShaderRegistryEntry registerShader(ResourceLocation name, String overlayType, EnumRarity rarity, int colourPrimary, int colourSecondary, int colourBackground, int colourBlade, String additionalTexture, int colourAdditional, boolean loot, boolean bags)
	{
		registerShaderCase(name, new ShaderCaseItem(new ShaderLayer(ieLoc("item/shader_0"), colourBackground),
				new ShaderLayer(ieLoc("item/shader_1"), colourPrimary), new ShaderLayer(ieLoc("item/shader_2"), colourSecondary)), rarity);

		List<ShaderLayer> revolver = new ArrayList<>();
		String folder = "item/revolvers/shaders/revolver_";
		revolver.add(new ShaderLayer(ieLoc(folder+"grip"), colourBackground));
		revolver.add(new ShaderLayer(ieLoc(folder+"0"), colourPrimary));
		revolver.add(new ShaderLayer(ieLoc(folder+"0"), colourBlade));
		revolver.add(new ShaderLayer(ieLoc(folder+"1_"+overlayType), colourSecondary));
		addAdditional(revolver, folder, additionalTexture, colourAdditional);
		revolver.add(new ShaderLayer(ieLoc(folder+"uncoloured"), 0xffffffff));
		registerShaderCase(name, new ShaderCaseRevolver(revolver), rarity);

		registerShaderCase(name, new ShaderCaseChemthrower(getToolLayers("chemthrower", overlayType, colourBackground, colourPrimary, colourSecondary, additionalTexture, colourAdditional)), rarity);
		registerShaderCase(name, new ShaderCaseRailgun(getToolLayers("railgun", overlayType, colourBackground, colourPrimary, colourSecondary, additionalTexture, colourAdditional)), rarity);
		//The head and the blades keep their own texture
		List<ShaderLayer> drill = getToolLayers("drill_diesel", overlayType, colourBackground, colourPrimary, colourSecondary, additionalTexture, colourAdditional);
		drill.add(new ShaderLayer(null, 0xffffffff));
		registerShaderCase(name, new ShaderCaseDrill(drill), rarity);
		List<ShaderLayer> buzzsaw = getToolLayers("buzzsaw_diesel", overlayType, colourBackground, colourPrimary, colourSecondary, additionalTexture, colourAdditional);
		buzzsaw.add(new ShaderLayer(null, 0xffffffff));
		registerShaderCase(name, new ShaderCaseBuzzsaw(buzzsaw), rarity);

		registerShaderCase(name, new ShaderCaseShield(getLayers("item/shaders/shield_", "", overlayType, colourPrimary, colourSecondary, additionalTexture, colourAdditional)), rarity);
		registerShaderCase(name, new ShaderCaseBalloon(getLayers("shaders/balloon_", "", overlayType, colourPrimary, colourSecondary, additionalTexture, colourAdditional)), rarity);
		registerShaderCase(name, new ShaderCaseBanner(getLayers("shaders/banner_", "", overlayType, colourPrimary, colourSecondary, additionalTexture, colourAdditional)), rarity);

		ShaderCaseMinecart minecart = registerShaderCase(name, new ShaderCaseMinecart(getLayers("textures/models/shaders/minecart_", ".png", overlayType, colourPrimary, colourSecondary, additionalTexture, colourAdditional)), rarity);
		if(overlayType.equals("1")||overlayType.equals("2")||overlayType.equals("7"))
			minecart.renderSides[1][1] = minecart.renderSides[1][2] = false;
		if(additionalTexture!=null)
			minecart.renderSides[2][1] = minecart.renderSides[2][2] = false;

		for(IShaderRegistryMethod method : shaderRegistrationMethods)
			method.apply(name, overlayType, rarity, colourBackground, colourPrimary, colourSecondary, colourBlade, additionalTexture, colourAdditional);
		return shaderRegistry.get(name).setCrateLoot(loot).setBagLoot(bags)
				.setReplicationCost(() -> new IngredientStack(defaultReplicationCost, 10-rarityWeightMap.get(rarity)));
	}
	private static List<ShaderLayer> getToolLayers(String tool, String overlayType, int colourGrip, int colourPrimary, int colourSecondary, String additionalTexture, int colourAdditional)
	{
		List<ShaderLayer> layers = getLayers("item/shaders/"+tool+"_", "", overlayType, colourPrimary, colourSecondary, additionalTexture, colourAdditional);
		layers.add(0, new ShaderLayer(ieLoc("item/shaders/"+tool+"_0"), colourGrip));
		return layers;
	}
	private static List<ShaderLayer> getLayers(String start, String end, String overlayType, int colourPrimary, int colourSecondary, String additionalTexture, int colourAdditional)
	{
		List<ShaderLayer> layers = new ArrayList<>();
		layers.add(new ShaderLayer(ieLoc(start+"0"+end), colourPrimary));
		layers.add(new ShaderLayer(ieLoc(start+"1_"+overlayType+end), colourSecondary));
		addAdditional(layers, start, additionalTexture==null?null: additionalTexture+end, colourAdditional);
		layers.add(new ShaderLayer(ieLoc(start+"uncoloured"+end), 0xffffffff));
		return layers;
	}
	private static void addAdditional(List<ShaderLayer> layers, String start, String texture, int colour)
	{
		if(texture!=null)
			layers.add(new ShaderLayer(texture.indexOf(':') >= 0?new ResourceLocation(texture): ieLoc(start+texture), colour));
	}
	private static ResourceLocation ieLoc(String path)
	{
		return new ResourceLocation("immersiveengineering", path);
	}

	public static <T extends ShaderCase> T registerShaderCase(ResourceLocation name, T shader, EnumRarity rarity)
	{
		if(!shaderRegistry.containsKey(name))
			shaderRegistry.put(name, new ShaderRegistryEntry(name, rarity, shader));
		else
			shaderRegistry.get(name).addCase(shader);
		return shader;
	}

	/** Called for every shader that {@link #registerShader} makes, so that other mods can add their own cases */
	public static Set<IShaderRegistryMethod> shaderRegistrationMethods = new HashSet<>();
	public static void addRegistrationMethod(IShaderRegistryMethod method)
	{
		shaderRegistrationMethods.add(method);
	}
	public interface IShaderRegistryMethod
	{
		ShaderCase apply(ResourceLocation name, String overlayType, EnumRarity rarity, int colourBackground, int colourPrimary, int colourSecondary, int colourBlade, String additionalTexture, int colourAdditional);
	}

	public static void compileWeight()
	{
		totalWeight.clear();
		chestLootShaders.clear();
		addWeights(totalWeight, new HashSet<>());
		for(ShaderRegistryEntry entry : shaderRegistry.values())
			if(entry.getIsCrateLoot())
				for(int i = 0; i < entry.getWeight(); i++)
					chestLootShaders.add(entry.getName());

		sortedRarityMap.clear();
		sortedRarityMap.addAll(rarityWeightMap.keySet());
		sortedRarityMap.sort((rarity0, rarity1) -> Integer.compare(rarityWeightMap.get(rarity0), rarityWeightMap.get(rarity1)));
	}
	/** @param received shaders that have only the least weight */
	private static void addWeights(Map<EnumRarity, Integer> weights, Collection<ResourceLocation> received)
	{
		for(ShaderRegistryEntry entry : shaderRegistry.values())
			if(entry.getIsBagLoot())
				for(EnumRarity bag : rarityWeightMap.keySet())
					if(entry.isInBag(bag))
						weights.merge(bag, received.contains(entry.getName())?1: entry.getWeight(), Integer::sum);
	}
	public static void recalculatePlayerTotalWeight(UUID player)
	{
		Map<EnumRarity, Integer> weights = new HashMap<>();
		addWeights(weights, receivedShaders.get(player));
		playerTotalWeight.put(player, weights);
	}
	public static void markShaderReceived(UUID player, ResourceLocation shader)
	{
		if(!receivedShaders.get(player).contains(shader))
		{
			receivedShaders.put(player, shader);
			recalculatePlayerTotalWeight(player);
		}
	}
	/** @return a shader from a bag, or null if there are none for the rarity */
	public static ResourceLocation getRandomShader(UUID player, Random rand, EnumRarity minRarity, boolean addToReceived)
	{
		Integer total = playerTotalWeight.getOrDefault(player, totalWeight).get(minRarity);
		int weight = total==null||total < 1?0: 1+rand.nextInt(total);
		for(ShaderRegistryEntry entry : shaderRegistry.values())
			if(entry.getIsBagLoot()&&entry.isInBag(minRarity))
			{
				weight -= receivedShaders.get(player).contains(entry.getName())?1: entry.getWeight();
				if(weight <= 0)
				{
					if(addToReceived)
						markShaderReceived(player, entry.getName());
					return entry.getName();
				}
			}
		return null;
	}
	public static ItemStack makeShaderStack(ResourceLocation name)
	{
		return makeStack(itemShader, "shader_name", name.toString());
	}
	public static ItemStack makeShaderBag(EnumRarity rarity)
	{
		return makeStack(itemShaderBag, "rarity", rarity.toString());
	}
	private static ItemStack makeStack(Item item, String key, String value)
	{
		ItemStack stack = new ItemStack(item);
		stack.setTagCompound(new NBTTagCompound());
		stack.getTagCompound().setString(key, value);
		return stack;
	}

	/** @return the shader that an item wears, or null */
	public static ShaderRegistryEntry getStoredShader(ItemStack stack)
	{
		if(stack==null||!(stack.getItem() instanceof IShaderEquipableItem))
			return null;
		ResourceLocation name = ((IShaderEquipableItem)stack.getItem()).getShader(stack);
		return name==null?null: shaderRegistry.get(name);
	}
	/** @return how the shader of an item looks, or null */
	public static ShaderCase getStoredCase(ItemStack stack)
	{
		ShaderRegistryEntry entry = getStoredShader(stack);
		return entry==null?null: entry.getCase(((IShaderEquipableItem)stack.getItem()).getShaderType());
	}

	public static EnumRarity getLowerRarity(EnumRarity rarity)
	{
		int idx = sortedRarityMap.indexOf(rarity);
		int weight = rarityWeightMap.get(rarity);
		for(int next=idx+1; next<sortedRarityMap.size(); next++)
			if(rarityWeightMap.get(sortedRarityMap.get(next))>weight)
				return sortedRarityMap.get(next);
		return null;
	}
	public static ArrayList<EnumRarity> getAllLowerRarities(EnumRarity rarity)
	{
		ArrayList<EnumRarity> list = new ArrayList<EnumRarity>();
		int idx = sortedRarityMap.indexOf(rarity);
		int weight = rarityWeightMap.get(rarity);
		for(int next=idx+1; next<sortedRarityMap.size(); next++)
			if(rarityWeightMap.get(sortedRarityMap.get(next))>weight)
				list.add(sortedRarityMap.get(next));
		return list;
	}
	public static ArrayList<EnumRarity> getHigherRarities(EnumRarity rarity)
	{
		ArrayList<EnumRarity> list = new ArrayList<EnumRarity>();
		int idx = sortedRarityMap.indexOf(rarity);
		if(idx<=0)
			return list;
		int next=idx-1;
		int weight = rarityWeightMap.get(rarity);
		int lowerWeight = -1;
		for(; next>=0; next--)
		{
			EnumRarity r = sortedRarityMap.get(next);
			int rWeight = rarityWeightMap.get(r);
			if(rWeight<weight && (lowerWeight==-1 || rWeight>=lowerWeight))
			{
				list.add(r);
				lowerWeight = rWeight;
			}
		}
		return list;
	}
	public static ArrayList<EnumRarity> getAllHigherRarities(EnumRarity rarity)
	{
		ArrayList<EnumRarity> list = new ArrayList<EnumRarity>();
		int idx = sortedRarityMap.indexOf(rarity);
		if(idx<=0)
			return list;
		int next=idx-1;
		int weight = rarityWeightMap.get(rarity);
		for(; next>=0; next--)
		{
			EnumRarity r = sortedRarityMap.get(next);
			int rWeight = rarityWeightMap.get(r);
			if(rWeight<weight)
				list.add(r);
		}
		return list;
	}

	public static class ShaderRegistryEntry
	{
		private static final IShaderEffectFunction NO_EFFECT = (world, item, shaderType, pos, dir, scale) -> {
		};

		public ResourceLocation name;
		public Map<ResourceLocation, ShaderCase> cases = new LinkedHashMap<>();
		public EnumRarity rarity;
		public int weight;
		public boolean isCrateLoot;
		public boolean isBagLoot;
		public boolean isInLowerBags = true;
		/** For the manual, each can be null */
		public String infoSet;
		public String infoReference;
		public String infoDetails;
		public Supplier<IngredientStack> replicationCost;
		public IShaderEffectFunction effectFunction = NO_EFFECT;

		public ShaderRegistryEntry(ResourceLocation name, EnumRarity rarity, Collection<ShaderCase> cases)
		{
			this.name = name;
			this.rarity = rarity;
			this.weight = rarityWeightMap.get(rarity);
			for(ShaderCase shaderCase : cases)
				addCase(shaderCase);
		}
		public ShaderRegistryEntry(ResourceLocation name, EnumRarity rarity, ShaderCase... cases)
		{
			this(name, rarity, Arrays.asList(cases));
		}

		public ShaderRegistryEntry addCase(ResourceLocation type, ShaderCase shaderCase)
		{
			cases.put(type, shaderCase);
			return this;
		}
		public ShaderRegistryEntry addCase(ShaderCase shaderCase)
		{
			return addCase(shaderCase.getShaderType(), shaderCase);
		}
		public ShaderCase getCase(ResourceLocation type)
		{
			return cases.get(type);
		}
		public List<ShaderCase> getCases()
		{
			return new ArrayList<>(cases.values());
		}

		public ResourceLocation getName()
		{
			return name;
		}
		public EnumRarity getRarity()
		{
			return rarity;
		}
		public ShaderRegistryEntry setWeight(int weight)
		{
			this.weight = weight;
			return this;
		}
		public int getWeight()
		{
			return weight;
		}
		public ShaderRegistryEntry setCrateLoot(boolean b)
		{
			isCrateLoot = b;
			return this;
		}
		public boolean getIsCrateLoot()
		{
			return isCrateLoot;
		}
		public ShaderRegistryEntry setBagLoot(boolean b)
		{
			isBagLoot = b;
			return this;
		}
		public boolean getIsBagLoot()
		{
			return isBagLoot;
		}
		public ShaderRegistryEntry setInLowerBags(boolean b)
		{
			isInLowerBags = b;
			return this;
		}
		public boolean getIsInLowerBags()
		{
			return isInLowerBags;
		}
		boolean isInBag(EnumRarity bag)
		{
			int bagWeight = rarityWeightMap.get(bag), ownWeight = rarityWeightMap.get(rarity);
			return isInLowerBags?bagWeight >= ownWeight: bagWeight==ownWeight;
		}

		public ShaderRegistryEntry setInfo(String set, String reference, String details)
		{
			infoSet = set;
			infoReference = reference;
			infoDetails = details;
			return this;
		}
		public ShaderRegistryEntry setReplicationCost(Supplier<IngredientStack> replicationCost)
		{
			this.replicationCost = replicationCost;
			return this;
		}
		public ShaderRegistryEntry setEffectFunction(IShaderEffectFunction effectFunction)
		{
			this.effectFunction = effectFunction;
			return this;
		}
		public IShaderEffectFunction getEffectFunction()
		{
			return effectFunction;
		}
	}
}
