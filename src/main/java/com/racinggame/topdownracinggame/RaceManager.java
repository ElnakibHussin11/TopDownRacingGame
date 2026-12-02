package com.racinggame.topdownracinggame;

import java.util.List;
import java.util.function.IntConsumer;

/**
 * Lap / checkpoint logic for both players.
 * GameUI calls update() once per frame while the race is active.
 */
public class RaceManager {

    /** Private per-player progress. */
    private static class Progress {
        private int lap = 0;                   // completed laps
        private int currentCheckpointIndex = 0;
        private boolean finished = false;
    }

    private final Track track;
    private final Vehicle[] vehicles;
    private final Progress[] progress = {new Progress(), new Progress()};
    private final int totalLaps;
    private final IntConsumer onWin; // receives 0 (player 1) or 1 (player 2)

    private boolean raceOver = false;
    private int winnerIndex = -1;

    public RaceManager(Track track, Vehicle v1, Vehicle v2, int totalLaps, IntConsumer onWin) {
        this.track = track;
        this.vehicles = new Vehicle[]{v1, v2};
        this.totalLaps = totalLaps;
        this.onWin = onWin;
    }

    /** One frame of race logic. */
    public void update() {
        if (raceOver) return;

        List<Checkpoint> checkpoints = track.getCheckpoints();

        for (int i = 0; i < 2; i++) {
            Vehicle v = vehicles[i];
            Progress p = progress[i];

            // 1. obstacles, boosts, walls
            track.applyTo(v);

            // 2. next checkpoint, in order
            if (p.currentCheckpointIndex < checkpoints.size()) {
                if (checkpoints.get(p.currentCheckpointIndex).intersects(v)) {
                    p.currentCheckpointIndex++;
                }
            }
            // 3. finish line only counts after ALL checkpoints. The index then
            //    resets to 0, so going back and forth over the line adds nothing.
            else if (track.getFinishLine().intersects(v)) {
                p.lap++;
                p.currentCheckpointIndex = 0;
            }

            // 4. winner
            if (p.lap >= totalLaps) {
                p.finished = true;
                raceOver = true;
                winnerIndex = i;
                onWin.accept(i);
                return;
            }
        }
    }

    // ---- getters ----
    /** Completed laps for player 0 or 1. */
    public int getLap(int player) { return progress[player].lap; }
    public int getCurrentCheckpointIndex(int player) { return progress[player].currentCheckpointIndex; }
    public boolean isFinished(int player) { return progress[player].finished; }
    public boolean isRaceOver() { return raceOver; }
    public int getWinnerIndex() { return winnerIndex; }
    public int getTotalLaps() { return totalLaps; }
}