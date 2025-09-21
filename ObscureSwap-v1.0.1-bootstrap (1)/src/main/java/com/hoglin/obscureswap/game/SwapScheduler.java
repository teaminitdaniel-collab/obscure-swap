package com.hoglin.obscureswap.game;

import org.bukkit.scheduler.BukkitRunnable;

public class SwapScheduler extends BukkitRunnable {
    private final GameManager game;
    private final int intervalSeconds;
    private int tick;

    public SwapScheduler(GameManager game, int intervalSeconds) {
        this.game = game; this.intervalSeconds = intervalSeconds;
    }

    public int getIntervalSeconds(){ return intervalSeconds; }

    @Override public void run() {
        tick++;
        game.onTickCountdown();
        if (tick % intervalSeconds == 0) {
            game.doSwap();
            if (game != null && game.getPlugin() != null && game.getPlugin().game() != null) {
                game.getPlugin().game().state.nextSwapEpochMs = System.currentTimeMillis() + intervalSeconds*1000L;
            }
        }
    }
}