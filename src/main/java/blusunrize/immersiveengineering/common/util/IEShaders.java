package blusunrize.immersiveengineering.common.util;

import java.util.function.Function;

import blusunrize.immersiveengineering.api.shader.DynamicShaderLayer;
import blusunrize.immersiveengineering.api.shader.ShaderCase;
import blusunrize.immersiveengineering.api.shader.ShaderLayer;
import blusunrize.immersiveengineering.api.shader.ShaderRegistry;
import blusunrize.immersiveengineering.api.shader.ShaderRegistry.ShaderRegistryEntry;
import blusunrize.immersiveengineering.api.shader.impl.ShaderCaseBalloon;
import blusunrize.immersiveengineering.api.shader.impl.ShaderCaseBanner;
import blusunrize.immersiveengineering.api.shader.impl.ShaderCaseBuzzsaw;
import blusunrize.immersiveengineering.api.shader.impl.ShaderCaseChemthrower;
import blusunrize.immersiveengineering.api.shader.impl.ShaderCaseDrill;
import blusunrize.immersiveengineering.api.shader.impl.ShaderCaseMinecart;
import blusunrize.immersiveengineering.api.shader.impl.ShaderCaseRailgun;
import blusunrize.immersiveengineering.api.shader.impl.ShaderCaseRevolver;
import blusunrize.immersiveengineering.api.shader.impl.ShaderCaseShield;
import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.common.util.network.MessageFractal;
import net.minecraft.block.Block;
import net.minecraft.item.EnumRarity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraftforge.common.util.EnumHelper;

/** The shaders of IE itself */
public class IEShaders
{
	public static final EnumRarity RARITY_MASTERWORK = EnumHelper.addRarity("IMMERSIVEENGINEERING_MASTERWORK", EnumChatFormatting.GOLD, "Masterwork");
	static
	{
		ShaderRegistry.rarityWeightMap.put(RARITY_MASTERWORK, 1);
		//These textures only hold the part of the sheet that they colour
		setDefaultTextureBounds(ieLoc("item/revolvers/shaders/revolver_whitestripe"), 0, .75, .25, 1);
		setDefaultTextureBounds(ieLoc("item/shaders/drill_diesel_whitestripe"), 0, 17/64d, .5, 42/64d);
	}

