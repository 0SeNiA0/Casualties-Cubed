package net.zaharenko424.casualties_cubed.client.gui.minigame;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.zaharenko424.casualties_cubed.CasualtiesCubed;
import net.zaharenko424.casualties_cubed.PlayerHealthProvider;
import net.zaharenko424.casualties_cubed.client.gui.StatusSprites;
import net.zaharenko424.casualties_cubed.client.gui.WidgetHelper;
import net.zaharenko424.casualties_cubed.client.gui.widget.RenderableImage;
import net.zaharenko424.casualties_cubed.item.api.AbstractBandage;
import net.zaharenko424.casualties_cubed.item.api.IBag;
import net.zaharenko424.casualties_cubed.item.api.INbtDrivenDurability;
import net.zaharenko424.casualties_cubed.limbs.Limb;
import net.zaharenko424.casualties_cubed.limbs.LimbStatistics;
import net.zaharenko424.casualties_cubed.limbs.PlayerHealthData;
import net.zaharenko424.casualties_cubed.network.ModNetwork;
import net.zaharenko424.casualties_cubed.network.packet.ServerboundUseBandagePacket;
import net.zaharenko424.casualties_cubed.registry.ModItems;
import net.zaharenko424.casualties_cubed.registry.ModSounds;
import net.zaharenko424.casualties_cubed.util.Util;
import org.joml.Vector2f;

public class BandageMinigameScreen extends MinigameScreen {

    private static final ResourceLocation CENTER_TEX = CasualtiesCubed.texLoc("gui/minigame/bandage/limb");
    private static final ResourceLocation BANDAGE_TEX = CasualtiesCubed.texLoc("gui/minigame/bandage/bandage_roll");
    private static final ResourceLocation BANDAGE_ON_LIMB_TEX = CasualtiesCubed.texLoc("gui/minigame/bandage/bandage_on_limb");

    private ItemStack stack;
    private final float maxDurability;
    private float lastDurability;
    private ItemStack lastStack;
    private final AbstractBandage bandage;

    private final int bagSlot;
    private final Limb limb;
    private final InteractionHand usedHand;

    private float bandageAngle = 0;
    private float lastActionAngle = 0;
    private boolean didWrap;
    private boolean dragging;
    private float sizeMultiplier = 0.9f;//wrap size

    private float bleedRate = 0;

    private final RenderableImage bandageRoll = new RenderableImage(BANDAGE_TEX, 104, 104);
    private final RenderableImage bandageOnLimb = new RenderableImage(BANDAGE_ON_LIMB_TEX, 200, 200)
            .fillMode(RenderableImage.FillMode.CLOCKWISE_360);

    public BandageMinigameScreen(Screen parent, Player target, ItemStack stack, int slot, Limb limb, InteractionHand hand) {
        super(Component.translatable("casualties_cubed.gui.minigame.bandage"), parent, target);

        this.stack = stack;
        lastStack = stack;
        bandage = (AbstractBandage) stack.getItem();
        maxDurability = bandage.getMaxNbtDurability(stack);
        lastDurability = bandage.getNbtDurability(stack);

        this.limb = limb;
        this.usedHand = hand;
        this.bagSlot = slot;

        float f = 1 - (1 - lastDurability / 100) * (1 - lastDurability / 100);
        angleToVec(bandageAngle, Util.REUSABLE_2F);
        Util.REUSABLE_2F.mul(Mth.lerp(f, 253, 390)).mul(1, -1);

        bandageRoll.offset.set(Util.REUSABLE_2F, 0);
        bandageRoll.scale.set(1 - (1 - lastDurability / 100) * (1 - lastDurability / 100)).mul(3);
        bandageRoll.tint = bandage.getColor();
        bandageOnLimb.scale.set(sizeMultiplier * 3);
        bandageOnLimb.tint = bandage.getColor();
    }

    protected void updateMinigame() {
        if (!Minecraft.getInstance().player.getCapability(PlayerHealthProvider.PLAYER_HEALTH_DATA).map(PlayerHealthData::isConscious).orElse(true)) {
            onClose();
            return;
        }

        stack = Minecraft.getInstance().player.getItemInHand(usedHand);// Grab updated bandage stack or fail trying

        if (stack.getItem() instanceof IBag bag) {
            if (bagSlot == -1 || bagSlot >= bag.size()) {
                onClose();
                return;
            }

            stack = bag.getItem(stack, bagSlot);
        }

        if (stack.getItem() != bandage) {
            onClose();
            return;
        }

        if (!ItemStack.isSameItemSameTags(lastStack, stack)) {
            lastStack = stack;
            lastDurability = bandage.getNbtDurability(stack);
        }

        if (lastDurability < 0) {
            onClose();
            return;
        }

        bleedRate = target.getCapability(PlayerHealthProvider.PLAYER_HEALTH_DATA).map(data ->
                data.getLimb(limb).bleedRate()).orElse(0f);

        dragBandage();
        update();
    }

    float angleFromVec(Vector2f vec) {
        float num = (float) (Math.atan2(vec.x, vec.y) * Mth.RAD_TO_DEG);
        if (num < 0f) {
            num += 360f;
        }
        return num;
    }

