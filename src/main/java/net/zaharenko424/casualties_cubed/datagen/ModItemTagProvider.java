package net.zaharenko424.casualties_cubed.datagen;

import net.zaharenko424.casualties_cubed.CasualtiesCubed;
import net.zaharenko424.casualties_cubed.CasualtiesCubedTags;
import net.zaharenko424.casualties_cubed.registry.ModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public class ModItemTagProvider extends ItemTagsProvider {

    public ModItemTagProvider(PackOutput p_275343_, CompletableFuture<HolderLookup.Provider> p_275729_, CompletableFuture<TagLookup<Block>> p_275322_, @Nullable ExistingFileHelper existingFileHelper) {
        super(p_275343_, p_275729_, p_275322_, CasualtiesCubed.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {

        this.tag(CasualtiesCubedTags.Item.DRESSINGS)
                .add(ModItems.DRESSING.get(),
                    ModItems.PLASTIC_DRESSING.get(),
                    ModItems.STERILIZED_DRESSING.get(),
                    ModItems.MEDICAL_GAUZE.get(),
                    ModItems.ALGINATE_DRESSING.get());

        this.tag(CasualtiesCubedTags.Item.VIAL_ITEMS)
                .add(ModItems.MEDICINE_VIAL.get(),
                        ModItems.WATER_BOTTLE.get(),
                        ModItems.PILL_BOTTLE.get(),
                        ModItems.AUTO_INJECTOR.get(),
                        ModItems.ANTISERUM_SYRINGE.get(),
                        ModItems.STREPTOKINASE_SYRINGE.get(),
                        ModItems.PROCOAGULANT_SYRINGE.get(),
                        ModItems.OPIUM_SYRINGE.get(),
                        ModItems.NALOXONE_SYRINGE.get(),
                        ModItems.MORPHINE_SYRINGE.get(),
                        ModItems.FENTANYL_SYRINGE.get(),
                        ModItems.CEFTRIAXONE_SYRINGE.get()
                );

        this.tag(CasualtiesCubedTags.Item.ALCOHOL_CREATABLE)
                .add(
                        Items.APPLE,
                        Items.POTATO,
                        Items.POISONOUS_POTATO,
                        Items.BROWN_MUSHROOM,
                        Items.RED_MUSHROOM,
                        Items.GLOW_BERRIES,
                        Items.SWEET_BERRIES
                );

        this.tag(CasualtiesCubedTags.Item.CAUTERIZE)
                .add(
                        Items.TORCH,
                        Items.SOUL_TORCH,
                        Items.MAGMA_BLOCK,
                        Items.LAVA_BUCKET
                );

    }
}
