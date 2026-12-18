package sk.panhaskins.bossbarvanish.vanishPlugins;

import me.quantiom.advancedvanish.event.PlayerUnVanishEvent;
import me.quantiom.advancedvanish.event.PlayerVanishEvent;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import sk.panhaskins.bossbarvanish.BossBarVanish;

public class AdvancedVanishPlugin implements Listener {


    public AdvancedVanishPlugin() {
    }

    @EventHandler
    public void onVanish(PlayerVanishEvent e) {
        Player player = e.getPlayer();
        BossBarVanish.indicator.addPlayer(player);
    }

    @EventHandler
    public void offVanish(PlayerUnVanishEvent e) {
        Player player = e.getPlayer();
        if (BossBarVanish.indicator.hasBar(player)) {
            BossBarVanish.indicator.removePlayer(player);
        }
    }
}
