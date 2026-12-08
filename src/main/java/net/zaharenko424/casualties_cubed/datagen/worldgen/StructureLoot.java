package net.zaharenko424.casualties_cubed.datagen.worldgen;

import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.EmptyLootItem;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer;
import net.minecraft.world.level.storage.loot.entries.LootTableReference;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.minecraftforge.registries.RegistryObject;
import net.zaharenko424.casualties_cubed.CasualtiesCubed;
import net.zaharenko424.casualties_cubed.item.multi_tank.MultiTankFluidItem;
import net.zaharenko424.casualties_cubed.loot.DefFilledFluidContainer;
import net.zaharenko424.casualties_cubed.loot.FilledFluidContainer;
import net.zaharenko424.casualties_cubed.registry.ModFluids;
import net.zaharenko424.casualties_cubed.registry.ModItems;

import java.util.function.BiConsumer;

public class StructureLoot implements LootTableSubProvider {

    public static final ResourceLocation CONTAINER = CasualtiesCubed.resourceLoc("container");
    public static final ResourceLocation DRUG = CasualtiesCubed.resourceLoc("drug");
    public static final ResourceLocation FOOD = CasualtiesCubed.resourceLoc("food");
    public static final ResourceLocation MEDICAL = CasualtiesCubed.resourceLoc("medical");
    public static final ResourceLocation TOOL = CasualtiesCubed.resourceLoc("tool");
    public static final ResourceLocation TRASH = CasualtiesCubed.resourceLoc("trash");
    public static final ResourceLocation UTILITY = CasualtiesCubed.resourceLoc("utility");
    public static final ResourceLocation WATER = CasualtiesCubed.resourceLoc("water");

    public static final ResourceLocation LIFE_POD = CasualtiesCubed.resourceLoc("life_pod_chest");
    public static final ResourceLocation CONTAINER_CRATE = CasualtiesCubed.resourceLoc("container_crate");
    public static final ResourceLocation FOOD_BOX = CasualtiesCubed.resourceLoc("food_box");
    public static final ResourceLocation MEDICAL_CRATE = CasualtiesCubed.resourceLoc("medical_crate");

