package net.zaharenko424.casualties_cubed.item.api;

import net.minecraft.world.item.ItemStack;
import net.zaharenko424.casualties_cubed.item.multi_tank.MultiTankFluidItem;
import net.zaharenko424.casualties_cubed.util.FluidUtil;

public interface FluidTint {

    default int getColor(ItemStack stack, int tintIndex) {
        if (tintIndex != 1 || !(stack.getItem() instanceof MultiTankFluidItem item)) return -1;

        if (item.getHandler(stack).totalFluid() <= 0) {
            return defTint();
        }

        return FluidUtil.getFluidColor(stack) | 0xFF000000;//TODO add transparency to fluids & mix it
    }

    default int defTint() {
        return -1;
    }
}
