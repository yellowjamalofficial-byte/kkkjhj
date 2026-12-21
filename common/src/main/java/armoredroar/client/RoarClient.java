package armoredroar.client;

import armoredroar.ArmoredRoar;
import armoredroar.ArmoredRoarSounds;
import armoredroar.Platform;
import armoredroar.RoarConfig;
import armoredroar.net.RoarEffectPayload;
import armoredroar.net.RoarRequestPayload;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;
import software.bernie.geckolib.animation.AnimationProcessor;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.model.GeoModel;

/** Everything the client does for the roar: key, sound, jaw, shaking, particles, overlay state. */
public final class RoarClient {
    public static KeyMapping ROAR_KEY;

    private static final class JawState {
        final long startNanos;
        final float duration;
        JawState(long startNanos, float duration) { this.startNanos = startNanos; this.duration = duration; }
    }

    private static final Map<Integer, JawState> JAW = new HashMap<>();

    // what is happening to MY screen
    private static long effectStartNanos = 0L;
    private static float effectDuration = 0.0f;
    private static float effectShake = 0.0f;
    private static float effectSuffer = 0.0f;

    private static int tickCounter = 0;

    private RoarClient() {}

    public static KeyMapping createKey() {
        return new KeyMapping("key.armoredroar.roar", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_H, "key.categories.armoredroar");
    }

    private static float smooth(float x) {
        x = Mth.clamp(x, 0.0f, 1.0f);
        return x * x * (3.0f - 2.0f * x);
    }

