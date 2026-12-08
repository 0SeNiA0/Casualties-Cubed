package net.zaharenko424.casualties_cubed.datagen;

import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraftforge.client.model.generators.ModelFile;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.registries.RegistryObject;
import net.zaharenko424.casualties_cubed.CasualtiesCubed;

import static net.zaharenko424.casualties_cubed.registry.ModItems.*;

public class ItemModelProvider extends net.minecraftforge.client.model.generators.ItemModelProvider {

    public ItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, CasualtiesCubed.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        basicItem(ALCOHOL_BOTTLE);
        basicItem(ALGINATE_DRESSING);
        basicItem(ANTIBIOTICS_BOTTLE);
        basicItem(ANTISEPTIC_BOTTLE);
        basicItem(AUTO_PUMP);
        basicItem(CHEST_DRAIN);

        withTintLayer(AUTO_INJECTOR);
        withTintLayer(MEDICINE_VIAL, CasualtiesCubed.resourceLoc("item/empty_vial"), CasualtiesCubed.resourceLoc("item/vial_color"));
        withTintLayer(PILL_BOTTLE, CasualtiesCubed.resourceLoc("item/generic_pill0"), CasualtiesCubed.resourceLoc("item/generic_pill1"));

        basicItem(ADHESIVE_BANDAGE);
        basicItem(PROCOAGULANT_SYRINGE);
        basicItem(WOUND_GLUE);
        basicItem(BONE_WELDING_TOOL);

        basicItem(BRAINGROW_BOTTLE);
        basicItem(BROWN_CAP_MUSH);
        basicItem(BRUISE_KIT);
        basicItem(DRESSING);
        basicItem(EXPERIMENTAL_TREATMENT);
        basicItem(GLOW_FRUIT);
        basicItem(HEAT_PACK);
        basicItem(ICE_PACK);
        basicItem(LRD);
        basicItem(MAKESHIFT_LRD);
        basicItem(MEDICAL_GAUZE);
        basicItem(MEDICAL_SUTURE);

        basicItem(BLEACH_JUG);
        basicItem(FENTANYL_SYRINGE);
        basicItem(MORPHINE_SYRINGE);
        basicItem(NALOXONE_SYRINGE);
        basicItem(NALTREXONE_BOTTLE);
        basicItem(VASOPRESSIN_BOTTLE);
        basicItem(AMIODARONE_BOTTLE);
        basicItem(CEFTRIAXONE_SYRINGE);
        basicItem(KERATIN_BOOSTER);
        basicItem(ANTIDEPRESSANT_BOTTLE);
        basicItem(MINDWIPE);
        basicItem(ANTIRAD_BOTTLE);
        basicItem(SLEEPING_PILLS);
        basicItem(OPIUM_SYRINGE.get());
        basicItem(OLD_RAG);
        basicItem(PAINKILLER_BOTTLE);

        basicItem(PLASTIC_DRESSING);
        basicItem(RELIEF_CREAM_BOTTLE);
        basicItem(RIPPED_DRESSING);
        basicItem(IV_BAG);

        basicItem(SYRINGE);
        basicItem(SPRAY_BOTTLE);
        basicItem(MILK_CARTON);
        basicItem(BOWL_OF_CEREAL);
        basicItem(CHOCO_MILK_BOTTLE);
        basicItem(KETCHUP_BOTTLE);
        basicItem(ENERGY_DRINK_CAN);
        basicItem(COFFEE_CUP);
        basicItem(SOUP_BOWL);
        basicItem(APPLE_JUICE_CARTON);
        basicItem(SODA_CAN);
        basicItem(CANTEEN);

        basicItem(SPLINT);
        basicItem(STERILIZED_DRESSING);
        basicItem(THERMOMETER);
        basicItem(TOURNIQUET);
        basicItem(TWEEZERS);

        basicItem(SCRAP_METAL);
        basicItem(CHUNK_OF_PLASTIC);
        basicItem(ILMENITE_CHUNK);
    }

    protected void basicItem(RegistryObject<? extends Item> item) {
        basicItem(item.getId());
    }

    protected void withTintLayer(RegistryObject<? extends Item> item) {
        ResourceLocation itemLoc = item.getId().withPrefix(ITEM_FOLDER + "/");
        withTintLayer(item, itemLoc, itemLoc.withSuffix("_fill"));
    }

    protected void withTintLayer(RegistryObject<? extends Item> item, ResourceLocation base, ResourceLocation tint) {
        getBuilder(item.getId().toString())
                .parent(new ModelFile.UncheckedModelFile("item/generated"))
                .texture("layer0", base)
                .texture("layer1", tint);
    }
}
