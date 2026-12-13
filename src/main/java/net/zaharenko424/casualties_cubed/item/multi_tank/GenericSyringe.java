package net.zaharenko424.casualties_cubed.item.multi_tank;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;

import java.util.function.Supplier;

public class GenericSyringe extends SyringeItem {

    protected final int capacity;
    protected final float injectSpeedMultiplier;
    protected final Supplier<? extends Fluid> defFluid;

    public GenericSyringe(int capacity) {
        this(capacity, null);
    }

    public GenericSyringe(Supplier<? extends Fluid> defFluid) {
        this(100, defFluid);
    }

    public GenericSyringe(int capacity, Supplier<? extends Fluid> defFluid) {
        this(capacity, capacity, defFluid);
    }

    public GenericSyringe(int capacity, float injectSpeedMultiplier, Supplier<? extends Fluid> defFluid) {
        this.capacity = capacity;
        this.injectSpeedMultiplier = injectSpeedMultiplier;
        this.defFluid = defFluid;
    }

    @Override
    public int getCapacity() {
        return capacity;
    }

    @Override
    public float getInjectSpeedMultiplier() {
        return injectSpeedMultiplier;
    }

    @Override
    public ItemStack withDefFluid() {
        return defFluid != null ? withFluid(defFluid.get()) : super.withDefFluid();
    }
}
