package net.zaharenko424.casualties_cubed.item.multi_tank;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.zaharenko424.casualties_cubed.fluid_system.MedicalFluidType;
import net.zaharenko424.casualties_cubed.fluid_system.MultiFluidHandler;
import net.zaharenko424.casualties_cubed.item.api.IAllowInMedicBags;
import net.zaharenko424.casualties_cubed.registry.ModSounds;
import net.zaharenko424.casualties_cubed.util.FluidUtil;

import java.util.List;
import java.util.function.Supplier;

public class GenericPillBottle extends MultiTankFluidItem implements IAllowInMedicBags {

    protected final int capacity;
    protected final float useAmount;
    protected final Supplier<? extends Fluid> defFluid;

    public GenericPillBottle(Supplier<? extends Fluid> defFluid) {
        this(100, 20, defFluid);
    }

    public GenericPillBottle(float useAmount, Supplier<? extends Fluid> defFluid) {
        this(100, useAmount, defFluid);
    }

    public GenericPillBottle(int capacity, float useAmount, Supplier<? extends Fluid> defFluid) {
        super(new Item.Properties().stacksTo(1).food(new FoodProperties.Builder().alwaysEat().build()));
        this.capacity = capacity;
        this.useAmount = useAmount;
        this.defFluid = defFluid;
    }

    @Override
    public int getCapacity() {
        return capacity;
    }

    public float getUseAmount() {
        return useAmount;
    }

    @Override
    public ItemStack withDefFluid() {
        return defFluid != null ? withFluid(defFluid.get()) : super.withDefFluid();
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level pLevel, LivingEntity pLivingEntity) {
        if (!(pLivingEntity instanceof ServerPlayer player)) return stack;

        MultiFluidHandler handler = getHandler(stack);
        float max = Math.min(handler.totalFluid(), getUseAmount());
        List<FluidStack> drained = handler.drainProportional(max, player.isCreative() ? IFluidHandler.FluidAction.SIMULATE : IFluidHandler.FluidAction.EXECUTE);
        for (FluidStack fs : drained) {
            MedicalFluidType.ingest(player, FluidUtil.amount(fs), fs.getRawFluid());
        }

        return stack;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack pStack) {
        return UseAnim.EAT;
    }

    @Override
    public SoundEvent getEatingSound() {
        return ModSounds.PILLS.get();
    }

    @Override
    public int getUseDuration(ItemStack pStack) {
        return 15;
    }
}
