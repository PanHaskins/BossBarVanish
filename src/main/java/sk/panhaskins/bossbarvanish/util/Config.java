package sk.panhaskins.bossbarvanish.util;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import sk.panhaskins.bossbarvanish.BossBarVanish;

import java.io.File;

public class Config {

    private final BossBarVanish plugin;
    private FileConfiguration customFile;
    private File file;
    String fileName = "config.yml";


    public Config(BossBarVanish plugin) {
        this.plugin = plugin;

        reloadFiles();
    }

    public void reloadFiles() {
        if (this.file == null)
            this.file = new File(this.plugin.getDataFolder(), this.fileName);
        if (!this.file.exists()) {
            this.plugin.saveResource(this.fileName, false);
        }
        this.customFile = YamlConfiguration.loadConfiguration(this.file);

    }

    public FileConfiguration get() {
        if (this.customFile == null)
            reloadFiles();

        return this.customFile;
    }
}
