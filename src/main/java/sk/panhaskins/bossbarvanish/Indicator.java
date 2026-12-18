package sk.panhaskins.bossbarvanish;

import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.title.Title;
import org.bukkit.entity.Player;
import sk.panhaskins.bossbarvanish.util.Colors;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;


public class Indicator {

    private final BossBarVanish plugin;
    private BossBar bossBar;
    private final Set<UUID> viewers = new HashSet<>();

    public Indicator(BossBarVanish plugin) {
        this.plugin = plugin;
    }

    public void create() {
        String message = cfg("Config.BossBarMessage");
        this.bossBar = message.isEmpty() ? null : BossBar.bossBar(
                Colors.translate(message),
                1.0f,
                color(cfg("Config.Color")),
                overlay(cfg("Config.Type")));
    }

    public void addPlayer(Player player) {
        showBar(player);
        sendScreen(player, "Vanished");
    }

    public void removePlayer(Player player) {
        hideBar(player);
        sendScreen(player, "UnVanished");
    }

    public boolean hasBar(Player player) {
        return this.viewers.contains(player.getUniqueId());
    }

    public void reloadBar() {
        List<Player> current = new ArrayList<>();
        for (UUID id : this.viewers) {
            Player p = this.plugin.getServer().getPlayer(id);
            if (p != null) current.add(p);
        }
        current.forEach(this::hideBar);
        create();
        current.forEach(this::showBar);
    }

    private void showBar(Player player) {
        if (this.bossBar != null) player.showBossBar(this.bossBar);
        this.viewers.add(player.getUniqueId());
    }

    private void hideBar(Player player) {
        if (this.bossBar != null) player.hideBossBar(this.bossBar);
        this.viewers.remove(player.getUniqueId());
    }

    private void sendScreen(Player player, String state) {
        String title = cfg("Config.Screen." + state + ".TitleMessage");
        String subtitle = cfg("Config.Screen." + state + ".SubtitleMessage");
        if (title.isEmpty() && subtitle.isEmpty()) return;
        Title.Times times = Title.Times.times(
                ticks("Config.Screen.FadeIn"),
                ticks("Config.Screen.Stay"),
                ticks("Config.Screen.FadeOut"));
        player.showTitle(Title.title(Colors.translate(title, player), Colors.translate(subtitle, player), times));
    }

    private static String cfg(String path) {
        return BossBarVanish.config.get().getString(path, "");
    }

    private static Duration ticks(String path) {
        return Duration.ofMillis(BossBarVanish.config.get().getInt(path) * 50L);
    }

    private static BossBar.Color color(String name) {
        BossBar.Color color = BossBar.Color.NAMES.value(name.toLowerCase(Locale.ROOT));
        if (color != null) return color;
        Logger.log(Logger.LogLevel.WARNING, "Unknown Color \"" + name + "\" in config.yml, using BLUE");
        return BossBar.Color.BLUE;
    }

    /** Maps the config's Bukkit BarStyle names onto Adventure overlays. */
    private static BossBar.Overlay overlay(String type) {
        return switch (type) {
            case "SEGMENTED_6" -> BossBar.Overlay.NOTCHED_6;
            case "SEGMENTED_10" -> BossBar.Overlay.NOTCHED_10;
            case "SEGMENTED_12" -> BossBar.Overlay.NOTCHED_12;
            case "SEGMENTED_20" -> BossBar.Overlay.NOTCHED_20;
            default -> BossBar.Overlay.PROGRESS;
        };
    }

}
