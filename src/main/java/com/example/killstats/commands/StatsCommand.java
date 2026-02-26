package com.example.killstats.commands;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import com.example.killstats.Main;
import com.example.killstats.StatsManager.PlayerStats;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

public class StatsCommand implements CommandExecutor, TabCompleter {

    private final Main plugin;

    public StatsCommand(Main plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Component.text(
                plugin.getConfig().getString("messages.player-only", "Only players can use this command."),
                NamedTextColor.RED));
            return true;
        }

        if (!player.hasPermission("killstats.stats")) {
            player.sendMessage(Component.text(
                plugin.getConfig().getString("messages.no-permission", "You don't have permission."),
                NamedTextColor.RED));
            return true;
        }

        if (args.length == 0) {
            PlayerStats stats = plugin.getStatsManager().getStats(player.getUniqueId(), player.getName());
            stats.setPseudo(player.getName());
            sendStatsMessage(player, stats);
            return true;
        }

        Player target = Bukkit.getPlayerExact(args[0]);
        if (target != null) {
            PlayerStats stats = plugin.getStatsManager().getStats(target.getUniqueId(), target.getName());
            sendStatsMessage(player, stats);
        } else {
            player.sendMessage(Component.text(
                plugin.getConfig().getString("messages.player-not-found", "Player not found."),
                NamedTextColor.RED));
        }
        return true;
    }

    private void sendStatsMessage(Player viewer, PlayerStats stats) {
        String separator = plugin.getConfig().getString("messages.stats-separator", "&8&m--------------------");
        Component sep = Component.text(separator.replace("&", "§"), NamedTextColor.DARK_GRAY);

        viewer.sendMessage(sep);
        viewer.sendMessage(Component.text("» Pseudo : ", NamedTextColor.GOLD)
            .append(Component.text(stats.getPseudo(), NamedTextColor.YELLOW)));
        viewer.sendMessage(Component.text("» Kills  : ", NamedTextColor.GOLD)
            .append(Component.text(String.valueOf(stats.getKills()), NamedTextColor.WHITE)));
        viewer.sendMessage(Component.text("» ECP    : ", NamedTextColor.GOLD)
            .append(Component.text(String.format("%.1f", stats.getEcp()), NamedTextColor.GREEN)));
        viewer.sendMessage(sep);
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        List<String> completions = new ArrayList<>();
        if (args.length == 1) {
            for (Player p : Bukkit.getOnlinePlayers()) {
                completions.add(p.getName());
            }
        }
        return completions;
    }
}
