package sk.panhaskins.bossbarvanish.vanishPlugins;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import sk.panhaskins.bossbarvanish.BossBarVanish;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;



public class SimpleVanishPlugin implements Listener {

    private static final MethodHandle GET_DATABASE;
    private static final MethodHandle IS_VANISHED;

    static {
        try {
            Class<?> database = Class.forName("net.achymake.simplevanish.files.Database");
            GET_DATABASE = MethodHandles.publicLookup().findStatic(Class.forName("net.achymake.simplevanish.SimpleVanish"), "getDatabase", MethodType.methodType(database));
            IS_VANISHED = MethodHandles.publicLookup().findVirtual(database, "isVanished", MethodType.methodType(boolean.class, OfflinePlayer.class));
        } catch (ReflectiveOperationException exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    public SimpleVanishPlugin() {
    }

    private static boolean isVanished(Player player) {
        try {
            return (boolean) IS_VANISHED.invoke(GET_DATABASE.invoke(), player);
        } catch (Throwable throwable) {
            throw new IllegalStateException("SimpleVanish isVanished call failed", throwable);
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        Player player = e.getPlayer();
        boolean isVanished = isVanished(player);
        if(isVanished){
            BossBarVanish.indicator.addPlayer(player);
        }
    }

    @EventHandler
    public void onLeft(PlayerQuitEvent e) {
        Player player = e.getPlayer();
        boolean isVanished = isVanished(player);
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
                    boolean isNotVanished = isVanished(player);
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
                    boolean isNotVanished = isVanished(target);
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

