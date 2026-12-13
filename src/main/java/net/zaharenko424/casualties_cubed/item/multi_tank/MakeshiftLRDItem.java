package net.zaharenko424.casualties_cubed.item.multi_tank;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.zaharenko424.casualties_cubed.PlayerHealthProvider;
import net.zaharenko424.casualties_cubed.fluid_system.MultiFluidHandler;
import net.zaharenko424.casualties_cubed.limbs.Limb;
import net.zaharenko424.casualties_cubed.limbs.LimbStatistics;
import net.zaharenko424.casualties_cubed.registry.ModFluids;
import net.zaharenko424.casualties_cubed.util.FluidUtil;
import net.zaharenko424.casualties_cubed.util.Util;

public class MakeshiftLRDItem extends LRDItem {

    public MakeshiftLRDItem() {
        super();
    }

    @Override
    public int getCapacity() {
        return 50;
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
                data.addCaffeinated(60);
                stats.addInfection(-10 * stats.infectionSpeedMult);
                stats.disinfectionTimerAtLeast(400);
                data.adrenaline(data.adrenaline() + 60);
                data.venomTotal(Util.moveTowards(12, data.venomTotal(), 0));

                for (Limb limb1 : limb.getConnectedLimbs()) {
                    stats = data.getLimb(limb1);

                    stats.addMuscleHealth(40);
                    stats.addInfection(-5 * stats.infectionSpeedMult);
                    stats.disinfectionTimerAtLeast(300);
                }

                if (limb == Limb.THORAX) data.internalBleeding(data.internalBleeding() * 0.75f);
            });

            source.level().playSound(null, source.getOnPos(), getUseSound(), SoundSource.PLAYERS);
        }
    }
}
