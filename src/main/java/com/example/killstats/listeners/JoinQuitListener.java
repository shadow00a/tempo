package com.example.killstats.listeners;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import com.example.killstats.Main;

public class JoinQuitListener implements Listener {

    private final Main plugin;

    public JoinQuitListener(Main plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        // Ensure stats entry exists
        plugin.getStatsManager().getStats(player.getUniqueId(), player.getName());

        if (plugin.getStatsManager().isHudEnabled(player.getUniqueId())) {
            // Small delay so the player's client is fully loaded
            org.bukkit.Bukkit.getScheduler().runTaskLater(plugin, () ->
                plugin.getHudManager().show(player), 10L);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        plugin.getHudManager().hide(event.getPlayer());
        plugin.getStatsManager().save();
    }
}