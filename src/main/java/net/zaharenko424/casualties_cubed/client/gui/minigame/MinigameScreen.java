package net.zaharenko424.casualties_cubed.client.gui.minigame;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.zaharenko424.casualties_cubed.CasualtiesCubed;
import net.zaharenko424.casualties_cubed.client.gui.screen.HealthScreen;
import net.zaharenko424.casualties_cubed.client.gui.widget.RenderableText;
import net.zaharenko424.casualties_cubed.config.ClientConfig;
import net.zaharenko424.casualties_cubed.limbs.Limb;
import net.zaharenko424.casualties_cubed.limbs.PlayerHealthData;
import net.zaharenko424.casualties_cubed.limbs.Stat;
import net.zaharenko424.casualties_cubed.util.Util;
import org.joml.Vector2f;
import org.lwjgl.glfw.GLFW;

import java.awt.*;

public abstract class MinigameScreen extends Screen implements Minigame {

    protected static final float WIDTH = 1920;
    protected static final float HEIGHT = 1080;

    private final Screen parent;

    protected final Player localPlayer;
    protected final Player target;

    //protected final Vector2f handPosO = new Vector2f();
    protected final Vector2f handPos = new Vector2f();
    protected final Vector2f handVelocity = new Vector2f();

    protected SpriteType spriteType;

    protected boolean startedClicking;
    protected boolean isClicking;
    protected boolean stoppedClicking;

    protected final RenderableText hintText = new RenderableText().alignment(RenderableText.TextAlignment.CENTER_XY)
            .offset(WIDTH / 2, 128.5f, 0).scale(3, 3, 1);
    protected final RenderableText exitText = new RenderableText().alignment(RenderableText.TextAlignment.CENTER_X)
            .offset(WIDTH / 2, 985, 0).scale(3, 3, 1)
            .component(Component.translatable("casualties_cubed.gui.minigame_exit")).color(Color.LIGHT_GRAY.getRGB());

    protected MinigameScreen(Component title, Screen parent, Player target, Component hint) {
        super(title);
        this.parent = parent;
        this.localPlayer = Minecraft.getInstance().player;
        this.target = target;
        hintText.component(hint, 300);

        if (parent instanceof HealthScreen hp) {
            hp.BGmode = true;
        }

        updateHandSprite();

        if (ClientConfig.NO_MINIGAME_CURSOR.get())
            GLFW.glfwSetInputMode(Minecraft.getInstance().getWindow().getWindow(), GLFW.GLFW_CURSOR, GLFW.GLFW_CURSOR_HIDDEN);
    }

    @Override
    public void tick() {
        if (target.isDeadOrDying()) {
            onClose();
            return;
        }

        parent.tick();

        updateHandSprite();

        updateHandPos();

        updateMinigame();

        startedClicking = false;
        stoppedClicking = false;
    }

    protected void updateHandSprite() {
        Limb hand = Limb.handFromArm(localPlayer.getMainArm());
        if (PlayerHealthData.of(localPlayer).map(data -> data.isAmputated(hand)).orElse(false)) {
            spriteType = SpriteType.GONE;
        } else spriteType = SpriteType.NORMAL;
    }

    protected void updateHandPos() {
        MouseHandler handler = Minecraft.getInstance().mouseHandler;
        Window window = Minecraft.getInstance().getWindow();
        Vector2f vec = new Vector2f((float) handler.xpos() * WIDTH / window.getScreenWidth() - WIDTH / 2f,
                HEIGHT / 2f - (float) handler.ypos() * HEIGHT / window.getScreenHeight());

        if (vec.x  > 524) vec.x = 524;
        if (vec.x < -524) vec.x = -524;
        if (vec.y > 524) vec.y = 524;
        if (vec.y < -524) vec.y = -524;

        float consciousness = PlayerHealthData.of(target).map(PlayerHealthData::consciousness).orElse(0f);
        float f = 75;
        float ff = 0.25f;
        float fff = 4 + PlayerHealthData.of(localPlayer).map(data -> data.skills.skillAbove10(Stat.STR)).orElse(0f) * 0.3f;
        float ffff = 1.5f;
        ff *= consciousness * 0.01f;
        fff *= consciousness * 0.01f;

        vec.sub(handPos).mul(ff);
        Util.clampLength(vec, f * 0.5f);

        handVelocity.lerp(vec, fff * Util.TICK_TO_SEC);
        handVelocity.lerp(Util.REUSABLE_2F.set(0), ffff * Util.TICK_TO_SEC);
        //handPosO.set(handPos);
        handPos.add(handVelocity.mul(120 * Util.TICK_TO_SEC, vec));
    }

