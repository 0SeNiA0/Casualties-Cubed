package net.zaharenko424.casualties_cubed.client.gui.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.zaharenko424.casualties_cubed.client.gui.AbstractContainerScreenExt;
import net.zaharenko424.casualties_cubed.fluid_system.MultiFluidHandler;
import net.zaharenko424.casualties_cubed.item.multi_tank.MultiTankFluidItem;
import net.zaharenko424.casualties_cubed.network.ModNetwork;
import net.zaharenko424.casualties_cubed.network.packet.ServerboundTransferFluidPacket;

import java.util.List;

public class FluidExchangeScreen extends Screen {

    private final AbstractContainerScreen<?> screen;
    private final ItemStack toItem;
    private final ItemStack fromItem;
    private final int toSlot;
    private final Button button;

    private float sliderValue = 1f;
    private float sourceAmount;
    private float targetCapacity;
    private float MaxSlider;

    public FluidExchangeScreen(AbstractContainerScreen<?> screen, ItemStack toItem, ItemStack fromItem, int toSlot) {
        super(Component.translatable("casualties_cubed.gui.fluid_exchange"));
        this.screen = screen;
        this.toItem = toItem;
        this.fromItem = fromItem;
        this.toSlot = toSlot;
        button = Button.builder(Component.translatable("casualties_cubed.gui.transfer"), b -> confirmTransfer()).bounds(width / 2 - 40, height / 2 + 30, 80, 20).build();
    }

    @Override
    protected void init() {
        button.setX(width / 2 - 40);
        button.setY(height / 2 + 30);
        addRenderableWidget(button);
    }

    @Override
    public void render(GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
        super.render(pGuiGraphics, pMouseX, pMouseY, pPartialTick);
        renderBackground(pGuiGraphics);
        pGuiGraphics.drawCenteredString(font, Component.translatable("casualties_cubed.gui.fluid_transfer"), width / 2, height / 2 - 60, 0xFFFFFF);

        int barWidth = 120;
        int barX = width / 2 - barWidth / 2;
        int barY = height / 2;

        if (fromItem.getItem() instanceof MultiTankFluidItem item) {
            sourceAmount = item.getHandler(fromItem).totalFluid();
        }
        if (toItem.getItem() instanceof MultiTankFluidItem item) {
            MultiFluidHandler handler = item.getHandler(toItem);
            float cap = handler.getTankCapacity(0);
            float filled = handler.totalFluid();
            targetCapacity = cap - filled;
        }

        int color = 0xFFFFFFFF;
        MaxSlider = Math.min(Mth.ceil(sourceAmount), targetCapacity);//extract slightly more so that you don't leave < 1 amount in container

        // draw slider bar
        pGuiGraphics.fill(barX, barY, barX + barWidth, barY + 8, 0xFF444444);
        pGuiGraphics.fill(barX, barY, barX + (int) (barWidth * sliderValue), barY + 8, (255 << 24) | color);

        pGuiGraphics.drawCenteredString(font, Component.translatable("casualties_cubed.gui.fluid_amount", (int) (sliderValue * MaxSlider)), width / 2, barY + 12, 0xAAAAAA);
    }

    @Override
    public boolean mouseDragged(double pMouseX, double pMouseY, int pButton, double pDragX, double pDragY) {
        int barWidth = 120;
        int barX = width / 2 - barWidth / 2;
        int barY = height / 2;
        if (pMouseY >= barY && pMouseY <= barY + 8 && pMouseX >= barX && pMouseX <= barX + barWidth) {
            sliderValue = (float) ((pMouseX - barX) / barWidth);
            sliderValue = Math.max(0f, Math.min(1f, sliderValue));
            return true;
        }
        return super.mouseDragged(pMouseX, pMouseY, pButton, pDragX, pDragY);
    }

    public void confirmTransfer() {
        float amount = sliderValue * MaxSlider;
        if (amount >= 1) {
            if (!minecraft.player.isCreative()) {
                ModNetwork.CHANNEL.sendToServer(new ServerboundTransferFluidPacket(toSlot, (int) amount));
            } else {
                creativeTransfer((int) amount);
            }
        }
        AbstractContainerScreenExt.setSkipNextRelease(screen);
        onClose();
    }

    private void creativeTransfer(int amount) {
        Player player = minecraft.player;
        AbstractContainerMenu menu = player.containerMenu;
        if (menu == null) return;

        ItemStack fromStack = menu.getCarried();
        ItemStack toStack = toItem;
        if (fromStack.isEmpty() || !(fromStack.getItem() instanceof MultiTankFluidItem fromTank)
                || toStack.isEmpty() || !(toStack.getItem() instanceof MultiTankFluidItem toTank)) return;

        float toTransfer = Math.min(amount, Math.min(fromTank.getHandler(fromStack).totalFluid(), toTank.getHandler(toStack).freeSpace()));

        if (toTransfer < 1) return;

        List<FluidStack> drained = fromTank.getHandler(fromStack).drainProportional(toTransfer, IFluidHandler.FluidAction.EXECUTE);
        MultiFluidHandler toHandler = toTank.getHandler(toStack);
        for (FluidStack stack : drained) {
            toHandler.fillDecimal(stack, IFluidHandler.FluidAction.EXECUTE);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
