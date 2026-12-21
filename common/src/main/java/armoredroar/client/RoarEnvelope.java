package armoredroar.client;

/** Loudness of the roar recording, 20 values per second (0..1). Shaking follows it, so the screen shakes in time with the voice. */
public final class RoarEnvelope {
    private static final float[] DATA = {
            0.55f, 0.68f, 0.49f, 0.81f, 0.65f, 0.51f, 0.48f, 0.50f, 0.64f, 0.38f, 0.42f, 0.47f,
            0.28f, 0.29f, 1.00f, 1.00f, 1.00f, 1.00f, 0.99f, 0.98f, 0.97f, 0.84f, 0.93f, 0.95f,
            0.84f, 0.93f, 0.87f, 0.85f, 0.88f, 0.93f, 0.91f, 0.91f, 0.91f, 0.82f, 0.87f, 0.84f,
            0.81f, 0.96f, 0.89f, 0.83f, 0.85f, 0.87f, 0.84f, 0.96f, 0.93f, 0.93f, 0.96f, 0.87f,
            0.90f, 0.89f, 0.87f, 0.85f, 0.84f, 0.82f, 0.82f, 0.90f, 0.92f, 0.88f, 0.89f, 0.87f,
            0.85f, 0.83f, 0.87f, 0.85f, 0.85f, 0.84f, 0.85f, 0.89f, 0.72f, 0.88f, 0.84f, 0.83f,
            0.85f, 0.72f, 0.69f, 0.64f, 0.59f, 0.70f, 0.61f, 0.57f, 0.57f, 0.93f, 0.96f, 1.00f,
            0.95f, 0.82f, 0.88f, 0.83f, 0.85f, 0.85f, 0.82f, 0.93f, 0.80f, 0.85f, 0.92f, 0.85f,
            0.82f, 0.85f, 0.82f, 0.93f, 0.80f, 0.79f, 0.83f, 0.90f, 0.87f, 0.90f, 0.86f, 0.88f,
            0.94f, 0.87f, 0.83f, 0.87f, 0.82f, 0.85f, 0.89f, 0.86f, 0.83f, 0.92f, 0.78f, 0.79f,
            0.77f, 0.74f, 0.77f, 0.70f, 0.74f, 0.77f, 0.82f, 0.76f, 0.67f, 0.68f, 0.76f, 0.73f,
            0.62f, 0.83f, 0.51f, 0.59f, 0.67f, 0.53f, 0.63f, 0.59f, 0.49f, 0.49f, 0.59f, 0.87f,
            0.95f, 0.94f, 0.87f, 0.89f, 0.90f, 0.83f, 0.87f, 0.85f, 0.77f, 0.81f, 0.86f, 0.85f,
            0.83f, 0.83f, 0.76f, 0.89f, 0.80f, 0.91f, 0.96f, 0.88f, 0.75f, 0.78f, 0.84f, 0.89f,
            0.80f, 0.81f, 0.84f, 0.73f, 0.85f, 0.88f, 0.92f, 0.90f, 0.84f, 0.90f, 0.81f, 0.92f,
            0.89f, 0.86f, 0.85f, 0.87f, 0.85f, 0.96f, 0.90f, 0.98f, 0.92f, 0.87f, 0.88f, 0.88f,
            0.91f, 0.89f, 0.79f, 0.63f, 0.58f, 0.00f, 0.00f, 0.00f, 0.00f, 0.00f, 0.00f, 0.00f,
            0.00f, 0.00f, 0.00f, 0.00f, 0.00f, 0.00f, 0.00f, 0.00f, 0.00f, 0.00f
    };

    private RoarEnvelope() {}

    public static float at(float seconds) {
        float p = seconds * 20.0f;
        if (p <= 0.0f) return DATA[0];
        int i = (int) p;
        if (i >= DATA.length - 1) return DATA[DATA.length - 1];
        float f = p - i;
        return DATA[i] * (1.0f - f) + DATA[i + 1] * f;
    }
}
