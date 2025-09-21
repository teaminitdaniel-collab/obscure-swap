package com.hoglin.obscureswap;

import com.hoglin.obscureswap.commands.ObscureSwapCommand;
import com.hoglin.obscureswap.game.GameManager;
import com.hoglin.obscureswap.task.TaskRegistry;
import org.bukkit.plugin.java.JavaPlugin;

public class ObscureSwapPlugin extends JavaPlugin {
    private static ObscureSwapPlugin instance;
    private GameManager gameManager;

    public static ObscureSwapPlugin get() { return instance; }

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();

        TaskRegistry.registerAll(this);
        gameManager = new GameManager(this);

        if (getCommand("obscureswap") != null) {
            getCommand("obscureswap").setExecutor(new ObscureSwapCommand(gameManager));
        }

        getLogger().info("ObscureSwap enabled.");
    }

    @Override
    public void onDisable() {
        if (gameManager != null) gameManager.shutdown();
        getLogger().info("ObscureSwap disabled.");
    }

    public GameManager game() { return gameManager; }
}