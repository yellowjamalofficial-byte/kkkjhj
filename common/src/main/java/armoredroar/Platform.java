package armoredroar;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

/** Tiny bridge so the shared code can send packets without knowing which loader it runs on. */
public final class Platform {
    public interface ServerSender { void send(ServerPlayer player, CustomPacketPayload payload); }
    public interface ClientSender { void send(CustomPacketPayload payload); }

    public static volatile ServerSender SERVER;
    public static volatile ClientSender CLIENT;

    private Platform() {}
}
