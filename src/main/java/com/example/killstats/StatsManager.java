package com.example.killstats;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import com.example.killstats.Main;
import com.example.killstats.StatsManager.PlayerStats;

public class StatsManager {

    private final Main plugin;
    private final Map<UUID, PlayerStats> statsMap = new HashMap<>();
    private final Map<UUID, Boolean> hudEnabled = new HashMap<>();
    private File dataFile;
    private FileConfiguration dataConfig;

    public StatsManager(Main plugin) {
        this.plugin = plugin;
    }

    public void load() {
        dataFile = new File(plugin.getDataFolder(), "data.yml");
        if (!dataFile.exists()) {
            try {
                plugin.getDataFolder().mkdirs();
                dataFile.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().severe("Could not create data.yml: " + e.getMessage());
            }
        }
        dataConfig = YamlConfiguration.loadConfiguration(dataFile);

        if (dataConfig.getConfigurationSection("players") == null) return;

        for (String uuidStr : dataConfig.getConfigurationSection("players").getKeys(false)) {
            try {
                UUID uuid = UUID.fromString(uuidStr);
                String path = "players." + uuidStr + ".";
                String pseudo = dataConfig.getString(path + "pseudo", "Unknown");
                int kills = dataConfig.getInt(path + "kills", 0);
                double ecp = dataConfig.getDouble(path + "ecp", 0.0);
                boolean hud = dataConfig.getBoolean(path + "hud", true);
                statsMap.put(uuid, new PlayerStats(pseudo, kills, ecp));
                hudEnabled.put(uuid, hud);
            } catch (IllegalArgumentException e) {
                plugin.getLogger().warning("Invalid UUID in data.yml: " + uuidStr);
            }
        }
    }

    public void save() {
        if (dataConfig == null) return;
        for (Map.Entry<UUID, PlayerStats> entry : statsMap.entrySet()) {
            String path = "players." + entry.getKey().toString() + ".";
            PlayerStats stats = entry.getValue();
            dataConfig.set(path + "pseudo", stats.getPseudo());
            dataConfig.set(path + "kills", stats.getKills());
            dataConfig.set(path + "ecp", stats.getEcp());
            dataConfig.set(path + "hud", isHudEnabled(entry.getKey()));
        }
        try {
            dataConfig.save(dataFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Could not save data.yml: " + e.getMessage());
        }
    }

    public PlayerStats getStats(UUID uuid, String playerName) {
        return statsMap.computeIfAbsent(uuid, id -> new PlayerStats(playerName, 0, 0.0));
    }

    public PlayerStats getStats(UUID uuid) {
        return statsMap.get(uuid);
    }

    public void addKill(UUID uuid, String playerName) {
        PlayerStats stats = getStats(uuid, playerName);
        stats.addKill();
    }

    public boolean isHudEnabled(UUID uuid) {
        return hudEnabled.getOrDefault(uuid, true);
    }

    public void toggleHud(UUID uuid) {
        hudEnabled.put(uuid, !hudEnabled.getOrDefault(uuid, true));
    }

    public static class PlayerStats {
        private String pseudo;
        private int kills;
        private double ecp;

        public PlayerStats(String pseudo, int kills, double ecp) {
            this.pseudo = pseudo;
            this.kills = kills;
            this.ecp = ecp;
        }

        public String getPseudo() {
            return pseudo;
        }

        public void setPseudo(String pseudo) {
            this.pseudo = pseudo;
        }

        public int getKills() {
            return kills;
        }

        public void addKill() {
            this.kills++;
            this.ecp += 10.0;
        }

        public double getEcp() {
            return ecp;
        }

        public void setEcp(double ecp) {
            this.ecp = ecp;
        }
    }

    /**
     * Auto-generated stub — implement this method.
     */
    public Object getStats() {
        return null;
    }

    /**
     * Auto-generated stub — implement this method.
     */
    public boolean isHudEnabled() {
        return false;
    }

    /**
     * Auto-generated stub — implement this method.
     */
    public void toggleHud() {
    }
}
