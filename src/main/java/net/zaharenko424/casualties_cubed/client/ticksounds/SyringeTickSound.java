package net.zaharenko424.casualties_cubed.client.ticksounds;

import net.zaharenko424.casualties_cubed.client.gui.minigame.SyringeMinigameScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;

public class SyringeTickSound extends AbstractTickableSoundInstance {

    private boolean done = false;

    public SyringeTickSound(SoundEvent sound) {
        super(sound, SoundSource.PLAYERS, RandomSource.create());
        this.looping = true;          // <— keep looping
        this.delay = 0;               // no delay between loops
        this.volume = 1.0f;
        this.pitch = 1.0f;
        this.x = (float) Minecraft.getInstance().player.getX();
        this.y = (float) Minecraft.getInstance().player.getY();
        this.z = (float) Minecraft.getInstance().player.getZ();
    }

    @Override
    public void tick() {
        if (done) {
            stop();
            return;
        }
        this.x = (float) Minecraft.getInstance().player.getX();
        this.y = (float) Minecraft.getInstance().player.getY();
        this.z = (float) Minecraft.getInstance().player.getZ();
        if (!(Minecraft.getInstance().screen instanceof SyringeMinigameScreen)){
            done = true;
            stop();
        }
    }

    public void setVolume(float volume) {
        this.volume = volume;
    }

    public void setPitch(float pitch) {
        this.pitch = pitch;
    }
}