	public static final ShaderRegistryEntry ROSEQUARTZ = addShader("rosequartz", 0, EnumRarity.common, 0xff412323, 0xffe6b4b4, 0xfff0cdcd, 0xffe6b4b4).setInfo(null, null, "rosequartz");
	public static final ShaderRegistryEntry ARGO = addShader("argo", 2, EnumRarity.common, 0xff2d2d2d, 0xffdcdcdc, 0xffdc7823, 0xffc8c8c8).setInfo(null, null, "argo");
	public static final ShaderRegistryEntry SUNSTRIKE = addShader("sunstrike", 5, EnumRarity.rare, 0xff737373, 0xffcd6900, 0xb9d73a00, 0xb9d73a00).setInfo(null, null, "sunstrike");
	public static final ShaderRegistryEntry LOCUS = addShader("locus", 2, EnumRarity.common, 0xff0a0a0a, 0xff4a4a4a, 0xff84964c, 0xff4a4a4a).setInfo("Mercenaries", "Red vs Blue", "locus");
	public static final ShaderRegistryEntry FELIX = addShader("felix", 1, EnumRarity.common, 0xff0a0a0a, 0xff4a4a4a, 0xfff08803, 0xff4a4a4a).setInfo("Mercenaries", "Red vs Blue", "felix");
	public static final ShaderRegistryEntry SHARKFACE = addShader("sharkface", 2, EnumRarity.uncommon, 0xff0a0a0a, 0xff4a4a4a, 0xff910008, 0xff4a4a4a, "shark", true, 0xffffffff).setInfo("Mercenaries", "Red vs Blue", "sharkface");
	public static final ShaderRegistryEntry DRAGONSBREATH = addShader("dragonsbreath", 1, EnumRarity.uncommon, 0xff191919, 0xff333f2b, 0xff8a8a8a, 0xff8a8a8a, "shark", true, 0xffffffff).setInfo(null, "Destiny", "dragonsbreath");
	public static final ShaderRegistryEntry HAWK = addShader("hawk", 3, EnumRarity.common, 0xff67636b, 0xfff4eeeb, 0xff2d2d2d, 0xfff4eeeb).setInfo(null, "Destiny", "hawk");
	public static final ShaderRegistryEntry EYAS = addShader("eyas", 3, EnumRarity.common, 0xff52534e, 0xff7a2a08, 0xff2d2d2d, 0xfff4eeeb).setInfo(null, "Destiny", "eyas");
	public static final ShaderRegistryEntry MAGNUM = addShader("magnum", 1, EnumRarity.common, 0xff56382c, 0xffdcdcdc, 0xffa0a0a0, 0xffdcdcdc).setInfo(null, null, "magnum");
	public static final ShaderRegistryEntry FOX = addShader("fox", 2, EnumRarity.uncommon, 0xff2d2d2d, 0xffd47e31, 0xffeaeaea, 0xffeaeaea).setInfo(null, null, "fox");
	public static final ShaderRegistryEntry VAULTTEC = addShader("vaulttec", 0, EnumRarity.common, 0xff56382c, 0xff1a4785, 0xffc0aa50, 0xffaaaaaa).setInfo(null, "Fallout", "vaulttec");
	public static final ShaderRegistryEntry SPONSOR = addShader("sponsor", 0, EnumRarity.epic, 0xff191919, 0xfff71b24, 0xffffffff, 0xffaaaaaa, "sponsor", false, 0xffffffff).setInfo(null, "Fallout", "sponsor");
	public static final ShaderRegistryEntry LUSUSNATURAE = addShader("lususnaturae", 0, EnumRarity.epic, 0xff141919, 0xff141919, 0xffadb4bf, 0xffadb4bf).setInfo(null, "RWBY", "lususnaturae");
	public static final ShaderRegistryEntry IKELOS = addShader("ikelos", 2, RARITY_MASTERWORK, 0xff74665d, 0xff424348, 0xff424348, 0xff313131).setInfo(null, "Destiny", "ikelos");
	public static final ShaderRegistryEntry MASSFUSION = addShader("massfusion", 3, EnumRarity.rare, 0xff6e5a37, 0xff394730, 0xff545454, 0xffaaaaaa, "fusion", true, 0xffffffff).setInfo(null, "Fallout", "massfusion");
	public static final ShaderRegistryEntry STORMFLOWER = addShader("stormflower", 1, EnumRarity.common, 0xff273427, 0xff286f30, 0xff4b9255, 0xff286f30).setInfo(null, "RWBY", "stormflower");
	public static final ShaderRegistryEntry MILO = addShader("milo", 2, EnumRarity.uncommon, 0xff3b1b10, 0xff670004, 0xffce7e10, 0xff670004).setInfo(null, "RWBY", "milo");
	public static final ShaderRegistryEntry TRIDENT = addShader("trident", 2, EnumRarity.uncommon, 0xff515151, 0xffa8a8a8, 0xff29d3ff, 0xffafafaf).setInfo(null, "RWBY", "trident");
	public static final ShaderRegistryEntry CHLORIS = addShader("chloris", 4, EnumRarity.rare, 0xff38322a, 0xff38322a, 0xff88fabe, 0xffc8c8c8).setInfo(null, "RWBY", "chloris");
	public static final ShaderRegistryEntry CRESCENTROSE = addShader("crescentrose", 2, EnumRarity.common, 0xff141414, 0xff910008, 0xff080808, 0xffa4a4a4).setInfo(null, "RWBY", "crescentrose");
	public static final ShaderRegistryEntry QROW = addShader("qrow", 2, EnumRarity.uncommon, 0xff6d1c11, 0xffd8d7d0, 0xff313640, 0xff730008).setInfo(null, "RWBY", "qrow");
	public static final ShaderRegistryEntry VANGUARD = addShader("vanguard", 3, EnumRarity.uncommon, 0xff373737, 0xff131b42, 0xffb86c14, 0xffdcdcdc).setInfo(null, "Destiny", "vanguard");
	public static final ShaderRegistryEntry REGAL = addShader("regal", 4, EnumRarity.uncommon, 0xffd8d4d1, 0xff431c1d, 0xffd8d4d1, 0xffd8d4d1).setInfo(null, "Destiny", "regal");
	public static final ShaderRegistryEntry HARROWED = addShader("harrowed", 4, EnumRarity.rare, 0xff161321, 0xff431c1d, 0xff161321, 0xff161321).setInfo(null, "Destiny", "harrowed");
	public static final ShaderRegistryEntry TAKEN = addShader("taken", 5, EnumRarity.epic, 0xff111c26, 0xff111c26, 0xffbad7dd, 0xff111c26, null, false, 0xffffffff).setInfo(null, "Destiny", "taken");
	public static final ShaderRegistryEntry ANGELSTHESIS = addShader("angelsthesis", 2, EnumRarity.epic, 0xff1e1e1e, 0xff754697, 0xff77b93d, 0xff505050, null, false, 0xffffffff).setInfo("Mecha", "Neon Genesis Evangelion", "angelsthesis");
	public static final ShaderRegistryEntry SUTHERLAND = addShader("sutherland", 0, EnumRarity.rare, 0xff44404f, 0xff6b5eae, 0xff702739, 0xff44404f, "whitestripe", true, 0xff702034).setInfo("Mecha", "Code Geass", "sutherland");
	public static final ShaderRegistryEntry EXIA = addShader("exia", 8, EnumRarity.rare, 0xffb2220c, 0xff5571d2, 0xffece7e1, 0xffc0fdc7, "whitestripe", true, 0xffc09032).setInfo("Mecha", "Gundam 00", "exia");
	public static final ShaderRegistryEntry CRIMSONLOTUS = addShader("crimsonlotus", 3, RARITY_MASTERWORK, 0xffd83239, 0xffd83239, 0xff4e4f53, 0xff2ff177, "whitestripe", true, 0xfff4b951).setInfo("Mecha", "Gurren Lagann", "crimsonlotus");
	public static final ShaderRegistryEntry DOMINATOR = addShader("dominator", 1, EnumRarity.uncommon, 0xff4c311f, 0xff2a2c36, 0xff5bfffb, 0xff2a2c36, "1_3", true, 0xff2a2c36).setInfo(null, "Psycho-Pass", "dominator");
	public static final ShaderRegistryEntry WARBIRD = addShader("warbird", 7, EnumRarity.uncommon, 0xff313640, 0xffd8d7d0, 0xffebac00, 0xffd8d7d0).setInfo(null, null, "warbird");
	public static final ShaderRegistryEntry MATRIX = addShader("matrix", 7, EnumRarity.rare, 0xff053f3c, 0xffe1e1ff, 0xffd4ffff, 0xffffffff, "pipes", true, 0xff84ddd8).setInfo(null, null, "matrix");
	public static final ShaderRegistryEntry TWILI = addShader("twili", 5, EnumRarity.epic, 0xff555d70, 0xff1a1e2b, 0xff222739, 0xff1db58e, "circuit", false, 0xff1db58e).setInfo(null, "The Legend of Zelda: Twilight Princess", "twili");
	public static final ShaderRegistryEntry USURPER = addShader("usurper", 3, EnumRarity.epic, 0xff3e1e1e, 0xff5c6156, 0xff111010, 0xff737a6c, "circuit", false, 0xffca2f38).setInfo(null, "The Legend of Zelda: Twilight Princess", "usurper");
	public static final ShaderRegistryEntry ANCIENT = addShader("ancient", 6, RARITY_MASTERWORK, 0xff9c3a2d, 0xff514848, 0xfff6ae4a, 0xff80fcf2).setInfo(null, "The Legend of Zelda: Breath of the Wild", "ancient");
	public static final ShaderRegistryEntry GLACIS = addShader("glacis", 6, EnumRarity.rare, 0xff499bc2, 0x3376d0f9, 0x33bdfffd, 0x33bdfffd).setInfo(null, null, "glacis");
	public static final ShaderRegistryEntry PHOENIX = addShader("phoenix", 5, EnumRarity.rare, 0xff750000, 0xffd00000, 0xffff7f00, 0xffff7f00).setInfo(null, null, "phoenix");
	public static final ShaderRegistryEntry RADIANT = addShader("radiant", 3, EnumRarity.uncommon, 0xffa36eab, 0xfff8dbbc, 0xffc79ab1, 0xffd8d8e3, "pipes", true, 0xfff1c91e).setInfo(null, "Kingdom Hearts", "radiant");
	public static final ShaderRegistryEntry HOLLOW = addShader("hollow", 4, EnumRarity.uncommon, 0xff542d1c, 0xffeec5e5, 0xffcc8980, 0xffc4a1aa, "pipes", true, 0xffc49838).setInfo(null, "Kingdom Hearts", "hollow");
	public static final ShaderRegistryEntry MICROSHARK = addShader("microshark", 8, EnumRarity.rare, 0xff775054, 0xfff7f6cf, 0xff936267, 0xff936267, "shark", true, 0xffffffff).setInfo(null, "Terraria", "microshark");
	public static final ShaderRegistryEntry N7 = addShader("n7", 2, EnumRarity.epic, 0xff13171b, 0xff524d4a, 0xffe01919, 0xff8a8684, "whitestripe", false, 0xffffffff).setInfo(null, "Mass Effect", "n7");
	public static final ShaderRegistryEntry NORMANDY = addShader("normandy", 8, EnumRarity.rare, 0xffffffff, 0xff1a1a1a, 0xffffffff, 0xffffffff, "whitestripe", true, 0xff35447e).setInfo(null, "Mass Effect", "normandy");
	public static final ShaderRegistryEntry OMNITOOL = addShader("omnitool", 2, EnumRarity.rare, 0x40ff952c, 0x30ff952c, 0x40ff952c, 0x20ff952c).setInfo(null, "Mass Effect", "omnitool");
	public static final ShaderRegistryEntry KINDLED = addShader("kindled", 5, EnumRarity.epic, 0xff2b160b, 0xff3a3a3a, 0x80bf541f, 0xff4f4f4f).setInfo(null, "Dark Souls", "kindled");
	public static final ShaderRegistryEntry DARKFIRE = addShader("darkfire", 5, EnumRarity.epic, 0xff1e131b, 0xff211633, 0xff330812, 0xff412965).setInfo(null, "Kingdom Hearts", "darkfire");
	public static final ShaderRegistryEntry ERRUPTION = addShader("erruption", 5, EnumRarity.rare, 0xff2b160b, 0xff58432f, 0x80bf301f, 0xff58432f).setInfo(null, null, "erruption");
	public static final ShaderRegistryEntry WAAAGH = addShader("waaagh", 5, EnumRarity.rare, 0xff0f0f0f, 0xffdea712, 0xffc15b09, 0xff2f2f2f, "1_7", true, 0xff2f2f2f).setInfo(null, "Warhammer 40k", "waaagh");
	public static final ShaderRegistryEntry ASTARTES = addShader("astartes", 3, EnumRarity.rare, 0xff212429, 0xff8e3334, 0xff7b7e87, 0xff7b7e87).setInfo(null, "Warhammer 40k", "astartes");
	public static final ShaderRegistryEntry NETHERFORGED = addShader("netherforged", 0, EnumRarity.epic, 0xff575046, 0xff323c2c, 0x80bf541f, 0xff4f4f4f).setInfo(null, null, "netherforged");
	public static final ShaderRegistryEntry TRANSPRIDE = addShader("transpride", 2, EnumRarity.epic, 0xfff5abb9, 0xff5bcffa, 0xfff5abb9, 0xffffffff, "whitestripe", true, 0xffffffff).setInfo("Pride", "Pride Flags", "transpride");
	public static final ShaderRegistryEntry ENBYPRIDE = addShader("enbypride", 8, EnumRarity.epic, 0xff282828, 0xff282828, 0xff9d59d2, 0xffffffff, "1_2", true, 0xfffcf431).setInfo("Pride", "Pride Flags", "enbypride");
	public static final ShaderRegistryEntry GAYPRIDE = addShader("gaypride", 8, EnumRarity.epic, 0xff5049cc, 0xff26ceaa, 0xff7bade2, 0xffffff, "whitestripe", true, 0xffffffff).setInfo("Pride", "Pride Flags", "gaypride");
	public static final ShaderRegistryEntry LESBIANPRIDE = addShader("lesbianpride", 8, EnumRarity.epic, 0xffa50062, 0xffd462a5, 0xffff9b55, 0xffa50062, "1_2", true, 0xffd62900).setInfo("Pride", "Pride Flags", "lesbianpride");
	public static final ShaderRegistryEntry BIPRIDE = addShader("bipride", 8, EnumRarity.epic, 0xff0035a9, 0xff9c4e97, 0xffd70071, 0xff0035a9).setInfo("Pride", "Pride Flags", "bipride");
	public static final ShaderRegistryEntry ACEPRIDE = addShader("acepride", 8, EnumRarity.epic, 0xff510053, 0xffffffff, 0xff6c6c6c, 0xff6c6c6c, "1_2", true, 0xff000000).setInfo("Pride", "Pride Flags", "acepride");

