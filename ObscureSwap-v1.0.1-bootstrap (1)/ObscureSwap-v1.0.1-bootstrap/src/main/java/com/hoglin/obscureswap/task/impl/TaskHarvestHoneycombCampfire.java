package com.hoglin.obscureswap.task.impl;

import com.hoglin.obscureswap.task.ObscureTask;
import io.papermc.paper.event.block.PlayerHarvestBeehiveEvent;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;

public class TaskHarvestHoneycombCampfire implements ObscureTask {
    private Player owner; private boolean done;
    @Override public String title(){ return "Sweet & Smoky"; }
    @Override public String description(){ return "Harvest §eHoneycomb§f from a hive with a §eCampfire§f below."; }
    @Override public String winText(){ return "Harvested honeycomb safely"; }
    @Override public boolean isCompleted(){ return done; }
    @Override public void onAnyEvent(Event e){
        if (done || owner==null) return;
        if (e instanceof PlayerHarvestBeehiveEvent ev && ev.getPlayer().equals(owner)){
            Block hive = ev.getBlock();
            if (hive.getRelative(BlockFace.DOWN).getType()== Material.CAMPFIRE || hive.getRelative(BlockFace.DOWN).getType()== Material.SOUL_CAMPFIRE){
                done = true;
            }
        }
    }
    @Override public ObscureTask copyFor(Player p){ TaskHarvestHoneycombCampfire t = new TaskHarvestHoneycombCampfire(); t.owner=p; return t; }
}