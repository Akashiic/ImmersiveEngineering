package blusunrize.immersiveengineering.common;

import blusunrize.immersiveengineering.common.util.IEShaders;
import blusunrize.immersiveengineering.common.blocks.cloth.TileEntityShaderBanner;
import blusunrize.immersiveengineering.common.blocks.cloth.BlockShaderBanner;
import blusunrize.immersiveengineering.common.items.ItemBannerPattern;
import blusunrize.immersiveengineering.common.items.BannerPattern;
import blusunrize.immersiveengineering.api.shader.ShaderRegistry;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.registry.EntityRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.common.registry.VillagerRegistry;
import net.minecraft.block.Block;
import net.minecraft.block.Block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemDye;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityFurnace;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.world.gen.structure.MapGenStructureIO;
import net.minecraftforge.common.ChestGenHooks;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.oredict.OreDictionary;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.text.WordUtils;
import static blusunrize.immersiveengineering.common.world.VillageEngineersHouse.crate;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.api.crafting.BlueprintCraftingRecipe;
import blusunrize.immersiveengineering.api.crafting.ClocheRecipe;
import blusunrize.immersiveengineering.api.energy.DieselHandler;
import blusunrize.immersiveengineering.api.energy.ThermoelectricHandler;
import blusunrize.immersiveengineering.api.excavator.ExcavatorHandler;
import blusunrize.immersiveengineering.api.tool.ChemthrowerHandler;
import blusunrize.immersiveengineering.api.tool.ChemthrowerHandler.ChemthrowerEffect_Potion;
import blusunrize.immersiveengineering.api.tool.ExternalHeaterHandler;
import blusunrize.immersiveengineering.api.tool.ShieldDisablingHandler;
import blusunrize.immersiveengineering.api.tool.conveyor.ConveyorHandler;
import blusunrize.immersiveengineering.api.tool.conveyor.ConveyorType;
import blusunrize.immersiveengineering.common.blocks.BlockFakeLight;
import blusunrize.immersiveengineering.common.blocks.BlockFakeLight.TileEntityFakeLight;
import blusunrize.immersiveengineering.common.blocks.BlockIEBase;
import blusunrize.immersiveengineering.common.blocks.BlockIEBase.BlockIESimple;
import blusunrize.immersiveengineering.common.blocks.BlockIECubes;
import blusunrize.immersiveengineering.common.blocks.BlockIECubes.Cube;
import blusunrize.immersiveengineering.common.blocks.BlockIEPillars;
import blusunrize.immersiveengineering.common.blocks.BlockIEScaffolding;
import blusunrize.immersiveengineering.common.blocks.BlockIESlabs;
import blusunrize.immersiveengineering.common.blocks.BlockIEStairs;
import blusunrize.immersiveengineering.common.blocks.BlockIEWalls;
import blusunrize.immersiveengineering.common.blocks.BlockStorage;
import blusunrize.immersiveengineering.common.blocks.ItemBlockIEBase;
import blusunrize.immersiveengineering.common.blocks.TileEntityIESlab;
import blusunrize.immersiveengineering.common.blocks.cloth.BlockBalloon;
import blusunrize.immersiveengineering.common.blocks.cloth.TileEntityBalloon;
import blusunrize.immersiveengineering.common.blocks.connectors.BlockConnector;
import blusunrize.immersiveengineering.common.blocks.connectors.BlockFeedthrough;
import blusunrize.immersiveengineering.common.blocks.connectors.TileEntityBreakerSwitch;
import blusunrize.immersiveengineering.common.blocks.connectors.TileEntityConnectorBundled;
import blusunrize.immersiveengineering.common.blocks.connectors.TileEntityConnectorProbe;
import blusunrize.immersiveengineering.common.blocks.connectors.TileEntityConnectorRedstone;
import blusunrize.immersiveengineering.common.blocks.connectors.TileEntityConnectorStructural;
import blusunrize.immersiveengineering.common.blocks.connectors.TileEntityElectricLantern;
import blusunrize.immersiveengineering.common.blocks.connectors.TileEntityEnergyConnector;
import blusunrize.immersiveengineering.common.blocks.connectors.TileEntityEnergyMeter;
import blusunrize.immersiveengineering.common.blocks.connectors.TileEntityFeedthrough;
import blusunrize.immersiveengineering.common.blocks.connectors.TileEntityFloodlight;
import blusunrize.immersiveengineering.common.blocks.connectors.TileEntityPostTransformer;
import blusunrize.immersiveengineering.common.blocks.connectors.TileEntityRedstoneBreaker;
import blusunrize.immersiveengineering.common.blocks.connectors.TileEntityRedstoneStateCell;
import blusunrize.immersiveengineering.common.blocks.connectors.TileEntityRedstoneSwitchboard;
import blusunrize.immersiveengineering.common.blocks.connectors.TileEntityRedstoneTimer;
import blusunrize.immersiveengineering.common.blocks.connectors.TileEntitySiren;
import blusunrize.immersiveengineering.common.blocks.connectors.TileEntityTransformer;
import blusunrize.immersiveengineering.common.blocks.devices.BlockDevice;
import blusunrize.immersiveengineering.common.blocks.devices.Placement;
import blusunrize.immersiveengineering.common.blocks.metal.BlockMetalDecoration;
import blusunrize.immersiveengineering.common.blocks.metal.BlockMetalDecoration2;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityBlastFurnacePreheater;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityCapacitor;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityChargingStation;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityChute;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityCloche;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityDynamo;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityElectromagnet;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityFluidPipe;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityFluidPlacer;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityFluidPump;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityFurnaceHeater;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityHatch;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityMetalBarrel;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityPipeValve;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntitySampleDrill;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityStructuralArm;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityTeslaCoil;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityThermoelectricGen;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityToolbox;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityTurretChem;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityTurretGun;
import blusunrize.immersiveengineering.common.blocks.metal.conveyors.BlockConveyor;
import blusunrize.immersiveengineering.common.blocks.metal.conveyors.ConveyorBasic;
import blusunrize.immersiveengineering.common.blocks.metal.conveyors.ConveyorDropper;
import blusunrize.immersiveengineering.common.blocks.metal.conveyors.ConveyorExtract;
import blusunrize.immersiveengineering.common.blocks.metal.conveyors.ConveyorRedstone;
import blusunrize.immersiveengineering.common.blocks.metal.conveyors.ConveyorSplitter;
import blusunrize.immersiveengineering.common.blocks.metal.conveyors.ConveyorVertical;
import blusunrize.immersiveengineering.common.blocks.metal.conveyors.TileEntityConveyorBelt;
import blusunrize.immersiveengineering.common.blocks.multiblocks.IEMultiblocks;
import blusunrize.immersiveengineering.common.blocks.plant.BlockIECrop;
import blusunrize.immersiveengineering.common.blocks.shaped.BlockCatwalk;
import blusunrize.immersiveengineering.common.blocks.shaped.BlockCatwalkStairs;
import blusunrize.immersiveengineering.common.blocks.shaped.BlockGunpowderBarrel;
import blusunrize.immersiveengineering.common.blocks.shaped.BlockIEDoor;
import blusunrize.immersiveengineering.common.blocks.shaped.BlockIEFenceGate;
import blusunrize.immersiveengineering.common.blocks.shaped.BlockIESign;
import blusunrize.immersiveengineering.common.blocks.shaped.BlockIETrapdoor;
import blusunrize.immersiveengineering.common.blocks.shaped.BlockLantern;
import blusunrize.immersiveengineering.common.blocks.shaped.BlockMetalLadder;
import blusunrize.immersiveengineering.common.blocks.shaped.BlockPlainShape;
import blusunrize.immersiveengineering.common.blocks.shaped.BlockPost;
import blusunrize.immersiveengineering.common.blocks.shaped.BlockPottedHemp;
import blusunrize.immersiveengineering.common.blocks.shaped.BlockRazorWire;
import blusunrize.immersiveengineering.common.blocks.shaped.BlockSawdust;
import blusunrize.immersiveengineering.common.blocks.shaped.BlockStripCurtain;
import blusunrize.immersiveengineering.common.blocks.shaped.BlockWallmount;
import blusunrize.immersiveengineering.common.blocks.shaped.BlockWarningSign;
import blusunrize.immersiveengineering.common.blocks.shaped.BlockWindow;
import blusunrize.immersiveengineering.common.blocks.shaped.ItemIESign;
import blusunrize.immersiveengineering.common.blocks.shaped.TileEntityIESign;
import blusunrize.immersiveengineering.common.blocks.shaped.TileEntityRazorWire;
import blusunrize.immersiveengineering.common.blocks.shaped.TileEntityShaped;
import blusunrize.immersiveengineering.common.blocks.shaped.TileEntityStripCurtain;
import blusunrize.immersiveengineering.common.blocks.stone.BlockClinkerBrick;
import blusunrize.immersiveengineering.common.blocks.stone.BlockIEFalling;
import blusunrize.immersiveengineering.common.blocks.stone.BlockIEOre;
import blusunrize.immersiveengineering.common.blocks.stone.BlockStoneDecoration;
import blusunrize.immersiveengineering.common.blocks.stone.BlockStoneDecoration2;
import blusunrize.immersiveengineering.common.blocks.stone.BlockStoneDevices;
import blusunrize.immersiveengineering.common.blocks.stone.ItemCoresample;
import blusunrize.immersiveengineering.common.blocks.stone.TileEntityCoresample;
import blusunrize.immersiveengineering.common.blocks.wooden.BlockCrate;
import blusunrize.immersiveengineering.common.blocks.wooden.BlockDesk;
import blusunrize.immersiveengineering.common.blocks.wooden.BlockWatermill;
import blusunrize.immersiveengineering.common.blocks.wooden.BlockWoodenDecoration;
import blusunrize.immersiveengineering.common.blocks.wooden.TileEntityBlueprintShelf;
import blusunrize.immersiveengineering.common.blocks.wooden.TileEntityCircuitTable;
import blusunrize.immersiveengineering.common.blocks.wooden.TileEntityCraftingTable;
import blusunrize.immersiveengineering.common.blocks.wooden.TileEntityFluidSorter;
import blusunrize.immersiveengineering.common.blocks.wooden.TileEntityItemBatcher;
import blusunrize.immersiveengineering.common.blocks.wooden.TileEntityLogicUnit;
import blusunrize.immersiveengineering.common.blocks.wooden.TileEntityMachineInterface;
import blusunrize.immersiveengineering.common.blocks.wooden.TileEntityModWorkbench;
import blusunrize.immersiveengineering.common.blocks.wooden.TileEntitySorter;
import blusunrize.immersiveengineering.common.blocks.wooden.TileEntityTurntable;
import blusunrize.immersiveengineering.common.blocks.wooden.TileEntityWatermill;
import blusunrize.immersiveengineering.common.blocks.wooden.TileEntityWindmill;
import blusunrize.immersiveengineering.common.blocks.wooden.TileEntityWoodenBarrel;
import blusunrize.immersiveengineering.common.blocks.wooden.TileEntityWoodenCrate;
import blusunrize.immersiveengineering.common.crafting.IEFuelHandler;
import blusunrize.immersiveengineering.common.crafting.MetalPressPackingRecipes;
import blusunrize.immersiveengineering.common.crafting.PotionRecipes;
import blusunrize.immersiveengineering.common.crafting.canon.CanonNames;
import blusunrize.immersiveengineering.common.crafting.canon.CanonRecipes;
import blusunrize.immersiveengineering.common.entities.EntityChemthrowerShot;
import blusunrize.immersiveengineering.common.entities.EntityFireworkShot;
import blusunrize.immersiveengineering.common.entities.EntityFluorescentTube;
import blusunrize.immersiveengineering.common.entities.EntityGunpowderBarrel;
import blusunrize.immersiveengineering.common.entities.EntityMinecartBarrel;
import blusunrize.immersiveengineering.common.entities.EntityMinecartCrate;
import blusunrize.immersiveengineering.common.entities.EntityRailgunShot;
import blusunrize.immersiveengineering.common.entities.EntityRevolvershot;
import blusunrize.immersiveengineering.common.entities.EntityRevolvershotFlare;
import blusunrize.immersiveengineering.common.entities.EntityRevolvershotHoming;
import blusunrize.immersiveengineering.common.entities.EntityRobotWolf;
import blusunrize.immersiveengineering.common.entities.EntitySawblade;
import blusunrize.immersiveengineering.common.entities.EntitySkylineHook;
import blusunrize.immersiveengineering.common.entities.EntityWolfpackShot;
import blusunrize.immersiveengineering.common.fluids.BlockIEFluidConcreteLegacy;
import blusunrize.immersiveengineering.common.fluids.BlockIEFluidLegacy;
import blusunrize.immersiveengineering.common.fluids.FluidPotion;
import blusunrize.immersiveengineering.common.items.ChemthrowerEffects;
import blusunrize.immersiveengineering.common.items.IEMaterials;
import blusunrize.immersiveengineering.common.items.ItemBlockCapacitor;
import blusunrize.immersiveengineering.common.items.ItemBullet;
import blusunrize.immersiveengineering.common.items.ItemBuzzsaw;
import blusunrize.immersiveengineering.common.items.ItemChemthrower;
import blusunrize.immersiveengineering.common.items.ItemDrill;
import blusunrize.immersiveengineering.common.items.ItemDrillhead;
import blusunrize.immersiveengineering.common.items.ItemEarmuffs;
import blusunrize.immersiveengineering.common.items.ItemEngineersBlueprint;
import blusunrize.immersiveengineering.common.items.ItemFaradaySuit;
import blusunrize.immersiveengineering.common.items.ItemFertilizer;
import blusunrize.immersiveengineering.common.items.ItemFluidContainers;
import blusunrize.immersiveengineering.common.items.ItemFluorescentTube;
import blusunrize.immersiveengineering.common.items.ItemGlider;
import blusunrize.immersiveengineering.common.items.ItemGraphiteElectrode;
import blusunrize.immersiveengineering.common.items.ItemHammer;
import blusunrize.immersiveengineering.common.items.ItemIEArmor;
import blusunrize.immersiveengineering.common.items.ItemIEBase;
import blusunrize.immersiveengineering.common.items.ItemIEMinecart;
import blusunrize.immersiveengineering.common.items.ItemIESeed;
import blusunrize.immersiveengineering.common.items.ItemIETool;
import blusunrize.immersiveengineering.common.items.ItemJerrycan;
import blusunrize.immersiveengineering.common.items.ItemLogicCircuitBoard;
import blusunrize.immersiveengineering.common.items.ItemMaintenanceKit;
import blusunrize.immersiveengineering.common.items.ItemPotionBucket;
import blusunrize.immersiveengineering.common.items.ItemPowerpack;
import blusunrize.immersiveengineering.common.items.ItemRailgun;
import blusunrize.immersiveengineering.common.items.ItemRevolver;
import blusunrize.immersiveengineering.common.items.ItemRevolverPart;
import blusunrize.immersiveengineering.common.items.ItemRobotWolf;
import blusunrize.immersiveengineering.common.items.ItemSawblade;
import blusunrize.immersiveengineering.common.items.ItemShader;
import blusunrize.immersiveengineering.common.items.ItemShaderBag;
import blusunrize.immersiveengineering.common.items.ItemShield;
import blusunrize.immersiveengineering.common.items.ItemSkyhook;
import blusunrize.immersiveengineering.common.items.ItemSpeedloader;
import blusunrize.immersiveengineering.common.items.ItemSteelTools;
import blusunrize.immersiveengineering.common.items.ItemToolUpgrade;
import blusunrize.immersiveengineering.common.items.ItemToolbox;
import blusunrize.immersiveengineering.common.items.ItemWireCoil;
import blusunrize.immersiveengineering.common.items.ItemWirecutter;
import blusunrize.immersiveengineering.common.items.RailgunProjectiles;
import blusunrize.immersiveengineering.common.util.IEAchievements;
import blusunrize.immersiveengineering.common.util.IELogger;
import blusunrize.immersiveengineering.common.util.IEPotions;
import blusunrize.immersiveengineering.common.util.Lib;
import blusunrize.immersiveengineering.common.util.compat.EtFuturumHelper;
import blusunrize.immersiveengineering.common.util.inventory.ToolboxTypes;
import blusunrize.immersiveengineering.common.world.IEWorldGen;
import blusunrize.immersiveengineering.common.world.VillageEngineersHouse;

