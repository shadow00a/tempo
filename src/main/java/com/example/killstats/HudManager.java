package com.example.killstats;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.Statistic;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.RenderType;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.ScoreboardManager;
import org.bukkit.scoreboard.Team;

import com.example.killstats.Main;
import com.example.killstats.StatsManager.PlayerStats;
import com.example.killstats.StatsManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;

public class HudManager {

    private final Main plugin;
    private final Map<UUID, Scoreboard> boards = new HashMap<>();

    private static final String[] ENTRIES = {
        "§0§r", "§1§r", "§2§r", "§3§r", "§4§r",
        "§5§r", "§6§r", "§7§r", "§8§r", "§9§r"
    };

    public HudManager(Main plugin) {
        this.plugin = plugin;
    }

    public void show(Player player) {
        ScoreboardManager sbm = Bukkit.getScoreboardManager();
        Scoreboard board = sbm.getNewScoreboard();

        Objective obj = board.registerNewObjective(
            "killstats",
            Criteria.DUMMY,
            Component.text("✦ Stats ✦", NamedTextColor.GOLD, TextDecoration.BOLD),
            RenderType.INTEGER
        );
        obj.setDisplaySlot(DisplaySlot.SIDEBAR);

        for (int i = 0; i < ENTRIES.length; i++) {
            Team team = board.registerNewTeam("line" + i);
            team.addEntry(ENTRIES[i]);
            obj.getScore(ENTRIES[i]).setScore(i);
        }

        boards.put(player.getUniqueId(), board);
        player.setScoreboard(board);
        update(player);
    }

    public void hide(Player player) {
        Scoreboard board = boards.remove(player.getUniqueId());
        if (board != null) {
            for (Team t : board.getTeams()) t.unregister();
        }
        player.setScoreboard(Bukkit.getScoreboardManager().getMainScoreboard());
    }

    public void update(Player player) {
        Scoreboard board = boards.get(player.getUniqueId());
        if (board == null) return;

        Objective obj = board.getObjective("killstats");
        if (obj == null) return;

        StatsManager sm = plugin.getStatsManager();
        StatsManager.PlayerStats stats = sm.getStats(player.getUniqueId(), player.getName());

        long ticks = player.getStatistic(org.bukkit.Statistic.PLAY_ONE_MINUTE);
        long seconds = ticks / 20;
        String time = formatTime(seconds);

        int cps = plugin.getClickTracker().getCPS(player.getUniqueId());

        setTeamText(board, "line9", "§r ", "");
        setTeamText(board, "line8", "§6Pseudo §f", stats.getPseudo());
        setTeamText(board, "line7", "§r  ", "");
        setTeamText(board, "line6", "§6Kills §f", String.valueOf(stats.getKills()));
        setTeamText(board, "line5", "§6ECP §a", String.format("%.1f", stats.getEcp()));
        setTeamText(board, "line4", "§r   ", "");
        setTeamText(board, "line3", "§6Temps §f", time);
        setTeamText(board, "line2", "§6CPS §f", String.valueOf(cps));
        setTeamText(board, "line1", "§r    ", "");
        setTeamText(board, "line0", "§6Time §f", time);
    }

    public void updateAll() {
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (plugin.getStatsManager().isHudEnabled(p.getUniqueId())) {
                update(p);
            }
        }
    }

    private void setTeamText(Scoreboard board, String teamName, String prefix, String suffix) {
        Team team = board.getTeam(teamName);
        if (team != null) {
            team.setPrefix(Component.text(prefix));
            team.setSuffix(Component.text(suffix));
        }
    }

    private String formatTime(long seconds) {
        long hours = seconds / 3600;
        long minutes = (seconds % 3600) / 60;
        long secs = seconds % 60;
        return String.format("%d:%02d:%02d", hours, minutes, secs);
    }

    /**
     * Auto-generated stub — implement this method.
     */
    public void show() {
    }

    /**
     * Auto-generated stub — implement this method.
     */
    public void hide() {
    }

    /**
     * Auto-generated stub — implement this method.
     */
    public void update() {
    }
}
