package com.kazukidev.battleclickerrpg.core.system;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class TickSystem {

    private static final int TICK_MS = 100;

    private final ScheduledExecutorService executor =
            Executors.newSingleThreadScheduledExecutor();

    private final Runnable onTick;

    private volatile boolean running = false;
    private boolean scheduled = false;

    public TickSystem(Runnable onTick) {
        this.onTick = onTick;
    }

    public synchronized void start() {
        if (!scheduled) {
            executor.scheduleWithFixedDelay(() -> {
                if (!running) return;
                onTick.run();
            }, 0, TICK_MS, TimeUnit.MILLISECONDS);
            scheduled = true;
        }
        running = true;
    }

    public void pause() {
        running = false;
    }

    public void stop() {
        running = false;
    }

    public void shutdown() {
        executor.shutdownNow();
    }
}

