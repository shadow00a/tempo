package com.example.killstats.commands;

import java.util.Collections;
import java.util.List;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import com.example.killstats.Main;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

public class SettingsCommand implements CommandExecutor, TabCompleter {

    private final Main plugin;

    public SettingsCommand(Main plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Component.text(
                plugin.getConfig().getString("messages.player-only", "Only players can use this command."),
                NamedTextColor.RED
            ));
            return true;
        }

        if (!player.hasPermission("killstats.settings")) {
            player.sendMessage(Component.text(
                plugin.getConfig().getString("messages.no-permission", "You don't have permission."),
                NamedTextColor.RED
            ));
            return true;
        }

        plugin.getSettingsGui().open(player);
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        return Collections.emptyList();
    }
}