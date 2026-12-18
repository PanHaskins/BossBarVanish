package sk.panhaskins.bossbarvanish.vanishPlugins;

import net.achymake.simplevanish.SimpleVanish;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import sk.panhaskins.bossbarvanish.BossBarVanish;



public class SimpleVanishPlugin implements Listener {

    public SimpleVanishPlugin() {
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        Player player = e.getPlayer();
        boolean isVanished = SimpleVanish.getDatabase().isVanished(player);
        if(isVanished){
            BossBarVanish.indicator.addPlayer(player);
        }
    }

    @EventHandler
    public void onLeft(PlayerQuitEvent e) {
        Player player = e.getPlayer();
        boolean isVanished = SimpleVanish.getDatabase().isVanished(player);
        if(isVanished){
            if(BossBarVanish.indicator.hasBar(player)){
                BossBarVanish.indicator.removePlayer(player);
            }
        }
    }

    @EventHandler
    public void usedVanishCommand(PlayerCommandPreprocessEvent e) {
        Player player = e.getPlayer();

        if (e.getMessage().equalsIgnoreCase("/vanish")) {

                if (player.hasPermission("simplevanish.command.vanish")) {
                    boolean isNotVanished = SimpleVanish.getDatabase().isVanished(player);
                    if (!isNotVanished) {
                        BossBarVanish.indicator.addPlayer(player);
                    } else {
                        if (BossBarVanish.indicator.hasBar(player)) {
                            BossBarVanish.indicator.removePlayer(player);
                        }
                    }
                }
        }

        if(e.getMessage().regionMatches(true, 0, "/vanish ", 0, 8)){
            String[] args = e.getMessage().split(" ");

            if(args.length > 1){
                Player target = Bukkit.getPlayerExact(args[1]);
                if(target == null || target != player && target.hasPermission("simplevanish.command.vanish.exempt")) {
                    return;
                }

                if (player.hasPermission("simplevanish.command.vanish.others")) {
                    boolean isNotVanished = SimpleVanish.getDatabase().isVanished(target);
                    if (!isNotVanished) {
                        BossBarVanish.indicator.addPlayer(target);
                    } else {
                        if (BossBarVanish.indicator.hasBar(target)) {
                            BossBarVanish.indicator.removePlayer(target);
                        }
                    }
                }

            }
        }
    }

}

