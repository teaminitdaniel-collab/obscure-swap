package com.hoglin.obscureswap.ui;

import com.hoglin.obscureswap.task.ObscureTask;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.title.Title;
import org.bukkit.entity.Player;

import java.time.Duration;

public class Ui {
    public static void title(Player p, String title, String sub, int fadeIn, int stay, int fadeOut){
        p.showTitle(Title.title(
            Component.text(col(title)),
            Component.text(col(sub)),
            Title.Times.times(Duration.ofMillis(fadeIn*50L), Duration.ofMillis(stay*50L), Duration.ofMillis(fadeOut*50L))
        ));
    }

    public static void action(Player p, String msg){
        p.sendActionBar(Component.text(col(msg)));
    }

    public static void privateTaskBrief(Player p, ObscureTask t){
        title(p, "§dYour Secret Task", "§f" + strip(t.description()) + " §7(/obscureswap task)", 10, 100, 10);
        action(p, "§7Hidden from your opponent!");
        p.sendMessage("§8--------------------------------");
        p.sendMessage(" §d§lTASK: §f" + strip(t.title()));
        p.sendMessage(" §7" + strip(t.description()));
        p.sendMessage("§8--------------------------------");
    }

    private static String col(String s){ return s.replace('&','§'); }
    private static String strip(String s){ return s.replace('§','&'); }
}