public class IEContent
{
	public static BlockIEBase blockOres;
	public static BlockIEBase blockStorage;
	public static BlockIEBase blockStorageSlabs;
	public static BlockIEBase blockStoneSlabs;
	public static BlockIEBase blockDeepslateOres;
	public static BlockIEBase blockRawStorage;
	public static BlockIEBase blockStoneBricks;
	public static BlockIEBase blockStonePillars;
	public static BlockIEBase blockClinkerBrick;
	public static BlockIEBase blockFalling;
	public static BlockIEBase blockStoneGlass;
	public static BlockIEBase blockSheetmetal;
	public static BlockIEBase blockSheetmetalColored;
	public static BlockIEBase blockSheetmetalSlabs;
	public static BlockIEBase blockSheetmetalColoredSlabs;
	public static BlockIEBase blockScaffolding;
	public static BlockIEBase blockScaffoldingSlabs;
	public static BlockIEBase blockCoils;
	public static BlockIEBase blockMetalEngineering;
	public static BlockIEBase blockWoodenEngineering;
	public static BlockIEBase blockTreatedWoodSlabs;
	public static BlockIEBase blockGlassSlabs;
	public static Block blockWalls;

	public static Block blockTreatedPost;
	public static Block blockSteelPost;
	public static Block blockAluminumPost;
	public static Block blockTreatedWallmount;
	public static Block blockSteelWallmount;
	public static Block blockAluminumWallmount;
	public static Block blockTreatedCatwalk;
	public static Block blockSteelCatwalk;
	public static Block blockAluminumCatwalk;
	public static Block blockTreatedCatwalkStairs;
	public static Block blockSteelCatwalkStairs;
	public static Block blockAluminumCatwalkStairs;
	public static Block blockTreatedWindow;
	public static Block blockSteelWindow;
	public static Block blockAluminumWindow;
	public static Block blockReinforcedWindow;
	public static Block blockTreatedFenceGate;
	public static Block blockSteelFenceGate;
	public static Block blockAluminumFenceGate;
	public static Block blockTreatedDoor;
	public static Block blockTreatedDoorFramed;
	public static Block blockSteelDoor;
	public static Block blockTreatedTrapdoor;
	public static Block blockTreatedTrapdoorFramed;
	public static Block blockSteelTrapdoor;
	public static Block blockMetalLadder;
	public static Block blockMetalLadderSteel;
	public static Block blockMetalLadderAluminum;
	public static Block blockLantern;
	public static Block blockCagelamp;
	public static Block blockWarningSign;
	public static Block blockConcreteSprayed;
	public static Block blockConcreteSheet;
	public static Block blockConcreteQuarter;
	public static Block blockConcreteThreeQuarter;
	public static Block blockSawdust;
	public static Block blockCushion;
	public static Block blockStripCurtain;
	public static Block blockGunpowderBarrel;
	public static Block blockPottedHemp;
	public static Block blockRazorWire;
	public static BlockDevice blockConnectorLV;
	public static BlockDevice blockConnectorLVRelay;
	public static BlockDevice blockConnectorMV;
	public static BlockDevice blockConnectorMVRelay;
	public static BlockDevice blockConnectorHV;
	public static BlockDevice blockConnectorHVRelay;
	public static BlockDevice blockConnectorStructural;
	public static BlockDevice blockConnectorRedstone;
	public static BlockDevice blockConnectorProbe;
	public static BlockDevice blockConnectorBundled;
	public static BlockDevice blockRedstoneStateCell;
	public static BlockDevice blockRedstoneTimer;
	public static BlockDevice blockRedstoneSwitchboard;
	public static BlockDevice blockSiren;
	public static BlockDevice blockBreakerSwitch;
	public static BlockDevice blockRedstoneBreaker;
	public static BlockDevice blockCurrentTransformer;
	public static BlockDevice blockTransformer;
	public static BlockDevice blockTransformerHV;
	public static BlockDevice blockPostTransformer;
	public static BlockDevice blockElectricLantern;
	public static BlockDevice blockFloodlight;
	public static Block blockFeedthrough;
	public static Item itemTreatedSign;
	public static Item itemSteelSign;
	public static Item itemAluminumSign;
	public static Item itemTreatedHangingSign;
	public static Item itemSteelHangingSign;
	public static Item itemAluminumHangingSign;
	/** The stairs of stone bricks, by metadata of {@link #blockStoneBricks}, and those of hempcrete */
	public static final Map<String, Block> blockStairs = new LinkedHashMap<String, Block>();
	public static BlockDevice blockCrate;
	public static BlockDevice blockReinforcedCrate;
	public static BlockDevice blockCapacitorLV;
	public static BlockDevice blockCapacitorMV;
	public static BlockDevice blockCapacitorHV;
	public static BlockDevice blockCapacitorCreative;
	public static BlockDevice blockDynamo;
	public static BlockDevice blockThermoelectricGen;
	public static BlockDevice blockFurnaceHeater;
	public static BlockDevice blockBlastFurnacePreheater;
	public static BlockDevice blockChargingStation;
	public static BlockDevice blockWoodenBarrel;
	public static BlockDevice blockMetalBarrel;
	public static BlockDevice blockFluidPlacer;
	public static BlockDevice blockPipeValve;
	public static BlockDevice blockTurntable;
	public static BlockDevice blockSampleDrill;
	public static BlockDevice blockCoresample;
	public static BlockDevice blockCloche;
	public static BlockDevice blockWatermill;
	public static BlockDevice blockWindmill;
	public static BlockDevice blockElectromagnet;
	public static BlockDevice blockFluidPipe;
	public static BlockDevice blockFluidPump;
	public static BlockDevice blockTeslaCoil;
	public static BlockDevice blockTurretGun;
	public static BlockDevice blockTurretChem;
	/** Of iron, steel, aluminum and copper */
	public static final BlockDevice[] blockChutes = new BlockDevice[4];
	/** By the canonical number of the colour */
	public static final BlockDevice[] blockColoredChutes = new BlockDevice[16];
	public static BlockDevice blockMachineInterface;
	public static BlockDevice blockFluidSorter;
	public static BlockDevice blockSorter;
	public static BlockDevice blockItemBatcher;
	public static BlockDevice blockLogicUnit;
	public static BlockDevice blockCircuitTable;
	public static BlockDevice blockToolbox;
	public static BlockDevice blockBlueprintShelf;
	public static BlockDevice blockHatch;
	public static BlockDevice blockCraftingTable;
	public static BlockDevice blockWorkbench;
	public static BlockIEBase blockMetalDecoration;
	public static BlockIEBase blockMetalDecoration2;
	public static BlockIEBase blockWoodenDecoration;
	public static BlockIEBase blockTreatedWood;
	public static Block blockWoodenStair;
	public static Block blockWoodenStair1;
	public static Block blockWoodenStair2;
	public static BlockIEBase blockStoneDevice;
	public static BlockIEBase blockStoneDecoration;
	public static BlockIEBase blockStoneDecoration2;
	public static Block blockConcreteStair;
	public static Block blockConcreteTileStair;
	public static Block blockCrop;
	public static Block blockFakeLight;
	public static BlockDevice blockBalloon;
	/** Banners become these when they get a shader */
	public static BlockShaderBanner blockShaderBanner;
	public static BlockShaderBanner blockShaderBannerWall;
	public static ItemIEBase itemMetal;
	public static ItemIEBase itemMaterial;
	public static ItemIEBase itemSeeds;
	public static ItemIEBase itemWireCoil;
	public static ItemIEBase itemTool;
	public static ItemHammer itemHammer;
	public static ItemWirecutter itemWirecutter;
	/** Sword, pickaxe, axe, shovel and hoe */
	public static Item[] itemsSteelTools;
	/** From helmet to boots */
	public static Item[] itemsSteelArmor = new Item[4];
	public static Item[] itemsFaradaySuit = new Item[4];
	public static ItemIEBase itemToolbox;
	public static ItemIEBase itemMinecart;
	public static ItemIEBase itemLogicCircuit;
	public static ItemIEBase itemRevolver;
	public static ItemIEBase itemSpeedloader;
	public static ItemIEBase itemRevolverPart;
	public static ItemIEBase itemBullet;
	public static ItemIEBase itemFluidContainers;
	public static ItemIEBase itemDrill;
	public static ItemIEBase itemDrillhead;
	public static ItemBuzzsaw itemBuzzsaw;
	public static ItemIEBase itemToolUpgrades;
	public static ItemIEBase itemSkyhook;
	public static ItemIEBase itemBlueprint;
	public static ItemIEBase itemGraphiteElectrode;
	public static ItemIEBase itemPotionBucket;
	public static ItemSawblade itemSawblade;
	public static ItemSawblade itemRockcutter;
	public static ItemSawblade itemGrindingDisk;
	public static ItemIEBase itemShader;
	public static ItemIEBase itemShaderBag;
	/** Only with Et Futurum, because the game itself has no banners */
	public static ItemBannerPattern itemBannerPattern;
	public static ItemIEBase itemFakeIcons;
	public static ItemIEBase itemJerrycan;
	public static ItemIEBase itemChemthrower;
	public static ItemIEBase itemRailgun;
	public static ItemPowerpack itemPowerpack;
	public static ItemShield itemShield;
	public static ItemGlider itemGlider;
	public static ItemEarmuffs itemEarmuffs;
	public static ItemMaintenanceKit itemMaintenanceKit;
	public static ItemFluorescentTube itemFluorescentTube;
	public static ItemRobotWolf itemRobotWolf;
	public static ItemIEBase itemFertilizer;
	public static ItemIEBase itemMold;
	public static Fluid fluidCreosote;
	public static Fluid fluidPlantoil;
	public static Fluid fluidEthanol;
	public static Fluid fluidBiodiesel;
	public static Fluid fluidConcrete;
	public static BlockIEFluidConcreteLegacy blockFluidConcrete;
	public static Fluid fluidRedstoneAcid;
	public static Fluid fluidAcetaldehyde;
	public static Fluid fluidPhenolicResin;
	public static Fluid fluidHerbicide;
	public static Fluid fluidPotion;
	public static Fluid fluidHighPowerBiodiesel;
	/** Fluids this mod registered itself, with the name of their textures */
	public static final Map<Fluid, String> ownFluids = new LinkedHashMap<Fluid, String>();

