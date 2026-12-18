package net.zaharenko424.casualties_cubed.client.gui.minigame;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.zaharenko424.casualties_cubed.CasualtiesCubed;
import net.zaharenko424.casualties_cubed.client.gui.WidgetHelper;
import net.zaharenko424.casualties_cubed.config.ServerConfig;
import net.zaharenko424.casualties_cubed.limbs.Limb;
import net.zaharenko424.casualties_cubed.limbs.PlayerHealthData;
import net.zaharenko424.casualties_cubed.network.ModNetwork;
import net.zaharenko424.casualties_cubed.network.packet.ServerboundAdjustShrapnelPacket;
import net.zaharenko424.casualties_cubed.network.packet.ServerboundShrapnelFailPacket;
import net.zaharenko424.casualties_cubed.registry.ModItems;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector2f;

import java.util.ArrayList;
import java.util.List;

public class ShrapnelMinigameScreen extends MinigameScreen {

    private static final ResourceLocation SHRAPNEL_TEX = CasualtiesCubed.texLoc("gui/minigame/shrapnel/shrapnel_piece");
    private static final ResourceLocation SHRAPNEL_TEX_RED = CasualtiesCubed.texLoc("gui/minigame/shrapnel/shrapnel_piece_red");
    private static final ResourceLocation SKIN_TEX = CasualtiesCubed.texLoc("gui/minigame/shrapnel/skin");

    private final Limb limb;
    private final InteractionHand usedHand;
    private final boolean hasTweezers;

    private final List<Vector2f> shrapnel = new ArrayList<>();
    private Vector2f holding;
    private final Vector2f holdingOffset = new Vector2f();

    private int expected;

    public ShrapnelMinigameScreen(Screen parent, Player target, Limb limb, InteractionHand usedHand) {
        super(Component.translatable("casualties_cubed.gui.minigame.shrapnel"), parent, target, Component.translatable("gui.casualties_cubed.shrapnel_instruction"));
        this.limb = limb;
        this.usedHand = usedHand;
        this.hasTweezers = localPlayer.getItemInHand(usedHand).is(ModItems.TWEEZERS.get());

        expected = PlayerHealthData.of(target).map(data -> data.getLimb(limb).shrapnel()).orElse(0);
        float startX = (expected * 78 + (expected - 1) * 40) / -2f + 39;
        RandomSource random = target.getRandom();
        for (int i = 0; i < expected; i++) {
            shrapnel.add(new Vector2f(startX, -320).add(random.nextFloat() * 40 - 20, random.nextFloat() * 40 - 20));
            startX += 78 + 40;
        }
    }

    @Override
    protected void updateHandSprite() {
        super.updateHandSprite();

        if (hasTweezers && spriteType == SpriteType.NORMAL) spriteType = SpriteType.TWEEZERS;
    }

    @Override
    protected void updateMinigame() {
        if (!PlayerHealthData.of(localPlayer).map(PlayerHealthData::isConscious).orElse(true)
                || PlayerHealthData.of(target).map(data -> data.getLimb(limb).shrapnel()).orElse(0) == 0) {
            onClose();
            return;
        }

        if (hasTweezers != localPlayer.getItemInHand(usedHand).is(ModItems.TWEEZERS.get())) {
            onClose();
            return;
        }

        if (startedClicking && handPos.y > -170) {
            for (Vector2f shrapnelPiece : shrapnel) {
                if (handPos.x > shrapnelPiece.x - 39 && handPos.x < shrapnelPiece.x + 39
                        && handPos.y > shrapnelPiece.y - 207 && handPos.y < shrapnelPiece.y + 207) {
                    holding = shrapnelPiece;
                    holding.sub(handPos, holdingOffset);
                    break;
                }
            }
        }

        if (holding != null) {
            if (holding.y > 35) {
                handPos.add(holdingOffset, holding);
            } else {
                holding.y = handPos.y + holdingOffset.y;

                if (Math.abs(handVelocity.y) > 2.2f && !hasTweezers) {
                    hurt();
                    return;
                }

                if (Math.abs(holding.x - handPos.x) > 42) {
                    hurt();
                    return;
                }
            }

            if (holding.y < - 364) {
                holding.y = -364;
            }
        }

        if (stoppedClicking) holding = null;

        int shrapnelIn = 0;
        for (Vector2f vec : shrapnel) {
            if (vec.y < 35) shrapnelIn++;
        }

        if (shrapnelIn != expected) {
            ModNetwork.CHANNEL.sendToServer(new ServerboundAdjustShrapnelPacket(target.getId(), limb, (byte) (shrapnelIn - expected)));
            expected = shrapnelIn;
        }

        if (shrapnelIn == 0) {
            onClose();
        }
    }

    private void hurt() {
        if (holding == null) return;

        holding = null;
        isClicking = false;

        ModNetwork.CHANNEL.sendToServer(new ServerboundShrapnelFailPacket(target.getId(), limb));
    }

    @Override
    public void renderMinigame(@NotNull GuiGraphics graphics, int pMouseX, int pMouseY, float pPartialTick) {
        PoseStack pose = graphics.pose();
        pose.pushPose();
        to1920x1080(pose);
        pose.translate(WIDTH / 2f, HEIGHT / 2f, 0);

        for (Vector2f shrapnelPiece : shrapnel) {// pos is the center of the sprite
            WidgetHelper.blit(ServerConfig.EXPIE_MODE.get() ? SHRAPNEL_TEX : SHRAPNEL_TEX_RED, pose, shrapnelPiece.x - 39, -(shrapnelPiece.y + 207), 78, 414, 26, 138);
        }

        RenderSystem.enableBlend();
        WidgetHelper.blit(SKIN_TEX, pose, -600, 171, 1200, 352, 200, 64, 200, 128);
        RenderSystem.disableBlend();

        pose.popPose();

        if (hasTweezers) {
            pose.pushPose();
            pose.translate(width / 3.5f, height / 5.5f, 0);
            ItemStack tweezers = localPlayer.getItemInHand(usedHand);
            graphics.renderItem(tweezers, 0, 0);

            pose.translate(0, -10, 0);
            graphics.drawString(font, tweezers.getHoverName(), 0, 0, 0xFFFFFF, false);
            pose.popPose();
        }
    }
}
