package net.zaharenko424.casualties_cubed.item.multi_tank;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentContents;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandlerItem;
import net.minecraftforge.registries.RegistryObject;
import net.zaharenko424.casualties_cubed.fluid_system.MedicalFluidType;
import net.zaharenko424.casualties_cubed.fluid_system.MultiFluidHandler;
import net.zaharenko424.casualties_cubed.util.ColorUtil;
import net.zaharenko424.casualties_cubed.util.FluidUtil;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class MultiTankFluidItem extends Item {

    private static final int capacity = 1000;

    public MultiTankFluidItem() {
        super(new Properties().stacksTo(1));
    }

    public MultiTankFluidItem(Properties properties) {
        super(properties);
    }

    public int getCapacity() {
        return capacity;
    }

    @Override
    public @Nullable ICapabilityProvider initCapabilities(ItemStack stack, @Nullable CompoundTag nbt) {
        return new ICapabilityProvider() {

            private final LazyOptional<IFluidHandlerItem> fluidCap =
                    LazyOptional.of(() -> new MultiFluidHandler(stack, getCapacity()));

            @Override
            @SuppressWarnings("unchecked")
            public <T> LazyOptional<T> getCapability(net.minecraftforge.common.capabilities.Capability<T> cap, net.minecraft.core.Direction side) {
                if (cap == ForgeCapabilities.FLUID_HANDLER_ITEM) {
                    return (LazyOptional<T>) fluidCap;
                }
                return LazyOptional.empty();
            }
        };
    }

    public MultiFluidHandler getHandler(ItemStack stack) {
        if (stack.isEmpty() || stack.getItem() != this) return null;
        LazyOptional<IFluidHandlerItem> cap = stack.getCapability(ForgeCapabilities.FLUID_HANDLER_ITEM);
        if (!cap.isPresent()) return null;

        IFluidHandlerItem handler = cap.orElse(null);
        if (handler instanceof MultiFluidHandler) {
            return (MultiFluidHandler) handler;
        }
        return null;
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        appendDescription(stack, level, tooltip, flag);
        appendFluidText(stack, tooltip);
    }

    @Override
    public Component getName(ItemStack stack) {
        float scale = getHandler(stack).totalFluid() / getCapacity();
        Component finalcomp = super.getName(stack);
        finalcomp = Component.empty().append(finalcomp)
                .append(Component.literal(" (").withStyle(ChatFormatting.GRAY))
                .append(Component.translatable("casualties_cubed.tooltip.percent", (int) (scale * 100)).withStyle(Style.EMPTY.withColor(ColorUtil.getRedToGreenColor(scale))))
                .append(Component.literal(")").withStyle(ChatFormatting.GRAY));
        return finalcomp;
    }

    public void appendDescription(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) {
        String key = getDescriptionId(pStack) + ".description";
        if (I18n.exists(key)) {
            pTooltipComponents.add(Component.translatable(key).withStyle(ChatFormatting.GRAY));
        }
        super.appendHoverText(pStack, pLevel, pTooltipComponents, pIsAdvanced);
    }

    public ItemStack withDefFluid() {
        return new ItemStack(this);
    }

    public void addFluid(ItemStack stack, RegistryObject<? extends Fluid> fluid, float ml) {
        getHandler(stack).fillDecimal(FluidUtil.setAmount(new FluidStack(fluid.get(), 0), ml), IFluidHandler.FluidAction.EXECUTE);
    }

    public ItemStack withFluid(RegistryObject<? extends Fluid> fluid) {
        return withFluid(fluid, getCapacity());
    }

    public ItemStack withFluid(Fluid fluid) {
        return withFluid(fluid, getCapacity());
    }

    public ItemStack withFluid(RegistryObject<? extends Fluid> fluid, int ml) {
        return withFluid(fluid.get(), ml);
    }

    public ItemStack withFluid(Fluid fluid, int ml) {
        ItemStack stack = new ItemStack(this);
        getHandler(stack).fillDecimal(FluidUtil.setAmount(new FluidStack(fluid, 0), ml), IFluidHandler.FluidAction.EXECUTE);
        return stack;
    }

    public void appendFluidText(ItemStack stack, List<Component> tooltip) {
        List<FluidStack> fluids = getHandler(stack).getFluids();
        if (fluids.isEmpty()) return;

        boolean hasSpecial = false;
        int color;
        Component desc;
        for (FluidStack fluid : fluids) {
            color = MedicalFluidType.getColor(fluid.getFluid());

            desc = MedicalFluidType.getDescription(fluid.getFluid());
            hasSpecial = !desc.getContents().equals(ComponentContents.EMPTY);

            tooltip.add(Component.empty()
                    .append(fluid.getDisplayName())
                    .withStyle(Style.EMPTY.withColor(color))
                    .append(Component.literal(" (").withStyle(ChatFormatting.GRAY))
                    .append(Component.translatable("casualties_cubed.tooltip.liquid.amount", Math.round(FluidUtil.amount(fluid))).withStyle(ChatFormatting.GRAY))
                    .append(Component.literal(")").withStyle(ChatFormatting.GRAY)));
            if (hasSpecial && Screen.hasShiftDown()) {
                tooltip.add(desc.copy().withStyle(Style.EMPTY.withColor(color)));
            }
        }

        if (hasSpecial && !Screen.hasShiftDown()) {
            tooltip.add(Component.translatable("casualties_cubed.multi_tank.hint").withStyle(ChatFormatting.GRAY));
        }
    }
}
