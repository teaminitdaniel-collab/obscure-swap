package com.hoglin.obscureswap.commands;

import com.hoglin.obscureswap.game.GameManager;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class ObscureSwapCommand implements CommandExecutor {
    private final GameManager game;

    public ObscureSwapCommand(GameManager game) { this.game = game; }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sender.sendMessage("§dObscureSwap §7— /" + label + " <start|stop|task|reload> [A] [B]");
            return true;
        }
        switch (args[0].toLowerCase()) {
            case "start" -> {
                if (args.length < 3) {
                    sender.sendMessage("§cUsage: /" + label + " start <playerA> <playerB>");
                    return true;
                }
                Player a = Bukkit.getPlayerExact(args[1]);
                Player b = Bukkit.getPlayerExact(args[2]);
                if (a == null || b == null) {
                    sender.sendMessage("§cBoth players must be online.");
                    return true;
                }
                game.startMatch(a, b);
                sender.sendMessage("§aMatch starting between §f" + a.getName() + " §aand §f" + b.getName());
            }
            case "stop" -> {
                game.stopMatch("Stopped by admin");
                sender.sendMessage("§eMatch stopped.");
            }
            case "task" -> {
                if (sender instanceof Player p) {
                    game.peekOwnTask(p);
                } else sender.sendMessage("Players only.");
            }
            case "reload" -> {
                game.getPlugin().reloadConfig();
                sender.sendMessage("§aConfig reloaded.");
            }
            default -> sender.sendMessage("§cUnknown subcommand.");
        }
        return true;
    }
}