package net.zaharenko424.casualties_cubed.client.gui.minigame;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.zaharenko424.casualties_cubed.CasualtiesCubed;
import net.zaharenko424.casualties_cubed.PlayerHealthProvider;
import net.zaharenko424.casualties_cubed.client.gui.WidgetHelper;
import net.zaharenko424.casualties_cubed.client.gui.widget.RenderableImage;
import net.zaharenko424.casualties_cubed.client.ticksounds.SyringeTickSound;
import net.zaharenko424.casualties_cubed.item.api.IBag;
import net.zaharenko424.casualties_cubed.item.multi_tank.SyringeItem;
import net.zaharenko424.casualties_cubed.limbs.Limb;
import net.zaharenko424.casualties_cubed.limbs.PlayerHealthData;
import net.zaharenko424.casualties_cubed.network.ModNetwork;
import net.zaharenko424.casualties_cubed.network.packet.ServerboundSyringeFailPacket;
import net.zaharenko424.casualties_cubed.network.packet.ServerboundSyringeInjectPacket;
import net.zaharenko424.casualties_cubed.registry.ModSounds;
import net.zaharenko424.casualties_cubed.util.FluidUtil;
import net.zaharenko424.casualties_cubed.util.Util;
import org.joml.Quaternionf;
import org.joml.Vector2f;

public class SyringeMinigameScreen extends MinigameScreen {

    private static final ResourceLocation SYRINGE_TEX = CasualtiesCubed.texLoc("gui/minigame/syringe/syringe");
    private static final ResourceLocation SYRINGE_FILL_TEX = CasualtiesCubed.texLoc("gui/minigame/syringe/syringe_fill");
    private static final ResourceLocation SKIN_TEX = CasualtiesCubed.texLoc("gui/minigame/syringe/skin");

    private ItemStack stack;
    private float lastTotalFluid;
    private ItemStack lastStack;
    private final SyringeItem syringe;

    private final int bagSlot;
    private final Limb limb;
    private final InteractionHand usedHand;

    private final Vector2f syringePos = new Vector2f(0, -168);
    private boolean holdingSyringe;
    private final Vector2f holdingOffset = new Vector2f();

    private final Quaternionf syringeRot = new Quaternionf();
    private final RenderableImage syringeFill = new RenderableImage(SYRINGE_FILL_TEX, 20, 78);

    private SyringeTickSound tickSound;
    private boolean injected = false;
    private float lastX;

    public SyringeMinigameScreen(Screen parent, Player target, ItemStack syringeStack, Limb limb, InteractionHand usedHand) {
        this(parent, target, syringeStack, -1, limb, usedHand);
    }

    public SyringeMinigameScreen(Screen parent, Player target, ItemStack syringeStack, int bagSlot, Limb limb, InteractionHand usedHand) {
        super(Component.translatable("casualties_cubed.gui.minigame.inject"), parent, target);
        this.limb = limb;
        this.usedHand = usedHand;
        this.bagSlot = bagSlot;

        this.stack = syringeStack;
        this.lastStack = stack;
        this.syringe = (SyringeItem) syringeStack.getItem();
        this.lastTotalFluid = syringe.getHandler(syringeStack).totalFluid();

        syringeFill.fillMode = RenderableImage.FillMode.BOTTOM_TO_TOP;
        syringeFill.scale.set(3, 3, 1);
        syringeFill.offset.y = -279;
    }

