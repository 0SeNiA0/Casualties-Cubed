package net.zaharenko424.casualties_cubed.item.multi_tank;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.zaharenko424.casualties_cubed.fluid_system.MedicalFluidType;
import net.zaharenko424.casualties_cubed.fluid_system.MultiFluidHandler;
import net.zaharenko424.casualties_cubed.item.api.IAllowInMedicBags;
import net.zaharenko424.casualties_cubed.item.api.ISimpleMedicalUsable;
import net.zaharenko424.casualties_cubed.limbs.Limb;
import net.zaharenko424.casualties_cubed.util.FluidUtil;

import java.util.List;

public class AutoInjectorItem extends MultiTankFluidItem implements ISimpleMedicalUsable, IAllowInMedicBags {

    @Override
    public int getCapacity() {
        return 100;
    }

    public float getInjectAmount() {
        return 33.334f;
    }

    @Override
    public void onMedicalUse(ServerPlayer source, ServerPlayer target, Limb limb, ItemStack stack) {
        MultiFluidHandler handler = getHandler(stack);
        float max = Math.min(handler.totalFluid(), getInjectAmount());
        List<FluidStack> drained = handler.drainProportional(max, source.isCreative() ? IFluidHandler.FluidAction.SIMULATE : IFluidHandler.FluidAction.EXECUTE);
        for (FluidStack fs : drained) {
            MedicalFluidType.inject(target, FluidUtil.amount(fs), limb, fs.getRawFluid());
        }
    }
}