    protected abstract void updateMinigame();

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        PoseStack stack = graphics.pose();
        stack.pushPose();
        stack.translate(0, 0, -200);
        parent.render(graphics, mouseX, mouseY, partialTick);
        stack.popPose();

        graphics.fill(0, 0, width, height, 0x88000000);
        super.render(graphics, mouseX, mouseY, partialTick);

        renderMinigame(graphics, mouseX, mouseY, partialTick);

        stack.pushPose();
        to1920x1080(stack);
        hintText.render(graphics);
        exitText.render(graphics);
        stack.popPose();

        renderHand(graphics, partialTick);
    }

    protected abstract void renderMinigame(GuiGraphics graphics, int mouseX, int mouseY, float partialTick);

    @Override
    public boolean mouseClicked(double pMouseX, double pMouseY, int pButton) {
        if (pButton == InputConstants.MOUSE_BUTTON_LEFT) {
            if (!isClicking) startedClicking = true;
            isClicking = true;
        }
        return super.mouseClicked(pMouseX, pMouseY, pButton);
    }

    @Override
    public boolean mouseReleased(double pMouseX, double pMouseY, int pButton) {
        if (pButton == InputConstants.MOUSE_BUTTON_LEFT) {
            if (isClicking) stoppedClicking = true;
            isClicking = false;
        }
        return super.mouseReleased(pMouseX, pMouseY, pButton);
    }

    @Override
    public void onClose() {
        super.onClose();

        if (parent instanceof HealthScreen hp) {
            hp.BGmode = false;
        }

        Minecraft.getInstance().setScreen(parent);
        if (ClientConfig.NO_MINIGAME_CURSOR.get()) 
            GLFW.glfwSetInputMode(Minecraft.getInstance().getWindow().getWindow(), GLFW.GLFW_CURSOR, GLFW.GLFW_CURSOR_NORMAL);
    }

    protected static void to1920x1080(PoseStack stack) {
        Window window = Minecraft.getInstance().getWindow();
        double guiScale = window.getGuiScale();
        stack.scale((float) (window.getWidth() / guiScale / WIDTH), (float) (window.getHeight() / guiScale / HEIGHT), 1);
    }

    protected void renderHand(GuiGraphics graphics, float partialTick) {
        PoseStack pose = graphics.pose();
        pose.pushPose();

        boolean left = localPlayer.getMainArm() == HumanoidArm.LEFT;
        Vector2f vec = Util.REUSABLE_2F.set(handPos); //handPosO.lerp(handPos, partialTick, Util.REUSABLE_2F);
        to1920x1080(pose);
        pose.translate(vec.x + WIDTH / 2f, -vec.y + HEIGHT / 2f, 0);
        vec.sub(WIDTH, HEIGHT / 3f * 2);
        pose.mulPose(Axis.ZP.rotation((float) Mth.atan2(vec.y, vec.x) * (left ? -1 : 1)));
        pose.scale(4.5f, 4.5f, 1);

        if (left) {
            pose.scale(-1, 1, 1);
            RenderSystem.disableCull();
        }

        switch (spriteType){
            case NORMAL -> {
                if (isClicking){
                    graphics.blit(
                            CasualtiesCubed.resourceLoc( "textures/gui/limbs/arm_click.png"),
                            -160, -32, 0, 0, 192, 64, 192, 64
                    );
                }else {
                    graphics.blit(
                            CasualtiesCubed.resourceLoc( "textures/gui/limbs/arm.png"),
                            -160, -32, 0, 0, 192, 64, 192, 64
                    );
                }
            }
            case TWEEZERS -> {
                if (isClicking){
                    graphics.blit(
                            CasualtiesCubed.resourceLoc( "textures/gui/limbs/arm_click_tweezers.png"),
                            -188, -53, 0, 0, 192, 64, 192, 64
                    );
                }else {
                    graphics.blit(
                            CasualtiesCubed.resourceLoc( "textures/gui/limbs/arm_tweezers.png"),
                            -188, -53, 0, 0, 192, 64, 192, 64
                    );
                }
            }
            case GONE ->
                    graphics.blit(CasualtiesCubed.resourceLoc( "textures/gui/limbs/arm_broken.png"),
                    -160, -32, 0, 0, 192, 64, 192, 64
            );
            case SAW ->
                    graphics.blit(CasualtiesCubed.resourceLoc( "textures/gui/limbs/arm_saw.png"),
                    -160, -32, 0, 0, 192, 64, 192, 64
            );
        }

        RenderSystem.enableCull();
        pose.popPose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    protected enum SpriteType {
        NORMAL,
        TWEEZERS,
        GONE,
        SAW
    }
}
