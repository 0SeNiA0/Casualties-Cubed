package net.zaharenko424.casualties_cubed.item.multi_tank;

import net.minecraft.world.item.ItemStack;
import net.zaharenko424.casualties_cubed.item.api.FluidTint;
import net.zaharenko424.casualties_cubed.registry.ModFluids;

public class HeroinSyringe extends SyringeItem implements FluidTint {

    @Override
    public int getCapacity() {
        return 150;
    }

    @Override
    public ItemStack withDefFluid() {
        ItemStack stack = withFluid(ModFluids.HEROIN, 100);
        addFluid(stack, ModFluids.CLEAN_WATER, 50);
        return stack;
    }

    @Override
    public int defTint() {
        return 0;
    }
}
