package com.hoglin.obscureswap.util;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;

public record Locations(World world, int x, int y, int z, float yaw, float pitch) {
    public Location toLocation(){ return new Location(world, x+0.5, y, z+0.5, yaw, pitch); }
    public World world(){ return world; }
    public int x(){ return x; }
    public int y(){ return y; }
    public int z(){ return z; }

    public static Locations fromConfig(org.bukkit.configuration.file.FileConfiguration cfg, String base){
        ConfigurationSection s = cfg.getConfigurationSection(base);
        if (s==null) throw new IllegalStateException("Missing config section: " + base);
        World w = Bukkit.getWorld(s.getString("world", "world"));
        if (w==null) throw new IllegalStateException("World not loaded for " + base);
        int x = s.getInt("center-x", s.getInt("x"));
        int y = s.getInt("center-y", s.getInt("y"));
        int z = s.getInt("center-z", s.getInt("z"));
        float yaw = (float)s.getDouble("yaw", 0.0);
        float pitch = (float)s.getDouble("pitch", 0.0);
        return new Locations(w, x, y, z, yaw, pitch);
    }
}