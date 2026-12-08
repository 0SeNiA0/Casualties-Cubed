package net.zaharenko424.casualties_cubed.item.multi_tank;

import net.minecraft.world.item.ItemStack;
import net.zaharenko424.casualties_cubed.item.api.FluidTint;
import net.zaharenko424.casualties_cubed.registry.ModFluids;

public class StreptokinaseInjectorItem extends AutoInjectorItem implements FluidTint {

    @Override
    public ItemStack withDefFluid() {
        return withFluid(ModFluids.STREPTOKINASE);
    }

    @Override
    public int defTint() {
        return 0;
    }
}
