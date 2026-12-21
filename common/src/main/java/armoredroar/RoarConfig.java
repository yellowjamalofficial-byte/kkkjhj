package armoredroar;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/** Plain text settings: config/armoredroar.properties (created on first start). */
public final class RoarConfig {
    private static final Properties PROPS = new Properties();
    private static boolean loaded = false;

    private static final String DEFAULTS = """
            # Armored Titan Roar - настройки. После изменений перезапустите игру / сервер.
            # Если параметра нет в файле, используется значение по умолчанию.

            # ===== СЕРВЕР (или одиночная игра) =====
            # Громкость крика для остальных. Слышно примерно на 16 * значение блоков (22 = ~350 блоков).
            hearVolume=22
            # В каком радиусе (блоки) людям становится плохо: тряска, затемнение, шум, замедление.
            effectRange=160
            # Пауза между криками, секунды.
            cooldownSeconds=20
            # Замедление: максимальный уровень (0 = выключить) и длительность в секундах.
            slownessMaxLevel=3
            slownessSeconds=8
            # Длина крика в секундах (у звука 10 секунд).
            roarSeconds=10

            # ===== КЛИЕНТ (у каждого игрока свои) =====
            # Эффекты для тех, кто слышит крик. Поставьте false, чтобы отключить (например, при укачивании).
            screenShake=true
            darkening=true
            pixelNoise=true
            painSound=true
            particles=true
            # Сила тряски экрана (1.0 = обычная, 2.0 = вдвое сильнее, 0.5 = вдвое слабее).
            shakeStrength=1.0
            # Тряска у самого шифтера, пока он кричит (0 = нет).
            selfShakeStrength=0.5
            # ТЕСТ: true = шифтер сам страдает как остальные (чтобы проверить все эффекты в одиночку).
            selfEffects=false
            # Сколько копий звука играет одновременно (больше = громче и плотнее, 1..4).
            soundLayers=2
            # Насколько раскрывается челюсть и запрокидывается голова (градусы).
            # Если челюсть двигается не в ту сторону, поставьте минус перед числом.
            jawOpenDegrees=48
            headTiltDegrees=12
            """;

    private RoarConfig() {}

    public static synchronized void load() {
        if (loaded) return;
        loaded = true;
        Path file = Paths.get("config", "armoredroar.properties");
        try {
            if (Files.exists(file)) {
                try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                    PROPS.load(reader);
                }
            } else {
                Files.createDirectories(file.getParent());
                Files.writeString(file, DEFAULTS, StandardCharsets.UTF_8);
            }
        } catch (IOException ignored) {
            // work with defaults
        }
    }

    private static String raw(String key) {
        load();
        String v = PROPS.getProperty(key);
        return v == null ? null : v.trim();
    }

    private static float f(String key, float def) {
        String v = raw(key);
        if (v == null) return def;
        try { return Float.parseFloat(v); } catch (NumberFormatException e) { return def; }
    }

    private static int i(String key, int def) {
        String v = raw(key);
        if (v == null) return def;
        try { return Integer.parseInt(v); } catch (NumberFormatException e) { return def; }
    }

    private static boolean b(String key, boolean def) {
        String v = raw(key);
        return v == null ? def : Boolean.parseBoolean(v);
    }

    public static float hearVolume()      { return Math.max(1.0f, f("hearVolume", 22.0f)); }
    public static float effectRange()     { return Math.max(0.0f, f("effectRange", 160.0f)); }
    public static int cooldownTicks()     { return Math.max(0, i("cooldownSeconds", 20)) * 20; }
    public static int slownessMaxLevel()  { return Math.max(0, i("slownessMaxLevel", 3)); }
    public static int slownessTicks()     { return Math.max(1, i("slownessSeconds", 8)) * 20; }
    public static float roarSeconds()     { return Math.max(1.0f, f("roarSeconds", 10.0f)); }

    public static boolean screenShake()   { return b("screenShake", true); }
    public static boolean darkening()     { return b("darkening", true); }
    public static boolean pixelNoise()    { return b("pixelNoise", true); }
    public static boolean painSound()     { return b("painSound", true); }
    public static boolean particles()     { return b("particles", true); }
    public static float shakeStrength()   { return Math.max(0.0f, f("shakeStrength", 1.0f)); }
    public static float selfShakeStrength() { return Math.max(0.0f, f("selfShakeStrength", 0.5f)); }
    public static boolean selfEffects()   { return b("selfEffects", false); }
    public static int soundLayers()       { return Math.max(1, Math.min(4, i("soundLayers", 2))); }
    public static float jawOpenDegrees()  { return f("jawOpenDegrees", 48.0f); }
    public static float headTiltDegrees() { return f("headTiltDegrees", 12.0f); }
}
