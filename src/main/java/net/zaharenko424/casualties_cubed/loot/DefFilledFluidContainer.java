package net.zaharenko424.casualties_cubed.loot;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryType;
import net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.zaharenko424.casualties_cubed.item.multi_tank.MultiTankFluidItem;
import net.zaharenko424.casualties_cubed.registry.LootFunctionRegistry;

import java.util.function.Consumer;

public class DefFilledFluidContainer extends LootPoolSingletonContainer {

    final MultiTankFluidItem item;

    protected DefFilledFluidContainer(MultiTankFluidItem item, int weight, int quality, LootItemCondition[] conditions, LootItemFunction[] functions) {
        super(weight, quality, conditions, functions);
        this.item = item;
    }

    @Override
    public LootPoolEntryType getType() {
        return LootFunctionRegistry.DEF_FILLED_FLUID_CONTAINER.get();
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
        if (item == null) return;
        stackConsumer.accept(item.withDefFluid());
    }

    public static LootPoolSingletonContainer.Builder<?> defFilled(MultiTankFluidItem item) {
        return simpleBuilder((weight, quality, conditions, functions) ->
                new DefFilledFluidContainer(item, weight, quality, conditions, functions));
    }

    public static class Serializer extends LootPoolSingletonContainer.Serializer<DefFilledFluidContainer> {

        public void serializeCustom(JsonObject object, DefFilledFluidContainer context, JsonSerializationContext conditions) {
            super.serializeCustom(object, context, conditions);
            object.addProperty("item", BuiltInRegistries.ITEM.getKey(context.item).toString());
        }

        @Override
        protected DefFilledFluidContainer deserialize(JsonObject pObject, JsonDeserializationContext pContext, int pWeight, int pQuality, LootItemCondition[] pConditions, LootItemFunction[] pFunctions) {
            Item item = GsonHelper.getAsItem(pObject, "item");
            return new DefFilledFluidContainer(item instanceof MultiTankFluidItem mtf ? mtf : null, pWeight, pQuality, pConditions, pFunctions);
        }
    }
}
