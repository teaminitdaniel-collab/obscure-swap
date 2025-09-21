package com.hoglin.obscureswap.task.impl;

import com.hoglin.obscureswap.task.ObscureTask;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.PotionType;

public class TaskDrinkSlowFalling implements ObscureTask {
    private Player owner; private boolean done;
    @Override public String title(){ return "Feather Fall"; }
    @Override public String description(){ return "Brew and drink a §bSlow Falling§f potion."; }
    @Override public String winText(){ return "Drank Slow Falling"; }
    @Override public boolean isCompleted(){ return done; }
    @Override public void onAnyEvent(Event e){
        if (done || owner==null) return;
        if (e instanceof PlayerItemConsumeEvent ev && ev.getPlayer().equals(owner)){
            if (ev.getItem()!=null && ev.getItem().getType()== Material.POTION){
                if (ev.getItem().getItemMeta() instanceof PotionMeta pm){
                    if (pm.getBasePotionType()== PotionType.SLOW_FALLING) done = true;
                }
            }
        }
    }
    @Override public ObscureTask copyFor(Player p){ TaskDrinkSlowFalling t = new TaskDrinkSlowFalling(); t.owner=p; return t; }
}