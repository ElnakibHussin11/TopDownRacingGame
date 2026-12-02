package com.racinggame.topdownracinggame;

/** Race clock. Starts when GO ends, stops when someone wins. Formats as mm:ss.s */
public class RaceTimer {
    private long startNanos = 0;
    private long stopNanos = 0;
    private boolean running = false;

    public void start() {
        startNanos = System.nanoTime();
        running = true;
    }

    public void stop() {
        if (running) {
            stopNanos = System.nanoTime();
            running = false;
        }
    }

    public boolean isRunning() {
        return running;
    }

    public double getElapsedSeconds() {
        if (startNanos == 0) return 0;
        long end = running ? System.nanoTime() : stopNanos;
        return (end - startNanos) / 1_000_000_000.0;
    }

    /** e.g. 01:05.3 */
    public String format() {
        double total = getElapsedSeconds();
        int minutes = (int) (total / 60);
        double seconds = total - minutes * 60;
        return String.format("%02d:%04.1f", minutes, seconds);
    }
}