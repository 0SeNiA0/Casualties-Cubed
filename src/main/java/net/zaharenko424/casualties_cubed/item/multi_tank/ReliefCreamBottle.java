package net.zaharenko424.casualties_cubed.item.multi_tank;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import net.zaharenko424.casualties_cubed.fluid_system.MedicalFluidType;
import net.zaharenko424.casualties_cubed.fluid_system.MultiTankHelper;
import net.zaharenko424.casualties_cubed.item.api.IAllowInMedicBags;
import net.zaharenko424.casualties_cubed.item.api.ISimpleMedicalUsable;
import net.zaharenko424.casualties_cubed.limbs.Limb;
import net.zaharenko424.casualties_cubed.registry.ModFluids;

import java.util.List;

public class ReliefCreamBottle extends MultiTankFluidItem implements ISimpleMedicalUsable, IAllowInMedicBags {

    @Override
    public int getCapacity() {
        return 100;
    }

    @Override
    public void onMedicalUse(ServerPlayer source, ServerPlayer target, Limb limb, ItemStack stack) {
        int max = (int) Math.min(MultiTankHelper.getFilledTotal(stack), 10);
        List<FluidStack> drained = MultiTankHelper.drain(stack, max, source.isCreative());
        for (FluidStack fs : drained) {
            MedicalFluidType.apply(target, fs.getAmount(), limb, fs.getFluid());
        }
        source.level().playSound(null, source.getOnPos(), getUseSound(), SoundSource.PLAYERS);
    }

    @Override
    public ItemStack withDefFluid() {
        return withFluid(ModFluids.RELIEF_CREAM);
    }
}
