package com.hoglin.obscureswap.task.impl;

import com.hoglin.obscureswap.task.ObscureTask;
import org.bukkit.Material;
import org.bukkit.entity.Chicken;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class TaskDinnerboneChicken implements ObscureTask {
    private Player owner; private boolean done;
    @Override public String title(){ return "Upside Cluck"; }
    @Override public String description(){ return "Use a §eName Tag§f named §eDinnerbone§f on a §fChicken§f."; }
    @Override public String winText(){ return "Named a chicken Dinnerbone"; }
    @Override public boolean isCompleted(){ return done; }
    @Override public void onAnyEvent(Event e){
        if (done || owner==null) return;
        if (e instanceof PlayerInteractEntityEvent ev && ev.getHand()== EquipmentSlot.HAND && ev.getPlayer().equals(owner)){
            if (ev.getRightClicked() instanceof Chicken){
                ItemStack inHand = owner.getInventory().getItemInMainHand();
                if (inHand.getType()== Material.NAME_TAG){
                    ItemMeta meta = inHand.getItemMeta();
                    if (meta!=null && meta.hasDisplayName() && meta.getDisplayName().equalsIgnoreCase("Dinnerbone")){
                        done = true;
                    }
                }
            }
        }
    }
    @Override public ObscureTask copyFor(Player p){ TaskDinnerboneChicken t = new TaskDinnerboneChicken(); t.owner=p; return t; }
}