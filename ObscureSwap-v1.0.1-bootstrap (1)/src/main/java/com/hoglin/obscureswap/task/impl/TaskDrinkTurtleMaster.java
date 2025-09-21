package com.hoglin.obscureswap.task.impl;

import com.hoglin.obscureswap.task.ObscureTask;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.PotionType;

public class TaskDrinkTurtleMaster implements ObscureTask {
    private Player owner; private boolean done;
    @Override public String title(){ return "Turtle Power"; }
    @Override public String description(){ return "Brew and drink a §aTurtle Master§f potion."; }
    @Override public String winText(){ return "Drank Turtle Master"; }
    @Override public boolean isCompleted(){ return done; }
    @Override public void onAnyEvent(Event e){
        if (done || owner==null) return;
        if (e instanceof PlayerItemConsumeEvent ev && ev.getPlayer().equals(owner)){
            if (ev.getItem()!=null && ev.getItem().getType()== Material.POTION){
                if (ev.getItem().getItemMeta() instanceof PotionMeta pm){
                    if (pm.getBasePotionType()== PotionType.TURTLE_MASTER) done = true;
                }
            }
        }
    }
    @Override public ObscureTask copyFor(Player p){ TaskDrinkTurtleMaster t = new TaskDrinkTurtleMaster(); t.owner=p; return t; }
}