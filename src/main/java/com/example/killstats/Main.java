package com.example.killstats;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import com.example.killstats.StatsManager;
import com.example.killstats.commands.DugCommand;
import com.example.killstats.commands.SettingsCommand;
import com.example.killstats.commands.StatsCommand;
import com.example.killstats.listeners.JoinQuitListener;
import com.example.killstats.listeners.KillListener;

public class Main extends JavaPlugin {

    private static Main instance;
    private StatsManager statsManager;
    private HudManager hudManager;
    private SettingsGui settingsGui;
    private ClickTracker clickTracker;
    private AdminGui adminGui;

    @Override
    public void onEnable() {
        instance = this;

        saveDefaultConfig();

        statsManager = new StatsManager(this);
        statsManager.load();

        clickTracker = new ClickTracker(this);
        hudManager = new HudManager(this);
        settingsGui = new SettingsGui(this);
        adminGui = new AdminGui(this);

        getServer().getPluginManager().registerEvents(new KillListener(this), this);
        getServer().getPluginManager().registerEvents(settingsGui, this);
        getServer().getPluginManager().registerEvents(clickTracker, this);
        getServer().getPluginManager().registerEvents(adminGui, this);
        getServer().getPluginManager().registerEvents(new JoinQuitListener(this), this);

        getCommand("stats").setExecutor(new StatsCommand(this));
        getCommand("stats").setTabCompleter(new StatsCommand(this));
        getCommand("settings").setExecutor(new SettingsCommand(this));
        getCommand("settings").setTabCompleter(new SettingsCommand(this));
        getCommand("dug").setExecutor(new DugCommand(this));
        getCommand("dug").setTabCompleter(new DugCommand(this));

        // Show HUD to already-online players (e.g. after /reload)
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (statsManager.isHudEnabled(player.getUniqueId())) {
                hudManager.show(player);
            }
        }

        // Refresh HUD every 20 ticks (1 second)
        Bukkit.getScheduler().runTaskTimer(this, hudManager::updateAll, 20L, 20L);

        getLogger().info("KillStats enabled.");
    }

    @Override
    public void onDisable() {
        if (statsManager != null) {
            statsManager.save();
        }
        getLogger().info("KillStats disabled.");
    }

    public static Main getInstance() {
        return instance;
    }

    public StatsManager getStatsManager() {
        return statsManager;
    }

    public HudManager getHudManager() {
        return hudManager;
    }

    public SettingsGui getSettingsGui() {
        return settingsGui;
    }

    public ClickTracker getClickTracker() {
        return clickTracker;
    }

    public AdminGui getAdminGui() {
        return adminGui;
    }
}