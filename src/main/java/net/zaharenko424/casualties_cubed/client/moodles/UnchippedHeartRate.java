package net.zaharenko424.casualties_cubed.client.moodles;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.zaharenko424.casualties_cubed.CasualtiesCubed;
import net.zaharenko424.casualties_cubed.limbs.PlayerHealthData;

import java.util.List;

public class UnchippedHeartRate extends AbstractMoodle {

    private static final ResourceLocation[] TEX = {
            CasualtiesCubed.texLoc("gui/moodles/tachycardia"),
            CasualtiesCubed.texLoc("gui/moodles/bradycardia"),
            CasualtiesCubed.texLoc("gui/moodles/palpitations")
    };
    private int state;

    @Override
    public boolean shouldBeDisplayed(PlayerHealthData data) {
        return data.chip().isInactive();
    }

    @Override
    public void update(Player player, PlayerHealthData data) {
        if (data.isCardiacArrest()) {
            clearStatus();
            return;
        }

        float heartRate = data.heartRate();

        if (data.fibrillationProgress() > 50 || heartRate > 240) {
            setStatus(MoodleStatus.CRITICAL_NEG);
            state = 2;
        } else if (heartRate > 110) {
            setStatus(heartRate > 200 ? MoodleStatus.HEAVY_NEG : heartRate > 160 ? MoodleStatus.NORMAL_NEG : MoodleStatus.LIGHT_NEG);
            state = 0;
        } else if (heartRate < 60) {
            setStatus(heartRate < 40 ? MoodleStatus.NORMAL_NEG : MoodleStatus.LIGHT_NEG);
            state = 1;
        } else {
            clearStatus();
        }
    }

    @Override
    protected void renderIcon(GuiGraphics graphics, float partialTicks, int x, int y) {
        graphics.blit(TEX[state], x, y, 0, 0, 16, 16, 16, 16);
    }

    @Override
    public List<Component> getTooltip(Player player) {
        return switch (state) {
            case 0 ->
                    List.of(Component.translatable("gui.casualties_cubed.moodle.tachycardia.title"),
                            Component.translatable("gui.casualties_cubed.moodle.tachycardia.description"));
            case 1 ->
                    List.of(Component.translatable("gui.casualties_cubed.moodle.bradycardia.title"),
                            Component.translatable("gui.casualties_cubed.moodle.bradycardia.description"));
            default ->
                    List.of(Component.translatable("gui.casualties_cubed.moodle.palpitations.title"),
                            Component.translatable("gui.casualties_cubed.moodle.palpitations.description"));
        };
    }
}
