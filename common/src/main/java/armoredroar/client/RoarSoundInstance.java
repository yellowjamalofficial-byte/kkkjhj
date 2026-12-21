package armoredroar.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** A sound that stays glued to the titan's head: if the titan walks away, the roar moves with it. */
public class RoarSoundInstance extends AbstractTickableSoundInstance {
    private final int titanId;

    public RoarSoundInstance(SoundEvent event, float volume, float pitch, int titanId, double x, double y, double z) {
        super(event, SoundSource.MASTER, SoundInstance.createUnseededRandom());
        this.volume = volume;
        this.pitch = pitch;
        this.titanId = titanId;
        this.x = x;
        this.y = y;
        this.z = z;
        this.looping = false;
        this.delay = 0;
        this.relative = false;
    }

    @Override
    public void tick() {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            this.stop();
            return;
        }
        Entity titan = level.getEntity(this.titanId);
        if (titan != null) {
            if (!titan.isAlive()) {
                this.stop();
                return;
            }
            Vec3 head = titan.getEyePosition();
            this.x = head.x;
            this.y = head.y;
            this.z = head.z;
        }
    }
}
