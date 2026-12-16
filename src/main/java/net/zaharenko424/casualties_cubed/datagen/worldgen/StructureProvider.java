package net.zaharenko424.casualties_cubed.datagen.worldgen;

import net.minecraft.core.HolderGetter;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.heightproviders.HeightProvider;
import net.minecraft.world.level.levelgen.heightproviders.UniformHeight;
import net.minecraft.world.level.levelgen.heightproviders.WeightedListHeight;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadType;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.structures.JigsawStructure;
import net.zaharenko424.casualties_cubed.CasualtiesCubed;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public class StructureProvider {

    private static final ResourceKey<Structure> LIFE_POD = key("life_pod");
    private static final ResourceKey<Structure> COLLAPSED_LIFE_POD = key("collapsed_life_pod");
    private static final ResourceKey<StructureSet> LIFE_POD_SET = setKey("life_pod");
    private static final ResourceKey<Structure> SPHERICAL_VAULT = key("spherical_vault");
    private static final ResourceKey<StructureSet> SPHERICAL_VAULT_SET = setKey("spherical_vault");
    private static final ResourceKey<Structure> STEEL_VAULT = key("steel_vault");
    private static final ResourceKey<StructureSet> STEEL_VAULT_SET = setKey("steel_vault");

    public static void bootstrap(BootstapContext<Structure> context) {
        HolderGetter<Biome> biomeGetter = context.lookup(Registries.BIOME);
        HolderGetter<StructureTemplatePool> poolGetter = context.lookup(Registries.TEMPLATE_POOL);

        HeightProvider provider = new WeightedListHeight(SimpleWeightedRandomList.<HeightProvider>builder()
                .add(UniformHeight.of(VerticalAnchor.absolute(-10), VerticalAnchor.absolute(0)), 3)
                .add(UniformHeight.of(VerticalAnchor.absolute(-30), VerticalAnchor.absolute(-10)), 2)
                .add(UniformHeight.of(VerticalAnchor.aboveBottom(16), VerticalAnchor.absolute(-30)), 1)
                .build());

        context.register(LIFE_POD, new JigsawStructure(
                new Structure.StructureSettings(
                        biomeGetter.getOrThrow(BiomeTags.IS_OVERWORLD),
                        Map.of(), GenerationStep.Decoration.TOP_LAYER_MODIFICATION, TerrainAdjustment.BEARD_THIN
                ),
                poolGetter.getOrThrow(TemplatePoolProvider.LIFE_POD),
                Optional.empty(),
                4,
                provider,
                false,
                Optional.of(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES),
                64
        ));

        context.register(COLLAPSED_LIFE_POD, new JigsawStructure(
                new Structure.StructureSettings(
                        biomeGetter.getOrThrow(BiomeTags.IS_OVERWORLD),
                        Map.of(), GenerationStep.Decoration.TOP_LAYER_MODIFICATION, TerrainAdjustment.BEARD_THIN
                ),
                poolGetter.getOrThrow(TemplatePoolProvider.COLLAPSED_LIFE_POD),
                Optional.empty(),
                4,
                provider,
                false,
                Optional.of(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES),
                64
        ));

        context.register(SPHERICAL_VAULT, new JigsawStructure(
                new Structure.StructureSettings(
                        biomeGetter.getOrThrow(BiomeTags.IS_OVERWORLD),
                        Map.of(), GenerationStep.Decoration.TOP_LAYER_MODIFICATION, TerrainAdjustment.BEARD_THIN
                ),
                poolGetter.getOrThrow(TemplatePoolProvider.SPHERICAL_VAULT),
                Optional.empty(),
                4,
                provider,
                false,
                Optional.of(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES),
                64
        ));

        context.register(STEEL_VAULT, new JigsawStructure(
                new Structure.StructureSettings(
                        biomeGetter.getOrThrow(BiomeTags.IS_OVERWORLD),
                        Map.of(), GenerationStep.Decoration.TOP_LAYER_MODIFICATION, TerrainAdjustment.BEARD_THIN
                ),
                poolGetter.getOrThrow(TemplatePoolProvider.STEEL_VAULT),
                Optional.empty(),
                4,
                provider,
                false,
                Optional.of(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES),
                64
        ));
    }

    public static void structureSet(BootstapContext<StructureSet> context) {
        HolderGetter<Structure> structureGetter = context.lookup(Registries.STRUCTURE);

        context.register(LIFE_POD_SET, new StructureSet(
                List.of(
                        StructureSet.entry(structureGetter.getOrThrow(LIFE_POD), 2),
                        StructureSet.entry(structureGetter.getOrThrow(COLLAPSED_LIFE_POD))
                ),
                new RandomSpreadStructurePlacement(Vec3i.ZERO, StructurePlacement.FrequencyReductionMethod.DEFAULT, 0.25f, 481425767, Optional.empty(), 24, 12, RandomSpreadType.LINEAR)));

        context.register(SPHERICAL_VAULT_SET, new StructureSet(
                List.of(
                        StructureSet.entry(structureGetter.getOrThrow(SPHERICAL_VAULT))
                ),
                new RandomSpreadStructurePlacement(Vec3i.ZERO, StructurePlacement.FrequencyReductionMethod.DEFAULT, 0.25f, 481196317, Optional.empty(), 24, 12, RandomSpreadType.LINEAR)));

        context.register(STEEL_VAULT_SET, new StructureSet(
                List.of(
                        StructureSet.entry(structureGetter.getOrThrow(STEEL_VAULT))
                ),
                new RandomSpreadStructurePlacement(Vec3i.ZERO, StructurePlacement.FrequencyReductionMethod.DEFAULT, 0.25f, 569322317, Optional.empty(), 24, 12, RandomSpreadType.LINEAR)));

    }

    private static @NotNull ResourceKey<Structure> key(String str) {
        return ResourceKey.create(Registries.STRUCTURE, CasualtiesCubed.resourceLoc(str));
    }

    private static ResourceKey<StructureSet> setKey(String str) {
        return ResourceKey.create(Registries.STRUCTURE_SET, CasualtiesCubed.resourceLoc(str));
    }
}