	public static void preInit()
	{
		SoundType stone = Block.soundTypeStone;
		SoundType metal = Block.soundTypeMetal;
		blockOres = new BlockIEOre("ore", new String[]{"rawCopper","rawAluminum","rawLead","rawSilver","rawNickel","rawUranium"},
				new Cube("Copper",3,3,"ore_Copper").tool("pickaxe",1), new Cube("Aluminum",3,3,"metal/ore_aluminum").tool("pickaxe",1),
				new Cube("Lead",3,3,"metal/ore_lead").tool("pickaxe",2), new Cube("Silver",3,3,"metal/ore_silver").tool("pickaxe",2),
				new Cube("Nickel",3,3,"metal/ore_nickel").tool("pickaxe",2), new Cube("Uranium",3,3,"metal/ore_uranium").tool("pickaxe",2));
		blockDeepslateOres = new BlockIEOre("deepslateOre", new String[]{"rawAluminum","rawLead","rawSilver","rawNickel","rawUranium"},
				new Cube("Aluminum",4.5f,3,"metal/deepslate_ore_aluminum").tool("pickaxe",1), new Cube("Lead",4.5f,3,"metal/deepslate_ore_lead").tool("pickaxe",2),
				new Cube("Silver",4.5f,3,"metal/deepslate_ore_silver").tool("pickaxe",2), new Cube("Nickel",4.5f,3,"metal/deepslate_ore_nickel").tool("pickaxe",2),
				new Cube("Uranium",4.5f,3,"metal/deepslate_ore_uranium").tool("pickaxe",2));
		blockRawStorage = new BlockIECubes("rawStorage", Material.rock, stone,
				new Cube("Aluminum",5,6,"metal/raw_aluminum").tool("pickaxe",1), new Cube("Lead",5,6,"metal/raw_lead").tool("pickaxe",2),
				new Cube("Silver",5,6,"metal/raw_silver").tool("pickaxe",2), new Cube("Nickel",5,6,"metal/raw_nickel").tool("pickaxe",2),
				new Cube("Uranium",5,6,"metal/raw_uranium").tool("pickaxe",2));
		blockStorage = new BlockStorage("Copper","Aluminum","Lead","Silver","Nickel","Constantan","Electrum","Steel","Uranium");
		blockStorageSlabs = new BlockIESlabs("storageSlab",Material.iron,"Copper","Aluminum","Lead","Silver","Nickel","Constantan","Electrum","Steel","Uranium");
		blockMetalDecoration = new BlockMetalDecoration();
		blockMetalDecoration2 = new BlockMetalDecoration2();
		IEMultiblocks.addBlocks();
		blockWoodenDecoration = new BlockWoodenDecoration();
		blockTreatedWood = (BlockIEBase)new BlockIESimple("treatedWood",Material.wood,ItemBlockIEBase.class, "0","1","2").setHasFlavour(true).setStrength(2, 5);
		blockWoodenStair = new BlockIEStairs("woodenStairs",blockTreatedWood,0).setHasFlavour(true);
		blockWoodenStair1 = new BlockIEStairs("woodenStairs1",blockTreatedWood,1).setHasFlavour(true);
		blockWoodenStair2 = new BlockIEStairs("woodenStairs2",blockTreatedWood,2).setHasFlavour(true);
		blockStoneDevice = new BlockStoneDevices();
		blockStoneDecoration = new BlockStoneDecoration();
		blockStoneDecoration2 = new BlockStoneDecoration2();
		addDecoration();
		addShapedBlocks();
		addConnectors();
		addDevices();
		blockConcreteStair = new BlockIEStairs("concreteStairs",blockStoneDecoration,4);
		blockConcreteTileStair = new BlockIEStairs("concreteTileStairs",blockStoneDecoration,5);
		blockCrop = new BlockIECrop("hemp", "0B","1B","2B","3B","4B","0T");
		blockFakeLight = new BlockFakeLight();
		blockBalloon = new BlockBalloon();
		blockShaderBanner = new BlockShaderBanner("shaderBanner", false);
		blockShaderBannerWall = new BlockShaderBanner("shaderBannerWall", true);

		itemMetal = new ItemIEBase("metal", 64,
				"ingotCopper","ingotAluminum","ingotLead","ingotSilver","ingotNickel","ingotConstantan","ingotElectrum","ingotSteel",  
				"dustIron","dustGold","dustCopper","dustAluminum","dustLead","dustSilver","dustNickel","dustConstantan","dustElectrum",
				"dustCoke","dustQuartz","dustHOPGraphite","ingotHOPGraphite",
				"nuggetIron","nuggetCopper","nuggetAluminum","nuggetLead","nuggetSilver","nuggetNickel","nuggetConstantan","nuggetElectrum","nuggetSteel",
				"plateIron","plateCopper","plateAluminum","plateLead","plateSilver","plateNickel","plateConstantan","plateElectrum","plateSteel",
				"dustSteel","plateGold","ingotUranium","dustUranium","nuggetUranium","plateUranium",
				"rawAluminum","rawLead","rawSilver","rawNickel","rawUranium","plateHOPGraphite","nuggetNetherite");

		itemMaterial = new ItemIEBase("material", 64,
				"treatedStick","waterwheelSegment","windmillBlade","hempFiber","fabric","windmillBladeAdvanced",
				"coalCoke",
				"gunpartBarrel","gunpartDrum","gunpartGrip","gunpartHammer",
				"componentIron","componentSteel","slag", "stickIron","stickSteel","stickAluminum",
				"dustSaltpeter","dustSulfur","dustWood","ersatzLeather","plateDuroplast",
				"electronTube","circuitBoard","componentElectronic","componentElectronicAdv","lightBulb",
				"wireCopper","wireElectrum","wireAluminum","wireSteel","wireLead","stickNetherite").setMetaHidden(7, 8, 10);

		itemSeeds = new ItemIESeed(blockCrop,"hemp");
		MinecraftForge.addGrassSeed(new ItemStack(itemSeeds), 5);
		itemWireCoil = new ItemWireCoil();
		itemHammer = new ItemHammer();
		itemWirecutter = new ItemWirecutter();
		itemTool = new ItemIETool();
		itemsSteelTools = new Item[]{
				ItemSteelTools.register(new ItemSteelTools.Sword(), "sword_steel"),
				ItemSteelTools.register(new ItemSteelTools.Pickaxe(), "pickaxe_steel"),
				ItemSteelTools.register(new ItemSteelTools.Axe(), "axe_steel"),
				ItemSteelTools.register(new ItemSteelTools.Shovel(), "shovel_steel"),
				ItemSteelTools.register(new ItemSteelTools.Hoe(), "hoe_steel")
		};
		for(int i=0; i<4; i++)
		{
			itemsSteelArmor[i] = new ItemIEArmor(IEMaterials.STEEL_ARMOR, "steel", "ingotSteel", i);
			itemsFaradaySuit[i] = new ItemFaradaySuit(i);
		}
		itemToolbox = new ItemToolbox();
		itemMinecart = new ItemIEMinecart();
		itemLogicCircuit = new ItemLogicCircuitBoard();
		itemRevolver = new ItemRevolver();
		itemSpeedloader = new ItemSpeedloader();
		itemRevolverPart = new ItemRevolverPart();
		itemBullet = new ItemBullet();
		itemFluidContainers = new ItemFluidContainers();
		itemDrill = new ItemDrill();
		itemDrillhead = new ItemDrillhead();
		itemBuzzsaw = new ItemBuzzsaw();
		itemToolUpgrades = new ItemToolUpgrade();
		itemSkyhook = new ItemSkyhook();
		itemBlueprint = new ItemEngineersBlueprint();
		itemPotionBucket = new ItemPotionBucket();
		itemSawblade = new ItemSawblade("sawblade", 10000, 8, 9);
		itemRockcutter = new ItemSawblade.Rockcutter("rockcutter", 5000, 8, 9);
		itemGrindingDisk = new ItemSawblade.GrindingDisk("grindingdisk", 4000, 20, 9);
		itemGraphiteElectrode = new ItemGraphiteElectrode();
		itemShader = new ItemShader();
		itemShaderBag = new ItemShaderBag();
		ShaderRegistry.itemShader = itemShader;
		ShaderRegistry.itemShaderBag = itemShaderBag;
		if(BannerPattern.isAvailable())
			itemBannerPattern = new ItemBannerPattern();
		itemFakeIcons =  new ItemIEBase("fakeIcon", 1, "birthday","lucky")
		{
			@Override
			public void getSubItems(Item item, CreativeTabs tab, List list)
			{
			}
		};
		itemJerrycan = new ItemJerrycan();
		itemChemthrower = new ItemChemthrower();
		itemRailgun= new ItemRailgun();
		itemPowerpack = new ItemPowerpack();
		itemShield = new ItemShield();
		itemGlider = new ItemGlider();
		itemEarmuffs = new ItemEarmuffs();
		itemMaintenanceKit = new ItemMaintenanceKit();
		itemFluorescentTube = new ItemFluorescentTube();
		itemRobotWolf = new ItemRobotWolf();
		itemFertilizer = new ItemFertilizer();
		itemMold = new ItemIEBase("mold", 1, "plate","gear","rod","packing4","packing9","unpacking","wire","bulletCasing");

		fluidCreosote = registerFluid("creosote", 1230, 2000, "creosote");
		fluidPlantoil = registerFluid("plantoil", 920, 1000, "plantoil");
		fluidEthanol = registerFluid("ethanol", 790, 1000, "ethanol");
		fluidBiodiesel = registerFluid("biodiesel", 880, 1000, "biodiesel");
		fluidConcrete = registerFluid("concrete", 2400, 4000, "concrete");
		fluidRedstoneAcid = registerFluid("redstone_acid", 1200, 1000, "redstone_acid");
		fluidAcetaldehyde = registerFluid("acetaldehyde", 788, 210, "acetaldehyde");
		fluidPhenolicResin = registerFluid("phenolic_resin", 1100, 2800, "resin");
		fluidPotion = new FluidPotion();
		FluidRegistry.registerFluid(fluidPotion);
		ownFluids.put(fluidPotion, "potion");
		fluidHerbicide = registerFluid("herbicide", 1100, 1000, "herbicide");
		fluidHighPowerBiodiesel = registerFluid("high_power_biodiesel", 910, 1000, "biodiesel");
		for(Fluid fluid : new Fluid[]{fluidCreosote,fluidPlantoil,fluidEthanol,fluidBiodiesel,fluidRedstoneAcid,fluidAcetaldehyde,fluidPhenolicResin,fluidHerbicide,fluidHighPowerBiodiesel})
			if(!fluid.canBePlacedInWorld())
				new BlockIEFluidLegacy("fluid_"+fluid.getName(), fluid, Material.water);
		blockFluidConcrete = new BlockIEFluidConcreteLegacy("fluidConcrete", fluidConcrete);

		//Ore Dict
		registerToOreDict("ore", blockOres);
		registerToOreDict("ore", blockDeepslateOres);
		registerToOreDict("blockRaw", blockRawStorage);
		registerToOreDict("block", blockStorage);
		registerToOreDict("blockSheetmetal", blockSheetmetal);
		registerToOreDict("slabSheetmetal", blockSheetmetalSlabs);
		OreDictionary.registerOre("blockSheetmetalIron", new ItemStack(blockMetalDecoration,1,BlockMetalDecoration.META_sheetMetal));
		OreDictionary.registerOre("blockSheetmetalAluminum", new ItemStack(blockMetalDecoration2,1,BlockMetalDecoration2.META_sheetMetalAlu));
		OreDictionary.registerOre("blockSheetmetalLead", new ItemStack(blockMetalDecoration2,1,BlockMetalDecoration2.META_sheetMetalLead));
		OreDictionary.registerOre("blockSheetmetalSteel", new ItemStack(blockMetalDecoration2,1,BlockMetalDecoration2.META_sheetMetalSteel));
		OreDictionary.registerOre("blockSheetmetalColored", new ItemStack(blockSheetmetalColored,1,OreDictionary.WILDCARD_VALUE));
		OreDictionary.registerOre("slabSheetmetalColored", new ItemStack(blockSheetmetalColoredSlabs,1,OreDictionary.WILDCARD_VALUE));
		registerToOreDict("slab", blockStorageSlabs);
		registerToOreDict("", itemMetal);
		registerOre("Cupronickel",	null,new ItemStack(itemMetal,1,5),new ItemStack(itemMetal,1,15),new ItemStack(blockStorage,1,5),new ItemStack(itemMetal,1,27));

		OreDictionary.registerOre("seedIndustrialHemp", new ItemStack(itemSeeds));
		OreDictionary.registerOre("treatedStick", new ItemStack(itemMaterial,1,0));
		OreDictionary.registerOre("fabricHemp", new ItemStack(itemMaterial,1,4));
		OreDictionary.registerOre("fuelCoke", new ItemStack(itemMaterial,1,6));
		OreDictionary.registerOre("plankTreatedWood", new ItemStack(blockTreatedWood,1,OreDictionary.WILDCARD_VALUE));
		OreDictionary.registerOre("slabTreatedWood", new ItemStack(blockTreatedWoodSlabs,1,OreDictionary.WILDCARD_VALUE));
		OreDictionary.registerOre("blockFuelCoke", new ItemStack(blockStoneDevice,1,3));
		OreDictionary.registerOre("blockFuelCoke", new ItemStack(blockStoneDecoration,1,3));
		OreDictionary.registerOre("concrete", new ItemStack(blockStoneDecoration,1,4));
		OreDictionary.registerOre("concrete", new ItemStack(blockStoneDecoration,1,5));
		OreDictionary.registerOre("fenceSteel", new ItemStack(blockMetalDecoration,1,BlockMetalDecoration.META_fence));
		OreDictionary.registerOre("fenceAluminum", new ItemStack(blockMetalDecoration,1,BlockMetalDecoration.META_aluminiumFence));
		OreDictionary.registerOre("itemSlag", new ItemStack(itemMaterial,1,13));
		OreDictionary.registerOre("stickIron", new ItemStack(itemMaterial,1,14));
		OreDictionary.registerOre("stickNetherite", new ItemStack(itemMaterial,1,32));
		OreDictionary.registerOre("nuggetNetherite", new ItemStack(itemMetal,1,51));
		OreDictionary.registerOre("stickSteel", new ItemStack(itemMaterial,1,15));
		OreDictionary.registerOre("stickAluminum", new ItemStack(itemMaterial,1,16));
		registerToOreDict("", itemMaterial, 17,18,19, 27,28,29,30,31);
		OreDictionary.registerOre("itemLeather", new ItemStack(itemMaterial,1,20));
		OreDictionary.registerOre("itemLeather", new ItemStack(Items.leather));
		OreDictionary.registerOre("platePlastic", new ItemStack(itemMaterial,1,21));
		//Vanilla OreDict
		OreDictionary.registerOre("bricksStone", new ItemStack(Blocks.stonebrick));
		OreDictionary.registerOre("blockIce", new ItemStack(Blocks.ice));
		OreDictionary.registerOre("blockPackedIce", new ItemStack(Blocks.packed_ice));
		OreDictionary.registerOre("craftingTableWood", new ItemStack(Blocks.crafting_table));
		OreDictionary.registerOre("rodBlaze", new ItemStack(Items.blaze_rod));
		OreDictionary.registerOre("charcoal", new ItemStack(Items.coal,1,1));
		//Fluid Containers
		ItemFluidContainers.registerContainers();
		//Mining
		blockStorage.setHarvestLevel("pickaxe", 1, 0);//Copper
		blockStorage.setHarvestLevel("pickaxe", 1, 1);//Aluminium
		blockStorage.setHarvestLevel("pickaxe", 2, 2);//Lead
		blockStorage.setHarvestLevel("pickaxe", 2, 3);//Silver
		blockStorage.setHarvestLevel("pickaxe", 2, 4);//Nickel
		blockStorage.setHarvestLevel("pickaxe", 2, 5);//Constantan
		blockStorage.setHarvestLevel("pickaxe", 2, 6);//Electrum
		blockStorage.setHarvestLevel("pickaxe", 2, 7);//Steel
		blockStorage.setHarvestLevel("pickaxe", 2, 8);//Uranium

		if(Loader.isModLoaded("etfuturum"))
			for(int i=0; i<5; i++)
				EtFuturumHelper.addDeepslateOre(blockOres, i+1, blockDeepslateOres, i);

		addConfiguredWorldgen(blockOres,0, "ore_copper");
		addConfiguredWorldgen(blockOres,1, "ore_bauxite");
		addConfiguredWorldgen(blockOres,2, "ore_lead");
		addConfiguredWorldgen(blockOres,3, "ore_silver");
		addConfiguredWorldgen(blockOres,4, "ore_nickel");
	}
	private static void addDevices()
	{
		blockCrate = new BlockCrate("crate", "crate", 2, 5);
		blockCrate.setFlammable(true);
		blockReinforcedCrate = new BlockCrate("reinforcedCrate", "reinforced_crate", 2, 1200);
		blockCapacitorLV = BlockDevice.metal("capacitorLV", "capacitor_lv", ItemBlockCapacitor.class, () -> new TileEntityCapacitor(0), Placement.NORTH).setSolid().setComparator();
		blockCapacitorMV = BlockDevice.metal("capacitorMV", "capacitor_mv", ItemBlockCapacitor.class, () -> new TileEntityCapacitor(1), Placement.NORTH).setSolid().setComparator();
		blockCapacitorHV = BlockDevice.metal("capacitorHV", "capacitor_hv", ItemBlockCapacitor.class, () -> new TileEntityCapacitor(2), Placement.NORTH).setSolid().setComparator();
		blockCapacitorCreative = BlockDevice.metal("capacitorCreative", "capacitor_creative", ItemBlockCapacitor.class, () -> new TileEntityCapacitor(3), Placement.NORTH).setSolid().setComparator();
		blockDynamo = BlockDevice.metal("dynamo", "dynamo", TileEntityDynamo::new, Placement.TO_PLAYER).setSolid();
		blockThermoelectricGen = BlockDevice.metal("thermoelectricGen", "thermoelectric_generator", TileEntityThermoelectricGen::new, Placement.NORTH).setSolid();
		blockFurnaceHeater = BlockDevice.metal("furnaceHeater", "furnace_heater", TileEntityFurnaceHeater::new, Placement.LOOKED_AT_3D).setSolid();
		blockBlastFurnacePreheater = BlockDevice.metal("blastFurnacePreheater", "blastfurnace_preheater", TileEntityBlastFurnacePreheater::new, Placement.LOOKED_AT).setParts(3);
		blockChargingStation = BlockDevice.metal("chargingStation", "charging_station", TileEntityChargingStation::new, Placement.TO_PLAYER).setGlass().setComparator();
		blockWoodenBarrel = BlockDevice.wood("woodenBarrel", "wooden_barrel", TileEntityWoodenBarrel::new, Placement.NORTH).setSolid().setComparator();
		blockMetalBarrel = new BlockDevice("metalBarrel", "metal_barrel", Material.iron, Block.soundTypeMetal, 2, 5, TileEntityMetalBarrel::new, Placement.NORTH).setSolid().setComparator();
		blockFluidPlacer = BlockDevice.metal("fluidPlacer", "fluid_placer", TileEntityFluidPlacer::new, Placement.NORTH);
		blockPipeValve = BlockDevice.metal("pipeValve", "pipe_valve", TileEntityPipeValve::new, Placement.ATTACHED);
		for(ConveyorType type : new ConveyorType[]{ConveyorBasic.TYPE, ConveyorRedstone.TYPE, ConveyorDropper.TYPE, ConveyorVertical.TYPE, ConveyorSplitter.TYPE, ConveyorExtract.TYPE})
			ConveyorHandler.registerType(type);
		for(ConveyorType type : ConveyorHandler.getTypes())
			new BlockConveyor(type);
		String[] chutes = {"iron", "steel", "aluminum", "copper"};
		for(int i=0; i<4; i++)
			blockChutes[i] = BlockDevice.metal("chute"+StringUtils.capitalize(chutes[i]), "chute_"+chutes[i], TileEntityChute::new, Placement.LOOKED_AT);
		for(int i=0; i<16; i++)
			blockColoredChutes[i] = BlockDevice.metal("chuteColored"+StringUtils.remove(WordUtils.capitalize(DYES[i], '_'), '_'), "chute_colored_"+DYES[i], TileEntityChute::new, Placement.LOOKED_AT);
		blockElectromagnet = BlockDevice.metal("electromagnet", "electromagnet", TileEntityElectromagnet::new, Placement.TO_PLAYER_3D);
		blockTeslaCoil = BlockDevice.metalAhead("teslaCoil", "tesla_coil", TileEntityTeslaCoil::new, Placement.SIDE);
		blockTurretGun = BlockDevice.metal("turretGun", "turret_gun", TileEntityTurretGun::new, Placement.LOOKED_AT).setParts(2);
		blockTurretChem = BlockDevice.metal("turretChem", "turret_chem", TileEntityTurretChem::new, Placement.LOOKED_AT).setParts(2);
		blockFluidPipe = BlockDevice.metal("fluidPipe", "fluid_pipe", TileEntityFluidPipe::new, Placement.NORTH);
		blockFluidPump = BlockDevice.metal("fluidPump", "fluid_pump", TileEntityFluidPump::new, Placement.NORTH).setParts(2);
		for(String name : new String[]{"treated_scaffold", "steel_scaffolding_standard", "steel_scaffolding_grate_top", "steel_scaffolding_wooden_top",
				"alu_scaffolding_standard", "alu_scaffolding_grate_top", "alu_scaffolding_wooden_top"})
			TileEntityFluidPipe.addCovering(CanonNames.instance().item("immersiveengineering:"+name));
		ConveyorHandler.registerMagnetSuppression(
				(entity, tile) -> entity.getEntityData().setBoolean(Lib.MAGNET_PREVENT_NBT, true),
				(entity, tile) -> entity.getEntityData().removeTag(Lib.MAGNET_PREVENT_NBT));
		blockTurntable = BlockDevice.wood("turntable", "turntable", TileEntityTurntable::new, Placement.LOOKED_AT_3D).setSolid();
		blockSampleDrill = BlockDevice.metal("sampleDrill", "sample_drill", TileEntitySampleDrill::new, Placement.NORTH).setParts(3);
		blockCoresample = new BlockDevice("coresample", "coresample", Material.rock, Block.soundTypeStone, 2, 10, ItemCoresample.class, TileEntityCoresample::new, Placement.TO_PLAYER);
		blockCloche = BlockDevice.metal("cloche", "cloche", TileEntityCloche::new, Placement.LOOKED_AT).setParts(3).setGlass();
		blockWatermill = new BlockWatermill();
		blockWindmill = BlockDevice.wood("windmill", "windmill", TileEntityWindmill::new, Placement.WALL_OR_TO_PLAYER);
		blockMachineInterface = BlockDevice.wood("machineInterface", "machine_interface", TileEntityMachineInterface::new, Placement.WALL_OR_LOOKED_AT).setSolid();
		blockFluidSorter = BlockDevice.wood("fluidSorter", "fluid_sorter", TileEntityFluidSorter::new, Placement.NORTH).setSolid();
		blockSorter = BlockDevice.wood("sorter", "sorter", TileEntitySorter::new, Placement.NORTH).setSolid();
		blockItemBatcher = BlockDevice.wood("itemBatcher", "item_batcher", TileEntityItemBatcher::new, Placement.LOOKED_AT_3D).setSolid();
		blockLogicUnit = BlockDevice.wood("logicUnit", "logic_unit", TileEntityLogicUnit::new, Placement.LOOKED_AT).setGlass();
		blockCircuitTable = new BlockDesk("circuitTable", "circuit_table", TileEntityCircuitTable::new);
		blockToolbox = BlockDevice.metal("toolboxBlock", "toolbox_block", TileEntityToolbox::new, Placement.TO_PLAYER).setHidden();
		blockBlueprintShelf = BlockDevice.wood("blueprintShelf", "blueprint_shelf", TileEntityBlueprintShelf::new, Placement.TO_PLAYER_3D_NOT_DOWN);
		blockHatch = BlockDevice.metal("hatch", "hatch", TileEntityHatch::new, Placement.SIDE);
		blockCraftingTable = BlockDevice.wood("craftingTable", "craftingtable", TileEntityCraftingTable::new, Placement.LOOKED_AT);
		blockWorkbench = new BlockDesk("workbench", "workbench", TileEntityModWorkbench::new);
	}

