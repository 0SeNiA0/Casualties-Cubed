package net.zaharenko424.casualties_cubed.client.gui.widget;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.zaharenko424.casualties_cubed.client.gui.WidgetHelper;
import net.zaharenko424.casualties_cubed.util.FloatBiConsumer;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class RenderableImage implements Renderable {

    protected ResourceLocation texture;
    public final int uOffset, u;
    public final int vOffset, v;
    public final int texWidth, texHeight;

    public float fillAmount = 1;
    public FillMode fillMode = FillMode.LEFT_TO_RIGHT;

    public final Vector3f offset = new Vector3f();
    public OffsetMode offsetMode = OffsetMode.CENTER;
    public final Quaternionf rotation = new Quaternionf();
    public final Vector3f scale = new Vector3f(1);

    public int tint = -1;

    public RenderableImage(ResourceLocation texture, int texWidth, int texHeight) {
        this(texture, 0, texWidth, 0, texHeight, texWidth, texHeight);
    }

    public RenderableImage(ResourceLocation texture, int uOffset, int u, int vOffset, int v, int texWidth, int texHeight) {
        this.texture = texture;
        this.uOffset = uOffset;
        this.u = u;
        this.vOffset = vOffset;
        this.v = v;
        this.texWidth = texWidth;
        this.texHeight = texHeight;
    }

    public RenderableImage texture(@NotNull ResourceLocation texture) {
        this.texture = texture;
        return this;
    }

    public RenderableImage fillMode(FillMode mode) {
        this.fillMode = mode;
        return this;
    }

    public RenderableImage offsetMode(OffsetMode mode) {
        this.offsetMode = mode;
        return this;
    }

    public void render(GuiGraphics graphics, float partialTick) {
        if (fillAmount <= 0) return;

        PoseStack stack = graphics.pose();
        stack.pushPose();

        stack.translate(offset.x, offset.y, offset.z);
        stack.mulPose(rotation);
        stack.scale(scale.x, scale.y, scale.z);
        if (offsetMode == OffsetMode.CENTER) stack.translate(-u / 2f, -v / 2f, 0);

        if (tint != -1) RenderSystem.setShaderColor(FastColor.ARGB32.red(tint) / 255f, FastColor.ARGB32.green(tint) / 255f, FastColor.ARGB32.blue(tint) / 255f, FastColor.ARGB32.alpha(tint) / 255f);

        if (fillAmount >= 1) {
            graphics.blit(texture, 0, 0, uOffset, vOffset, u, v, texWidth, texHeight);
        } else fillMode.renderer.render(graphics, this, partialTick);

        if (tint != -1) RenderSystem.setShaderColor(1, 1, 1, 1);

        stack.popPose();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        render(graphics, partialTick);
    }

    public interface FillRenderer {
        void render(GuiGraphics graphics, RenderableImage image, float partialTick);
    }

    public enum FillMode {
        LEFT_TO_RIGHT((graphics, image, partialTick) ->
                WidgetHelper.blit(image.texture, graphics.pose(), 0, 0, image.u * image.fillAmount, image.v, image.uOffset, image.vOffset, image.u * image.fillAmount, image.v, image.texWidth, image.texHeight)),
        RIGHT_TO_LEFT((graphics, image, partialTick) ->
                WidgetHelper.blit(image.texture, graphics.pose(), image.u * (1 - image.fillAmount), 0, image.u * image.fillAmount, image.v, image.uOffset + image.u * (1 - image.fillAmount), image.vOffset, image.u * image.fillAmount, image.v, image.texWidth, image.texHeight)),
        BOTTOM_TO_TOP((graphics, image, partialTick) ->
                WidgetHelper.blit(image.texture, graphics.pose(), 0, image.v * (1 - image.fillAmount), image.u, image.v * image.fillAmount, image.uOffset, image.vOffset + image.v * (1 - image.fillAmount), image.u, image.v * image.fillAmount, image.texWidth, image.texHeight)),
        CLOCKWISE_360((graphics, image, partialTick) -> {
            float amount = image.fillAmount;
            for (int i = 0; i < 4; i++) {
                if ((i + 1) * 0.25f <= amount) {//draw fully filled pieces
                    float x = i < 2 ? image.u / 2f : 0;
                    float y = i == 0 ? 0 : image.v / 2f;
                    WidgetHelper.blit(image.texture, graphics.pose(), x, y, image.u / 2f, image.v / 2f, image.uOffset + x, image.vOffset + y, image.u / 2f, image.v / 2f, image.texWidth, image.texHeight);
                    if ((i + 1) * 0.25f == amount) return;
                    continue;
                }

                // Idea - draw first 2 vertices in a quad : then draw the other 2 together until
                // the top right corner is reached :˙ after which one of the points is left in the corner
                // and the other one continues down to form a full quad ::
                // rotate for all 4 sub quads of a bigger quad

                RenderSystem.setShaderTexture(0, image.texture);
                RenderSystem.setShader(GameRenderer::getPositionTexShader);
                PoseStack pose = graphics.pose();
                Matrix4f matrix4f = pose.last().pose();
                BufferBuilder bufferbuilder = Tesselator.getInstance().getBuilder();
                bufferbuilder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
                float halfU = image.u / 2f, halfV = image.v / 2f;
                float rad = Mth.TWO_PI * image.fillAmount;
                float x = 0, y = 0;
                
                FloatBiConsumer consumer = (x1, y1) ->
                        bufferbuilder.vertex(matrix4f, x1, y1, 0).uv((image.uOffset + x1) / image.texWidth, (image.vOffset + y1) / image.texHeight).endVertex();
                
                switch (i) {
                    case 0 -> {
                        if (rad < Mth.PI / 4) {// tan a = x / y; x = tan a * y, y = x / tan a
                            x = (float) (Math.tan(rad) * halfV);
                        } else {
                            x = halfU;
                            y = halfU - (float) (halfU / Math.tan(rad));
                        }

                        consumer.accept(halfU, 0);
                        consumer.accept(halfU, halfV);
                        consumer.accept(halfU + x, y);
                        consumer.accept(halfU + x, 0);
                    }
                    case 1 -> {
                        if (rad < Mth.PI / 4 * 3) {// tan a = x / y; x = tan a * y, y = x / tan a
                            x = halfU;
                            y = -(float) (halfU / Math.tan(rad));
                        } else {
                            x = -(float) (Math.tan(rad) * halfV);
                            y = halfV;
                        }

                        consumer.accept(halfU, halfV);
                        consumer.accept(halfU + x, halfV + y);
                        consumer.accept(image.u, halfV + y);
                        consumer.accept(image.u, halfV);
                    }
                    case 2 -> {
                        if (rad < Mth.PI + Mth.PI / 4) {// tan a = x / y; x = tan a * y, y = x / tan a
                            x = halfU - (float) (Math.tan(rad) * halfV);
                            y = halfV;
                        } else {
                            y = (float) (halfU / Math.tan(rad));
                        }

                        consumer.accept(x, halfV + y);
                        consumer.accept(x, image.v);
                        consumer.accept(halfU, image.v);
                        consumer.accept(halfU, halfV);
                    }
                    default -> {//3
                        if (rad < Mth.PI + Mth.PI / 4 * 3) {// tan a = x / y; x = tan a * y, y = x / tan a
                            y = halfV + (float) (halfU / Math.tan(rad));
                        } else {
                            x = halfU + (float) (Math.tan(rad) * halfV);
                        }

                        consumer.accept(0, y);
                        consumer.accept(0, halfV);
                        consumer.accept(halfU, halfV);
                        consumer.accept(x, y);
                    }
                }
                BufferUploader.drawWithShader(bufferbuilder.end());
                return;
            }
        });

        public final FillRenderer renderer;

        FillMode(FillRenderer renderer) {
            this.renderer = renderer;
        }
    }
}