    protected void updateMinigame() {
        if (!Minecraft.getInstance().player.getCapability(PlayerHealthProvider.PLAYER_HEALTH_DATA).map(PlayerHealthData::isConscious).orElse(true)) {
            onClose();
            return;
        }

        stack = Minecraft.getInstance().player.getItemInHand(usedHand);// Grab updated syringe stack or fail trying

        if (stack.getItem() instanceof IBag bag) {
            if (bagSlot == -1 || bagSlot >= bag.size()) {
                onClose();
                return;
            }

            stack = bag.getItem(stack, bagSlot);
        }

        if (stack.getItem() != syringe) {
            onClose();
            return;
        }

        if (!ItemStack.isSameItemSameTags(lastStack, stack)) {
            lastStack = stack;
            lastTotalFluid = syringe.getHandler(stack).totalFluid();
        }

        if (startedClicking) {
            if (handPos.x > syringePos.x - 45 && handPos.x < syringePos.x + 45
                    && handPos.y > syringePos.y && handPos.y < syringePos.y + 492) {
                holdingSyringe = true;
                syringePos.sub(handPos, holdingOffset);
            }
        }

        final float lowEnough = -219;
        final float maxDepth = -345;

        if (holdingSyringe) {
            handPos.add(holdingOffset, syringePos);
            if (syringePos.y < lowEnough) {
                syringePos.x = lastX;
                float num = lastX - holdingOffset.x - handPos.x;
                syringeRot.identity().rotateXYZ(0, 0, -num * 0.125f * Mth.DEG_TO_RAD);
                if (Math.abs(num) > 80) {
                    Minecraft.getInstance().player.playSound(SoundEvents.GLASS_BREAK, 1f, 1f);//TODO replace the sound
                    ModNetwork.CHANNEL.sendToServer(new ServerboundSyringeFailPacket(target.getId(), limb, usedHand));
                    onClose();
                    return;
                }

                if (!injected) {
                    injected = true;
                    Minecraft.getInstance().player.playSound(ModSounds.SYRINGE_USE.get(), 1f, 1f);

                    tickSound = new SyringeTickSound(ModSounds.SYRINGE_LOOP.get());
                    Minecraft.getInstance().getSoundManager().play(tickSound);
                }

                if (lastTotalFluid > 0) {
                    float depth = Util.remap(syringePos.y, lowEnough, maxDepth, 0, 1);
                    tickSound.setVolume(depth);
                    ModNetwork.CHANNEL.sendToServer(new ServerboundSyringeInjectPacket(target.getId(), limb, usedHand, (byte) bagSlot, depth * Util.TICK_TO_SEC));
                } else {
                    tickSound.setVolume(0);
                }
            } else {
                lastX = syringePos.x;
                if (injected) {
                    injected = false;
                    Minecraft.getInstance().getSoundManager().stop(tickSound);
                    tickSound = null;
                }

                Util.REUSABLE_QUAT.identity().rotateXYZ(0, 0, Mth.rotLerp(syringeRot.getEulerAnglesXYZ(Util.REUSABLE_3F).z, 0, 4 * Util.TICK_TO_SEC), syringeRot);
            }

            if (syringePos.y < maxDepth) {
                syringePos.set(lastX, maxDepth);
                handPos.y = syringePos.y - holdingOffset.y;
                if (handVelocity.y < 0) handVelocity.y = 0;
            }
        }

        if (tickSound != null) tickSound.setPitch(1.6f - lastTotalFluid / syringe.getCapacity());

        if (!isClicking) holdingSyringe = false;
    }

    @Override
    public void render(GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
        super.render(pGuiGraphics, pMouseX, pMouseY, pPartialTick);

        // Draw syringe
        PoseStack pose = pGuiGraphics.pose();
        pose.pushPose();
        to1920x1080(pose);
        pose.translate(WIDTH / 2f, HEIGHT / 2f, 0);

        pose.pushPose();
        pose.translate(syringePos.x, -syringePos.y, 0);
        pose.mulPose(syringeRot);
        syringeFill.fillAmount = lastTotalFluid / syringe.getCapacity();
        syringeFill.tint = FluidUtil.getFluidColor(lastStack);
        syringeFill.render(pGuiGraphics, pPartialTick);
        WidgetHelper.blit(SYRINGE_TEX, pose, -45, -492, 90, 492, 30, 164);
        pose.popPose();

        RenderSystem.enableBlend();
        WidgetHelper.blit(SKIN_TEX, pose, -600, 219, 1200, 174, 200, 29);
        RenderSystem.disableBlend();

        pose.popPose();

        renderHand(pGuiGraphics, pPartialTick);

        WidgetHelper.drawCenteredComp(pGuiGraphics, font, Component.translatable("casualties_cubed.gui.syringe_instruction"), width / 2f, 15, -1, false);
        WidgetHelper.drawCenteredComp(pGuiGraphics, font, Component.translatable("casualties_cubed.gui.minigame_exit"), this.width / 2f, height * 0.9f, FastColor.ARGB32.color(255, 192, 192, 192), false);

        pose.pushPose();
        pose.translate(width / 3.5f, height / 7.25f, 0);
        pGuiGraphics.renderItem(lastStack, 0, 0);

        pose.translate(0, -10, 0);
        pGuiGraphics.drawString(font, lastStack.getHoverName(), 0, 0, 0xFFFFFF, false);
        pose.popPose();
    }
}
