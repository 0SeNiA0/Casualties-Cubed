package net.zaharenko424.casualties_cubed.loot;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryType;
import net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;
import net.minecraftforge.registries.RegistryObject;
import net.zaharenko424.casualties_cubed.item.multi_tank.MultiTankFluidItem;
import net.zaharenko424.casualties_cubed.registry.LootFunctionRegistry;

import java.util.function.Consumer;

public class FilledFluidContainer extends LootPoolSingletonContainer {

    final MultiTankFluidItem item;
    final Fluid fluid;
    final NumberProvider amount;

    protected FilledFluidContainer(MultiTankFluidItem item, Fluid fluid, NumberProvider amount, int weight, int quality, LootItemCondition[] conditions, LootItemFunction[] functions) {
        super(weight, quality, conditions, functions);
        this.item = item;
        this.fluid = fluid;
        this.amount = amount;
    }

    @Override
    public LootPoolEntryType getType() {
        return LootFunctionRegistry.FILLED_FLUID_CONTAINER.get();
    }

    /**
     * Generate the loot stacks of this entry.
     * Contrary to the method name this method does not always generate one stack, it can also generate zero or multiple
     * stacks.
     *
     * @param stackConsumer
     * @param lootContext
     */
    @Override
    protected void createItemStack(Consumer<ItemStack> stackConsumer, LootContext lootContext) {
        if (item == null || fluid == null) return;
        stackConsumer.accept(amount != null ? item.withFluid(fluid, amount.getInt(lootContext)) : item.withFluid(fluid));
    }

    public static Builder<?> filled(MultiTankFluidItem item, RegistryObject<? extends Fluid> fluid) {
        return filled(item, fluid.get());
    }

    public static Builder<?> filled(MultiTankFluidItem item, Fluid fluid) {
        return filled(item, fluid, null);
    }

    public static Builder<?> filled(MultiTankFluidItem item, RegistryObject<? extends Fluid> fluid, NumberProvider amount) {
        return filled(item, fluid.get(), amount);
    }

    public static Builder<?> filled(MultiTankFluidItem item, Fluid fluid, NumberProvider amount) {
        return simpleBuilder((weight, quality, conditions, functions) ->
                new FilledFluidContainer(item, fluid, amount, weight, quality, conditions, functions));
    }

    public static class Serializer extends LootPoolSingletonContainer.Serializer<FilledFluidContainer> {

        public void serializeCustom(JsonObject object, FilledFluidContainer context, JsonSerializationContext serializationContext) {
            super.serializeCustom(object, context, serializationContext);

            object.addProperty("item", BuiltInRegistries.ITEM.getKey(context.item).toString());

            if (context.fluid != null) {
                object.addProperty("fluid", BuiltInRegistries.FLUID.getKey(context.fluid).toString());
            }

            if (context.amount != null) {
                object.add("amount", serializationContext.serialize(context.amount));
            }
        }

        @Override
        protected FilledFluidContainer deserialize(JsonObject pObject, JsonDeserializationContext pContext, int pWeight, int pQuality, LootItemCondition[] pConditions, LootItemFunction[] pFunctions) {
            Item item = GsonHelper.getAsItem(pObject, "item");

            ResourceLocation loc = ResourceLocation.tryParse(GsonHelper.getAsString(pObject, "fluid", ""));
            Fluid fluid = loc == null ? null : BuiltInRegistries.FLUID.get(loc);

            NumberProvider amount = GsonHelper.getAsObject(pObject, "amount", null, pContext, NumberProvider.class);
            return new FilledFluidContainer(item instanceof MultiTankFluidItem mtf ? mtf : null, fluid, amount, pWeight, pQuality, pConditions, pFunctions);
        }
    }
}