	private static void addConnectors()
	{
		blockConnectorLV = new BlockConnector("connectorLV", "connector_lv", () -> new TileEntityEnergyConnector(0, false), Placement.ATTACHED);
		blockConnectorLVRelay = new BlockConnector("connectorLVRelay", "connector_lv_relay", () -> new TileEntityEnergyConnector(0, true), Placement.ATTACHED);
		blockConnectorMV = new BlockConnector("connectorMV", "connector_mv", () -> new TileEntityEnergyConnector(1, false), Placement.ATTACHED);
		blockConnectorMVRelay = new BlockConnector("connectorMVRelay", "connector_mv_relay", () -> new TileEntityEnergyConnector(1, true), Placement.ATTACHED);
		blockConnectorHV = new BlockConnector("connectorHV", "connector_hv", () -> new TileEntityEnergyConnector(2, false), Placement.ATTACHED);
		blockConnectorHVRelay = new BlockConnector("connectorHVRelay", "connector_hv_relay", () -> new TileEntityEnergyConnector(2, true), Placement.ATTACHED);
		blockConnectorStructural = new BlockConnector("connectorStructural", "connector_structural", TileEntityConnectorStructural::new, Placement.ATTACHED);
		blockConnectorRedstone = new BlockConnector("connectorRedstone", "connector_redstone", TileEntityConnectorRedstone::new, Placement.ATTACHED);
		blockConnectorProbe = new BlockConnector("connectorProbe", "connector_probe", TileEntityConnectorProbe::new, Placement.ATTACHED).setGlass();
		blockConnectorBundled = new BlockConnector("connectorBundled", "connector_bundled", TileEntityConnectorBundled::new, Placement.ATTACHED);
		blockRedstoneStateCell = new BlockConnector("redstoneStateCell", "redstone_state_cell", TileEntityRedstoneStateCell::new, Placement.ATTACHED);
		blockRedstoneTimer = new BlockConnector("redstoneTimer", "redstone_timer", TileEntityRedstoneTimer::new, Placement.ATTACHED);
		blockRedstoneSwitchboard = new BlockConnector("redstoneSwitchboard", "redstone_switchboard", TileEntityRedstoneSwitchboard::new, Placement.WALL_OR_LOOKED_AT);
		blockSiren = new BlockConnector("siren", "siren", TileEntitySiren::new, Placement.LOOKED_AT_3D_NOT_DOWN);
		blockBreakerSwitch = new BlockConnector("breakerSwitch", "breaker_switch", TileEntityBreakerSwitch::new, Placement.ATTACHED);
		blockRedstoneBreaker = new BlockConnector("redstoneBreaker", "redstone_breaker", TileEntityRedstoneBreaker::new, Placement.ATTACHED);
		blockCurrentTransformer = new BlockConnector("currentTransformer", "current_transformer", TileEntityEnergyMeter::new, Placement.TO_PLAYER).setParts(2).setComparator();
		blockTransformer = new BlockConnector("transformer", "transformer", () -> new TileEntityTransformer(false), Placement.LOOKED_AT).setParts(3);
		blockTransformerHV = new BlockConnector("transformerHV", "transformer_hv", () -> new TileEntityTransformer(true), Placement.LOOKED_AT).setParts(3);
		blockPostTransformer = new BlockConnector("postTransformer", "post_transformer", TileEntityPostTransformer::new, Placement.POST);
		blockElectricLantern = new BlockConnector("electricLantern", "electric_lantern", TileEntityElectricLantern::new, Placement.DOWN);
		blockFloodlight = new BlockConnector("floodlight", "floodlight", TileEntityFloodlight::new, Placement.SIDE).setGlass();
		blockFeedthrough = new BlockFeedthrough();
	}


