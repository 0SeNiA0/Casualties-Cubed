package net.zaharenko424.casualties_cubed.datagen;

import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.FrameType;
import net.minecraft.advancements.critereon.*;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Items;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.common.data.ForgeAdvancementProvider;
import net.zaharenko424.casualties_cubed.CasualtiesCubed;
import net.zaharenko424.casualties_cubed.criterion.HealthDataPredicate;
import net.zaharenko424.casualties_cubed.criterion.PlayerPredicateExt;
import net.zaharenko424.casualties_cubed.registry.ModBlocks;
import net.zaharenko424.casualties_cubed.registry.ModItems;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

public class AdvancementProvider extends ForgeAdvancementProvider {

    /**
     * Constructs an advancement provider using the generators to write the
     * advancements to a file.
     *
     * @param output             the target directory of the data generator
     * @param registries         a future of a lookup for registries and their objects
     * @param existingFileHelper a helper used to find whether a file exists
     */
    public AdvancementProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries, ExistingFileHelper existingFileHelper) {
        super(output, registries, existingFileHelper, List.of(AdvancementProvider::generate));
    }

    private static void generate(HolderLookup.Provider registries, Consumer<Advancement> saver, ExistingFileHelper existingFileHelper) {
        Advancement root = Advancement.Builder.recipeAdvancement()
                .display(
                        ModItems.GLOW_FRUIT.get(),
                        Component.translatable("advancements.casualties_cubed.root.title"),
                        Component.translatable("advancements.casualties_cubed.root.description"),
                        CasualtiesCubed.texLoc("block/ilmenite"),
                        FrameType.TASK,
                        false, false, false
                )
                .addCriterion("tick", PlayerTrigger.TriggerInstance.tick())
                .save(saver, CasualtiesCubed.resourceLoc("root"), existingFileHelper);

        Advancement smallBag = Advancement.Builder.recipeAdvancement()
                .parent(root)
                .display(
                        ModItems.SMALL_MEDIBAG.get(),
                        Component.translatable("advancements.casualties_cubed.small_medibag.title"),
                        Component.translatable("advancements.casualties_cubed.small_medibag.description"),
                        null,
                        FrameType.TASK,
                        true, true, false
                )
                .addCriterion("has_small_medibag", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.SMALL_MEDIBAG.get()))
                .save(saver, CasualtiesCubed.resourceLoc("small_medibag"), existingFileHelper);

        Advancement mediumBag = Advancement.Builder.recipeAdvancement()
                .parent(smallBag)
                .display(
                        ModItems.MEDIUM_MEDIBAG.get(),
                        Component.translatable("advancements.casualties_cubed.medium_medibag.title"),
                        Component.translatable("advancements.casualties_cubed.medium_medibag.description"),
                        null,
                        FrameType.GOAL,
                        true, true, false
                )
                .addCriterion("has_medium_medibag", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.MEDIUM_MEDIBAG.get()))
                .save(saver, CasualtiesCubed.resourceLoc("medium_medibag"), existingFileHelper);

        Advancement.Builder.recipeAdvancement()
                .parent(mediumBag)
                .display(
                        ModItems.LARGE_MEDIBAG.get(),
                        Component.translatable("advancements.casualties_cubed.large_medibag.title"),
                        Component.translatable("advancements.casualties_cubed.large_medibag.description"),
                        null,
                        FrameType.CHALLENGE,
                        true, true, false
                )
                .addCriterion("has_large_medibag", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.LARGE_MEDIBAG.get()))
                .rewards(AdvancementRewards.Builder.experience(50))
                .save(saver, CasualtiesCubed.resourceLoc("large_medibag"), existingFileHelper);

        Advancement.Builder.recipeAdvancement()
                .parent(root)
                .display(
                        ModItems.ADHESIVE_BANDAGE.get(),
                        Component.translatable("advancements.casualties_cubed.first_death.title"),
                        Component.translatable("advancements.casualties_cubed.first_death.description"),
                        null,
                        FrameType.TASK,
                        true, true, false
                )
                .addCriterion("first_death", new PlayerTrigger.TriggerInstance(CriteriaTriggers.TICK.getId(),
                        EntityPredicate.wrap(EntityPredicate.Builder.entity().entityType(EntityTypePredicate.of(EntityType.PLAYER))
                                .subPredicate(
                                        PlayerPredicate.Builder.player().addStat(Stats.CUSTOM.get(Stats.DEATHS), MinMaxBounds.Ints.atLeast(1))
                                .build())
                        .build())))
                .save(saver, CasualtiesCubed.resourceLoc("first_death"), existingFileHelper);

        Advancement.Builder.recipeAdvancement()
                .parent(root)
                .display(
                        ModItems.TOXIROCK.get(),
                        Component.translatable("advancements.casualties_cubed.step_on_toxirock.title"),
                        Component.translatable("advancements.casualties_cubed.step_on_toxirock.description"),
                        null,
                        FrameType.TASK,
                        true, true, true
                )
                .addCriterion("step_on_toxirock", PlayerTrigger.TriggerInstance.located(
                        EntityPredicate.Builder.entity().steppingOn(
                                LocationPredicate.Builder.location().setBlock(
                                        BlockPredicate.Builder.block().of(ModBlocks.TOXIROCK.get()).build())
                                .build())
                        .build()))
                .rewards(AdvancementRewards.Builder.experience(100))
                .save(saver, CasualtiesCubed.resourceLoc("step_on_toxirock"), existingFileHelper);

        Advancement essentialEquipment = Advancement.Builder.recipeAdvancement()
                .parent(root)
                .display(
                        ModItems.TWEEZERS.get(),
                        Component.translatable("advancements.casualties_cubed.essential_equipment.title"),
                        Component.translatable("advancements.casualties_cubed.essential_equipment.description"),
                        null,
                        FrameType.TASK,
                        true, true, false
                )
                .addCriterion("essential_equipment", InventoryChangeTrigger.TriggerInstance.hasItems(
                        ItemPredicate.Builder.item().of(ModItems.SPLINT.get(), ModItems.TOURNIQUET.get(), ModItems.TWEEZERS.get()).build()))
                .save(saver, CasualtiesCubed.resourceLoc("essential_equipment"), existingFileHelper);

        Advancement.Builder.recipeAdvancement()
                .parent(essentialEquipment)
                .display(
                        ModItems.AUTO_PUMP.get(),
                        Component.translatable("advancements.casualties_cubed.auto_pump.title"),
                        Component.translatable("advancements.casualties_cubed.auto_pump.description"),
                        null,
                        FrameType.GOAL,
                        true, true, true
                )
                .addCriterion("has_auto_pump", InventoryChangeTrigger.TriggerInstance.hasItems(
                        ItemPredicate.Builder.item().of(ModItems.AUTO_PUMP.get()).build()))
                .save(saver, CasualtiesCubed.resourceLoc("auto_pump"), existingFileHelper);

        Advancement.Builder.recipeAdvancement()
                .parent(essentialEquipment)
                .display(
                        ModItems.AUTO_PUMP.get(),
                        Component.translatable("advancements.casualties_cubed.auto_pump_use.title"),
                        Component.translatable("advancements.casualties_cubed.auto_pump_use.description"),
                        null,
                        FrameType.CHALLENGE,
                        true, true, true
                )
                .addCriterion("auto_pump_use", new PlayerTrigger.TriggerInstance(CriteriaTriggers.TICK.getId(),
                        EntityPredicate.wrap(
                                EntityPredicate.Builder.entity().equipment(
                                        EntityEquipmentPredicate.Builder.equipment().chest(ItemPredicate.Builder.item().of(ModItems.AUTO_PUMP.get()).build()).build()
                                ).entityType(EntityTypePredicate.of(EntityType.PLAYER)).subPredicate(
                                        PlayerPredicateExt.ccu$healthData(PlayerPredicate.Builder.player().build(),
                                                HealthDataPredicate.Builder.healthData().heartRate(MinMaxBounds.Doubles.exactly(0)).build())
                                ).build()
                        )))
                .save(saver, CasualtiesCubed.resourceLoc("auto_pump_use"), existingFileHelper);

        Advancement splint = Advancement.Builder.recipeAdvancement()
                .parent(essentialEquipment)
                .display(
                        ModItems.SPLINT.get(),
                        Component.translatable("advancements.casualties_cubed.splint.title"),
                        Component.translatable("advancements.casualties_cubed.splint.description"),
                        null,
                        FrameType.TASK,
                        true, true, false
                )
                .addCriterion("has_splint", InventoryChangeTrigger.TriggerInstance.hasItems(
                        ItemPredicate.Builder.item().of(ModItems.SPLINT.get()).build()))
                .save(saver, CasualtiesCubed.resourceLoc("splint"), existingFileHelper);

        Advancement.Builder.recipeAdvancement()
                .parent(splint)
                .display(
                        ModItems.BONE_WELDING_TOOL.get(),
                        Component.translatable("advancements.casualties_cubed.bone_welding_tool.title"),
                        Component.translatable("advancements.casualties_cubed.bone_welding_tool.description"),
                        null,
                        FrameType.GOAL,
                        true, true, true
                )
                .addCriterion("has_bone_welding_tool", InventoryChangeTrigger.TriggerInstance.hasItems(
                        ItemPredicate.Builder.item().of(ModItems.BONE_WELDING_TOOL.get()).build()))
                .save(saver, CasualtiesCubed.resourceLoc("bone_welding_tool"), existingFileHelper);

        Advancement.Builder.recipeAdvancement()
                .parent(essentialEquipment)
                .display(
                        ModItems.TOURNIQUET.get(),
                        Component.translatable("advancements.casualties_cubed.tourniquet.title"),
                        Component.translatable("advancements.casualties_cubed.tourniquet.description"),
                        null,
                        FrameType.TASK,
                        true, true, false
                )
                .addCriterion("has_tourniquet", InventoryChangeTrigger.TriggerInstance.hasItems(
                        ItemPredicate.Builder.item().of(ModItems.TOURNIQUET.get()).build()))
                .save(saver, CasualtiesCubed.resourceLoc("tourniquet"), existingFileHelper);

        Advancement.Builder.recipeAdvancement()
                .parent(essentialEquipment)
                .display(
                        ModItems.TWEEZERS.get(),
                        Component.translatable("advancements.casualties_cubed.tweezers.title"),
                        Component.translatable("advancements.casualties_cubed.tweezers.description"),
                        null,
                        FrameType.TASK,
                        true, true, false
                )
                .addCriterion("has_tweezers", InventoryChangeTrigger.TriggerInstance.hasItems(
                        ItemPredicate.Builder.item().of(ModItems.TWEEZERS.get()).build()))
                .save(saver, CasualtiesCubed.resourceLoc("tweezers"), existingFileHelper);

        Advancement peculiarMushroom = Advancement.Builder.recipeAdvancement()
                .parent(root)
                .display(
                        ModItems.BROWN_CAP.get(),
                        Component.translatable("advancements.casualties_cubed.brown_cap.title"),
                        Component.translatable("advancements.casualties_cubed.brown_cap.description"),
                        null,
                        FrameType.TASK,
                        true, true, false
                )
                .addCriterion("has_brown_cap", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.BROWN_CAP.get()))
                .save(saver, CasualtiesCubed.resourceLoc("brown_cap"), existingFileHelper);

        Advancement mush = Advancement.Builder.recipeAdvancement()
                .parent(peculiarMushroom)
                .display(
                        ModItems.BROWN_CAP_MUSH.get(),
                        Component.translatable("advancements.casualties_cubed.brown_cap_mush.title"),
                        Component.translatable("advancements.casualties_cubed.brown_cap_mush.description"),
                        null,
                        FrameType.GOAL,
                        true, true, false
                )
                .addCriterion("has_brown_cap_mush", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.BROWN_CAP_MUSH.get()))
                .save(saver, CasualtiesCubed.resourceLoc("brown_cap_mush"), existingFileHelper);

        Advancement.Builder.recipeAdvancement()
                .parent(mush)
                .display(
                        ModItems.EXPERIMENTAL_TREATMENT.get(),
                        Component.translatable("advancements.casualties_cubed.exp_treatment.title"),
                        Component.translatable("advancements.casualties_cubed.exp_treatment.description"),
                        null,
                        FrameType.CHALLENGE,
                        true, true, true
                )
                .addCriterion("has_exp_treatment", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.EXPERIMENTAL_TREATMENT.get()))
                .rewards(AdvancementRewards.Builder.experience(75))
                .save(saver, CasualtiesCubed.resourceLoc("exp_treatment"), existingFileHelper);

        Advancement.Builder.recipeAdvancement()
                .parent(root)
                .display(
                        Items.DRAGON_HEAD,
                        Component.translatable("advancements.casualties_cubed.true_hardcore.title"),
                        Component.translatable("advancements.casualties_cubed.true_hardcore.description"),
                        null,
                        FrameType.CHALLENGE,
                        true, true, true
                )
                .addCriterion("true_hardcore", new KilledTrigger.TriggerInstance(CriteriaTriggers.PLAYER_KILLED_ENTITY.getId(),
                        EntityPredicate.wrap(
                                EntityPredicate.Builder.entity().entityType(EntityTypePredicate.of(EntityType.PLAYER))
                                        .subPredicate(
                                                PlayerPredicate.Builder.player().addStat(Stats.CUSTOM.get(Stats.DEATHS), MinMaxBounds.Ints.atMost(0))
                                                        .build())
                                        .build()
                        ),
                        EntityPredicate.wrap(
                                EntityPredicate.Builder.entity().entityType(EntityTypePredicate.of(EntityType.ENDER_DRAGON)).build()
                        ), DamageSourcePredicate.ANY))
                .rewards(AdvancementRewards.Builder.experience(500))
                .save(saver, CasualtiesCubed.resourceLoc("true_hardcore"), existingFileHelper);

        Advancement hasMedMixer = Advancement.Builder.recipeAdvancement()
                .parent(root)
                .display(
                        ModItems.MEDICAL_MIXER.get(),
                        Component.translatable("advancements.casualties_cubed.medical_mixer.title"),
                        Component.translatable("advancements.casualties_cubed.medical_mixer.description"),
                        null,
                        FrameType.TASK,
                        true, true, false
                )
                .addCriterion("has_med_mixer", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.MEDICAL_MIXER.get()))
                .save(saver, CasualtiesCubed.resourceLoc("medical_mixer"), existingFileHelper);


    }
}
