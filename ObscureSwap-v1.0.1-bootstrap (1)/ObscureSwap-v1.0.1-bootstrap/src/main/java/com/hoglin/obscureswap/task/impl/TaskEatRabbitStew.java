package com.hoglin.obscureswap.task.impl;

import com.hoglin.obscureswap.task.ObscureTask;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.player.PlayerItemConsumeEvent;

public class TaskEatRabbitStew implements ObscureTask {
    private Player owner; private boolean done;
    @Override public String title(){ return "Comfort Food"; }
    @Override public String description(){ return "Craft and eat a §eRabbit Stew§f."; }
    @Override public String winText(){ return "Ate a Rabbit Stew"; }
    @Override public boolean isCompleted(){ return done; }
    @Override public void onAnyEvent(Event e){
        if (done || owner==null) return;
        if (e instanceof PlayerItemConsumeEvent ev && ev.getPlayer().equals(owner)){
            if (ev.getItem()!=null && ev.getItem().getType()== Material.RABBIT_STEW) done = true;
        }
    }
    @Override public ObscureTask copyFor(Player p){ TaskEatRabbitStew t = new TaskEatRabbitStew(); t.owner=p; return t; }
}