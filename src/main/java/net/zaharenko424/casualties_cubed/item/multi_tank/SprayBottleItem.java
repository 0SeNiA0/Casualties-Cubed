package net.zaharenko424.casualties_cubed.item.multi_tank;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.zaharenko424.casualties_cubed.fluid_system.MedicalFluidType;
import net.zaharenko424.casualties_cubed.fluid_system.MultiFluidHandler;
import net.zaharenko424.casualties_cubed.item.api.ISimpleMedicalUsable;
import net.zaharenko424.casualties_cubed.limbs.Limb;
import net.zaharenko424.casualties_cubed.registry.ModSounds;
import net.zaharenko424.casualties_cubed.util.FluidUtil;

import java.util.List;

public class SprayBottleItem extends MultiTankFluidItem implements ISimpleMedicalUsable {

    public int getOnSkinAmount() {
        return 10;
    }

    @Override
    public int getCapacity() {
        return 200;
    }

    @Override
    public void onMedicalUse(ServerPlayer source, ServerPlayer target, Limb limb, ItemStack stack) {
        MultiFluidHandler handler = getHandler(stack);
        float max = Math.min(handler.totalFluid(), getOnSkinAmount());
        List<FluidStack> drained = handler.drainProportional(max, source.isCreative() ? IFluidHandler.FluidAction.SIMULATE : IFluidHandler.FluidAction.EXECUTE);
        for (FluidStack fs : drained) {
            MedicalFluidType.apply(target, FluidUtil.amount(fs), limb, fs.getRawFluid());
        }
        source.level().playSound(null, source.getOnPos(), getUseSound(), SoundSource.PLAYERS);
    }

    @Override
    public SoundEvent getUseSound() {
        return ModSounds.SPRAY.get();
    }
}