    void angleToVec(float angle, Vector2f vec) {
        angle *= Mth.DEG_TO_RAD;
        vec.set(Mth.sin(angle), Mth.cos(angle));
    }

    void dragBandage() {
        if (dragging) {
            //handPosO.lerp(handPos, Minecraft.getInstance().getDeltaFrameTime(), Util.REUSABLE_2F).mul(1, -1).normalize();
            handVelocity.lerp(new Vector2f(), 34 * 1/*bandage speed mult*/ * Util.TICK_TO_SEC);
            float newAngle = angleFromVec(Util.REUSABLE_2F.set(handPos).normalize());
            float newBandageAngle = newAngle - bandageAngle;
            float newLastActionAngle = newAngle - lastActionAngle;
            if (newBandageAngle < 20) {
                if (bandageAngle > 350 && (newAngle < 90 || newAngle == 360)) {
                    bandageAngle -= 360;
                    lastActionAngle -= 360;
                    didWrap = true;
                    Minecraft.getInstance().player.playSound(ModSounds.BANDAGE_USE.get());
                    doBandageAction();
                } else if (newLastActionAngle > 20) {
                    doBandageAction();
                }

                bandageAngle = newAngle;
            }
        }

        if (handPos.lengthSquared() < 250 * 250) {
            handVelocity.add(handPos.normalize(Util.REUSABLE_2F).mul(Util.TICK_TO_SEC * 25));
            handPos.normalize(250);
            //handPosO.set(handPos);
            if (!dragging) {
                handVelocity.mul(0.9f);
            }
        }
    }

    void update() {
        if (startedClicking) {
            angleToVec(bandageAngle, Util.REUSABLE_2F);
            dragging = Util.REUSABLE_2F.dot(handPos.normalize(new Vector2f())) > 0.9f;
        }
        if (stoppedClicking) {
            dragging = false;
        }

        float rollScale = 1 - (1 - lastDurability / 100) * (1 - lastDurability / 100);

        angleToVec(bandageAngle, Util.REUSABLE_2F);
        Util.REUSABLE_2F.mul(Mth.lerp(rollScale, 253, 390)).mul(1, -1);

        bandageRoll.offset.set(Util.REUSABLE_2F, 0);
        bandageRoll.rotation.identity().rotateXYZ(0, 0, bandageAngle * Mth.DEG_TO_RAD * 3);
        bandageRoll.scale.set(rollScale).mul(3);
    }

    void doBandageAction() {
        ModNetwork.CHANNEL.sendToServer(new ServerboundUseBandagePacket(target.getId(), limb, usedHand, (byte) bagSlot));
        lastActionAngle += 20;
        if (didWrap) {
            sizeMultiplier += 0.0015f;
        }
        lastDurability -= ModItems.DRESSING.get().durabilityScale(AbstractBandage.ANGLE_PER_PACKET);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);

        PoseStack pose = graphics.pose();
        pose.pushPose();
        to1920x1080(pose);
        pose.translate(WIDTH / 2, HEIGHT / 2 ,0);

        bandageOnLimb.scale.set(sizeMultiplier * 3);
        bandageOnLimb.fillAmount = didWrap ? 1 : bandageAngle / 360;
        bandageOnLimb.render(graphics, partialTick);
        bandageRoll.render(graphics, partialTick);
        WidgetHelper.blit(CENTER_TEX, pose, -246, -246, 492, 492, 164, 164);

        pose.popPose();

        if (bleedRate > 0) {
            float bleedscale = 0.5f + 1.4f * (bleedRate / LimbStatistics.MAX_BLEED_RATE);
            float sizePx = 20 * bleedscale;
            graphics.blit(StatusSprites.BLEED.tex(), (int) (width / 2f - sizePx / 2), (int) (height / 2f - sizePx / 2 + 10), 0, 0, (int) sizePx, (int) sizePx, (int) sizePx, (int) sizePx);
        }

        renderHand(graphics, partialTick);

        WidgetHelper.drawCenteredComp(graphics, font, Component.translatable("casualties_cubed.gui.bandage_instruction1"), this.width / 2f, 10, -1, false);
        WidgetHelper.drawCenteredComp(graphics, font, Component.translatable("casualties_cubed.gui.bandage_instruction2"), width / 2f, 20, -1, false);
        WidgetHelper.drawCenteredComp(graphics, font, Component.translatable("casualties_cubed.gui.minigame_exit"), width / 2f, height * 0.9f, FastColor.ARGB32.color(255, 192, 192, 192), false);

        pose.pushPose();
        pose.translate(width / 3.5f, height / 7.25f, 0);
        graphics.renderItem(lastStack, 0, 0);

        pose.translate(0, -10, 0);
        Component comp = INbtDrivenDurability.appendDurability(lastDurability / maxDurability, Component.translatable(lastStack.getDescriptionId()));
        graphics.drawString(font, comp, 0, 0, 0xFFFFFF, false);
        pose.popPose();
    }
}
