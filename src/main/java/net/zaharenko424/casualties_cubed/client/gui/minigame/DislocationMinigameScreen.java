package net.zaharenko424.casualties_cubed.client.gui.minigame;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.zaharenko424.casualties_cubed.CasualtiesCubed;
import net.zaharenko424.casualties_cubed.client.gui.WidgetHelper;
import net.zaharenko424.casualties_cubed.client.gui.widget.RenderableText;
import net.zaharenko424.casualties_cubed.limbs.Limb;
import net.zaharenko424.casualties_cubed.limbs.PlayerHealthData;
import net.zaharenko424.casualties_cubed.network.ModNetwork;
import net.zaharenko424.casualties_cubed.network.packet.ServerboundAdjustDislocationPacket;
import net.zaharenko424.casualties_cubed.network.packet.ServerboundHitDislocatedBonePacket;
import net.zaharenko424.casualties_cubed.util.Util;
import org.joml.Vector2f;

import java.awt.*;

public class DislocationMinigameScreen extends MinigameScreen {

    private static final ResourceLocation BONE_BASE_TEX = CasualtiesCubed.texLoc("gui/minigame/dislocation/bone_base");
    private static final ResourceLocation BONE_GHOST_TEX = CasualtiesCubed.texLoc("gui/minigame/dislocation/bone_ghost");
    private static final ResourceLocation BONE_TEX = CasualtiesCubed.texLoc("gui/minigame/dislocation/bone");
    private static final Vector2f FINISH_POS = new Vector2f(375, 54.6f);

    private final Limb limb;

    private final Vector2f bone = new Vector2f();
    private final Vector2f boneVelocity = new Vector2f();

    private float expectedDist;

    private final RenderableText progressText = new RenderableText().alignment(RenderableText.TextAlignment.CENTER_X)
            .offset(0, 377, 0).scale(6, 6, 1);

    public DislocationMinigameScreen(Screen parent, Player target, Limb limb) {
        super(Component.translatable("casualties_cubed.gui.minigame.dislocation"), parent, target, Component.translatable("gui.casualties_cubed.dislocation_instruction"));
        this.limb = limb;

        PlayerHealthData targetData = PlayerHealthData.nonNullOf(target);
        float random = target.getRandom().nextFloat() * 2.0943952f - 1.0471976f;
        FINISH_POS.add(Util.REUSABLE_2F.set(Mth.cos(random), Mth.sin(random)).mul(targetData.getLimb(limb).dislocationTimer() * 5), bone);
        expectedDist = bone.distance(FINISH_POS);
    }

    @Override
    protected void updateMinigame() {
        PlayerHealthData data = PlayerHealthData.ofOrNull(localPlayer);
        PlayerHealthData targetData = PlayerHealthData.ofOrNull(target);
        if (data == null || targetData == null || !data.isConscious() || targetData.getLimb(limb).dislocationTimer() == 0) {
            onClose();
            return;
        }

        checkHit(data, targetData);

        bone.add(boneVelocity.mul(3.5f * Util.TICK_TO_SEC, Util.REUSABLE_2F));
        boneVelocity.lerp(Util.REUSABLE_2F.set(0), 3.5f * Util.TICK_TO_SEC);
        bone.set(Mth.clamp(bone.x, -500, 900), Mth.clamp(bone.y, -500, 500));

        if (localPlayer == target && targetData.averagePain() > 75) {
            progressText.component(Component.translatable("gui.casualties_cubed.too_much_pain"));
        } else {
            progressText.component(Component.literal(Math.round(targetData.getLimb(limb).dislocationTimer()) + "%"));
        }
        int gb = (int) ((1 - targetData.getLimb(limb).dislocationTimer() * 0.01f) * 255);
        progressText.color = FastColor.ARGB32.color(255, 255, gb, gb);

        float distToFinish = bone.distance(FINISH_POS);
        if (expectedDist != distToFinish) {
            ModNetwork.CHANNEL.sendToServer(new ServerboundAdjustDislocationPacket(target.getId(), limb, (distToFinish - expectedDist) * 0.2f));
            expectedDist = distToFinish;
        }
    }

    private void checkHit(PlayerHealthData data, PlayerHealthData targetData) {
        if (data.averagePain() > 75 || boneVelocity.length() > 60 || !isClicking || handVelocity.length() < 4) {
            return;
        }

        //check bone hit load the texture & transform into bitset where 0 is empty & 1 non-empty pixel, to look up round the clicked pos
        if (!(handPos.x > bone.x - 484.5f && handPos.x < bone.x + 484.5f
                && handPos.y > bone.y - 180 && handPos.y < bone.y + 180)) return;

        if (false) {//blunt damage item (no mace in 1.20...)
            boneVelocity.add(Util.REUSABLE_2F.set(handVelocity).mul(24));
            //move to server
            targetData.getLimb(limb).addPain((float)Math.random() * 6 + 4);
        } else {
            boneVelocity.add(Util.REUSABLE_2F.set(handVelocity).mul(((float)Math.random() * 0.6f + 0.7f) * 20));

            ModNetwork.CHANNEL.sendToServer(new ServerboundHitDislocatedBonePacket(target.getId(), limb));
        }

        handVelocity.mul(-0.2f);
        isClicking = false;
        localPlayer.playSound(SoundEvents.SHIELD_BLOCK, 1, 0.7f);
    }

    @Override
    public void renderMinigame(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        PoseStack pose = graphics.pose();
        pose.pushPose();
        to1920x1080(pose);
        pose.translate(WIDTH / 2, HEIGHT / 2, 0);

        RenderSystem.enableBlend();
        WidgetHelper.blit(BONE_BASE_TEX, pose, -414 - 111, -(FINISH_POS.y + 67f), 414, 243, 138, 81);

        WidgetHelper.blit(BONE_GHOST_TEX, pose, FINISH_POS.x - 484.5f, -(FINISH_POS.y + 74f), 546, 246, 182, 82);
        RenderSystem.disableBlend();

        WidgetHelper.blit(BONE_TEX, pose, bone.x - 484.5f, -(bone.y + 180), 969, 360, 323, 120);

        progressText.render(graphics);
        pose.popPose();
    }
}
