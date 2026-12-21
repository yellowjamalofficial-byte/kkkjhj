package armoredroar;

import net.minecraft.sounds.SoundEvent;

public final class ArmoredRoarSounds {
    /** Clean roar: heard by the shifter himself. */
    public static final SoundEvent ROAR_CLEAN = SoundEvent.createVariableRangeEvent(ArmoredRoar.id("roar_clean"));
    /** Distorted, painfully loud roar: heard by everybody else. */
    public static final SoundEvent ROAR_HARSH = SoundEvent.createVariableRangeEvent(ArmoredRoar.id("roar_harsh"));
    /** White noise + ringing, played locally for people who suffer from the roar. */
    public static final SoundEvent ROAR_NOISE = SoundEvent.createVariableRangeEvent(ArmoredRoar.id("roar_noise"));

    private ArmoredRoarSounds() {}
}
