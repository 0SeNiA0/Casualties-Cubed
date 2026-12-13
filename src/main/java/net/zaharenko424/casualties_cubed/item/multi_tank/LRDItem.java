package net.zaharenko424.casualties_cubed.item.multi_tank;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.zaharenko424.casualties_cubed.PlayerHealthProvider;
import net.zaharenko424.casualties_cubed.fluid_system.MultiFluidHandler;
import net.zaharenko424.casualties_cubed.item.api.IAllowInMedicBags;
import net.zaharenko424.casualties_cubed.item.api.ISimpleMedicalUsable;
import net.zaharenko424.casualties_cubed.limbs.Limb;
import net.zaharenko424.casualties_cubed.limbs.LimbStatistics;
import net.zaharenko424.casualties_cubed.registry.ModFluids;
import net.zaharenko424.casualties_cubed.util.FluidUtil;
import net.zaharenko424.casualties_cubed.util.Util;

public class LRDItem extends MultiTankFluidItem implements ISimpleMedicalUsable, IAllowInMedicBags {

    public LRDItem() {
        super(new Properties().stacksTo(1));
    }

    @Override
    public int getCapacity() {
        return 75;
    }

    @Override
    public void onMedicalUse(ServerPlayer source, ServerPlayer target, Limb limb, ItemStack stack) {
        MultiFluidHandler handler = getHandler(stack);
        FluidStack lrd = new FluidStack(ModFluids.LRD_SERUM.get(), 25);
        if (FluidUtil.amount(handler.drainDecimal(lrd, IFluidHandler.FluidAction.SIMULATE)) >= 24) {
            if (!source.isCreative()) {
                handler.drainDecimal(lrd, IFluidHandler.FluidAction.EXECUTE);
            }

            target.getCapability(PlayerHealthProvider.PLAYER_HEALTH_DATA).ifPresent(data -> {
                LimbStatistics stats = data.getLimb(limb);

                stats.addMuscleHealth(50);
                stats.addInfection(-10 * stats.infectionSpeedMult);
                stats.disinfectionTimerAtLeast(600);
                data.addCaffeinated(60);
                data.adrenaline(data.adrenaline() + 90);
                stats.bleedRate(stats.bleedRate() * 0.7f);
                data.painkillers.addOpiates(10);
                data.venomTotal(Util.moveTowards(12, data.venomTotal(), 0));

                for (Limb limb1 : limb.getConnectedLimbs()) {
                    stats = data.getLimb(limb1);

                    stats.addMuscleHealth(40);
                    stats.addInfection(-5 * stats.infectionSpeedMult);
                    stats.disinfectionTimerAtLeast(300);
                    stats.bleedRate(stats.bleedRate() * 0.85f);
                }

                if (limb == Limb.THORAX) data.internalBleeding(data.internalBleeding() * 0.45f);
            });

            source.level().playSound(null, source.getOnPos(), getUseSound(), SoundSource.PLAYERS);
        }
    }

    @Override
    public SoundEvent getUseSound() {
        return SoundEvents.BONE_MEAL_USE;
    }
}
