package com.hoglin.obscureswap.task.impl;

import com.hoglin.obscureswap.task.ObscureTask;
import org.bukkit.Material;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.block.BlockPlaceEvent;

public class TaskGrindstoneOnFurnace implements ObscureTask {
    private Player owner; private boolean done;
    @Override public String title(){ return "Sharp Heat"; }
    @Override public String description(){ return "Place a §eGrindstone§f directly on top of a §eFurnace§f."; }
    @Override public String winText(){ return "Grindstone atop Furnace"; }
    @Override public boolean isCompleted(){ return done; }
    @Override public void onAnyEvent(Event e){
        if (done || owner==null) return;
        if (e instanceof BlockPlaceEvent ev && ev.getPlayer().equals(owner)){
            if (ev.getBlockPlaced().getType()== Material.GRINDSTONE){
                if (ev.getBlockPlaced().getRelative(BlockFace.DOWN).getType()== Material.FURNACE) done = true;
            }
        }
    }
    @Override public ObscureTask copyFor(Player p){ TaskGrindstoneOnFurnace t = new TaskGrindstoneOnFurnace(); t.owner=p; return t; }
}