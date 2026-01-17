package utils;

public class SlowMo {

    // default 800ms per step (can override from maven command)
    private static final long DELAY_MS =
            Long.parseLong(System.getProperty("slowmo", "800"));

    public static void pause() {
        try {
            Thread.sleep(DELAY_MS);
        } catch (InterruptedException ignored) {
        }
    }
}
