package armoredroar;

import armoredroar.net.RoarEffectPayload;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public final class RoarServer {
    private static final Map<UUID, Long> LAST_ROAR = new HashMap<>();
    /** Inside this distance the effects are at full strength. */
    private static final float FULL_STRENGTH_DISTANCE = 30.0f;

    private RoarServer() {}

    private static Entity findTitan(ServerPlayer player) {
        Entity vehicle = player.getVehicle();
        if (ArmoredRoar.isArmoredTitan(vehicle)) return vehicle;
        Entity root = player.getRootVehicle();
        if (ArmoredRoar.isArmoredTitan(root)) return root;
        return null;
    }

    public static void handleRequest(ServerPlayer player) {
        Entity titan = findTitan(player);
        if (titan == null) {
            player.displayClientMessage(Component.translatable("message.armoredroar.not_titan"), true);
            return;
        }

        ServerLevel level = player.serverLevel();
        long now = level.getGameTime();
        int cooldown = RoarConfig.cooldownTicks();
        Long last = LAST_ROAR.get(player.getUUID());
        if (last != null && now >= last && now - last < cooldown) {
            long secondsLeft = (cooldown - (now - last) + 19) / 20;
            player.displayClientMessage(Component.translatable("message.armoredroar.cooldown", secondsLeft), true);
            return;
        }
        LAST_ROAR.put(player.getUUID(), now);

        Vec3 head = titan.getEyePosition();
        float hearVolume = RoarConfig.hearVolume();
        double hearRange = 16.0 * hearVolume;
        double effectRange = RoarConfig.effectRange();
        int durationTicks = Math.round(RoarConfig.roarSeconds() * 20.0f);

        // The sound itself is played by every client from a sound source glued to the titan's head,
        // so the server only tells who should hear it and how much they suffer.
        int maxSlow = RoarConfig.slownessMaxLevel();
        for (ServerPlayer other : level.players()) {
            double distance = other.distanceTo(titan);
            if (distance > hearRange) continue;

            boolean self = other == player;
            float intensity = 0.0f;
            if (!self && !other.isSpectator() && distance <= effectRange) {
                float t = (float) ((distance - FULL_STRENGTH_DISTANCE) / Math.max(1.0, effectRange - FULL_STRENGTH_DISTANCE));
                intensity = Mth.clamp(1.0f - t, 0.12f, 1.0f);
                if (maxSlow > 0) {
                    int slowLevel = Math.max(1, Math.round(intensity * maxSlow));
                    other.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, RoarConfig.slownessTicks(), slowLevel - 1, false, false, true));
                }
            }
            if (Platform.SERVER != null) {
                Platform.SERVER.send(other, new RoarEffectPayload(titan.getId(), durationTicks, intensity, self, hearVolume, head.x, head.y, head.z));
            }
        }
    }
}
