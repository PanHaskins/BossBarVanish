package sk.panhaskins.bossbarvanish;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;
import sk.panhaskins.bossbarvanish.util.Colors;
import sk.panhaskins.bossbarvanish.vanishPlugins.PluginType;
import sk.panhaskins.bossbarvanish.util.Config;

import java.util.HashSet;
import java.util.Locale;


public final class BossBarVanish extends JavaPlugin implements Listener {

    private static final String SPIGOT_URL = "https://www.spigotmc.org/resources/bbv-boss-bar-for-vanish.101063/";

    public static Config config;
    public static Indicator indicator;

    public static HashSet <String> enabledSupportedPlugins = new HashSet<>();

    private volatile Component updateMessage;


    @Override
    public void onEnable() {
            // PLUGIN LOADING LOG
            //---------------------------------------------------------------------------------
            Logger.log(Logger.LogLevel.OUTLINE, "&b-------------------------------");
            Logger.log(Logger.LogLevel.OUTLINE, "&bBossBarVanish &fAddon");
            Logger.log(Logger.LogLevel.INFO, "Plugin loading...");

            config = new Config(this);
            indicator = new Indicator(this);

            this.getCommand("bbv").setExecutor(new Commands());
            this.getCommand("bbv").setTabCompleter(new TabComplete());

            for (PluginType pluginType : PluginType.values()) {
                pluginType.registerEvents(this);
            }


            if (config.get().getBoolean("Config.UpdateChecker", true)) {
                this.getServer().getPluginManager().registerEvents(this, this);
                new UpdateChecker(this, 101063).getLatestVersion(this::updateCheck);
            }

        if (enabledSupportedPlugins.size() != 1) {
            Logger.log(Logger.LogLevel.ERROR, "Plugin is not loaded!");

            Logger.log(Logger.LogLevel.OUTLINE, "");
            Logger.log(Logger.LogLevel.ERROR, "You must install one of the supported plugins");
            Logger.log(Logger.LogLevel.ERROR, "or you have more than 1 plugin on your server");
            Logger.log(Logger.LogLevel.ERROR, "that supports this plugin.");
            Logger.log(Logger.LogLevel.OUTLINE, "");
            Logger.log(Logger.LogLevel.OUTLINE, "&b-------------------------------");

            this.getServer().getPluginManager().disablePlugin(this);
            return;

        } else {
            Logger.log(Logger.LogLevel.SUCCESS, "Plugin is loaded!");

            enabledSupportedPlugins.forEach(plugin -> {
                if (!PluginType.valueOf(plugin.toUpperCase(Locale.ROOT)).getIsSupported()) {
                    Logger.log(Logger.LogLevel.WARNING, "The " + plugin + " plugin is no longer supported.");
                }
            });

            Logger.log(Logger.LogLevel.OUTLINE, "&b-------------------------------");
        }



        indicator.create();
    }
        //---------------------------------------------------------------------------------

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        if (this.updateMessage == null || !player.isOp()) return;
        player.sendMessage(this.updateMessage);
    }

    private void updateCheck(String version) {
        if (UpdateChecker.isNewer(version, this.getDescription().getVersion())) {
            this.updateMessage = Colors.translate("&eBossBarVanish &fhas a new version &a" + MiniMessage.miniMessage().escapeTags(version)
                    + " <click:open_url:'" + SPIGOT_URL + "'><aqua><u>Download</u></aqua></click>");
            Logger.log(Logger.LogLevel.OUTLINE, "");
            Logger.log(Logger.LogLevel.WARNING, "&eBossBarVanish &fAddon");
            Logger.log(Logger.LogLevel.WARNING, "&fYour plugin version is out of date.");
            Logger.log(Logger.LogLevel.WARNING, "&fI recommend updating it.");
            Logger.log(Logger.LogLevel.WARNING, SPIGOT_URL);
            Logger.log(Logger.LogLevel.OUTLINE, "");
        }
    }
}
