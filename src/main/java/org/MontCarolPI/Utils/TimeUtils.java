package org.MontCarolPI.Utils;

public final class TimeUtils {
    private TimeUtils() {}

    public static void sleepInterval_ThreadFree(double updateInterval) throws InterruptedException {
        long milliseconds = (long) updateInterval;
        int nanoseconds = (int) Math.round((updateInterval - milliseconds) * 1_000_000);

        if (nanoseconds >= 1_000_000) {
            milliseconds += 1;
            nanoseconds = 0;
        }

        Thread.sleep(milliseconds, nanoseconds);
    }

    public static void sleepInterval_ThreadAlloc(double updateInterval) throws InterruptedException {
        long targetNanos = Math.round(updateInterval * 1_000_000);
        long end = System.nanoTime() + targetNanos;

        long sleepNanos = targetNanos - 2_000_000;
        if (sleepNanos > 0) {
            Thread.sleep(sleepNanos / 1_000_000, (int) (sleepNanos % 1_000_000));
        }

        while (System.nanoTime() < end) {
            Thread.onSpinWait();
        }
    }
}