	public static void init()
	{
		((ShaderCaseMinecart)SPONSOR.getCase(ShaderCaseMinecart.TYPE)).mirrorSideForPass[2] = false;
		SPONSOR.getCase(ShaderCaseRevolver.TYPE).getLayers()[4].setTextureBounds(0, .75, .25, 1);
		SPONSOR.getCase(ShaderCaseDrill.TYPE).getLayers()[3].setTextureBounds(10/64d, 14/64d, 26/64d, 30/64d);
		SPONSOR.getCase(ShaderCaseBuzzsaw.TYPE).getLayers()[3].setTextureBounds(2/64d, 33/64d, 23/64d, 54/64d);
		SPONSOR.getCase(ShaderCaseChemthrower.TYPE).getLayers()[3].setTextureBounds(6/64d, 32/64d, 22/64d, 48/64d);
		SPONSOR.getCase(ShaderCaseShield.TYPE).getLayers()[2].setTextureBounds(0/32d, 7/32d, 14/32d, 23/32d).setCutoutBounds(.0625, 0, .9375, 1);
		addBlockScaledLayer(LUSUSNATURAE, "minecraft:destroy_stage_8", 0xbb940c0c);
		addLayer(LUSUSNATURAE, "1_4", 0xffadb4bf);
		addDynamicLayer(IKELOS, "circuit", 0xffefa117, 40, .15f, 1f);
		addLayer(IKELOS, "1_4", 0xff5f646a);
		IKELOS.setEffectFunction((world, item, shaderType, pos, dir, scale) -> {
			Vec3[] axes = {Vec3.createVectorHelper(0, 1, 0), Vec3.createVectorHelper(0, 0, 1), Vec3.createVectorHelper(1, 0, 0)};
			for(Vec3 axis : axes)
				MessageFractal.send(world, pos, dir!=null?dir: axis, scale, MessageFractal.RED);
		});
		addDynamicLayer(ANCIENT, "1_6", 0xff80fcf2, 60, .05f, .5f);
		addLayer(ANCIENT, "circuit", 0x99bc9377);
		((ShaderCaseDrill)ANCIENT.getCase(ShaderCaseDrill.TYPE)).addHeadLayers(new ShaderLayer(ieLoc("item/drill_iron"), 0xff80fcf2));
		addBlockScaledLayer(KINDLED, "minecraft:fire_layer_0", 0x80ffffff);
		addBlockScaledLayer(DARKFIRE, "immersiveengineering:shaders/greyscale_fire", 0xff9e83eb);
		addBlockScaledLayer(ERRUPTION, "minecraft:destroy_stage_8", 0xffff6314);
		addLayer(ASTARTES, "1_8", 0xff8e3334);
		addBlockScaledLayer(NETHERFORGED, getMagma(), 0xffffffff);
		NETHERFORGED.getCase(ShaderCaseRevolver.TYPE).getLayers()[4].setTextureBounds(0, .6875, .3125, 1);
		addLayer(NETHERFORGED, "1_8", 0xff323c2c);
		NETHERFORGED.getCase(ShaderCaseRevolver.TYPE).getLayers()[5].setTextureBounds(0, .8125, 1, 1).setCutoutBounds(0, 0, 1, .1875);
		addLayer(NETHERFORGED, "1_0", 0xff323c2c);
		addLayer(ENBYPRIDE, "whitestripe", 0xffffffff);
		addLayer(GAYPRIDE, "1_3", 0xff98e8e6);
		addLayer(LESBIANPRIDE, "whitestripe", 0xffffffff);
		addLayer(ACEPRIDE, "whitestripe", 0xff510053);
	}
	/** Only newer versions have magma blocks, or mods that bring them */
	private static String getMagma()
	{
		return Block.getBlockFromName("etfuturum:magma")!=null?"minecraft:magma": "minecraft:lava_still";
	}

