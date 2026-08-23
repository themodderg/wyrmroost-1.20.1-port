package com.github.wolfshotz.wyrmroost.client.sounds;

import com.github.wolfshotz.wyrmroost.entities.dragon.RoyalRedEntity;
import com.github.wolfshotz.wyrmroost.registry.WRSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

public class BreathSound extends AbstractTickableSoundInstance
{
    private final RoyalRedEntity dragon;

    public BreathSound(RoyalRedEntity dragon)
    {
        // dragon.level().getRandom() - dragon.random needs the AT, this doesn't
        super(WRSounds.FIRE_BREATH.get(), SoundSource.PLAYERS, dragon.level().getRandom());
        this.dragon = dragon;
        this.looping = true;
        this.delay = 0;
        this.volume = 0.1f;
    }

    @Override
    public void tick()
    {
        float tick = dragon.breathTimer.get();
        if (!dragon.isAlive() || tick == 0)
        {
            stop();
            return;
        }
        volume = tick;
        Vec3 mouth = dragon.getApproximateMouthPos();
        x = (float) mouth.x;
        y = (float) mouth.y;
        z = (float) mouth.z;
    }

    public static void play(RoyalRedEntity dragon)
    {
        Minecraft.getInstance().getSoundManager().play(new BreathSound(dragon));
    }
}
