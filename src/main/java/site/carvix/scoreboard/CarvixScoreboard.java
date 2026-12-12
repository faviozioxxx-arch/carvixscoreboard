package site.carvix.scoreboard;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.HashSet;
import java.util.Set;

public final class CarvixScoreboard extends JavaPlugin {
    private final Set<UUID> hiddenPlayers = new HashSet<>();

    private final String[] entries = {
        ChatColor.BLACK.toString(), ChatColor.DARK_BLUE.toString(),
        ChatColor.DARK_GREEN.toString(), ChatColor.DARK_AQUA.toString(),
        ChatColor.DARK_RED.toString(), ChatColor.DARK_PURPLE.toString(),
        ChatColor.GOLD.toString(), ChatColor.GRAY.toString(),
        ChatColor.DARK_GRAY.toString(), ChatColor.BLUE.toString(),
        ChatColor.GREEN.toString(), ChatColor.AQUA.toString(),
        ChatColor.RED.toString(), ChatColor.LIGHT_PURPLE.toString(),
        ChatColor.YELLOW.toString()
    };

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(new ScoreboardListener(this), this);

        if (getCommand("scoreboard") != null) {
            getCommand("scoreboard").setExecutor((sender, command, label, args) -> {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage("This command can only be used by a player.");
                    return true;
                }
                if (!player.hasPermission("carvixscoreboard.toggle")) {
                    player.sendMessage(color("&cУ вас нет прав."));
                    return true;
                }
                boolean currentlyShown = player.getScoreboard() != Bukkit.getScoreboardManager().getMainScoreboard()
                        && player.getScoreboard().getObjective("carvix") != null;
                if (currentlyShown) {
                    hiddenPlayers.add(player.getUniqueId());
                    player.setScoreboard(Bukkit.getScoreboardManager().getMainScoreboard());
                    player.sendMessage(color(getConfig().getString("messages.disabled", "&cТабло выключено.")));
                } else {
                    hiddenPlayers.remove(player.getUniqueId());
                    update(player);
                    player.sendMessage(color(getConfig().getString("messages.enabled", "&aТабло включено.")));
                }
                return true;
            });
        }

        long interval = Math.max(10L, getConfig().getLong("scoreboard.update-interval-ticks", 20L));
        Bukkit.getScheduler().runTaskTimer(this, () -> {
            if (!getConfig().getBoolean("scoreboard.enabled", true)) return;
            for (Player player : Bukkit.getOnlinePlayers()) update(player);
        }, 1L, interval);

        for (Player player : Bukkit.getOnlinePlayers()) update(player);
        getLogger().info("CarvixScoreboard enabled.");
    }

    @Override
    public void onDisable() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            player.setScoreboard(Bukkit.getScoreboardManager().getMainScoreboard());
        }
    }

    void update(Player player) {
        if (!getConfig().getBoolean("scoreboard.enabled", true)) return;
        if (hiddenPlayers.contains(player.getUniqueId())) return;
        List<String> lines = getConfig().getStringList("scoreboard.lines");
        if (lines.size() > 15) lines = lines.subList(0, 15);

        Scoreboard board = player.getScoreboard();
        Objective objective = board.getObjective("carvix");
        if (objective == null) {
            board = Bukkit.getScoreboardManager().getNewScoreboard();
            objective = board.registerNewObjective("carvix", "dummy",
                    color(getConfig().getString("scoreboard.title", "&8&lCARVIX")));
            objective.setDisplaySlot(DisplaySlot.SIDEBAR);
            player.setScoreboard(board);
        } else {
            objective.setDisplayName(color(getConfig().getString("scoreboard.title", "&8&lCARVIX")));
        }

        for (int i = 0; i < 15; i++) {
            String teamName = "cv" + i;
            Team team = board.getTeam(teamName);
            if (team == null) team = board.registerNewTeam(teamName);
            String entry = entries[i];
            if (!team.hasEntry(entry)) team.addEntry(entry);

            if (i < lines.size()) {
                String rendered = color(replace(lines.get(i), player));
                String prefix = rendered.length() > 64 ? rendered.substring(0, 64) : rendered;
                String suffix = rendered.length() > 64
                        ? rendered.substring(64, Math.min(rendered.length(), 128)) : "";
                team.setPrefix(prefix);
                team.setSuffix(suffix);
                objective.getScore(entry).setScore(lines.size() - i);
            } else {
                team.setPrefix("");
                team.setSuffix("");
                if (board.getEntries().contains(entry)) board.resetScores(entry);
            }
        }
    }

    private String replace(String text, Player player) {
        return text
                .replace("%player%", player.getName())
                .replace("%online%", String.valueOf(Bukkit.getOnlinePlayers().size()))
                .replace("%max_players%", String.valueOf(Bukkit.getMaxPlayers()))
                .replace("%world%", player.getWorld().getName())
                .replace("%ping%", String.valueOf(Math.max(0, player.getPing())))
                .replace("%kills%", String.valueOf(player.getStatistic(org.bukkit.Statistic.PLAYER_KILLS)))
                .replace("%deaths%", String.valueOf(player.getStatistic(org.bukkit.Statistic.DEATHS)))
                .replace("%x%", String.valueOf(player.getLocation().getBlockX()))
                .replace("%y%", String.valueOf(player.getLocation().getBlockY()))
                .replace("%z%", String.valueOf(player.getLocation().getBlockZ()))
                .replace("%server%", getConfig().getString("server.name", "carvix.mineserver.uno"))
                .replace("%website%", getConfig().getString("server.website", "carvix.site.je"));
    }

    private String color(String text) {
        return ChatColor.translateAlternateColorCodes('&', text == null ? "" : text);
    }
}
