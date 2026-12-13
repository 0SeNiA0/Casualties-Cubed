package net.zaharenko424.casualties_cubed.util;

import com.google.errorprone.annotations.CanIgnoreReturnValue;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.fluids.FluidStack;
import net.zaharenko424.casualties_cubed.fluid_system.MedicalFluidType;
import net.zaharenko424.casualties_cubed.fluid_system.MultiFluidHandler;
import net.zaharenko424.casualties_cubed.item.multi_tank.MultiTankFluidItem;

import java.util.HashMap;
import java.util.Map;

public class FluidUtil {

    private static final String DECIMAL_KEY = "decimal";

    public static boolean isDecimal(FluidStack stack) {
        return stack.hasTag() && stack.getTag().contains(DECIMAL_KEY, Tag.TAG_FLOAT);
    }

    public static boolean isEmpty(FluidStack stack) {
        return stack.getRawFluid() == Fluids.EMPTY || amount(stack) <= 0;
    }

    public static float amount(FluidStack stack) {
        float amount = stack.getAmount();
        if (stack.hasTag()) amount += stack.getTag().getFloat(DECIMAL_KEY);

        return amount;
    }

    @CanIgnoreReturnValue
    public static FluidStack addAmount(FluidStack stack, float amount) {
        if (stack.getRawFluid() == Fluids.EMPTY) return stack;

        amount += amount(stack);
        if (amount < 0) amount = 0;

        setAmount(stack, amount);
        return stack;
    }

    @CanIgnoreReturnValue
    public static FluidStack setAmount(FluidStack stack, float amount) {
        if (stack.getRawFluid() == Fluids.EMPTY) return stack;

        float decimal = amount % 1;
        stack.setAmount(Mth.floor(amount));
        if (decimal != 0) {
            stack.getOrCreateTag().putFloat(DECIMAL_KEY, decimal);
        } else if (stack.hasTag()) stack.getTag().remove(DECIMAL_KEY);
        return stack;
    }

    /**
     * Always sanitize stacks that "escape" the decimal context to make sure that some mods don't count them as different because the tags are different.
     *
     * @param other {@link FluidStack} to be copied
     * @return sanitized copy with decimal tag removed
     */
    public static FluidStack sanitizedCopy(FluidStack other) {
        FluidStack copy = other.copy();
        if (copy.hasTag()) {
            CompoundTag tag = copy.getTag();
            tag.remove(DECIMAL_KEY);
            if (tag.isEmpty()) copy.setTag(null);
        }
        return copy;
    }

    /**
     * Determines if the FluidIDs and NBT Tags are equal. This does not check amounts.
     *
     * @param other
     *            The FluidStack for comparison
     * @return true if the Fluids (IDs and NBT Tags) are the same (excluding decimal tag)
     */
    public static boolean isSameFluidSameTag(FluidStack stack, FluidStack other) {
        if (stack.getRawFluid() != other.getRawFluid()) return false;
        if (stack.hasTag() != other.hasTag()) return false;
        if (!stack.hasTag() && !other.hasTag()) return true;

        CompoundTag tag1 = stack.getTag(), tag2 = other.getTag();
        if (tag1.contains(DECIMAL_KEY)) {
            tag1 = tag1.copy();
            tag1.remove(DECIMAL_KEY);
        }

        if (tag2.contains(DECIMAL_KEY)) {
            tag2 = tag2.copy();
            tag2.remove(DECIMAL_KEY);
        }

        return tag1.equals(tag2);
    }

    public static int getFluidColor(ItemStack stack) {
        MultiFluidHandler handler = stack.getItem() instanceof MultiTankFluidItem item ? item.getHandler(stack) : null;
        if (handler == null) return 0;

        Map<Integer, Float> colors = new HashMap<>();
        float total = handler.totalFluid();
        for (FluidStack fs : handler.getFluids()) {
            colors.put(MedicalFluidType.getColor(fs.getFluid()), amount(fs) / total);
        }

        return ColorUtil.mixColors(colors);
    }
}
