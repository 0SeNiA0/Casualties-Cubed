package net.zaharenko424.casualties_cubed.item.multi_tank;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.zaharenko424.casualties_cubed.fluid_system.MedicalFluidType;
import net.zaharenko424.casualties_cubed.fluid_system.MultiFluidHandler;
import net.zaharenko424.casualties_cubed.item.api.ISimpleMedicalUsable;
import net.zaharenko424.casualties_cubed.limbs.Limb;
import net.zaharenko424.casualties_cubed.registry.ModFluids;
import net.zaharenko424.casualties_cubed.util.FluidUtil;

import java.util.List;

public class BottleItem extends MultiTankFluidItem implements ISimpleMedicalUsable {

    public BottleItem() {
        super(new Properties().stacksTo(1).food(new FoodProperties.Builder().alwaysEat().build()));
    }

    @Override
    public int getCapacity() {
        return 500;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level pLevel, LivingEntity pLivingEntity) {
        if (!(pLivingEntity instanceof ServerPlayer player)) return stack;

        MultiFluidHandler handler = getHandler(stack);
        float max = Math.min(handler.totalFluid(), getDrinkingAmount());
        List<FluidStack> drained = handler.drainProportional(max, player.isCreative() ? IFluidHandler.FluidAction.SIMULATE : IFluidHandler.FluidAction.EXECUTE);
        for (FluidStack fs : drained) {
            MedicalFluidType.ingest(player, FluidUtil.amount(fs), fs.getRawFluid());
        }

        return stack;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack pStack) {
        return UseAnim.DRINK;
    }

    @Override
    public SoundEvent getEatingSound() {
        return SoundEvents.GENERIC_DRINK;
    }

    @Override
    public int getUseDuration(ItemStack pStack) {
        return 15;
    }

    public float getDrinkingAmount() {
        return 100;
    }

    public float getOnSkinAmount() {
        return 100;
    }

    @Override
    public void onMedicalUse(ServerPlayer source, ServerPlayer target, Limb limb, ItemStack stack) {
        MultiFluidHandler handler = getHandler(stack);
        float max = Math.min(handler.totalFluid(), getOnSkinAmount());
        List<FluidStack> drained = handler.drainProportional(max, source.isCreative() ? IFluidHandler.FluidAction.SIMULATE : IFluidHandler.FluidAction.EXECUTE);
        for (FluidStack fs : drained) {
            MedicalFluidType.apply(target, FluidUtil.amount(fs), limb, fs.getRawFluid());
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        MultiFluidHandler handler = getHandler(stack);

        // First do a fluid raytrace (the same one buckets use)
        BlockHitResult hitResult = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
        float amountOfFluids = handler.totalFluid();
        float amountToFill = Math.min(100, getCapacity() - amountOfFluids);
        if (hitResult.getType() == HitResult.Type.BLOCK && amountToFill > 0) {
            BlockPos pos = hitResult.getBlockPos();
            BlockState state = level.getBlockState(pos);

            // Check for water source
            if (state.getBlock() == Blocks.WATER && state.getFluidState().isSource()) {
                handler.fillDecimal(new FluidStack(ModFluids.GROUNDWATER.get(), 100), IFluidHandler.FluidAction.EXECUTE);

                // play a sound (optional)
                player.playSound(SoundEvents.BOTTLE_FILL, 1.0F, 1.0F);

                // Return success
                return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
            }
        }

        // Fallback to normal drinking/use
        if (handler.totalFluid() > 0) player.startUsingItem(hand);

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}