    // ---------------------------------------------------------------- input + tick
    public static void clientTick(Minecraft mc) {
        if (ROAR_KEY != null) {
            while (ROAR_KEY.consumeClick()) {
                if (mc.player == null) continue;
                if (!ArmoredRoar.isArmoredTitan(mc.player.getVehicle())) {
                    mc.player.displayClientMessage(Component.translatable("message.armoredroar.not_titan"), true);
                } else if (Platform.CLIENT != null) {
                    Platform.CLIENT.send(new RoarRequestPayload());
                }
            }
        }
        if (JAW.isEmpty()) return;

        tickCounter++;
        long now = System.nanoTime();
        ClientLevel level = mc.level;
        Iterator<Map.Entry<Integer, JawState>> it = JAW.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Integer, JawState> entry = it.next();
            JawState s = entry.getValue();
            float t = (now - s.startNanos) / 1.0e9f;
            if (t > s.duration + 1.0f) {
                it.remove();
                continue;
            }
            if (level != null && mc.player != null && t >= 0.0f && t <= s.duration && RoarConfig.particles()) {
                Entity titan = level.getEntity(entry.getKey());
                if (titan != null && mc.player.distanceTo(titan) < 110.0f) {
                    spawnParticles(level, titan, t);
                }
            }
        }
    }

    private static void spawnParticles(ClientLevel level, Entity titan, float t) {
        // expanding sound-wave rings in front of the mouth
        if (tickCounter % 8 == 0) {
            Vec3 eye = titan.getEyePosition();
            Vec3 look = titan.getLookAngle();
            level.addParticle(ParticleTypes.SONIC_BOOM, eye.x + look.x * 3.0, eye.y + look.y * 3.0 - 1.5, eye.z + look.z * 3.0, 0.0, 0.0, 0.0);
        }
        // a ring of dust racing outwards along the ground
        if (tickCounter % 3 == 0) {
            double radius = 3.0 + (t * 16.0) % 34.0;
            for (int k = 0; k < 24; k++) {
                double a = (Math.PI * 2.0 * k) / 24.0 + t;
                double cx = Math.cos(a);
                double cz = Math.sin(a);
                level.addParticle(ParticleTypes.POOF, titan.getX() + cx * radius, titan.getY() + 0.4, titan.getZ() + cz * radius, cx * 0.25, 0.03, cz * 0.25);
            }
        }
    }

    // ---------------------------------------------------------------- network
    public static void onEffect(RoarEffectPayload p) {
        long now = System.nanoTime();
        float duration = p.durationTicks() / 20.0f;
        JAW.put(p.titanId(), new JawState(now, duration));

        boolean selfTest = p.self() && RoarConfig.selfEffects();
        float suffer = p.self() ? (selfTest ? 1.0f : 0.0f) : p.intensity();
        float shake = p.self() ? (selfTest ? 1.0f : RoarConfig.selfShakeStrength()) : p.intensity();

        effectStartNanos = now;
        effectDuration = duration;
        effectShake = Mth.clamp(shake, 0.0f, 2.0f);
        effectSuffer = Mth.clamp(suffer, 0.0f, 1.0f);

        Minecraft mc = Minecraft.getInstance();
        // clean roar for the shifter, the painful one for everybody else; both follow the head
        SoundEvent event = (p.self() && !selfTest) ? ArmoredRoarSounds.ROAR_CLEAN : ArmoredRoarSounds.ROAR_HARSH;
        float volume = p.self() ? Math.max(4.0f, 1.0f) : Math.max(1.0f, p.volume());
        int layers = RoarConfig.soundLayers();
        for (int n = 0; n < layers; n++) {
            float pitch = n == 0 ? 1.0f : 1.0f - 0.03f * n;
            mc.getSoundManager().play(new RoarSoundInstance(event, volume, pitch, p.titanId(), p.x(), p.y(), p.z()));
        }
        if (effectSuffer > 0.0f && RoarConfig.painSound()) {
            float noiseVolume = Mth.clamp(0.35f + effectSuffer * 0.65f, 0.0f, 1.0f);
            mc.getSoundManager().play(SimpleSoundInstance.forUI(ArmoredRoarSounds.ROAR_NOISE, 1.0f, noiseVolume));
        }
    }

    // ---------------------------------------------------------------- jaw (called from GeoModelMixin)
    private static float jawOpenness(float t, float duration) {
        if (t < 0.0f || t > duration + 0.4f) return 0.0f;
        float opening = smooth(t / 0.30f);
        float closing = 1.0f - smooth((t - (duration - 0.6f)) / 0.6f);
        // the jaw "bites" the air in time with the voice
        float voice = 0.80f + 0.20f * RoarEnvelope.at(t);
        float tremble = 1.0f - 0.08f * (0.5f + 0.5f * (float) Math.sin(t * 21.0f));
        return Math.min(opening, closing) * voice * tremble;
    }

    public static void applyJaw(GeoModel<?> model, Object animatable) {
        if (JAW.isEmpty() || !(animatable instanceof Entity entity)) return;
        JawState state = JAW.get(entity.getId());
        if (state == null) return;
        float open = jawOpenness((System.nanoTime() - state.startNanos) / 1.0e9f, state.duration);
        if (open <= 0.0f) return;

        AnimationProcessor<?> processor = model.getAnimationProcessor();
        // In this renderer a NEGATIVE X rotation lowers the chin and a POSITIVE one raises the head.
        GeoBone jaw = processor.getBone("mouth");
        if (jaw != null) {
            jaw.setRotX(jaw.getRotX() - open * (float) Math.toRadians(RoarConfig.jawOpenDegrees()));
        }
        GeoBone head = processor.getBone("head");
        if (head != null) {
            head.setRotX(head.getRotX() + open * (float) Math.toRadians(RoarConfig.headTiltDegrees()));
        }
    }

    // ---------------------------------------------------------------- effects on my own screen
    public static float effectElapsed() {
        return (System.nanoTime() - effectStartNanos) / 1.0e9f;
    }

    private static float fade(float t) {
        float in = smooth(t / 0.20f);
        float out = smooth((effectDuration + 0.6f - t) / 2.5f);
        return Math.min(in, out);
    }

    private static boolean expired(float t) {
        if (t < 0.0f || t > effectDuration + 0.6f) {
            effectShake = 0.0f;
            effectSuffer = 0.0f;
            return true;
        }
        return false;
    }

    /** 0.. : how hard the screen shakes right now (follows the loudness of the roar). */
    public static float shakeEnvelope() {
        if (effectShake <= 0.0f) return 0.0f;
        float t = effectElapsed();
        if (expired(t)) return 0.0f;
        return effectShake * fade(t) * (0.45f + 0.55f * RoarEnvelope.at(t));
    }

    /** 0..1 : how much I suffer right now (darkening, noise). */
    public static float sufferEnvelope() {
        if (effectSuffer <= 0.0f) return 0.0f;
        float t = effectElapsed();
        if (expired(t)) return 0.0f;
        return effectSuffer * fade(t);
    }

    /** {yawDegrees, pitchDegrees, rollDegrees} to add to the camera, or null when there is nothing to do. */
    public static float[] cameraOffset() {
        if (!RoarConfig.screenShake()) return null;
        float a = RoarConfig.shakeStrength() * shakeEnvelope();
        if (a <= 0.001f) return null;
        float t = effectElapsed();
        // a heavy blow at the very start, then a violent wobble
        float blow = (float) Math.exp(-t * 4.5f) * RoarConfig.shakeStrength() * Math.min(effectShake, 1.0f);
        float yaw = a * (4.0f * (float) Math.sin(t * 2.3f) + 2.2f * (float) Math.sin(t * 9.1f + 1.1f) + 1.4f * (float) Math.sin(t * 31.0f));
        float pitch = a * (3.2f * (float) Math.sin(t * 1.9f + 2.0f) + 2.0f * (float) Math.sin(t * 10.7f) + 1.2f * (float) Math.sin(t * 37.0f + 0.5f))
                + blow * 6.0f * (float) Math.sin(t * 38.0f);
        float roll = a * (3.5f * (float) Math.sin(t * 1.3f + 0.7f) + 1.6f * (float) Math.sin(t * 8.3f) + 0.8f * (float) Math.sin(t * 29.0f));
        return new float[] {yaw, pitch, roll};
    }

    /** Degrees to add to the field of view: the picture "breathes" with the voice. */
    public static float fovOffset() {
        if (!RoarConfig.screenShake()) return 0.0f;
        float a = RoarConfig.shakeStrength() * shakeEnvelope();
        if (a <= 0.001f) return 0.0f;
        float t = effectElapsed();
        return a * (4.0f * RoarEnvelope.at(t) + 1.5f * (float) Math.sin(t * 18.0f));
    }
}
