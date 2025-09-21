package com.hoglin.obscureswap.task;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;

public interface ObscureTask {
    String title();
    String description();
    String winText();
    boolean isCompleted();
    void onAnyEvent(Event event);
    ObscureTask copyFor(Player p);
    default String getWinText(){ return winText(); }
}