	private static ShaderRegistryEntry addShader(String name, int overlayType, EnumRarity rarity, int colourBackground, int colourPrimary, int colourSecondary, int colourBlade)
	{
		return addShader(name, overlayType, rarity, colourBackground, colourPrimary, colourSecondary, colourBlade, null, true, 0xffffffff);
	}
	private static ShaderRegistryEntry addShader(String name, int overlayType, EnumRarity rarity, int colourBackground, int colourPrimary, int colourSecondary, int colourBlade, String additionalTexture, boolean loot, int colourOverlay)
	{
		return ShaderRegistry.registerShader(ieLoc(name), Integer.toString(overlayType), rarity, colourPrimary, colourSecondary, colourBackground, colourBlade, additionalTexture, colourOverlay, loot, true);
	}
	/** Adds the texture of a block in its own size, at one place of each thing */
	private static void addBlockScaledLayer(ShaderRegistryEntry entry, String texture, int colour)
	{
		ResourceLocation name = new ResourceLocation(texture);
		entry.getCase(ShaderCaseRevolver.TYPE).addLayers(new ShaderLayer(name, colour).setTextureBounds(0, .8125, .25, 1));
		entry.getCase(ShaderCaseDrill.TYPE).addLayers(new ShaderLayer(name, colour).setTextureBounds(10/64d, 14/64d, 26/64d, 30/64d).setCutoutBounds(.1875f, 0, .8125, .75f));
		entry.getCase(ShaderCaseBuzzsaw.TYPE).addLayers(new ShaderLayer(name, colour).setTextureBounds(0/64f, 44/64f, 26/64f, 54/64f).setCutoutBounds(0, .615, 1, 1));
		entry.getCase(ShaderCaseChemthrower.TYPE).addLayers(new ShaderLayer(name, colour).setTextureBounds(6/64d, 40/64d, 22/64d, 48/64d).setCutoutBounds(0, 0, 1, .5));
		entry.getCase(ShaderCaseRailgun.TYPE).addLayers(new ShaderLayer(name, colour).setTextureBounds(55/64d, 6/64d, 1, 16/64d).setCutoutBounds(.25, .125, .75, .6875));
		entry.getCase(ShaderCaseShield.TYPE).addLayers(new ShaderLayer(name, colour).setTextureBounds(0/32f, 6/32f, 14/32f, 23/32f).setCutoutBounds(.0625, 0, .9375, 1));
		entry.getCase(ShaderCaseBalloon.TYPE).addLayers(new ShaderLayer(name, colour).setTextureBounds(0, .125, .75, .625).setCutoutBounds(.125, 0, .875, .5));
		entry.getCase(ShaderCaseBanner.TYPE).addLayers(new ShaderLayer(name, colour).setTextureBounds(1/64d, 23/64d, 21/64d, 43/64d));
	}
	private static void addLayer(ShaderRegistryEntry entry, String texture, int colour)
	{
		addLayers(entry, texture, name -> new ShaderLayer(name, colour));
	}
	private static void addDynamicLayer(ShaderRegistryEntry entry, String texture, int colour, int pulse, float minAlpha, float maxAlpha)
	{
		addLayers(entry, texture, name -> new PulsingLayer(name, colour, pulse, minAlpha, maxAlpha));
	}
	private static void addLayers(ShaderRegistryEntry entry, String texture, Function<ResourceLocation, ShaderLayer> layer)
	{
		for(ShaderCase shaderCase : entry.getCases())
		{
			String name = getTexture(shaderCase.getShaderType(), texture);
			if(name!=null)
				shaderCase.addLayers(layer.apply(ieLoc(name)));
		}
	}
	private static String getTexture(ResourceLocation type, String texture)
	{
		if(type==ShaderCaseRevolver.TYPE)
			return "item/revolvers/shaders/revolver_"+texture;
		if(type==ShaderCaseDrill.TYPE||type==ShaderCaseBuzzsaw.TYPE)
			return "item/shaders/"+type.getResourcePath()+"_diesel_"+texture;
		if(type==ShaderCaseChemthrower.TYPE||type==ShaderCaseRailgun.TYPE||type==ShaderCaseShield.TYPE)
			return "item/shaders/"+type.getResourcePath()+"_"+texture;
		if(type==ShaderCaseMinecart.TYPE)
			return "textures/models/shaders/minecart_"+texture+".png";
		if(type==ShaderCaseBalloon.TYPE||type==ShaderCaseBanner.TYPE)
			return "shaders/"+type.getResourcePath()+"_"+texture;
		return null;
	}
	private static void setDefaultTextureBounds(ResourceLocation texture, double... bounds)
	{
		ShaderRegistry.defaultLayerBounds.put(texture, bounds);
	}
	private static ResourceLocation ieLoc(String path)
	{
		return new ResourceLocation("immersiveengineering", path);
	}

	private static class PulsingLayer extends DynamicShaderLayer
	{
		private final int pulse;
		private final float minAlpha;
		private final float maxAlpha;

		PulsingLayer(ResourceLocation texture, int colour, int pulse, float minAlpha, float maxAlpha)
		{
			super(texture, colour);
			this.pulse = pulse;
			this.minAlpha = minAlpha;
			this.maxAlpha = maxAlpha;
		}

		@Override
		public int getColour()
		{
			return ClientUtils.pulseAlpha(super.getColour(), pulse, minAlpha, maxAlpha);
		}
		@Override
		public boolean isTranslucent()
		{
			return true;
		}
	}
}
