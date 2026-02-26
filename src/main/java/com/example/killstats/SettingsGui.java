package com.example.killstats;

import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import com.example.killstats.Main;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;

public class SettingsGui implements Listener {

    private final Main plugin;

    public SettingsGui(Main plugin) {
        this.plugin = plugin;
    }

    public void open(Player player) {
        Inventory inv = Bukkit.createInventory(null, 27,
            Component.text("⚙ Paramètres KillStats", NamedTextColor.GOLD));

        fillBorder(inv);
        inv.setItem(13, buildToggleItem(player));

        player.openInventory(inv);
    }

    private void fillBorder(Inventory inv) {
        ItemStack glass = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta meta = glass.getItemMeta();
        meta.displayName(Component.text(" ").decoration(TextDecoration.ITALIC, false));
        glass.setItemMeta(meta);
        for (int i = 0; i < 27; i++) {
            if (i < 9 || i >= 18 || i % 9 == 0 || i % 9 == 8)
                inv.setItem(i, glass.clone());
        }
    }

    private ItemStack buildToggleItem(Player player) {
        boolean enabled = plugin.getStatsManager().isHudEnabled(player.getUniqueId());
        ItemStack item = new ItemStack(enabled ? Material.LIME_DYE : Material.GRAY_DYE);
        ItemMeta meta = item.getItemMeta();

        meta.displayName(Component.text(
            enabled ? "✔ HUD Activé" : "✘ HUD Désactivé",
            enabled ? NamedTextColor.GREEN : NamedTextColor.RED,
            TextDecoration.BOLD
        ).decoration(TextDecoration.ITALIC, false));

        meta.lore(List.of(
            Component.text("Affiche vos stats en sidebar.", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false),
            Component.empty(),
            Component.text("Cliquez pour " + (enabled ? "désactiver" : "activer") + ".", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false)
        ));

        item.setItemMeta(meta);
        return item;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;

        Component title = event.getView().title();
        if (!title.toString().contains("Paramètres KillStats")) return;

        event.setCancelled(true);
        if (event.getSlot() != 13) return;

        plugin.getStatsManager().toggleHud(player.getUniqueId());
        boolean nowEnabled = plugin.getStatsManager().isHudEnabled(player.getUniqueId());

        if (nowEnabled) {
            player.sendMessage(Component.text(
                plugin.getConfig().getString("messages.hud-enabled", "&aKill stats interface &lenabled&a."),
                NamedTextColor.GREEN
            ));
            plugin.getHudManager().show(player);
        } else {
            player.sendMessage(Component.text(
                plugin.getConfig().getString("messages.hud-disabled", "&cKill stats interface &ldisabled&c."),
                NamedTextColor.RED
            ));
            plugin.getHudManager().hide(player);
        }

        inv.setItem(13, buildToggleItem(player));
        player.openInventory(inv);
    }

    /**
     * Auto-generated stub — implement this method.
     */
    public void open() {
    }
}