	/** The canonical building blocks, which exist only as cubes, slabs, stairs and walls */
	private static void addShapedBlocks()
	{
		SoundType stone = Block.soundTypeStone;
		SoundType metal = Block.soundTypeMetal;
		SoundType wood = Block.soundTypeWood;
		blockTreatedPost = new BlockPost("treatedPost", "treated_post", Material.wood, wood, 2, 5);
		blockTreatedWallmount = new BlockWallmount("treatedWallmount", "treated_wallmount", Material.wood, wood, 2, 5);
		blockTreatedCatwalk = new BlockCatwalk("treatedCatwalk", "treated_catwalk", Material.wood, wood, 2, 5);
		blockTreatedCatwalkStairs = new BlockCatwalkStairs("treatedCatwalkStairs", "treated_catwalk_stairs", Material.wood, wood, 2, 5);
		blockTreatedWindow = new BlockWindow("treatedWindow", "treated_window", Material.wood, wood, 2, 5);
		blockTreatedFenceGate = new BlockIEFenceGate("treatedFenceGate", "treated_fence_gate", Material.wood, wood, 2, 5);
		blockSteelPost = new BlockPost("steelPost", "steel_post", Material.iron, metal, 3, 15);
		blockSteelWallmount = new BlockWallmount("steelWallmount", "steel_wallmount", Material.iron, metal, 3, 15);
		blockSteelCatwalk = new BlockCatwalk("steelCatwalk", "steel_catwalk", Material.iron, metal, 3, 15);
		blockSteelCatwalkStairs = new BlockCatwalkStairs("steelCatwalkStairs", "steel_catwalk_stairs", Material.iron, metal, 3, 15);
		blockSteelWindow = new BlockWindow("steelWindow", "steel_window", Material.iron, metal, 3, 15);
		blockSteelFenceGate = new BlockIEFenceGate("steelFenceGate", "steel_fence_gate", Material.iron, metal, 3, 15);
		blockAluminumPost = new BlockPost("aluminumPost", "alu_post", Material.iron, metal, 3, 15);
		blockAluminumWallmount = new BlockWallmount("aluminumWallmount", "alu_wallmount", Material.iron, metal, 3, 15);
		blockAluminumCatwalk = new BlockCatwalk("aluminumCatwalk", "alu_catwalk", Material.iron, metal, 3, 15);
		blockAluminumCatwalkStairs = new BlockCatwalkStairs("aluminumCatwalkStairs", "alu_catwalk_stairs", Material.iron, metal, 3, 15);
		blockAluminumWindow = new BlockWindow("aluminumWindow", "alu_window", Material.iron, metal, 3, 15);
		blockAluminumFenceGate = new BlockIEFenceGate("aluminumFenceGate", "alu_fence_gate", Material.iron, metal, 3, 15);
		blockReinforcedWindow = new BlockWindow("reinforcedWindow", "reinforced_window", Material.iron, metal, 20, 1200);
		blockTreatedDoor = new BlockIEDoor("treatedDoor", "treated_door", "door_treated", Material.wood, wood, 2, 5);
		blockTreatedDoorFramed = new BlockIEDoor("treatedDoorFramed", "treated_door_framed", "door_treated_framed", Material.wood, wood, 2, 5);
		blockSteelDoor = new BlockIEDoor("steelDoor", "steel_door", "door_steel", Material.iron, metal, 3, 15);
		blockTreatedTrapdoor = new BlockIETrapdoor("treatedTrapdoor", "treated_trapdoor", Material.wood, wood, 2, 5);
		blockTreatedTrapdoorFramed = new BlockIETrapdoor("treatedTrapdoorFramed", "treated_trapdoor_framed", Material.wood, wood, 2, 5);
		blockSteelTrapdoor = new BlockIETrapdoor("steelTrapdoor", "steel_trapdoor", Material.iron, metal, 3, 15);
		blockMetalLadder = new BlockMetalLadder("metalLadder", "metal_ladder_none", false);
		blockMetalLadderSteel = new BlockMetalLadder("metalLadderSteel", "metal_ladder_steel", true);
		blockMetalLadderAluminum = new BlockMetalLadder("metalLadderAluminum", "metal_ladder_alu", true);
		blockLantern = new BlockLantern("lantern", "lantern");
		blockCagelamp = new BlockLantern.Cagelamp("cagelamp", "cagelamp");
		blockWarningSign = new BlockWarningSign();
		blockConcreteSprayed = new BlockPlainShape.SprayedConcrete();
		blockConcreteSheet = new BlockPlainShape("concreteSheet", "concrete_sheet", Material.rock, stone, 2, 20, .0625);
		blockConcreteQuarter = new BlockPlainShape("concreteQuarter", "concrete_quarter", Material.rock, stone, 2, 20, .25);
		blockConcreteThreeQuarter = new BlockPlainShape("concreteThreeQuarter", "concrete_three_quarter", Material.rock, stone, 2, 20, .75);
		blockSawdust = new BlockSawdust();
		blockCushion = new BlockPlainShape.Cushion();
		blockStripCurtain = new BlockStripCurtain();
		blockGunpowderBarrel = new BlockGunpowderBarrel();
		blockPottedHemp = new BlockPottedHemp();
		blockRazorWire = new BlockRazorWire();
		itemTreatedSign = addSign("treatedSign", "treated_wood", "sign_treated", false);
		itemSteelSign = addSign("steelSign", "steel", "sign_steel", false);
		itemAluminumSign = addSign("aluminumSign", "aluminum", "sign_aluminum", false);
		itemTreatedHangingSign = addSign("treatedHangingSign", "treated_wood", "sign_treated_hanging", true);
		itemSteelHangingSign = addSign("steelHangingSign", "steel", "sign_steel_hanging", true);
		itemAluminumHangingSign = addSign("aluminumHangingSign", "aluminum", "sign_aluminum_hanging", true);
	}
	private static Item addSign(String name, String texture, String icon, boolean hanging)
	{
		boolean wood = texture.equals("treated_wood");
		return new ItemIESign(name, new BlockIESign(name+"Standing", texture, hanging, false, wood), new BlockIESign(name+"Wall", texture, hanging, true, wood), icon);
	}

