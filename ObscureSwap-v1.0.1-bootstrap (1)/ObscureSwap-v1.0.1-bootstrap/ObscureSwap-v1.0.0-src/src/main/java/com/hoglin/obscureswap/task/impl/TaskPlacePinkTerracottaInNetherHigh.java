package com.hoglin.obscureswap.task.impl;

import com.hoglin.obscureswap.task.ObscureTask;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.block.BlockPlaceEvent;

public class TaskPlacePinkTerracottaInNetherHigh implements ObscureTask {
    private Player owner; private boolean done;
    @Override public String title(){ return "Pink in the Abyss"; }
    @Override public String description(){ return "Place §dPink Glazed Terracotta§f in the §cNether§f at §eY ≥ 100§f."; }
    @Override public String winText(){ return "Pink Terracotta placed high in Nether"; }
    @Override public boolean isCompleted(){ return done; }
    @Override public void onAnyEvent(Event e){
        if (done || owner==null) return;
        if (e instanceof BlockPlaceEvent ev && ev.getPlayer().equals(owner)){
            if (ev.getBlockPlaced().getType()== Material.PINK_GLAZED_TERRACOTTA){
                World w = ev.getBlock().getWorld();
                if (w.getEnvironment()== World.Environment.NETHER && ev.getBlockPlaced().getY()>=100) done = true;
            }
        }
    }
    @Override public ObscureTask copyFor(Player p){ TaskPlacePinkTerracottaInNetherHigh t = new TaskPlacePinkTerracottaInNetherHigh(); t.owner=p; return t; }
}