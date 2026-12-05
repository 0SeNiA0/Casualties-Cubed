package net.zaharenko424.casualties_cubed.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryType;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import net.zaharenko424.casualties_cubed.CasualtiesCubed;
import net.zaharenko424.casualties_cubed.loot.DefFilledFluidContainer;
import net.zaharenko424.casualties_cubed.loot.FilledFluidContainer;
import net.zaharenko424.casualties_cubed.loot.NBTDurabilityItemFunction;

public class LootFunctionRegistry {

    public static final DeferredRegister<LootItemFunctionType> LOOT_FUNCTIONS = DeferredRegister.create(Registries.LOOT_FUNCTION_TYPE, CasualtiesCubed.MOD_ID);
    public static final DeferredRegister<LootPoolEntryType> LOOT_ENTRY = DeferredRegister.create(Registries.LOOT_POOL_ENTRY_TYPE, CasualtiesCubed.MOD_ID);

    public static final RegistryObject<LootItemFunctionType> NBT_DURABILITY_ITEM_FUNC = LOOT_FUNCTIONS.register("nbt_durability_item", () -> new LootItemFunctionType(new NBTDurabilityItemFunction.Serializer()));

    public static final RegistryObject<LootPoolEntryType> DEF_FILLED_FLUID_CONTAINER = LOOT_ENTRY.register("def_filled_fluid_container", () -> new LootPoolEntryType(new DefFilledFluidContainer.Serializer()));
    public static final RegistryObject<LootPoolEntryType> FILLED_FLUID_CONTAINER = LOOT_ENTRY.register("filled_fluid_container", () -> new LootPoolEntryType(new FilledFluidContainer.Serializer()));
}