	private static void addDecoration()
	{
		SoundType stone = Block.soundTypeStone;
		SoundType metal = Block.soundTypeMetal;
		SoundType wood = Block.soundTypeWood;
		blockStoneBricks = new BlockIECubes("stoneBricks", Material.rock, stone,
				new Cube("slagBrick",2,8,"stone_decoration/slag_brick/slag_brick").variants(8),
				new Cube("clinkerBrick",2,8,"stone_decoration/clinker_brick/clinker_brick").variants(8),
				new Cube("hempcreteBrick",1.75f,10,"stone_decoration/hempcrete_brick/hempcrete_brick").variants(8),
				new Cube("hempcreteBrickCracked",1.75f,10,"stone_decoration/hempcrete_brick_cracked"),
				new Cube("hempcreteChiseled",2,10,"stone_decoration/hempcrete_chiseled"),
				new Cube("concreteBrick",1.75f,10,"stone_decoration/concrete_brick/concrete_brick").variants(8),
				new Cube("concreteBrickCracked",1.75f,10,"stone_decoration/concrete_brick_cracked"),
				new Cube("concreteChiseled",2,10,"stone_decoration/concrete_chiseled"),
				new Cube("concreteLeaded",2,100,"stone_decoration/concrete_leaded"),
				new Cube("concreteReinforced",20,1200,"stone_decoration/concrete_reinforced"),
				new Cube("concreteReinforcedTile",20,1200,"stone_decoration/concrete_reinforced_tile"));
		blockStonePillars = new BlockIEPillars("stonePillars", Material.rock, stone,
				new Cube("hempcretePillar",2,10,"stone_decoration/hempcrete/hempcrete0","stone_decoration/hempcrete_pillar"),
				new Cube("concretePillar",2,10,"stone_decoration/concrete_tile/concrete_tile0","stone_decoration/concrete_pillar"));
		blockClinkerBrick = new BlockClinkerBrick();
		blockFalling = new BlockIEFalling("falling", Block.soundTypeGravel,
				new Cube("slagGravel",.6f,.6f,"stone_decoration/slag_gravel/slag_gravel").variants(8).tool("shovel",0),
				new Cube("gritSand",.6f,.6f,"stone_decoration/grit_sand/grit_sand").variants(8).tool("shovel",0));
		blockStoneGlass = new BlockIECubes("stoneGlass", Material.rock, stone,
				new Cube("slagGlass",.5f,.5f,"stone_decoration/slag_glass"),
				new Cube("duroplast",.5f,.5f,"stone_decoration/duroplast")).setGlass(true).setMetaLightOpacity(0, 8);
		blockSheetmetal = new BlockIECubes("sheetmetal", Material.iron, metal,
				sheetmetal("Copper"), sheetmetal("Constantan"), sheetmetal("Electrum"), sheetmetal("Gold"), sheetmetal("Nickel"), sheetmetal("Silver"), sheetmetal("Uranium"));
		Cube[] colored = new Cube[16];
		for(int i=0; i<16; i++)
			colored[i] = new Cube(ItemDye.field_150923_a[15-i], 2, 2, "metal/sheetmetal_"+DYES[i]).noToolNeeded();
		blockSheetmetalColored = new BlockIECubes("sheetmetalColored", Material.iron, metal, colored);
		blockScaffolding = new BlockIEScaffolding();
		blockCoils = new BlockIEPillars("coilBlock", Material.iron, metal,
				new Cube("lv",3,15,"metal_decoration/coil_lv_top","metal_decoration/coil_lv_side"),
				new Cube("mv",3,15,"metal_decoration/coil_mv_top","metal_decoration/coil_mv_side"),
				new Cube("hv",3,15,"metal_decoration/coil_hv_top","metal_decoration/coil_hv_side"));
		blockMetalEngineering = new BlockIECubes("metalEngineering", Material.iron, metal,
				new Cube("resonanzEngineering",3,15,"metal_decoration/resonanz_engineering"));
		blockWoodenEngineering = new BlockIECubes("woodenEngineering", Material.wood, wood,
				new Cube("basicEngineering",2,5,"wooden_decoration/basic_engineering").tool("axe",0),
				new Cube("fiberboard",1.25f,1,"wooden_decoration/fiberboard").tool("axe",0));

		for(int i=0; i<9; i++)
			((BlockIESlabs)blockStorageSlabs).setBase(i, blockStorage, i);
		blockStoneSlabs = new BlockIESlabs("stoneSlab", Material.rock, "hempcrete","concrete","concreteTile","slagBrick","clinkerBrick","hempcreteBrick",
				"concreteBrick","concreteLeaded","concreteReinforced","concreteReinforcedTile","cokeBrick","blastBrick","blastBrickReinforced","coalCoke","alloyBrick")
				.setBase(0, blockStoneDecoration, 0).setBase(1, blockStoneDecoration, 4).setBase(2, blockStoneDecoration, 5)
				.setBase(3, blockStoneBricks, 0).setBase(4, blockStoneBricks, 1).setBase(5, blockStoneBricks, 2).setBase(6, blockStoneBricks, 5)
				.setBase(7, blockStoneBricks, 8).setBase(8, blockStoneBricks, 9).setBase(9, blockStoneBricks, 10)
				.setBase(10, blockStoneDecoration, 1).setBase(11, blockStoneDecoration, 2).setBase(12, blockStoneDecoration, 6)
				.setBase(13, blockStoneDecoration, 3).setBase(14, blockStoneDecoration2, 0);
		blockGlassSlabs = new BlockIESlabs("glassSlab", Material.rock, "insulatingGlass").setBase(0, blockStoneDevice, 4);
		blockSheetmetalSlabs = new BlockIESlabs("sheetmetalSlab", Material.iron, "Copper","Constantan","Electrum","Gold","Nickel","Silver","Uranium","Iron","Aluminum","Lead","Steel")
				.setBase(7, blockMetalDecoration, BlockMetalDecoration.META_sheetMetal).setBase(8, blockMetalDecoration2, 0)
				.setBase(9, blockMetalDecoration2, 1).setBase(10, blockMetalDecoration2, 2);
		for(int i=0; i<7; i++)
			((BlockIESlabs)blockSheetmetalSlabs).setBase(i, blockSheetmetal, i);
		blockSheetmetalColoredSlabs = new BlockIESlabs("sheetmetalColoredSlab", Material.iron, blockSheetmetalColored.subNames);
		for(int i=0; i<16; i++)
			((BlockIESlabs)blockSheetmetalColoredSlabs).setBase(i, blockSheetmetalColored, i);
		blockTreatedWoodSlabs = new BlockIESlabs("treatedWoodSlab", Material.wood, blockTreatedWood.subNames);
		for(int i=0; i<3; i++)
			((BlockIESlabs)blockTreatedWoodSlabs).setBase(i, blockTreatedWood, i);
		blockScaffoldingSlabs = new BlockIESlabs("scaffoldingSlab", Material.iron, "steel","steelWooden","steelGrate","aluminum","aluminumWooden","aluminumGrate");
		ItemStack[] scaffoldings = {
				new ItemStack(blockMetalDecoration,1,BlockMetalDecoration.META_scaffolding), new ItemStack(blockMetalDecoration,1,BlockMetalDecoration.META_scaffolding2),
				new ItemStack(blockScaffolding,1,0), new ItemStack(blockMetalDecoration,1,BlockMetalDecoration.META_aluminiumScaffolding),
				new ItemStack(blockMetalDecoration,1,BlockMetalDecoration.META_aluminiumScaffolding2), new ItemStack(blockScaffolding,1,1)};
		for(int i=0; i<6; i++)
		{
			BlockIEBase base = (BlockIEBase)Block.getBlockFromItem(scaffoldings[i].getItem());
			((BlockIESlabs)blockScaffoldingSlabs).setBase(i, base, scaffoldings[i].getItemDamage());
			addStairs("scaffoldingStairs_"+blockScaffoldingSlabs.subNames[i], base, scaffoldings[i].getItemDamage());
		}

		addStairs("slagBrickStairs", blockStoneBricks, 0);
		addStairs("clinkerBrickStairs", blockStoneBricks, 1);
		addStairs("hempcreteStairs", blockStoneDecoration, 0);
		addStairs("hempcreteBrickStairs", blockStoneBricks, 2);
		addStairs("concreteBrickStairs", blockStoneBricks, 5);
		addStairs("concreteLeadedStairs", blockStoneBricks, 8);
		blockWalls = new BlockIEWalls("wall",
				new ItemStack(blockStoneBricks,1,0), new ItemStack(blockStoneBricks,1,1), new ItemStack(blockStoneDecoration,1,0), new ItemStack(blockStoneBricks,1,2),
				new ItemStack(blockStoneDecoration,1,4), new ItemStack(blockStoneBricks,1,5), new ItemStack(blockStoneDecoration,1,5), new ItemStack(blockStoneBricks,1,8))
				.setTexture(0, "stone_decoration/slag_brick/slag_brick_top", "stone_decoration/slag_brick/slag_brick_wall", 8)
				.setTexture(1, "stone_decoration/clinker_brick/clinker_brick_top", "stone_decoration/clinker_brick/clinker_brick_wall", 8)
				.setTexture(7, "stone_decoration/concrete_leaded_wall_top", "stone_decoration/concrete_leaded", 0);
	}
	/** In the order of wool, unlike the dyes themselves */
	private static final String[] DYES = {"white","orange","magenta","light_blue","yellow","lime","pink","gray","light_gray","cyan","purple","blue","brown","green","red","black"};
	private static Cube sheetmetal(String metal)
	{
		return new Cube(metal, 2, 2, "metal/sheetmetal_"+metal.toLowerCase(Locale.ENGLISH)).noToolNeeded();
	}
	private static void addStairs(String name, BlockIEBase base, int meta)
	{
		blockStairs.put(name, new BlockIEStairs(name, base, meta));
	}

