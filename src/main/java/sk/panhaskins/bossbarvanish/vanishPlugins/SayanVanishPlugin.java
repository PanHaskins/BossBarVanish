package sk.panhaskins.bossbarvanish.vanishPlugins;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.sayandev.sayanvanish.bukkit.api.event.BukkitUserUnVanishEvent;
import org.sayandev.sayanvanish.bukkit.api.event.BukkitUserVanishEvent;
import sk.panhaskins.bossbarvanish.BossBarVanish;

public class SayanVanishPlugin implements Listener {

    public SayanVanishPlugin() {
    }

    @EventHandler
    public void offVanish(BukkitUserUnVanishEvent e){
        Player player = e.getUser().player();
        assert player != null;
        if (BossBarVanish.indicator.hasBar(player)) {
            BossBarVanish.indicator.removePlayer(player);
        }
    }

    @EventHandler
    public void onVanish(BukkitUserVanishEvent e){
        Player player = e.getUser().player();
        BossBarVanish.indicator.addPlayer(player);
    }
}
