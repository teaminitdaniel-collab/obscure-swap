package com.hoglin.obscureswap.game;

import com.hoglin.obscureswap.task.ObscureTask;
import org.bukkit.BossBar;
import org.bukkit.Location;
import org.bukkit.entity.Player;

public class MatchState {
    public final Player a, b;
    public ObscureTask taskA, taskB;
    public Location lastAStart, lastBStart;
    public BossBar countdown;
    public long nextSwapEpochMs;
    public boolean running = false;

    public MatchState(Player a, Player b) {
        this.a = a; this.b = b;
    }
}