	public static void init()
	{
		IEShaders.init();
		/**TILEENTITIES*/
		registerTile(TileEntityIESlab.class);

		registerTile(TileEntityWoodenCrate.class);
		registerTile(TileEntityModWorkbench.class);
		registerTile(TileEntityWoodenBarrel.class);

		registerTile(TileEntityCapacitor.class);
		registerTile(TileEntityFluidPlacer.class);
		registerTile(TileEntityPipeValve.class);
		ToolboxTypes.register();
		registerTile(TileEntityTurntable.class);
		registerTile(TileEntityCoresample.class);
		registerTile(TileEntityCloche.class);
		registerTile(TileEntityWatermill.class);
		registerTile(TileEntityWindmill.class);
		registerTile(TileEntityChute.class);
		registerTile(TileEntityTeslaCoil.class);
		registerTile(TileEntityTurretGun.class);
		registerTile(TileEntityTurretChem.class);
		registerTile(TileEntityElectromagnet.class);
		registerTile(TileEntityMachineInterface.class);
		registerTile(TileEntityFluidSorter.class);
		registerTile(TileEntitySorter.class);
		registerTile(TileEntityItemBatcher.class);
		registerTile(TileEntityLogicUnit.class);
		registerTile(TileEntityCircuitTable.class);
		registerTile(TileEntityToolbox.class);
		registerTile(TileEntityBlueprintShelf.class);
		registerTile(TileEntityHatch.class);
		registerTile(TileEntityCraftingTable.class);
		registerTile(TileEntityDynamo.class);
		registerTile(TileEntityThermoelectricGen.class);
		registerTile(TileEntityConveyorBelt.class);
		registerTile(TileEntityFurnaceHeater.class);
		registerTile(TileEntitySampleDrill.class);


		registerTile(TileEntityStructuralArm.class);
		registerTile(TileEntityShaped.class);
		registerTile(TileEntityStripCurtain.class);
		registerTile(TileEntityRazorWire.class);
		registerTile(TileEntityIESign.class);

		registerTile(TileEntityEnergyConnector.class);
		registerTile(TileEntityConnectorStructural.class);
		registerTile(TileEntityConnectorRedstone.class);
		registerTile(TileEntityConnectorProbe.class);
		registerTile(TileEntityConnectorBundled.class);
		registerTile(TileEntityRedstoneStateCell.class);
		registerTile(TileEntityRedstoneTimer.class);
		registerTile(TileEntityRedstoneSwitchboard.class);
		registerTile(TileEntitySiren.class);
		registerTile(TileEntityBreakerSwitch.class);
		registerTile(TileEntityRedstoneBreaker.class);
		registerTile(TileEntityEnergyMeter.class);
		registerTile(TileEntityTransformer.class);
		registerTile(TileEntityPostTransformer.class);
		registerTile(TileEntityElectricLantern.class);
		registerTile(TileEntityFloodlight.class);
		registerTile(TileEntityFeedthrough.class);

		registerTile(TileEntityFluidPipe.class);
		registerTile(TileEntityFluidPump.class);
		registerTile(TileEntityMetalBarrel.class);
		registerTile(TileEntityChargingStation.class);
		registerTile(TileEntityBlastFurnacePreheater.class);

		registerTile(TileEntityFakeLight.class);


		registerTile(TileEntityBalloon.class);
		registerTile(TileEntityShaderBanner.class);

		/**ENTITIES*/
		EntityRegistry.registerModEntity(EntityRevolvershot.class, "revolverShot", 0, ImmersiveEngineering.instance, 64, 1, true);
		EntityRegistry.registerModEntity(EntitySkylineHook.class, "skylineHook", 1, ImmersiveEngineering.instance, 64, 1, true);
		EntityRegistry.registerModEntity(EntityGunpowderBarrel.class, "gunpowderBarrel", 20, ImmersiveEngineering.instance, 64, 10, true);
		EntityRegistry.registerModEntity(EntityRevolvershotHoming.class, "revolverShotHoming", 3, ImmersiveEngineering.instance, 64, 1, true);
		EntityRegistry.registerModEntity(EntityWolfpackShot.class, "revolverShotWolfpack", 4, ImmersiveEngineering.instance, 64, 1, true);
		EntityRegistry.registerModEntity(EntityRevolvershotFlare.class, "revolverShotFlare", 7, ImmersiveEngineering.instance, 128, 1, true);
		EntityRegistry.registerModEntity(EntityFireworkShot.class, "revolverShotFirework", 8, ImmersiveEngineering.instance, 64, 1, true);
		EntityRegistry.registerModEntity(EntityChemthrowerShot.class, "chemthrowerShot", 5, ImmersiveEngineering.instance, 64, 1, true);
		EntityRegistry.registerModEntity(EntityRailgunShot.class, "railgunShot", 6, ImmersiveEngineering.instance, 64, 5, true);
		EntityRegistry.registerModEntity(EntitySawblade.class, "sawblade", 9, ImmersiveEngineering.instance, 64, 5, true);
		EntityRegistry.registerModEntity(EntityFluorescentTube.class, "fluorescentTube", 10, ImmersiveEngineering.instance, 64, 10, true);
		EntityRegistry.registerModEntity(EntityRobotWolf.class, "robotWolf", 11, ImmersiveEngineering.instance, 80, 3, true);
		ShieldDisablingHandler.registerDisablingFunction(EntityPlayer.class, ItemShield::disable);
		EntityRegistry.registerModEntity(EntityMinecartCrate.class, "cartWoodenCrate", 30, ImmersiveEngineering.instance, 80, 3, true);
		EntityRegistry.registerModEntity(EntityMinecartCrate.Reinforced.class, "cartReinforcedCrate", 31, ImmersiveEngineering.instance, 80, 3, true);
		EntityRegistry.registerModEntity(EntityMinecartBarrel.class, "cartWoodenBarrel", 32, ImmersiveEngineering.instance, 80, 3, true);
		EntityRegistry.registerModEntity(EntityMinecartBarrel.Metal.class, "cartMetalBarrel", 33, ImmersiveEngineering.instance, 80, 3, true);
		int villagerId = Config.getInt("villager_engineer");
		VillagerRegistry.instance().registerVillagerId(villagerId);
		if (Config.getBoolean("buildVillage"))
		{
			VillagerRegistry.instance().registerVillageCreationHandler(new VillageEngineersHouse.VillageManager());
			try{
				MapGenStructureIO.func_143031_a(VillageEngineersHouse.class, "IEVillageEngineersHouse");
			}catch (Exception e){
				IELogger.error("Engineer's House not added to Villages");
			}
		}

		/**CRAFTING*/
		IERecipes.initCraftingRecipes();

		/**POTIONS*/
		IEPotions.init();
		blockFluidConcrete.setPotionEffects(new PotionEffect(Potion.moveSlowdown.id, 20, 3));
		setFluidEffect(fluidCreosote, IEPotions.flammable, 100, 0);
		setFluidEffect(fluidEthanol, Potion.confusion, 70, 0);
		setFluidEffect(fluidBiodiesel, IEPotions.flammable, 100, 1);
		setFluidEffect(fluidHighPowerBiodiesel, IEPotions.flammable, 100, 2);
		setFluidEffect(fluidRedstoneAcid, IEPotions.conductive, 100, 1);
		setFluidEffect(fluidAcetaldehyde, Potion.confusion, 70, 0);
		setFluidEffect(fluidPhenolicResin, IEPotions.sticky, 40, 1);

		GameRegistry.registerFuelHandler(new IEFuelHandler());


		IERecipes.initCrusherRecipes();

		IERecipes.initArcSmeltingRecipes();

		DieselHandler.registerDrillFuel(fluidBiodiesel);
		DieselHandler.registerDrillFuel(FluidRegistry.getFluid("fuel"));
		DieselHandler.registerDrillFuel(FluidRegistry.getFluid("biofuel"));
		DieselHandler.registerDrillFuel(FluidRegistry.getFluid("diesel"));

		DieselHandler.registerFuel(FluidRegistry.getFluid("fuel"), 375);
		DieselHandler.registerFuel(FluidRegistry.getFluid("diesel"), 175);

		ChemthrowerEffects.register();
		ChemthrowerHandler.registerEffect("oil", new ChemthrowerEffect_Potion(null,0, new PotionEffect(IEPotions.flammable.id,140,0),new PotionEffect(Potion.blindness.id,80,1)));
		ChemthrowerHandler.registerFlammable("oil");
		ChemthrowerHandler.registerEffect("fuel", new ChemthrowerEffect_Potion(null,0, IEPotions.flammable,100,1));
		ChemthrowerHandler.registerFlammable("fuel");
		ChemthrowerHandler.registerEffect("diesel", new ChemthrowerEffect_Potion(null,0, IEPotions.flammable,140,1));
		ChemthrowerHandler.registerFlammable("diesel");
		ChemthrowerHandler.registerEffect("kerosene", new ChemthrowerEffect_Potion(null,0, IEPotions.flammable,100,1));
		ChemthrowerHandler.registerFlammable("kerosene");
		ChemthrowerHandler.registerEffect("biofuel", new ChemthrowerEffect_Potion(null,0, IEPotions.flammable,140,1));
		ChemthrowerHandler.registerFlammable("biofuel");
		ChemthrowerHandler.registerEffect("rocket_fuel", new ChemthrowerEffect_Potion(null,0, IEPotions.flammable,60,2));
		ChemthrowerHandler.registerFlammable("rocket_fuel");

		RailgunProjectiles.register();

		ExternalHeaterHandler.defaultFurnaceEnergyCost = Config.getInt("heater_consumption");
		ExternalHeaterHandler.defaultFurnaceSpeedupCost= Config.getInt("heater_speedupConsumption");
		ExternalHeaterHandler.registerHeatableAdapter(TileEntityFurnace.class, new ExternalHeaterHandler.DefaultFurnaceAdapter());



		ThermoelectricHandler.registerSourceInKelvin("blockIce", 260);
		ThermoelectricHandler.registerSourceInKelvin("blockPackedIce", 240);
		ThermoelectricHandler.registerSourceInKelvin("minecraft:snow::0", 273);
		for(int i=0; i<8; i++)
			ThermoelectricHandler.registerSourceInKelvin("minecraft:snow_layer::"+i, 273);
		ThermoelectricHandler.registerSourceInKelvin("blockPlutonium", 4000);
		ThermoelectricHandler.registerSourceInKelvin("blockBlutonium", 4000);
		ThermoelectricHandler.registerSourceInKelvin("blockUranium", 2000);
		ThermoelectricHandler.registerSourceInKelvin("blockYellorium", 2000);

		ExcavatorHandler.mineralVeinYield = Config.getInt("excavator_yield");
		ExcavatorHandler.initialVeinDepletion = Config.getDouble("excavator_initial_depletion");
		ExcavatorHandler.mineralNoiseThreshold = Config.getDouble("excavator_chance");


		IEMultiblocks.register();

		IEAchievements.init();

		//Railcraft Compat
		if(Loader.isModLoaded("Railcraft"))
		{
			Block rcCube = GameRegistry.findBlock("Railcraft", "cube");
			if(rcCube!=null)
				OreDictionary.registerOre("blockFuelCoke", new ItemStack(rcCube,1,0));
		}
		/*VILLAGE LOOT*/

		ChestGenHooks.getInfo(crate).setMax(9);
		ChestGenHooks.getInfo(crate).setMin(3);
		ChestGenHooks.getInfo(crate).addItem(new WeightedRandomChestContent(IEContent.itemMaterial,0, 2,7, 20));
		ChestGenHooks.getInfo(crate).addItem(new WeightedRandomChestContent(IEContent.itemMaterial,11, 1,2, 8));
		ChestGenHooks.getInfo(crate).addItem(new WeightedRandomChestContent(IEContent.itemMaterial,12, 1,1, 5));
		ChestGenHooks.getInfo(crate).addItem(new WeightedRandomChestContent(IEContent.itemMetal,0, 2,5, 16));
		ChestGenHooks.getInfo(crate).addItem(new WeightedRandomChestContent(IEContent.itemMetal,1, 1,4, 10));
		ChestGenHooks.getInfo(crate).addItem(new WeightedRandomChestContent(IEContent.itemMetal,2, 1,4, 10));
		ChestGenHooks.getInfo(crate).addItem(new WeightedRandomChestContent(IEContent.itemMetal,7, 1,4, 8));
		ChestGenHooks.getInfo(crate).addItem(new WeightedRandomChestContent(IEContent.itemBlueprint,BlueprintCraftingRecipe.blueprintCategories.indexOf("bullet"), 1,1, 5));
		ChestGenHooks.getInfo(crate).addItem(new WeightedRandomChestContent(IEContent.itemBlueprint,BlueprintCraftingRecipe.blueprintCategories.indexOf("specialBullet"), 1,1, 2));
		ChestGenHooks.getInfo(crate).addItem(new WeightedRandomChestContent(IEContent.itemBlueprint,BlueprintCraftingRecipe.blueprintCategories.indexOf("electrode"), 1,1, 1));
		ChestGenHooks.getInfo(crate).addItem(new WeightedRandomChestContent(IEContent.itemShader,0, 1,1, 5));
		VillageEngineersHouse.crateContents = ChestGenHooks.getInfo(crate);
	}

