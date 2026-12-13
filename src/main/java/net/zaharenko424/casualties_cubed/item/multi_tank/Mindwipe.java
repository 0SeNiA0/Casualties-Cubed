package net.zaharenko424.casualties_cubed.item.multi_tank;

import net.minecraft.world.item.ItemStack;
import net.zaharenko424.casualties_cubed.registry.ModFluids;

public class Mindwipe extends BottleItem {

    @Override
    public int getCapacity() {
        return 60;
    }

    @Override
    public float getDrinkingAmount() {
        return 60;
    }

    @Override
    public ItemStack withDefFluid() {
        ItemStack stack = withFluid(ModFluids.MINDWIPE, 30);
        addFluid(stack, ModFluids.MORPHINE, 30);
        return stack;
    }
}
