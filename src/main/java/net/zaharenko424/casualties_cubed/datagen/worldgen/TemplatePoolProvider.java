package net.zaharenko424.casualties_cubed.datagen.worldgen;

import com.mojang.datafixers.util.Pair;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstapContext;
import net.minecraft.data.worldgen.Pools;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.zaharenko424.casualties_cubed.CasualtiesCubed;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class TemplatePoolProvider {

    public static final ResourceKey<StructureTemplatePool> LIFE_POD = key("life_pod");
    public static final ResourceKey<StructureTemplatePool> COLLAPSED_LIFE_POD = key("collapsed_life_pod");
    public static final ResourceKey<StructureTemplatePool> SPHERICAL_VAULT = key("spherical_vault");
    public static final ResourceKey<StructureTemplatePool> STEEL_VAULT = key("steel_vault");

    public static void bootstrap(@NotNull BootstapContext<StructureTemplatePool> context) {
        HolderGetter<StructureTemplatePool> poolGetter = context.lookup(Registries.TEMPLATE_POOL);
        Holder<StructureTemplatePool> empty = poolGetter.getOrThrow(Pools.EMPTY);

        context.register(LIFE_POD, new StructureTemplatePool(
                empty, List.of(
                Pair.of(StructurePoolElement.single(loc("life_pod")), 1)
        ),
                StructureTemplatePool.Projection.RIGID
        ));

        context.register(COLLAPSED_LIFE_POD, new StructureTemplatePool(
                empty, List.of(
                Pair.of(StructurePoolElement.single(loc("collapsed_life_pod")), 1)
        ),
                StructureTemplatePool.Projection.RIGID
        ));

        context.register(SPHERICAL_VAULT, new StructureTemplatePool(
                empty, List.of(
                Pair.of(StructurePoolElement.single(loc("spherical_vault")), 1)
        ),
                StructureTemplatePool.Projection.RIGID
        ));

        context.register(STEEL_VAULT, new StructureTemplatePool(
                empty, List.of(
                Pair.of(StructurePoolElement.single(loc("steel_vault")), 1)
        ),
                StructureTemplatePool.Projection.RIGID
        ));
    }

    private static @NotNull ResourceKey<StructureTemplatePool> key(String str) {
        return ResourceKey.create(Registries.TEMPLATE_POOL, CasualtiesCubed.resourceLoc(str));
    }

    @Contract(pure = true)
    private static @NotNull String loc(String str) {
        return CasualtiesCubed.MOD_ID + ":" + str;
    }
}
