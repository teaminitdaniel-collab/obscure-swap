package com.hoglin.obscureswap.task.impl;

import com.hoglin.obscureswap.task.ObscureTask;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.entity.Strider;
import org.bukkit.event.Event;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.EquipmentSlot;

public class TaskRideStriderFungusStick implements ObscureTask {
    private Player owner; private boolean done;
    @Override public String title(){ return "Lava Cowboy"; }
    @Override public String description(){ return "Ride a §cStrider§f while holding a §eWarped Fungus on a Stick§f."; }
    @Override public String winText(){ return "Rode a Strider with fungus stick"; }
    @Override public boolean isCompleted(){ return done; }
    @Override public void onAnyEvent(Event e){
        if (done || owner==null) return;
        if (e instanceof PlayerInteractEntityEvent ev && ev.getHand()== EquipmentSlot.HAND && ev.getPlayer().equals(owner)){
            if (ev.getRightClicked() instanceof Strider){
                var inHand = owner.getInventory().getItemInMainHand();
                if (inHand != null && inHand.getType()== Material.WARPED_FUNGUS_ON_A_STICK){
                    done = true;
                }
            }
        }
    }
    @Override public ObscureTask copyFor(Player p){ TaskRideStriderFungusStick t = new TaskRideStriderFungusStick(); t.owner=p; return t; }
}