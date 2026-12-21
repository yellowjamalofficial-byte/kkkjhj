package armoredroar.net;

import armoredroar.ArmoredRoar;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client -> server: "I pressed the roar key". */
public record RoarRequestPayload() implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<RoarRequestPayload> TYPE =
            new CustomPacketPayload.Type<>(ArmoredRoar.id("roar_request"));
    public static final StreamCodec<RegistryFriendlyByteBuf, RoarRequestPayload> STREAM_CODEC =
            StreamCodec.unit(new RoarRequestPayload());

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
