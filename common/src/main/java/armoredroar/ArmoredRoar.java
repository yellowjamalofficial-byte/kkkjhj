package armoredroar;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

public final class ArmoredRoar {
    public static final String MOD_ID = "armoredroar";

    private ArmoredRoar() {}

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    /** Danny's AOT: entity id is "<modid>:armored_titan" (modid differs between loaders, so only the start is compared). */
    public static boolean isArmoredTitan(Entity entity) {
        if (entity == null) return false;
        ResourceLocation key = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
        return key != null && key.getPath().equals("armored_titan") && key.getNamespace().startsWith("dannys");
    }
}
