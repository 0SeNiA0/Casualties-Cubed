package net.zaharenko424.casualties_cubed.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import net.zaharenko424.casualties_cubed.CasualtiesCubed;

import static net.zaharenko424.casualties_cubed.registry.ModItems.*;

public class ModCreativeTab {

    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, CasualtiesCubed.MOD_ID);

    public static final RegistryObject<CreativeModeTab> MAIN_TAB = CREATIVE_TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.casualties_cubed_tab")) // lang key
                    .icon(() -> new ItemStack(DRESSING.get())) // icon for the tab
                    .displayItems((parameters, output) -> {

                        output.accept(GLOW_FRUIT.get());
                        output.accept(BROWN_CAP.get());
                        output.accept(BROWN_CAP_MUSH.get());
                        output.accept(EXPERIMENTAL_TREATMENT.get());

                        output.accept(THERMOMETER.get());
                        output.accept(SIMPLE_EAR_PROTECTION.get());

                        output.accept(MEDICINE_VIAL.get());
                        output.accept(AUTO_INJECTOR.get());
                        output.accept(PILL_BOTTLE.get());

                        //
                        output.accept(SCRAP_PILE.get());
                        output.accept(TRASH_PILE.get());
                        output.accept(STEEL_TILE.get());
                        output.accept(RUBBER.get());
                        output.accept(PLASTIC.get());
                        output.accept(HEAT_RESISTANT_ALLOY.get());
                        output.accept(MARBLE.get());
                        output.accept(LIMESTONE.get());
                        output.accept(TOXIROCK.get());
                        output.accept(COPPER.get());
                        output.accept(ILMENITE.get());

                        output.accept(EXPIE_PLUSHY.get());
                        output.accept(MEDICAL_MIXER.get());

                        output.accept(SCRAP_METAL.get());
                        output.accept(CHUNK_OF_PLASTIC.get());
                        output.accept(ILMENITE_CHUNK.get());

                        //
                        output.accept(SMALL_MEDIBAG.get());
                        output.accept(MEDIUM_MEDIBAG.get());
                        output.accept(LARGE_MEDIBAG.get());

                        //
                        output.accept(OLD_RAG.get());
                        output.accept(RIPPED_DRESSING.get());
                        output.accept(ADHESIVE_BANDAGE.get());
                        output.accept(DRESSING.get());
                        output.accept(PLASTIC_DRESSING.get());
                        output.accept(STERILIZED_DRESSING.get());
                        output.accept(ALGINATE_DRESSING.get());
                        output.accept(MEDICAL_GAUZE.get());
                        output.accept(MEDICAL_SUTURE.get());

                        output.accept(BRUISE_KIT.get());
                        output.accept(HEAT_PACK.get());
                        output.accept(ICE_PACK.get());
                        output.accept(BONE_WELDING_TOOL.get());
                        output.accept(MAKESHIFT_LRD.get());
                        output.accept(LRD.get());
                        output.accept(MAKESHIFT_LRD.get().withFluid(ModFluids.LRD_SERUM));
                        output.accept(LRD.get().withFluid(ModFluids.LRD_SERUM));
                        output.accept(AUTO_PUMP.get());
                        output.accept(CHEST_DRAIN.get());

                        output.accept(SPLINT.get());
                        output.accept(TWEEZERS.get());
                        output.accept(TOURNIQUET.get());

                        //Empty
                        output.accept(OPIUM_SYRINGE.get());
                        output.accept(MORPHINE_SYRINGE.get());
                        output.accept(FENTANYL_SYRINGE.get());
                        output.accept(HEROIN_SYRINGE.get());
                        output.accept(PAINKILLER_BOTTLE.get());
                        output.accept(NALOXONE_SYRINGE.get());
                        output.accept(NALTREXONE_BOTTLE.get());
                        output.accept(SODIUM_NITROPRUSSIDE_BOTTLE.get());
                        output.accept(VASOPRESSIN_BOTTLE.get());
                        output.accept(AMIODARONE_BOTTLE.get());
                        output.accept(CEFTRIAXONE_SYRINGE.get());
                        output.accept(KERATIN_BOOSTER.get());
                        output.accept(ANTIDEPRESSANT_BOTTLE.get());
                        output.accept(ANTIBIOTICS_BOTTLE.get());
                        output.accept(MINDWIPE.get());
                        output.accept(ANTISERUM_SYRINGE.get());
                        output.accept(ANTIRAD_BOTTLE.get());
                        output.accept(SLEEPING_PILLS.get());
                        output.accept(PROCOAGULANT_SYRINGE.get());
                        output.accept(COMBAT_PEN.get());
                        output.accept(STREPTOKINASE_SYRINGE.get());

                        output.accept(ALCOHOL_BOTTLE.get());
                        output.accept(RELIEF_CREAM_BOTTLE.get());
                        output.accept(WOUND_GLUE.get());
                        output.accept(BRAINGROW_BOTTLE.get());
                        output.accept(BLOOD_BAG.get());
                        output.accept(IV_BAG.get());
                        output.accept(ANTISEPTIC_BOTTLE.get());
                        output.accept(BLEACH_JUG.get());

                        //
                        output.accept(SYRINGE.get());
                        output.accept(SPRAY_BOTTLE.get());
                        output.accept(WATER_BOTTLE.get());
                        output.accept(MILK_CARTON.get());
                        output.accept(BOWL_OF_CEREAL.get());
                        output.accept(CHOCO_MILK_BOTTLE.get());
                        output.accept(KETCHUP_BOTTLE.get());
                        output.accept(WATER_JUG.get());
                        output.accept(ENERGY_DRINK_CAN.get());
                        output.accept(COFFEE_CUP.get());
                        output.accept(SOUP_BOWL.get());
                        output.accept(SODA_BOTTLE.get());
                        output.accept(APPLE_JUICE_CARTON.get());
                        output.accept(LEMONADE_JAR.get());
                        output.accept(ICED_TEA_BOTTLE.get());
                        output.accept(SODA_CAN.get());
                        output.accept(CANTEEN.get());

                        //Filled
                        output.accept(OPIUM_SYRINGE.get().withDefFluid());
                        output.accept(MORPHINE_SYRINGE.get().withDefFluid());
                        output.accept(FENTANYL_SYRINGE.get().withDefFluid());
                        output.accept(HEROIN_SYRINGE.get().withDefFluid());
                        output.accept(PAINKILLER_BOTTLE.get().withDefFluid());
                        output.accept(NALOXONE_SYRINGE.get().withDefFluid());
                        output.accept(NALTREXONE_BOTTLE.get().withDefFluid());
                        output.accept(SODIUM_NITROPRUSSIDE_BOTTLE.get().withDefFluid());
                        output.accept(VASOPRESSIN_BOTTLE.get().withDefFluid());
                        output.accept(AMIODARONE_BOTTLE.get().withDefFluid());
                        output.accept(CEFTRIAXONE_SYRINGE.get().withDefFluid());
                        output.accept(KERATIN_BOOSTER.get().withDefFluid());
                        output.accept(ANTIDEPRESSANT_BOTTLE.get().withDefFluid());
                        output.accept(ANTIBIOTICS_BOTTLE.get().withDefFluid());
                        output.accept(MINDWIPE.get().withDefFluid());
                        output.accept(ANTISERUM_SYRINGE.get().withDefFluid());
                        output.accept(ANTIRAD_BOTTLE.get().withDefFluid());
                        output.accept(SLEEPING_PILLS.get().withDefFluid());
                        output.accept(PROCOAGULANT_SYRINGE.get().withDefFluid());
                        output.accept(COMBAT_PEN.get().withDefFluid());
                        output.accept(STREPTOKINASE_SYRINGE.get().withDefFluid());

                        output.accept(ALCOHOL_BOTTLE.get().withDefFluid());
                        output.accept(RELIEF_CREAM_BOTTLE.get().withDefFluid());
                        output.accept(WOUND_GLUE.get().withDefFluid());
                        output.accept(BRAINGROW_BOTTLE.get().withDefFluid());
                        output.accept(BLOOD_BAG.get().withDefFluid());
                        output.accept(IV_BAG.get().withDefFluid());
                        output.accept(ANTISEPTIC_BOTTLE.get().withDefFluid());
                        output.accept(BLEACH_JUG.get().withDefFluid());

                        //
                        output.accept(WATER_BOTTLE.get().withDefFluid());
                        output.accept(MILK_CARTON.get().withDefFluid());
                        output.accept(BOWL_OF_CEREAL.get().withDefFluid());
                        output.accept(CHOCO_MILK_BOTTLE.get().withDefFluid());
                        output.accept(KETCHUP_BOTTLE.get().withDefFluid());
                        output.accept(WATER_JUG.get().withDefFluid());
                        output.accept(ENERGY_DRINK_CAN.get().withDefFluid());
                        output.accept(COFFEE_CUP.get().withDefFluid());
                        output.accept(SOUP_BOWL.get().withDefFluid());
                        output.accept(SODA_BOTTLE.get().withDefFluid());
                        output.accept(APPLE_JUICE_CARTON.get().withDefFluid());
                        output.accept(LEMONADE_JAR.get().withDefFluid());
                        output.accept(ICED_TEA_BOTTLE.get().withDefFluid());
                        output.accept(SODA_CAN.get().withDefFluid());
                    })
                    .build()
    );
}
