package com.hoglin.obscureswap.game;

import com.hoglin.obscureswap.ObscureSwapPlugin;
import com.hoglin.obscureswap.task.ObscureTask;
import com.hoglin.obscureswap.task.TaskRegistry;
import com.hoglin.obscureswap.ui.Ui;
import com.hoglin.obscureswap.util.Locations;
import org.bukkit.*;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityBreedEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.scheduler.BukkitRunnable;
import io.papermc.paper.event.block.PlayerHarvestBeehiveEvent;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class GameManager implements Listener {
    private final ObscureSwapPlugin plugin;
    public MatchState state;
    private SwapScheduler scheduler;
    private BedrockBox box;

    public GameManager(ObscureSwapPlugin plugin) {
        this.plugin = plugin;
        Bukkit.getPluginManager().registerEvents(this, plugin);
        this.box = new BedrockBox(plugin);
    }

    public ObscureSwapPlugin getPlugin() { return plugin; }

    public void startMatch(Player a, Player b) {
        stopMatch(null);
        box.ensureBuilt();
        box.sequester(a);
        box.sequester(b);

        List<ObscureTask> pool = TaskRegistry.enabledTasks(plugin);
        if (pool.size() < 2) throw new IllegalStateException("Need at least 2 enabled tasks");
        Collections.shuffle(pool, ThreadLocalRandom.current());

        state = new MatchState(a, b);
        state.taskA = pool.get(0).copyFor(a);
        state.taskB = pool.get(1).copyFor(b);

        Ui.privateTaskBrief(a, state.taskA);
        Ui.privateTaskBrief(b, state.taskB);

        Locations locA = Locations.fromConfig(plugin.getConfig(), "spawn-a");
        Locations locB = Locations.fromConfig(plugin.getConfig(), "spawn-b");
        a.teleport(locA.toLocation());
        b.teleport(locB.toLocation());

        BarColor color = BarColor.valueOf(plugin.getConfig().getString("bossbar.color", "PURPLE"));
        BarStyle style = BarStyle.valueOf(plugin.getConfig().getString("bossbar.style", "SEGMENTED_10"));
        BossBar bar = Bukkit.createBossBar("Swap in 00:00", color, style);
        bar.addPlayer(a); bar.addPlayer(b);
        state.countdown = bar;

        registerTaskListeners();

        int interval = plugin.getConfig().getInt("swap-interval-seconds", 120);
        state.nextSwapEpochMs = System.currentTimeMillis() + interval*1000L;
        scheduler = new SwapScheduler(this, interval);
        scheduler.runTaskTimer(plugin, 0L, 20L);
        state.running = true;

        Ui.title(a, "§dObscureSwap", "§fYour secret task awaits… §7(/obscureswap task)", 10, 60, 10);
        Ui.title(b, "§dObscureSwap", "§fYour secret task awaits… §7(/obscureswap task)", 10, 60, 10);
    }

    public void stopMatch(String reason) {
        if (scheduler != null) { scheduler.cancel(); scheduler = null; }
        if (state != null) {
            if (state.countdown != null) state.countdown.removeAll();
            if (state.a != null && state.a.isOnline()) box.sequester(state.a);
            if (state.b != null && state.b.isOnline()) box.sequester(state.b);
        }
        HandlerList.unregisterAll(this);
        Bukkit.getPluginManager().registerEvents(this, plugin);
        state = null;
        box = new BedrockBox(plugin);
    }

    public void shutdown() { stopMatch("Server stopping"); }

    public void peekOwnTask(Player p) {
        if (state == null || !state.running) { p.sendMessage("§7No active match."); return; }
        if (p.equals(state.a)) Ui.privateTaskBrief(p, state.taskA);
        else if (p.equals(state.b)) Ui.privateTaskBrief(p, state.taskB);
        else p.sendMessage("§7You’re not in the current match.");
    }

    public void onTickCountdown() {
        if (state == null || !state.running) return;
        long remaining = Math.max(0, state.nextSwapEpochMs - System.currentTimeMillis());
        double frac = remaining / (scheduler.getIntervalSeconds()*1000.0);
        int secs = (int)Math.ceil(remaining/1000.0);
        state.countdown.setTitle("§dSwap in §f" + format(secs));
        state.countdown.setProgress(Math.max(0, Math.min(1, frac)));
    }

    public void doSwap() {
        if (state == null || !state.running) return;
        Player a = state.a, b = state.b;
        if (a == null || b == null || !a.isOnline() || !b.isOnline()) return;

        // Preserve inventories and health/etc so players "keep the same"
        var invA = a.getInventory().getContents().clone();
        var invB = b.getInventory().getContents().clone();
        var armorA = a.getInventory().getArmorContents().clone();
        var armorB = b.getInventory().getArmorContents().clone();
        var extraA = a.getInventory().getExtraContents().clone();
        var extraB = b.getInventory().getExtraContents().clone();
        double healthA = a.getHealth();
        double healthB = b.getHealth();
        int foodA = a.getFoodLevel();
        int foodB = b.getFoodLevel();
        float satA = a.getSaturation();
        float satB = b.getSaturation();
        int airA = a.getRemainingAir();
        int airB = b.getRemainingAir();
        int fireA = a.getFireTicks();
        int fireB = b.getFireTicks();

        Location la = a.getLocation().clone();
        Location lb = b.getLocation().clone();

        if (plugin.getConfig().getBoolean("fx.swap-particles", true)) {
            a.getWorld().spawnParticle(Particle.PORTAL, la, 200, 1,1,1, 0.2);
            b.getWorld().spawnParticle(Particle.PORTAL, lb, 200, 1,1,1, 0.2);
        }
        if (plugin.getConfig().getBoolean("fx.swap-sounds", true)) {
            a.playSound(la, Sound.ENTITY_ENDERMAN_TELEPORT, 1f, 1f);
            b.playSound(lb, Sound.ENTITY_ENDERMAN_TELEPORT, 1f, 1f);
        }

        // Swap positions only (not inventories)
        a.teleport(lb);
        b.teleport(la);

        // Restore each player's own state exactly
        a.getInventory().setContents(invA); a.getInventory().setArmorContents(armorA); a.getInventory().setExtraContents(extraA);
        b.getInventory().setContents(invB); b.getInventory().setArmorContents(armorB); b.getInventory().setExtraContents(extraB);
        a.setHealth(Math.min(healthA, a.getAttribute(org.bukkit.attribute.Attribute.GENERIC_MAX_HEALTH).getValue()));
        b.setHealth(Math.min(healthB, b.getAttribute(org.bukkit.attribute.Attribute.GENERIC_MAX_HEALTH).getValue()));
        a.setFoodLevel(foodA); b.setFoodLevel(foodB);
        a.setSaturation(satA); b.setSaturation(satB);
        a.setRemainingAir(airA); b.setRemainingAir(airB);
        a.setFireTicks(fireA); b.setFireTicks(fireB);

        Ui.action(a, "§d§lSWAP! §7(Inventory & health preserved)");
        Ui.action(b, "§d§lSWAP! §7(Inventory & health preserved)");
    }

    public int winnerIfAny() {
        if (state == null) return 0;
        if (state.taskA != null && state.taskA.isCompleted()) return +1; // A wins
        if (state.taskB != null && state.taskB.isCompleted()) return -1; // B wins
        return 0;
    }

    public void declareWinner(Player winner, Player loser, String reason) {
        state.running = false;
        if (scheduler != null) scheduler.cancel();
        if (state.countdown != null) state.countdown.removeAll();

        Ui.title(winner, "§a§lYOU WIN!", "§7" + reason, 10, 120, 20);
        Ui.title(loser,  "§c§lYOU LOSE", "§7Opponent: " + winner.getName(), 10, 120, 20);
        firework(winner.getLocation());

        new BukkitRunnable(){
            @Override public void run() {
                box.sequester(loser);
                box.sequester(winner);
            }
        }.runTaskLater(plugin, 60L);
    }

    private void firework(Location l) {
        World w = l.getWorld();
        if (w == null) return;
        w.spawn(l, org.bukkit.entity.Firework.class, fw -> {
            var meta = fw.getFireworkMeta();
            meta.addEffect(org.bukkit.FireworkEffect.builder()
                .flicker(true).trail(true)
                .withColor(Color.fromRGB(170, 0, 255))
                .withFade(Color.WHITE)
                .with(org.bukkit.FireworkEffect.Type.BALL_LARGE).build());
            meta.setPower(1);
            fw.setFireworkMeta(meta);
        });
    }

    private static String format(int totalSeconds) {
        int m = totalSeconds / 60; int s = totalSeconds % 60;
        return String.format("%02d:%02d", m, s);
    }

    private final Set<Listener> taskListeners = new HashSet<>();

    private void registerTaskListeners() {
        for (Listener l : taskListeners) HandlerList.unregisterAll(l);
        taskListeners.clear();

        Listener router = new Listener() {
            @EventHandler public void onBlockPlace(BlockPlaceEvent e){
                routeEvent(e.getPlayer(), e);
            }
            @EventHandler public void onInteract(PlayerInteractEvent e){
                if (e.getHand() == EquipmentSlot.OFF_HAND) return;
                routeEvent(e.getPlayer(), e);
            }
            @EventHandler public void onConsume(PlayerItemConsumeEvent e){
                routeEvent(e.getPlayer(), e);
            }
            @EventHandler public void onInteractEntity(PlayerInteractEntityEvent e){
                routeEvent(e.getPlayer(), e);
            }
            @EventHandler public void onSpawn(CreatureSpawnEvent e){
                if (state == null || !state.running) return;
                state.taskA.onAnyEvent(e);
                state.taskB.onAnyEvent(e);
                checkWin();
            }
            @EventHandler public void onBreed(EntityBreedEvent e){
                if (state == null || !state.running) return;
                state.taskA.onAnyEvent(e);
                state.taskB.onAnyEvent(e);
                checkWin();
            }
            @EventHandler public void onBeeHarvest(PlayerHarvestBeehiveEvent e){
                if (state == null || !state.running) return;
                state.taskA.onAnyEvent(e);
                state.taskB.onAnyEvent(e);
                checkWin();
            }
        };
        Bukkit.getPluginManager().registerEvents(router, plugin);
        taskListeners.add(router);
    }

    private void routeEvent(Player p, Event e){
        if (state == null || !state.running) return;
        if (p.equals(state.a)) state.taskA.onAnyEvent(e);
        if (p.equals(state.b)) state.taskB.onAnyEvent(e);
        checkWin();
    }

    private void checkWin(){
        int res = winnerIfAny();
        if (res == +1) declareWinner(state.a, state.b, state.taskA.getWinText());
        else if (res == -1) declareWinner(state.b, state.a, state.taskB.getWinText());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e){
        if (state == null || !state.running) return;
        if (e.getPlayer().equals(state.a)) declareWinner(state.b, state.a, "Opponent left");
        else if (e.getPlayer().equals(state.b)) declareWinner(state.a, state.b, "Opponent left");
    }
}