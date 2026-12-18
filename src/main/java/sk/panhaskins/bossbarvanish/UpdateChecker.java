package sk.panhaskins.bossbarvanish;

import org.bukkit.Bukkit;

import java.io.IOException;
import java.net.URI;
import java.net.URLConnection;
import java.util.Scanner;
import java.util.function.Consumer;

public class UpdateChecker {

    private static final int TIMEOUT_MILLIS = 5000;

    private final BossBarVanish plugin;
    private final int resourceID;

    public UpdateChecker(BossBarVanish plugin, int resourceID)
    {
        this.plugin = plugin;
        this.resourceID = resourceID;
    }
    public void getLatestVersion(Consumer<String> consumer) {
        Bukkit.getScheduler().runTaskAsynchronously(this.plugin, () ->
        {
            try {
                URLConnection connection = URI.create("https://api.spigotmc.org/legacy/update.php?resource=" + this.resourceID).toURL().openConnection();
                connection.setConnectTimeout(TIMEOUT_MILLIS);
                connection.setReadTimeout(TIMEOUT_MILLIS);
                try (Scanner scanner = new Scanner(connection.getInputStream())) {
                    if(scanner.hasNext())
                    {
                        consumer.accept(scanner.next());
                    }
                }
            } catch (IOException exception)
            {
                Logger.log(Logger.LogLevel.ERROR, "UPDATE CHECKER is broken, can´t find an update!\n" + exception.getMessage());
            }
        });
    }

    static boolean isNewer(String latest, String current) {
        String[] latestParts = latest.split("\\.");
        String[] currentParts = current.split("\\.");
        for (int i = 0; i < Math.max(latestParts.length, currentParts.length); i++) {
            int latestPart = i < latestParts.length ? number(latestParts[i]) : 0;
            int currentPart = i < currentParts.length ? number(currentParts[i]) : 0;
            if (latestPart != currentPart) return latestPart > currentPart;
        }
        return false;
    }

    private static int number(String part) {
        int end = 0;
        while (end < part.length() && part.charAt(end) >= '0' && part.charAt(end) <= '9') end++;
        if (end == 0) return 0;
        try {
            return Integer.parseInt(part, 0, end, 10);
        } catch (NumberFormatException exception) {
            return 0;
        }
    }
}
