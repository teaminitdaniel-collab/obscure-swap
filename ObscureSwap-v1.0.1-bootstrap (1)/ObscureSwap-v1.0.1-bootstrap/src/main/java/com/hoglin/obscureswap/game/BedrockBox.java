package com.hoglin.obscureswap.game;

import com.hoglin.obscureswap.ObscureSwapPlugin;
import com.hoglin.obscureswap.util.Locations;
import org.bukkit.*;
import org.bukkit.entity.Player;

public class BedrockBox {
    private final ObscureSwapPlugin plugin;
    private final Locations center;
    private final int inner;
    private final int thick;

    public BedrockBox(ObscureSwapPlugin plugin){
        this.plugin = plugin;
        this.center = Locations.fromConfig(plugin.getConfig(), "privacy-box");
        this.inner = plugin.getConfig().getInt("privacy-box.inner", 7);
        this.thick = plugin.getConfig().getInt("privacy-box.thickness", 1);
    }

    public void ensureBuilt(){
        World w = center.world();
        int half = inner/2;
        int minX = center.x() - half - thick;
        int maxX = center.x() + half + thick;
        int minY = center.y() - half - thick;
        int maxY = center.y() + half + thick;
        int minZ = center.z() - half - thick;
        int maxZ = center.z() + half + thick;

        for (int x=minX; x<=maxX; x++){
            for (int y=minY; y<=maxY; y++){
                for (int z=minZ; z<=maxZ; z++){
                    boolean shell = (x==minX||x==maxX||y==minY||y==maxY||z==minZ||z==maxZ);
                    if (shell) w.getBlockAt(x,y,z).setType(Material.BEDROCK, false);
                    else w.getBlockAt(x,y,z).setType(Material.AIR, false);
                }
            }
        }
        w.getBlockAt(center.x(), center.y()-half, center.z()).setType(Material.SMOOTH_STONE, false);
        w.getBlockAt(center.x(), center.y()-half+1, center.z()).setType(Material.TORCH, false);
    }

    public void sequester(Player p){
        p.teleport(center.toLocation());
        p.addPotionEffect(new org.bukkit.potion.PotionEffect(org.bukkit.potion.PotionEffectType.BLINDNESS, 20*3, 0, false, false));
    }
}