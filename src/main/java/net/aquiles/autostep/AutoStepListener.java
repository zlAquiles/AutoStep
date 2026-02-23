package net.aquiles.autostep;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;

public class AutoStepListener implements Listener {

    private final AutoStep plugin;

    public AutoStepListener(AutoStep plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void alEntrar(PlayerJoinEvent e) {
        plugin.actualizarPaso(e.getPlayer());
    }

    @EventHandler
    public void alAgacharse(PlayerToggleSneakEvent e) {
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            plugin.actualizarPaso(e.getPlayer());
        }, 1L);
    }

    @EventHandler
    public void alMoverse(PlayerMoveEvent e) {
        Location from = e.getFrom();
        Location to = e.getTo();

        if (to != null && (from.getBlockX() != to.getBlockX() || from.getBlockY() != to.getBlockY() || from.getBlockZ() != to.getBlockZ())) {
            Player p = e.getPlayer();

            if (plugin.quiereAutoStep(p)) {
                plugin.actualizarPaso(p);
            }
        }
    }
}