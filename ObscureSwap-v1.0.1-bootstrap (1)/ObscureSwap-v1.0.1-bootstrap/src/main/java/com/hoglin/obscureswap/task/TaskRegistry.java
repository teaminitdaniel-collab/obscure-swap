package com.hoglin.obscureswap.task;

import com.hoglin.obscureswap.ObscureSwapPlugin;
import com.hoglin.obscureswap.task.impl.*;
import org.bukkit.configuration.ConfigurationSection;

import java.util.*;

public class TaskRegistry {
    private static final Map<TaskKey, TaskFactory> registry = new EnumMap<>(TaskKey.class);

    public static void registerAll(ObscureSwapPlugin plugin){
        registry.clear();
        registry.put(TaskKey.EAT_RABBIT_STEW, TaskEatRabbitStew::new);
        registry.put(TaskKey.PINK_TERRACOTTA_NETHER_Y100, TaskPlacePinkTerracottaInNetherHigh::new);
        registry.put(TaskKey.BUILD_SNOW_GOLEM, TaskBuildSnowGolem::new);
        registry.put(TaskKey.DINNERBONE_CHICKEN, TaskDinnerboneChicken::new);
        registry.put(TaskKey.DRINK_SLOW_FALLING, TaskDrinkSlowFalling::new);
        registry.put(TaskKey.KILL_GUARDIAN_WITH_BOW, TaskKillGuardianWithBow::new);
        registry.put(TaskKey.RIDE_STRIDER_FUNGUS_STICK, TaskRideStriderFungusStick::new);
        registry.put(TaskKey.PLANT_CHORUS_OVERWORLD, TaskPlantChorusOverworld::new);
        registry.put(TaskKey.DRINK_TURTLE_MASTER, TaskDrinkTurtleMaster::new);
        registry.put(TaskKey.BREED_CATS, TaskBreedCats::new);
        registry.put(TaskKey.GRINDSTONE_ON_FURNACE, TaskGrindstoneOnFurnace::new);
        registry.put(TaskKey.HARVEST_HONEYCOMB_CAMPFIRE, TaskHarvestHoneycombCampfire::new);
    }

    public static java.util.List<com.hoglin.obscureswap.task.ObscureTask> enabledTasks(ObscureSwapPlugin plugin){
        List<ObscureTask> list = new ArrayList<>();
        ConfigurationSection sec = plugin.getConfig().getConfigurationSection("tasks");
        if (sec == null) return list;
        for (String key : sec.getKeys(false)){
            boolean enabled = sec.getBoolean(key + ".enabled", true);
            TaskKey tk = TaskKey.valueOf(key);
            if (enabled && registry.containsKey(tk)) list.add(registry.get(tk).create());
        }
        return list;
    }

    private interface TaskFactory { ObscureTask create(); }
}