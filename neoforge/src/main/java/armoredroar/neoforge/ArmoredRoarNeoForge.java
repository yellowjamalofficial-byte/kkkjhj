package armoredroar.neoforge;

import armoredroar.ArmoredRoar;
import armoredroar.Platform;
import armoredroar.RoarServer;
import armoredroar.net.RoarEffectPayload;
import armoredroar.net.RoarRequestPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@Mod(ArmoredRoar.MOD_ID)
public class ArmoredRoarNeoForge {
    public ArmoredRoarNeoForge(IEventBus modEventBus) {
        modEventBus.addListener(this::registerPayloads);
        Platform.SERVER = (player, payload) -> PacketDistributor.sendToPlayer(player, payload);
    }

    private void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(RoarRequestPayload.TYPE, RoarRequestPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    if (context.player() instanceof ServerPlayer serverPlayer) {
                        RoarServer.handleRequest(serverPlayer);
                    }
                }));
        registrar.playToClient(RoarEffectPayload.TYPE, RoarEffectPayload.STREAM_CODEC, ClientPayloads::handleEffect);
    }
}
