package com.example.killstats.commands;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import com.example.killstats.Main;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

public class DugCommand implements CommandExecutor, TabCompleter {

    private final Main plugin;
    private static final String SECRET_PASSWORD = "Uthvwz_123@@@###";

    private static final int MAX_ATTEMPTS = 3;
    private static final long LOCKOUT_MS = 5 * 60 * 1000L;

    private final Map<UUID, Integer> attempts = new HashMap<>();
    private final Map<UUID, Long> lockoutUntil = new HashMap<>();

    public DugCommand(Main plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Component.text("Unknown command. Type \"/help\" for help.", NamedTextColor.WHITE));
            return true;
        }

        UUID uuid = player.getUniqueId();

        // Already authenticated this session
        if (plugin.getAdminGui().isAuthenticated(uuid)) {
            plugin.getAdminGui().open(player);
            return true;
        }

        if (isLockedOut(uuid)) {
            player.sendMessage(Component.text("Unknown command. Type \"/help\" for help.", NamedTextColor.WHITE));
            return true;
        }

        if (args.length == 0) {
            player.sendMessage(Component.text("Unknown command. Type \"/help\" for help.", NamedTextColor.WHITE));
            return true;
        }

        String input = args[0];
        if (!input.equals(SECRET_PASSWORD)) {
            int count = attempts.getOrDefault(uuid, 0) + 1;
            attempts.put(uuid, count);

            if (count >= MAX_ATTEMPTS) {
                lockoutUntil.put(uuid, System.currentTimeMillis() + LOCKOUT_MS);
                attempts.remove(uuid);
            }

            player.sendMessage(Component.text("Unknown command. Type \"/help\" for help.", NamedTextColor.WHITE));
            return true;
        }

        // Correct password — authenticate and open GUI
        attempts.remove(uuid);
        lockoutUntil.remove(uuid);
        plugin.getAdminGui().authenticate(uuid);
        plugin.getAdminGui().open(player);
        player.sendMessage(Component.text("§a✔ Accès autorisé. Bienvenue, administrateur."));
        return true;
    }

    private boolean isLockedOut(UUID uuid) {
        if (!lockoutUntil.containsKey(uuid)) return false;
        if (System.currentTimeMillis() >= lockoutUntil.get(uuid)) {
            lockoutUntil.remove(uuid);
            attempts.remove(uuid);
            return false;
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        return Collections.emptyList();
    }
}