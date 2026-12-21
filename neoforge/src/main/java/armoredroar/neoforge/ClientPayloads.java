package armoredroar.neoforge;

import armoredroar.client.RoarClient;
import armoredroar.net.RoarEffectPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Kept in its own class so the dedicated server never loads client code. */
public final class ClientPayloads {
    private ClientPayloads() {}

    public static void handleEffect(RoarEffectPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> RoarClient.onEffect(payload));
    }
}
