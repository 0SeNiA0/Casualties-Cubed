package net.zaharenko424.casualties_cubed.item.multi_tank;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fml.DistExecutor;
import net.zaharenko424.casualties_cubed.client.MinigameOpener;
import net.zaharenko424.casualties_cubed.fluid_system.MedicalFluidType;
import net.zaharenko424.casualties_cubed.fluid_system.MultiFluidHandler;
import net.zaharenko424.casualties_cubed.item.api.IAllowInMedicBags;
import net.zaharenko424.casualties_cubed.item.api.IMedicalMinigameUsable;
import net.zaharenko424.casualties_cubed.limbs.Limb;
import net.zaharenko424.casualties_cubed.util.FluidUtil;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class SyringeItem extends MultiTankFluidItem implements IMedicalMinigameUsable, IAllowInMedicBags {

    @Override
    public int getCapacity() {
        return 100;
    }

    @Override
    public void openMinigameScreen(Player target, ItemStack stack, @Nullable Limb limb, InteractionHand hand) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
            MinigameOpener.OpenSyringeMinigame(target, stack, limb, hand);
        });
    }

    @Override
    public void openMinigameBagScreen(Player target, ItemStack stack, ItemStack bagStack, int slot, @Nullable Limb limb, InteractionHand hand) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
            MinigameOpener.OpenSyringeMinigame(target, stack, slot, limb, hand);
        });
    }

    public float getInjectSpeedMultiplier() {
        return getCapacity();
    }

    public void inject(ServerPlayer source, ServerPlayer target, Limb limb, float multiplier, ItemStack syringe) {
        MultiFluidHandler handler = getHandler(syringe);

        List<FluidStack> fluids = handler.drainProportional(multiplier * getInjectSpeedMultiplier(), source.isCreative() ? IFluidHandler.FluidAction.SIMULATE : IFluidHandler.FluidAction.EXECUTE);
        for (FluidStack stack : fluids) {
            MedicalFluidType.inject(target, FluidUtil.amount(stack), limb, stack.getRawFluid());
        }
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return oldStack.getItem() != newStack.getItem();
    }
}
