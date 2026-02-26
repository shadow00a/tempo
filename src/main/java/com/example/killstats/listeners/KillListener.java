package com.example.killstats.listeners;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;

import com.example.killstats.Main;
import com.example.killstats.StatsManager.PlayerStats;
import net.kyori.adventure.text.Component;

public class KillListener implements Listener {

    private final Main plugin;

    public KillListener(Main plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player victim = event.getPlayer();
        Player killer = victim.getKiller();
        if (killer == null || killer.equals(victim)) return;

        plugin.getStatsManager().addKill(killer.getUniqueId(), killer.getName());

        // Update HUD immediately after kill (instant refresh)
        if (plugin.getStatsManager().isHudEnabled(killer.getUniqueId())) {
            plugin.getHudManager().update(killer);
        }

        PlayerStats stats = plugin.getStatsManager().getStats(killer.getUniqueId(), killer.getName());
        String raw = plugin.getConfig().getString(
            "messages.kill-notification",
            "&6+1 Kill &7| Kills: {kills} &7| ECP: &a{ecp}"
        );
        String formatted = raw
            .replace("{kills}", String.valueOf(stats.getKills()))
            .replace("{ecp}", String.format("%.1f", stats.getEcp()))
            .replace("&", "§");

        killer.sendMessage(Component.text(formatted));
    }
}