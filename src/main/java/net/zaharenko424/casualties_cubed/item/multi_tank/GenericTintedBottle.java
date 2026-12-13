package net.zaharenko424.casualties_cubed.item.multi_tank;

import net.minecraft.world.level.material.Fluid;
import net.zaharenko424.casualties_cubed.item.api.FluidTint;

import java.util.function.Supplier;

public class GenericTintedBottle extends GenericBottle implements FluidTint {

    public GenericTintedBottle(int capacity) {
        super(capacity);
    }

    public GenericTintedBottle(Supplier<? extends Fluid> defFluid) {
        super(defFluid);
    }

    public GenericTintedBottle(int capacity, Supplier<? extends Fluid> defFluid) {
        super(capacity, defFluid);
    }

    public GenericTintedBottle(Supplier<? extends Fluid> defFluid, float drinkAmount) {
        super(defFluid, drinkAmount);
    }

    public GenericTintedBottle(int capacity, float drinkAmount, Supplier<? extends Fluid> defFluid) {
        super(capacity, drinkAmount, defFluid);
    }

    @Override
    public int defTint() {
        return 0;
    }
}
