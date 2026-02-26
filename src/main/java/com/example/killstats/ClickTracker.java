package com.example.killstats;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;

import com.example.killstats.Main;

public class ClickTracker implements Listener {

    private final Main plugin;
    private final Map<UUID, Integer> clicksThisSecond = new HashMap<>();
    private final Map<UUID, Integer> cpsSnapshot = new HashMap<>();

    public ClickTracker(Main plugin) {
        this.plugin = plugin;
        // Every 20 ticks (1 second): snapshot clicks, reset counter
        Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            for (Player p : Bukkit.getOnlinePlayers()) {
                UUID uuid = p.getUniqueId();
                cpsSnapshot.put(uuid, clicksThisSecond.getOrDefault(uuid, 0));
                clicksThisSecond.put(uuid, 0);
            }
        }, 20L, 20L);
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        Action action = event.getAction();
        if (action == Action.LEFT_CLICK_AIR || action == Action.LEFT_CLICK_BLOCK
                || action == Action.RIGHT_CLICK_AIR || action == Action.RIGHT_CLICK_BLOCK) {
            UUID uuid = event.getPlayer().getUniqueId();
            clicksThisSecond.merge(uuid, 1, Integer::sum);
        }
    }

    public int getCPS(UUID uuid) {
        return cpsSnapshot.getOrDefault(uuid, 0);
    }

    public void removePlayer(UUID uuid) {
        clicksThisSecond.remove(uuid);
        cpsSnapshot.remove(uuid);
    }

    /**
     * Auto-generated stub — implement this method.
     */
    public Object getCPS() {
        return null;
    }
}