    @Override
    public void generate(BiConsumer<ResourceLocation, LootTable.Builder> output) {
        output.accept(CONTAINER, LootTable.lootTable().withPool(LootPool.lootPool()
                .add(LootItem.lootTableItem(ModItems.SMALL_MEDIBAG.get()).setWeight(8))
                .add(LootItem.lootTableItem(ModItems.MEDIUM_MEDIBAG.get()).setWeight(4))
                .add(LootItem.lootTableItem(ModItems.LARGE_MEDIBAG.get()).setWeight(2))
        ));

        output.accept(DRUG, LootTable.lootTable().withPool(LootPool.lootPool()
                .add(defFilled(ModItems.OPIUM_SYRINGE))
                .add(defFilled(ModItems.MORPHINE_SYRINGE))
                .add(defFilled(ModItems.FENTANYL_SYRINGE))
                .add(defFilled(ModItems.HEROIN_SYRINGE))
                .add(defFilled(ModItems.PAINKILLER_BOTTLE))
                .add(defFilled(ModItems.NALOXONE_SYRINGE))
                .add(defFilled(ModItems.NALTREXONE_BOTTLE))
                .add(defFilled(ModItems.SODIUM_NITROPRUSSIDE_BOTTLE))
                .add(defFilled(ModItems.VASOPRESSIN_BOTTLE))
                .add(defFilled(ModItems.AMIODARONE_BOTTLE))
                .add(defFilled(ModItems.CEFTRIAXONE_SYRINGE))
                .add(defFilled(ModItems.KERATIN_BOOSTER))
                .add(defFilled(ModItems.ANTIDEPRESSANT_BOTTLE))
                .add(defFilled(ModItems.ANTIBIOTICS_BOTTLE))
                .add(defFilled(ModItems.MINDWIPE))
                .add(defFilled(ModItems.ANTISERUM_SYRINGE))
                .add(defFilled(ModItems.ANTIRAD_BOTTLE))
                .add(defFilled(ModItems.SLEEPING_PILLS))
                .add(defFilled(ModItems.PROCOAGULANT_SYRINGE))
                .add(defFilled(ModItems.COMBAT_PEN))
                //clotting mush
                .add(defFilled(ModItems.STREPTOKINASE_SYRINGE))
        ));

        output.accept(FOOD, LootTable.lootTable().withPool(LootPool.lootPool()
                .add(LootItem.lootTableItem(Items.BREAD))
                .add(LootItem.lootTableItem(Items.CAKE))
                .add(LootItem.lootTableItem(Items.APPLE))//banana
                .add(LootItem.lootTableItem(Items.DRIED_KELP))//foliage meal
                //burger
                //pancake
                //pizza slice
                .add(LootItem.lootTableItem(Items.COOKED_CHICKEN))//bucket of chicken
                //popcorn
                .add(LootItem.lootTableItem(Items.COOKED_BEEF))
                //pemmican
                .add(LootItem.lootTableItem(Items.COOKIE).apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 3))))
                .add(LootItem.lootTableItem(Items.BAKED_POTATO))//chips
                .add(defFilled(ModItems.BOWL_OF_CEREAL))
                //dogfood
                //hard candy (jawbreaker?)
                .add(LootItem.lootTableItem(Items.PORKCHOP))//flesh chunk
                //candy bar
                //chocolate bar
                .add(LootItem.lootTableItem(Items.RABBIT_STEW))//paprikash
                //nondescript can
                .add(defFilled(ModItems.KETCHUP_BOTTLE))
                //nutrient bar
                .add(LootItem.lootTableItem(Items.ROTTEN_FLESH))//expie flesh
                .add(LootItem.lootTableItem(Items.BEEF))//animal flesh
        ));

        output.accept(MEDICAL, LootTable.lootTable().withPool(LootPool.lootPool()
                .add(LootItem.lootTableItem(ModItems.DRESSING.get()))
                .add(LootItem.lootTableItem(ModItems.RIPPED_DRESSING.get()))
                .add(LootItem.lootTableItem(ModItems.BRUISE_KIT.get()))
                .add(LootItem.lootTableItem(ModItems.MEDICAL_SUTURE.get()))
                .add(LootItem.lootTableItem(ModItems.TOURNIQUET.get()))
                .add(LootItem.lootTableItem(ModItems.ADHESIVE_BANDAGE.get()))
                .add(LootItem.lootTableItem(ModItems.MEDICAL_GAUZE.get()))
                .add(LootItem.lootTableItem(ModItems.ALGINATE_DRESSING.get()))
                .add(LootItem.lootTableItem(ModItems.OLD_RAG.get()))
                .add(LootItem.lootTableItem(ModItems.STERILIZED_DRESSING.get()))
                .add(LootItem.lootTableItem(ModItems.PLASTIC_DRESSING.get()))
                .add(defFilled(ModItems.RELIEF_CREAM_BOTTLE))
                .add(defFilled(ModItems.WOUND_GLUE))
                .add(LootItem.lootTableItem(ModItems.BONE_WELDING_TOOL.get()))
                .add(defFilled(ModItems.MAKESHIFT_LRD))
                .add(defFilled(ModItems.LRD))
                .add(defFilled(ModItems.BRAINGROW_BOTTLE))
                .add(LootItem.lootTableItem(ModItems.AUTO_PUMP.get()))
                .add(LootItem.lootTableItem(ModItems.SPLINT.get()))
                .add(LootItem.lootTableItem(ModItems.CHEST_DRAIN.get()))
                .add(LootItem.lootTableItem(ModItems.ICE_PACK.get()))
                .add(LootItem.lootTableItem(ModItems.HEAT_PACK.get()))
                .add(LootItem.lootTableItem(ModItems.TWEEZERS.get()))
                .add(FilledFluidContainer.filled(ModItems.BLOOD_BAG.get(), ModFluids.YELLOW_BLOOD))
                .add(defFilled(ModItems.IV_BAG))
                .add(FilledFluidContainer.filled(ModItems.IV_BAG.get(), ModFluids.RINGER_SOLUTION))
                .add(FilledFluidContainer.filled(ModItems.BLOOD_BAG.get(), ModFluids.RED_BLOOD))
                .add(defFilled(ModItems.ANTISEPTIC_BOTTLE))
                .add(defFilled(ModItems.BLEACH_JUG))
        ));

        output.accept(TOOL, LootTable.lootTable().withPool(LootPool.lootPool()//tmp, add tools & weapons from CU?
                .add(LootItem.lootTableItem(Items.IRON_SWORD))
                .add(LootItem.lootTableItem(Items.IRON_PICKAXE))
                .add(LootItem.lootTableItem(Items.IRON_AXE))
                .add(LootItem.lootTableItem(Items.IRON_SHOVEL))
        ));

        output.accept(TRASH, LootTable.lootTable().withPool(LootPool.lootPool()
                .add(LootItem.lootTableItem(ModItems.SCRAP_METAL.get()))
                //circuit board
        ));

        output.accept(UTILITY, LootTable.lootTable().withPool(LootPool.lootPool()
                //lots missing
                .add(LootItem.lootTableItem(Items.FLINT_AND_STEEL))
                .add(LootItem.lootTableItem(Items.TORCH))


                .add(LootItem.lootTableItem(ModItems.SIMPLE_EAR_PROTECTION.get()))
        ));

        output.accept(WATER, LootTable.lootTable().withPool(LootPool.lootPool()
                .add(defFilled(ModItems.WATER_BOTTLE))
                .add(defFilled(ModItems.MILK_CARTON))
                .add(defFilled(ModItems.CHOCO_MILK_BOTTLE))
                .add(defFilled(ModItems.WATER_JUG))
                .add(defFilled(ModItems.ENERGY_DRINK_CAN))
                .add(defFilled(ModItems.COFFEE_CUP))
                .add(defFilled(ModItems.SOUP_BOWL))
                .add(defFilled(ModItems.SODA_CAN))
                .add(defFilled(ModItems.APPLE_JUICE_CARTON))
                .add(defFilled(ModItems.LEMONADE_JAR))
                .add(defFilled(ModItems.ICED_TEA_BOTTLE))
                .add(defFilled(ModItems.SODA_BOTTLE))
                .add(defFilled(ModItems.ALCOHOL_BOTTLE))
        ));

        // ====================================================================================================== //

        output.accept(LIFE_POD, LootTable.lootTable().withPool(LootPool.lootPool()
                .add(LootTableReference.lootTableReference(MEDICAL).setWeight(2000))
                .add(LootTableReference.lootTableReference(CONTAINER).setWeight(1333))
                .add(LootTableReference.lootTableReference(DRUG).setWeight(1333))
                .add(LootTableReference.lootTableReference(FOOD).setWeight(1333))
                .add(LootTableReference.lootTableReference(UTILITY).setWeight(1333))
                .add(LootTableReference.lootTableReference(WATER).setWeight(1333))
                .add(LootTableReference.lootTableReference(TOOL).setWeight(667))
                .add(LootTableReference.lootTableReference(TRASH).setWeight(667))
        ));

        output.accept(CONTAINER_CRATE, LootTable.lootTable().withPool(LootPool.lootPool()
                .add(LootTableReference.lootTableReference(CONTAINER).setWeight(3333))
                .add(LootTableReference.lootTableReference(UTILITY).setWeight(3333))
                .add(LootTableReference.lootTableReference(MEDICAL).setWeight(1667))
                .add(LootTableReference.lootTableReference(TOOL).setWeight(1667))
        ));

        output.accept(FOOD_BOX, LootTable.lootTable().withPool(LootPool.lootPool()
                .add(LootTableReference.lootTableReference(FOOD).setWeight(6667))
                .add(LootTableReference.lootTableReference(WATER).setWeight(3333))
        ));

        output.accept(MEDICAL_CRATE, LootTable.lootTable().withPool(LootPool.lootPool()
                    .add(LootTableReference.lootTableReference(MEDICAL).setWeight(625))
                    .add(LootTableReference.lootTableReference(DRUG).setWeight(250))
                    .add(LootTableReference.lootTableReference(WATER).setWeight(125))
                ).withPool(LootPool.lootPool()
                     .add(FilledFluidContainer.filled(ModItems.BLOOD_BAG.get(), ModFluids.RED_BLOOD, UniformGenerator.between(375, 750)).setWeight(5))
                     .add(EmptyLootItem.emptyItem().setWeight(95))
        ));
    }

    protected LootPoolSingletonContainer.Builder<?> defFilled(RegistryObject<? extends MultiTankFluidItem> item) {
        return DefFilledFluidContainer.defFilled(item.get());
    }
}
