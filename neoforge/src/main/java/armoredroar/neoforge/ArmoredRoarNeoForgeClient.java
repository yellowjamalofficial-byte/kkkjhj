package armoredroar.neoforge;

import armoredroar.ArmoredRoar;
import armoredroar.Platform;
import armoredroar.client.RoarClient;
import armoredroar.client.RoarOverlay;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;

@Mod(value = ArmoredRoar.MOD_ID, dist = Dist.CLIENT)
public class ArmoredRoarNeoForgeClient {
    public ArmoredRoarNeoForgeClient(IEventBus modEventBus) {
        RoarClient.ROAR_KEY = RoarClient.createKey();
        modEventBus.addListener(this::registerKeys);
        modEventBus.addListener(this::registerGuiLayers);
        NeoForge.EVENT_BUS.addListener(this::onClientTick);
        NeoForge.EVENT_BUS.addListener(this::onCameraAngles);
        NeoForge.EVENT_BUS.addListener(this::onFov);
        Platform.CLIENT = payload -> PacketDistributor.sendToServer(payload);
    }

    private void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(RoarClient.ROAR_KEY);
    }

    private void registerGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAboveAll(ArmoredRoar.id("roar_overlay"), (graphics, deltaTracker) -> RoarOverlay.render(graphics));
    }

    private void onClientTick(ClientTickEvent.Post event) {
        RoarClient.clientTick(Minecraft.getInstance());
    }

    private void onCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        float[] offset = RoarClient.cameraOffset();
        if (offset != null) {
            event.setYaw(event.getYaw() + offset[0]);
            event.setPitch(event.getPitch() + offset[1]);
            event.setRoll(event.getRoll() + offset[2]);
        }
    }

    private void onFov(ViewportEvent.ComputeFov event) {
        float fov = RoarClient.fovOffset();
        if (fov != 0.0f) {
            event.setFOV(event.getFOV() + fov);
        }
    }
}
