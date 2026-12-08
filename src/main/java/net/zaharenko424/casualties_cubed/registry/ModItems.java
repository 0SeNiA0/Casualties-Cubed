package net.zaharenko424.casualties_cubed.registry;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.zaharenko424.casualties_cubed.CasualtiesCubed;
import net.zaharenko424.casualties_cubed.item.ScrapMetal;
import net.zaharenko424.casualties_cubed.item.api.ItemWithDescription;
import net.zaharenko424.casualties_cubed.item.bandages.*;
import net.zaharenko424.casualties_cubed.item.misc.BrownCapItem;
import net.zaharenko424.casualties_cubed.item.misc.BrownCapMushItem;
import net.zaharenko424.casualties_cubed.item.misc.ExperimentalTreatmentItem;
import net.zaharenko424.casualties_cubed.item.multi_tank.*;
import net.zaharenko424.casualties_cubed.item.reusable.IcePackItem;
import net.zaharenko424.casualties_cubed.item.reusable.SplintItem;
import net.zaharenko424.casualties_cubed.item.reusable.TourniquetItem;
import net.zaharenko424.casualties_cubed.item.reusable.TweezersItem;
import net.zaharenko424.casualties_cubed.item.special.SimpleEarProtection;
import net.zaharenko424.casualties_cubed.item.special.bag.LargeMedibagItem;
import net.zaharenko424.casualties_cubed.item.special.bag.MediumMedibagItem;
import net.zaharenko424.casualties_cubed.item.special.bag.SmallMedibagItem;
import net.zaharenko424.casualties_cubed.item.usable.*;

