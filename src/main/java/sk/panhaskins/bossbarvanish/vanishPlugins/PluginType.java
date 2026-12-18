package sk.panhaskins.bossbarvanish.vanishPlugins;

import org.bukkit.Bukkit;
import org.bukkit.event.Listener;
import sk.panhaskins.bossbarvanish.BossBarVanish;
import sk.panhaskins.bossbarvanish.Logger;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;

public enum PluginType {

    PREMIUMVANISH("PremiumVanish", "PSVanishPlugins", true),
    SUPERVANISH("SuperVanish", "PSVanishPlugins", true),
    VELOCITYVANISH("VelocityVanish", "VelocityVanishPlugin", false),
    ADVANCEDVANISH("AdvancedVanish","AdvancedVanishPlugin", true),
    SIMPLEVANISH("SimpleVanish", "SimpleVanishPlugin", true),
    SAYANVANISH("SayanVanish", "SayanVanishPlugin", true);

    private final String name;
    private final String className;
    private final boolean isSupported;

    PluginType(String name, String className, boolean isSupported) {
        this.name = name;
        this.className = className;
        this.isSupported = isSupported;
    }

    public boolean getIsSupported() {
        return this.isSupported;
    }

    public void registerEvents(BossBarVanish plugin) {
        if (Bukkit.getPluginManager().getPlugin(this.name) != null) {
            Logger.log(Logger.LogLevel.INFO, this.name + ": &ais found");
            BossBarVanish.enabledSupportedPlugins.add(this.name);
            String classPath = PluginType.class.getPackageName() + "." + this.className;
            try {
                Class<?> listenerClass = Class.forName(classPath);
                Constructor<?> constructor = listenerClass.getDeclaredConstructor();
                Object instance = constructor.newInstance();

                if (instance instanceof Listener) {
                    plugin.getServer().getPluginManager().registerEvents((Listener) instance, plugin);
                }
            } catch (ClassNotFoundException | NoSuchMethodException | IllegalAccessException | InstantiationException |
                     InvocationTargetException error) {
                Logger.log(Logger.LogLevel.ERROR, error.getMessage());
            }
        } else {
            Logger.log(Logger.LogLevel.INFO, this.name + ": &cnot found");
        }
    }
}