package net.zaharenko424.casualties_cubed.datagen.worldgen;

import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.EmptyLootItem;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootTableReference;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.zaharenko424.casualties_cubed.CasualtiesCubed;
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
                .add(DefFilledFluidContainer.defFilled(ModItems.OPIUM_VIAL.get()))
                .add(DefFilledFluidContainer.defFilled(ModItems.MORPHINE_VIAL.get()))
                .add(DefFilledFluidContainer.defFilled(ModItems.FENTANYL_VIAL.get()))
                .add(DefFilledFluidContainer.defFilled(ModItems.HEROIN_SYRINGE.get()))
                .add(DefFilledFluidContainer.defFilled(ModItems.PAINKILLERS_PILLS.get()))
                .add(DefFilledFluidContainer.defFilled(ModItems.NALOXONE_VIAL.get()))
                .add(FilledFluidContainer.filled(ModItems.MEDICINE_VIAL.get(), ModFluids.NALTREXONE))
                .add(FilledFluidContainer.filled(ModItems.MEDICINE_VIAL.get(), ModFluids.SODIUM_NITROPRUSSIDE))
                .add(FilledFluidContainer.filled(ModItems.MEDICINE_VIAL.get(), ModFluids.VASOPRESSIN))
                .add(FilledFluidContainer.filled(ModItems.MEDICINE_VIAL.get(), ModFluids.AMIODARONE))
                .add(DefFilledFluidContainer.defFilled(ModItems.CEFTRIAXONE_VIAL.get()))
                //keratin booster
                .add(FilledFluidContainer.filled(ModItems.PILL_BOTTLE.get(), ModFluids.ANTIDEPRESSANTS))
                .add(DefFilledFluidContainer.defFilled(ModItems.ANTIBIOTICS_PILLS.get()))
                //.add(DefFilledFluidContainer.create(ModItems.))//mindwipe 30 mw 30 morphine
                .add(DefFilledFluidContainer.defFilled(ModItems.ANTISERUM_INJECTOR.get()))
                .add(FilledFluidContainer.filled(ModItems.MEDICINE_VIAL.get(), ModFluids.ANTIRAD))
                .add(FilledFluidContainer.filled(ModItems.PILL_BOTTLE.get(), ModFluids.SLEEPING_PILLS))
                .add(DefFilledFluidContainer.defFilled(ModItems.PROCOAGULANT_INJECTOR.get()))
                .add(DefFilledFluidContainer.defFilled(ModItems.COMBAT_PEN.get()))
                //clotting mush
                .add(DefFilledFluidContainer.defFilled(ModItems.STREPTOKINASE_INJECTOR.get()))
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
                .add(LootItem.lootTableItem(Items.MUSHROOM_STEW))//cereal
                //dogfood
                //hard candy (jawbreaker?)
                .add(LootItem.lootTableItem(Items.PORKCHOP))//flesh chunk
                //candy bar
                //chocolate bar
                .add(LootItem.lootTableItem(Items.RABBIT_STEW))//paprikash
                //nondescript can
                //ketchup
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
                .add(DefFilledFluidContainer.defFilled(ModItems.RELIEF_CREAM_BOTTLE.get()))
                .add(DefFilledFluidContainer.defFilled(ModItems.WOUND_GLUE_SPRAY.get()))
                .add(LootItem.lootTableItem(ModItems.BONE_WELDER.get()))
                .add(DefFilledFluidContainer.defFilled(ModItems.MAKESHIFT_LRD.get()))
                .add(DefFilledFluidContainer.defFilled(ModItems.LRD.get()))
                .add(DefFilledFluidContainer.defFilled(ModItems.BRAIN_GROW_PILLS.get()))
                .add(LootItem.lootTableItem(ModItems.AUTO_PUMP.get()))
                .add(LootItem.lootTableItem(ModItems.SPLINT.get()))
                .add(LootItem.lootTableItem(ModItems.CHEST_DRAIN.get()))
                .add(LootItem.lootTableItem(ModItems.ICE_PACK.get()))
                .add(LootItem.lootTableItem(ModItems.HEAT_PACK.get()))
                .add(LootItem.lootTableItem(ModItems.TWEEZERS.get()))
                .add(FilledFluidContainer.filled(ModItems.BLOOD_BAG.get(), ModFluids.YELLOW_BLOOD))
                .add(DefFilledFluidContainer.defFilled(ModItems.IV_BAG.get()))
                .add(FilledFluidContainer.filled(ModItems.IV_BAG.get(), ModFluids.RINGER_SOLUTION))
                .add(LootItem.lootTableItem(ModItems.ALGINATE_DRESSING.get()))
                .add(FilledFluidContainer.filled(ModItems.BLOOD_BAG.get(), ModFluids.RED_BLOOD))
                .add(DefFilledFluidContainer.defFilled(ModItems.ANTISEPTIC_SPRAY.get()))
                .add(DefFilledFluidContainer.defFilled(ModItems.BLEACH_JUG.get()))
                .add(LootItem.lootTableItem(ModItems.ALGINATE_DRESSING.get()))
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
        ));

        output.accept(WATER, LootTable.lootTable().withPool(LootPool.lootPool()
                .add(DefFilledFluidContainer.defFilled(ModItems.WATER_BOTTLE.get()))
                //milk
                //choco milk
                .add(DefFilledFluidContainer.defFilled(ModItems.WATER_JUG.get()))
                //energy
                //coffee
                //soup
                //soda can
                //apple juice
                //lemonade
                //ice tea
                //soda bottle
                //
                .add(DefFilledFluidContainer.defFilled(ModItems.ALCOHOL_BOTTLE.get()))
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
}
