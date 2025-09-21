package com.hoglin.obscureswap.task.impl;

import com.hoglin.obscureswap.task.ObscureTask;
import org.bukkit.event.Event;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;

public class TaskBuildSnowGolem implements ObscureTask {
    private Player owner; private boolean done;
    @Override public String title(){ return "Frosty Friend"; }
    @Override public String description(){ return "Create a §fSnow Golem§f (place a §eCarved Pumpkin §fon §fSnow§f)."; }
    @Override public String winText(){ return "Built a Snow Golem"; }
    @Override public boolean isCompleted(){ return done; }
    @Override public void onAnyEvent(Event e){
        if (done) return;
        if (e instanceof CreatureSpawnEvent ev){
            if (ev.getEntityType()== EntityType.SNOW_GOLEM && ev.getSpawnReason()== CreatureSpawnEvent.SpawnReason.BUILD_SNOWMAN){
                if (owner!=null && ev.getLocation().distanceSquared(owner.getLocation())<=36) done=true;
            }
        }
    }
    @Override public ObscureTask copyFor(Player p){ TaskBuildSnowGolem t = new TaskBuildSnowGolem(); t.owner=p; return t; }
}