	public static void postInit()
	{
		ClocheRecipe.registerSoilTexture(new ItemStack(Blocks.dirt, 1, 0), Blocks.farmland, 7);
		ClocheRecipe.registerSoilTexture(new ItemStack(Blocks.dirt, 1, 1), Blocks.farmland, 7);
		ClocheRecipe.registerSoilTexture(new ItemStack(Blocks.grass), Blocks.farmland, 7);
		CanonRecipes.load(IERecipes.ownCrafting);
		PotionRecipes.register();
		MetalPressPackingRecipes.init();
		IERecipes.postInitCrusherAndArcRecipes();
		//Villager Trades
		//These are done so late to account for Blueprints added by addons
		int villagerId = Config.getInt("villager_engineer");
		IEVillagerTradeHandler.instance = new IEVillagerTradeHandler();
		VillagerRegistry.instance().registerVillageTradeHandler(villagerId, IEVillagerTradeHandler.instance);
	}

	private static Fluid registerFluid(String name, int density, int viscosity, String texture)
	{
		Fluid fluid = FluidRegistry.getFluid(name);
		if(fluid==null)
		{
			fluid = new Fluid(name).setDensity(density).setViscosity(viscosity);
			FluidRegistry.registerFluid(fluid);
			ownFluids.put(fluid, texture);
		}
		return fluid;
	}
	private static void setFluidEffect(Fluid fluid, Potion potion, int duration, int amplifier)
	{
		if(fluid.getBlock() instanceof BlockIEFluidLegacy)
			((BlockIEFluidLegacy)fluid.getBlock()).setPotionEffects(new PotionEffect(potion.id, duration, amplifier));
	}

	public static void registerToOreDict(String type, ItemIEBase item, int... metas)
	{
		if(metas==null||metas.length<1)
			for(int meta=0; meta<item.subNames.length; meta++)
				OreDictionary.registerOre(type+item.subNames[meta], new ItemStack(item,1,meta));
		else
			for(int meta: metas)
				OreDictionary.registerOre(type+item.subNames[meta], new ItemStack(item,1,meta));
	}
	public static void registerToOreDict(String type, BlockIEBase item, int... metas)
	{
		if(metas==null||metas.length<1)
			for(int meta=0; meta<item.subNames.length; meta++)
				OreDictionary.registerOre(type+item.subNames[meta], new ItemStack(item,1,meta));
		else
			for(int meta: metas)
				OreDictionary.registerOre(type+item.subNames[meta], new ItemStack(item,1,meta));
	}
	public static void registerOre(String type, ItemStack ore, ItemStack ingot, ItemStack dust, ItemStack block, ItemStack nugget)
	{
		if(ore!=null)
			OreDictionary.registerOre("ore"+type, ore);
		if(ingot!=null)
			OreDictionary.registerOre("ingot"+type, ingot);
		if(dust!=null)
			OreDictionary.registerOre("dust"+type, dust);
		if(block!=null)
			OreDictionary.registerOre("block"+type, block);
		if(nugget!=null)
			OreDictionary.registerOre("nugget"+type, nugget);
	}

	public static void registerTile(Class<? extends TileEntity> tile)
	{
		String s = tile.getSimpleName();
		s = s.substring(s.indexOf("TileEntity")+"TileEntity".length());
		GameRegistry.registerTileEntity(tile, ImmersiveEngineering.MODID+":"+ s);
	}

	public static void addConfiguredWorldgen(Block block, int meta, String config)
	{	
		int[] values = Config.getIntArray(config);
		if(values!=null && values.length>=5 && values[0]>0)
			IEWorldGen.addOreGen(block, meta, values[0],values[1],values[2], values[3],values[4]);
	}
}
