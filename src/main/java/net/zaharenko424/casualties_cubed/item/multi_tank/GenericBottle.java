package net.zaharenko424.casualties_cubed.item.multi_tank;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;

import java.util.function.Supplier;

public class GenericBottle extends BottleItem {

    protected final int capacity;
    protected final float drinkAmount;
    protected final Supplier<? extends Fluid> defFluid;

    public GenericBottle(int capacity) {
        this(capacity, null);
    }

    public GenericBottle(Supplier<? extends Fluid> defFluid) {
        this(500, defFluid);
    }

    public GenericBottle(int capacity, Supplier<? extends Fluid> defFluid) {
        this(capacity, 100, defFluid);
    }

    public GenericBottle(Supplier<? extends Fluid> defFluid, float drinkAmount) {
        this(500, drinkAmount, defFluid);
    }

    public GenericBottle(int capacity, float drinkAmount, Supplier<? extends Fluid> defFluid) {
        this.capacity = capacity;
        this.drinkAmount = drinkAmount;
        this.defFluid = defFluid;
    }

    @Override
    public int getCapacity() {
        return capacity;
    }

    @Override
    public float getDrinkingAmount() {
        return drinkAmount;
    }

    @Override
    public ItemStack withDefFluid() {
        return defFluid != null ? withFluid(defFluid.get()) : super.withDefFluid();
    }
}
