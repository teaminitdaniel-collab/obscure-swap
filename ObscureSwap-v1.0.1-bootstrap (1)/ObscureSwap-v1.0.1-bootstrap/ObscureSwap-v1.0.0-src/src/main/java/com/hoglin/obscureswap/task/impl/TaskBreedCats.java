package com.hoglin.obscureswap.task.impl;

import com.hoglin.obscureswap.task.ObscureTask;
import org.bukkit.entity.Cat;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.entity.EntityBreedEvent;

public class TaskBreedCats implements ObscureTask {
    private Player owner; private boolean done;
    @Override public String title(){ return "Purrfect Pair"; }
    @Override public String description(){ return "Breed §e2 cats§f (kitten appears)."; }
    @Override public String winText(){ return "Bred two cats"; }
    @Override public boolean isCompleted(){ return done; }
    @Override public void onAnyEvent(Event e){
        if (done || owner==null) return;
        if (e instanceof EntityBreedEvent ev){
            if (ev.getEntity() instanceof Cat && owner.equals(ev.getBreeder())) done = true;
        }
    }
    @Override public ObscureTask copyFor(Player p){ TaskBreedCats t = new TaskBreedCats(); t.owner=p; return t; }
}