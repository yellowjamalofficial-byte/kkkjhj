package armoredroar.net;

import armoredroar.ArmoredRoar;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Server -> client: a titan started to roar.
 * titanId   entity id of the roaring titan (the client opens its jaw and ties the sound to its head)
 * intensity 0..1, how much this player suffers (distance based)
 * self      true for the shifter himself
 * volume    sound volume (range is about 16 blocks per 1.0)
 * x,y,z     head position at the start (used if the titan is not loaded on the client)
 */
public record RoarEffectPayload(int titanId, int durationTicks, float intensity, boolean self, float volume,
                                double x, double y, double z) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<RoarEffectPayload> TYPE =
            new CustomPacketPayload.Type<>(ArmoredRoar.id("roar_effect"));

    public static final StreamCodec<RegistryFriendlyByteBuf, RoarEffectPayload> STREAM_CODEC =
            new StreamCodec<RegistryFriendlyByteBuf, RoarEffectPayload>() {
                @Override
                public RoarEffectPayload decode(RegistryFriendlyByteBuf buf) {
                    int titanId = buf.readVarInt();
                    int durationTicks = buf.readVarInt();
                    float intensity = buf.readFloat();
                    boolean self = buf.readBoolean();
                    float volume = buf.readFloat();
                    double x = buf.readDouble();
                    double y = buf.readDouble();
                    double z = buf.readDouble();
                    return new RoarEffectPayload(titanId, durationTicks, intensity, self, volume, x, y, z);
                }

                @Override
                public void encode(RegistryFriendlyByteBuf buf, RoarEffectPayload p) {
                    buf.writeVarInt(p.titanId());
                    buf.writeVarInt(p.durationTicks());
                    buf.writeFloat(p.intensity());
                    buf.writeBoolean(p.self());
                    buf.writeFloat(p.volume());
                    buf.writeDouble(p.x());
                    buf.writeDouble(p.y());
                    buf.writeDouble(p.z());
                }
            };

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
