package com.hoglin.obscureswap.task.impl;

import com.hoglin.obscureswap.task.ObscureTask;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.Event;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.projectiles.ProjectileSource;

public class TaskKillGuardianWithBow implements ObscureTask {
    private Player owner; private boolean done;
    @Override public String title(){ return "Pierced the Depths"; }
    @Override public String description(){ return "Kill a §3Guardian§f using a §eBow/Arrow§f."; }
    @Override public String winText(){ return "Guardian slain with bow"; }
    @Override public boolean isCompleted(){ return done; }
    @Override public void onAnyEvent(Event e){
        if (done || owner==null) return;
        if (e instanceof EntityDeathEvent death){
            if (death.getEntity().getType()== EntityType.GUARDIAN && death.getEntity().getKiller()!=null && death.getEntity().getKiller().equals(owner)){
                // try to confirm last damage was projectile (arrow)
                var cause = death.getEntity().getLastDamageCause();
                if (cause instanceof EntityDamageByEntityEvent edbe){
                    var damager = edbe.getDamager();
                    if (damager instanceof Projectile proj){
                        ProjectileSource src = proj.getShooter();
                        if (src instanceof Player p && p.equals(owner)) {
                            done = true;
                        }
                    }
                } else {
                    // If not available, still count the kill since killer==owner
                    done = true;
                }
            }
        }
    }
    @Override public ObscureTask copyFor(Player p){ TaskKillGuardianWithBow t = new TaskKillGuardianWithBow(); t.owner=p; return t; }
}