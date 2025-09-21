package com.hoglin.obscureswap.task.impl;

import com.hoglin.obscureswap.task.ObscureTask;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.block.BlockPlaceEvent;

public class TaskPlantChorusOverworld implements ObscureTask {
    private Player owner; private boolean done;
    @Override public String title(){ return "Chorus in Bloom"; }
    @Override public String description(){ return "Plant a §dChorus Flower§f in the §aOverworld§f."; }
    @Override public String winText(){ return "Planted chorus flower in Overworld"; }
    @Override public boolean isCompleted(){ return done; }
    @Override public void onAnyEvent(Event e){
        if (done || owner==null) return;
        if (e instanceof BlockPlaceEvent ev && ev.getPlayer().equals(owner)){
            if (ev.getBlockPlaced().getType()== Material.CHORUS_FLOWER){
                if (ev.getBlock().getWorld().getEnvironment()== World.Environment.NORMAL) done = true;
            }
        }
    }
    @Override public ObscureTask copyFor(Player p){ TaskPlantChorusOverworld t = new TaskPlantChorusOverworld(); t.owner=p; return t; }
}