public class ModItems {

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, CasualtiesCubed.MOD_ID);

    public static final RegistryObject<Item> GLOW_FRUIT = ITEMS.register("glow_fruit", () -> new GlowFruitItem(ModBlocks.GLOW_FRUIT_BUSH.get()));

    public static final RegistryObject<Item> BROWN_CAP = ITEMS.register("brown_cap", () -> new BrownCapItem(ModBlocks.BROWN_CAP.get()));
    public static final RegistryObject<Item> BROWN_CAP_MUSH = ITEMS.register("brown_cap_mush", BrownCapMushItem::new);
    public static final RegistryObject<Item> EXPERIMENTAL_TREATMENT = ITEMS.register("experimental_treatment", ExperimentalTreatmentItem::new);

    public static final RegistryObject<Item> THERMOMETER = ITEMS.register("thermometer", ThermometerItem::new);
    public static final RegistryObject<Item> SIMPLE_EAR_PROTECTION = ITEMS.register("simple_ear_protection", SimpleEarProtection::new);

    @Deprecated(forRemoval = true)
    public static final RegistryObject<MedicineVialItem> MEDICINE_VIAL = ITEMS.register("medicine_vial", MedicineVialItem::new);
    @Deprecated(forRemoval = true)
    public static final RegistryObject<AutoInjectorItem> AUTO_INJECTOR = ITEMS.register("auto_injector", AutoInjectorItem::new);
    @Deprecated(forRemoval = true)
    public static final RegistryObject<GenericPillBottle> PILL_BOTTLE = ITEMS.register("pill_bottle", () -> new GenericPillBottle(10, null));

    public static final RegistryObject<GenericBottle> ALCOHOL_BOTTLE = ITEMS.register("alcohol_bottle", () -> new GenericBottle(400, ModFluids.ALCOHOL));

    // =================================================== Blocks =================================================== //

    public static final RegistryObject<BlockItem> SCRAP_PILE = blockItem(ModBlocks.SCRAP_PILE);
    public static final RegistryObject<BlockItem> TRASH_PILE = blockItem(ModBlocks.TRASH_PILE);
    public static final RegistryObject<BlockItem> STEEL_TILE = blockItem(ModBlocks.STEEL_TILE);
    public static final RegistryObject<BlockItem> RUBBER = blockItem(ModBlocks.RUBBER);
    public static final RegistryObject<BlockItem> PLASTIC = blockItem(ModBlocks.PLASTIC);
    public static final RegistryObject<BlockItem> HEAT_RESISTANT_ALLOY = blockItem(ModBlocks.HEAT_RESISTANT_ALLOY);
    public static final RegistryObject<BlockItem> MARBLE = blockItem(ModBlocks.MARBLE);
    public static final RegistryObject<BlockItem> LIMESTONE = blockItem(ModBlocks.LIMESTONE);
    //public static final RegistryObject<BlockItem> SCAFFOLDING = blockItem(ModBlocks.SCAFFOLDING);
    public static final RegistryObject<BlockItem> TOXIROCK = blockItem(ModBlocks.TOXIROCK);
    public static final RegistryObject<BlockItem> COPPER = blockItem(ModBlocks.COPPER);
    public static final RegistryObject<BlockItem> ILMENITE = blockItem(ModBlocks.ILMENITE);

    public static final RegistryObject<Item> EXPIE_PLUSHY = ITEMS.register("expie_plushy", () ->
            new BlockItem(ModBlocks.EXPIE_PLUSHY.get(), new Item.Properties()));

    public static final RegistryObject<Item> MEDICAL_MIXER = ITEMS.register("medical_mixer", () ->
            new BlockItem(ModBlocks.MEDICAL_MIXER.get(), new Item.Properties()));

    public static final RegistryObject<ScrapMetal> SCRAP_METAL = ITEMS.register("scrap_metal", () -> new ScrapMetal(new Item.Properties()));
    public static final RegistryObject<Item> CHUNK_OF_PLASTIC = ITEMS.register("chunk_of_plastic", () -> new ItemWithDescription(new Item.Properties()));
    public static final RegistryObject<Item> ILMENITE_CHUNK = ITEMS.register("ilmenite_chunk", () -> new ItemWithDescription(new Item.Properties()));

    // ================================================= Containers ================================================= //

    public static final RegistryObject<Item> SMALL_MEDIBAG = ITEMS.register("small_medibag", SmallMedibagItem::new);
    public static final RegistryObject<Item> MEDIUM_MEDIBAG = ITEMS.register("medium_medibag", MediumMedibagItem::new);
    public static final RegistryObject<Item> LARGE_MEDIBAG = ITEMS.register("large_medibag", LargeMedibagItem::new);

    // ==================================================== Drugs =================================================== //

    public static final RegistryObject<GenericSyringe> OPIUM_SYRINGE = ITEMS.register("opium_syringe", () -> new GenericSyringe(ModFluids.OPIUM));
    public static final RegistryObject<GenericSyringe> MORPHINE_SYRINGE = ITEMS.register("morphine_syringe", () -> new GenericSyringe(ModFluids.MORPHINE));
    public static final RegistryObject<FentanylSyringe> FENTANYL_SYRINGE = ITEMS.register("fentanyl_syringe", FentanylSyringe::new);
    public static final RegistryObject<HeroinSyringe> HEROIN_SYRINGE = ITEMS.register("heroin_syringe", HeroinSyringe::new);
    public static final RegistryObject<GenericPillBottle> PAINKILLER_BOTTLE = ITEMS.register("painkiller_bottle", () -> new GenericPillBottle(10, ModFluids.PAINKILLERS));
    public static final RegistryObject<GenericSyringe> NALOXONE_SYRINGE = ITEMS.register("naloxone_syringe", () -> new GenericSyringe(ModFluids.NALOXONE));
    public static final RegistryObject<GenericPillBottle> NALTREXONE_BOTTLE = ITEMS.register("naltrexone_bottle", () -> new GenericPillBottle(ModFluids.NALTREXONE));
    public static final RegistryObject<GenericTintedBottle> SODIUM_NITROPRUSSIDE_BOTTLE = ITEMS.register("sodium_nitroprusside_bottle", () -> new GenericTintedBottle(100, 50, ModFluids.SODIUM_NITROPRUSSIDE));
    public static final RegistryObject<GenericBottle> VASOPRESSIN_BOTTLE = ITEMS.register("vasopressin_bottle", () -> new GenericBottle(ModFluids.VASOPRESSIN, 50));
    public static final RegistryObject<GenericBottle> AMIODARONE_BOTTLE = ITEMS.register("amiodarone_bottle", () -> new GenericBottle(ModFluids.AMIODARONE, 50));
    public static final RegistryObject<GenericSyringe> CEFTRIAXONE_SYRINGE = ITEMS.register("ceftriaxone_syringe", () -> new GenericSyringe(ModFluids.CEFTRIAXONE));
    public static final RegistryObject<GenericBottle> KERATIN_BOOSTER = ITEMS.register("keratin_booster", () -> new GenericBottle(100, 50, ModFluids.KERATIN_BOOSTER));
    public static final RegistryObject<GenericPillBottle> ANTIDEPRESSANT_BOTTLE = ITEMS.register("antidepressant_bottle", () -> new GenericPillBottle(140, 20, ModFluids.ANTIDEPRESSANTS));
    public static final RegistryObject<GenericPillBottle> ANTIBIOTICS_BOTTLE = ITEMS.register("antibiotics_bottle", () -> new GenericPillBottle(ModFluids.ANTIBIOTICS));
    public static final RegistryObject<Mindwipe> MINDWIPE = ITEMS.register("mindwipe", Mindwipe::new);
    public static final RegistryObject<AntiserumInjectorItem> ANTISERUM_SYRINGE = ITEMS.register("antiserum_syringe", AntiserumInjectorItem::new);
    public static final RegistryObject<GenericPillBottle> ANTIRAD_BOTTLE = ITEMS.register("antirad_bottle", () -> new GenericPillBottle(ModFluids.ANTIRAD));
    public static final RegistryObject<GenericPillBottle> SLEEPING_PILLS = ITEMS.register("sleeping_pills_packet", () -> new GenericPillBottle(25, 5, ModFluids.SLEEPING_PILLS));
    public static final RegistryObject<ProcoagulantInjectorItem> PROCOAGULANT_SYRINGE = ITEMS.register("procoagulant_syringe", ProcoagulantInjectorItem::new);
    public static final RegistryObject<CombatPenItem> COMBAT_PEN = ITEMS.register("combat_pen", CombatPenItem::new);
    //clotting mush
    public static final RegistryObject<StreptokinaseInjectorItem> STREPTOKINASE_SYRINGE = ITEMS.register("streptokinase_syringe", StreptokinaseInjectorItem::new);

    // ============================================== Fluid containers ============================================== //

    public static final RegistryObject<SyringeItem> SYRINGE = ITEMS.register("syringe", SyringeItem::new);
    public static final RegistryObject<SprayBottleItem> SPRAY_BOTTLE = ITEMS.register("spray_bottle", SprayBottleItem::new);
    public static final RegistryObject<GenericTintedBottle> WATER_BOTTLE = ITEMS.register("water_bottle", () -> new GenericTintedBottle(ModFluids.CLEAN_WATER));
    //mini barrel
    public static final RegistryObject<GenericBottle> MILK_CARTON = ITEMS.register("milk_carton", () -> new GenericBottle(1000, ForgeMod.MILK));
    public static final RegistryObject<GenericBottle> BOWL_OF_CEREAL = ITEMS.register("bowl_of_cereal", () -> new GenericBottle(500, ModFluids.CEREAL));
    public static final RegistryObject<GenericBottle> CHOCO_MILK_BOTTLE = ITEMS.register("chocolate_milk_bottle", () -> new GenericBottle(1000, ModFluids.CHOCOLATE_MILK));
    public static final RegistryObject<GenericBottle> KETCHUP_BOTTLE = ITEMS.register("ketchup_bottle", () -> new GenericBottle(300, ModFluids.KETCHUP));
    public static final RegistryObject<GenericTintedBottle> WATER_JUG = ITEMS.register("water_jug", () -> new GenericTintedBottle(3000, ModFluids.CLEAN_WATER));
    public static final RegistryObject<GenericBottle> ENERGY_DRINK_CAN = ITEMS.register("energy_drink_can", () -> new GenericBottle(250, ModFluids.ENERGY_DRINK));
    public static final RegistryObject<GenericBottle> COFFEE_CUP = ITEMS.register("coffee_cup", () -> new GenericBottle(250, ModFluids.COFFEE));
    public static final RegistryObject<GenericBottle> SOUP_BOWL = ITEMS.register("soup_bowl", () -> new GenericBottle(300, ModFluids.SOUP));
    public static final RegistryObject<GenericTintedBottle> SODA_BOTTLE = ITEMS.register("soda_bottle", () -> new GenericTintedBottle(1000, ModFluids.SODA));
    public static final RegistryObject<GenericBottle> APPLE_JUICE_CARTON = ITEMS.register("apple_juice_carton", () -> new GenericBottle(800, ModFluids.APPLE_JUICE));
    public static final RegistryObject<GenericTintedBottle> LEMONADE_JAR = ITEMS.register("lemonade_jar", () -> new GenericTintedBottle(750, ModFluids.LEMONADE));
    public static final RegistryObject<GenericTintedBottle> ICED_TEA_BOTTLE = ITEMS.register("iced_tea_bottle", () -> new GenericTintedBottle(ModFluids.ICE_TEA));
    public static final RegistryObject<GenericBottle> SODA_CAN = ITEMS.register("soda_can", () -> new GenericBottle(250, ModFluids.SODA));
    //liquid pouch
    //temporary bottle
    public static final RegistryObject<GenericBottle> CANTEEN = ITEMS.register("canteen", () -> new GenericBottle(300));

    // =================================================== Medical ================================================== //

    public static final RegistryObject<DressingItem> DRESSING = ITEMS.register("dressing", DressingItem::new);
    public static final RegistryObject<Item> RIPPED_DRESSING = ITEMS.register("ripped_dressing", RippedDressingItem::new);
    public static final RegistryObject<Item> BRUISE_KIT = ITEMS.register("bruise_kit", BruiseKitItem::new);
    public static final RegistryObject<Item> MEDICAL_SUTURE = ITEMS.register("medical_suture", MedicalSutureItem::new);
    public static final RegistryObject<Item> TOURNIQUET = ITEMS.register("tourniquet", TourniquetItem::new);
    public static final RegistryObject<Item> ADHESIVE_BANDAGE = ITEMS.register("adhesive_bandage", AdhesiveBandage::new);
    public static final RegistryObject<Item> MEDICAL_GAUZE = ITEMS.register("medical_gauze", MedicalGauzeItem::new);
    public static final RegistryObject<Item> ALGINATE_DRESSING = ITEMS.register("alginate_dressing", AlginateDressingItem::new);
    public static final RegistryObject<Item> OLD_RAG = ITEMS.register("old_rag", OldRagItem::new);
    public static final RegistryObject<Item> STERILIZED_DRESSING = ITEMS.register("sterilized_dressing", SterilizedDressingItem::new);
    public static final RegistryObject<Item> PLASTIC_DRESSING = ITEMS.register("plastic_dressing", PlasticDressingItem::new);
    public static final RegistryObject<ReliefCreamBottle> RELIEF_CREAM_BOTTLE = ITEMS.register("relief_cream_bottle", ReliefCreamBottle::new);
    public static final RegistryObject<WoundGlueSprayItem> WOUND_GLUE = ITEMS.register("wound_glue", WoundGlueSprayItem::new);
    public static final RegistryObject<BoneWeldingTool> BONE_WELDING_TOOL = ITEMS.register("bone_welding_tool", BoneWeldingTool::new);
    public static final RegistryObject<MakeshiftLRDItem> MAKESHIFT_LRD = ITEMS.register("makeshift_lrd", MakeshiftLRDItem::new);
    public static final RegistryObject<LRDItem> LRD = ITEMS.register("lrd", LRDItem::new);
    public static final RegistryObject<GenericPillBottle> BRAINGROW_BOTTLE = ITEMS.register("braingrow_bottle", () -> new GenericPillBottle(ModFluids.BRAINGROW));
    public static final RegistryObject<Item> AUTO_PUMP = ITEMS.register("auto_pump", AutoPumpItem::new);
    public static final RegistryObject<Item> SPLINT = ITEMS.register("splint", SplintItem::new);
    public static final RegistryObject<ChestDrainItem> CHEST_DRAIN = ITEMS.register("chest_drain", ChestDrainItem::new);
    public static final RegistryObject<IcePackItem> ICE_PACK = ITEMS.register("ice_pack", IcePackItem::new);
    public static final RegistryObject<Item> HEAT_PACK = ITEMS.register("heat_pack", HeatPackItem::new);
    public static final RegistryObject<Item> TWEEZERS = ITEMS.register("tweezers", TweezersItem::new);
    public static final RegistryObject<BloodBagItem> BLOOD_BAG = ITEMS.register("blood_bag", BloodBagItem::new);
    public static final RegistryObject<GenericSyringe> IV_BAG = ITEMS.register("iv_bag", () -> new GenericSyringe(750, ModFluids.SALINE));
    public static final RegistryObject<AntisepticSprayItem> ANTISEPTIC_BOTTLE = ITEMS.register("antiseptic_bottle", AntisepticSprayItem::new);
    public static final RegistryObject<GenericBottle> BLEACH_JUG = ITEMS.register("bleach_jug", () -> new GenericBottle(1500, ModFluids.BLEACH));

    private static RegistryObject<BlockItem> blockItem(RegistryObject<? extends Block> block) {
        return ITEMS.register(block.getId().getPath(), () -> new BlockItem(block.get(), new Item.Properties()));
    }
}
