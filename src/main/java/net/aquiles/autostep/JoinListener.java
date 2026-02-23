package net.aquiles.autostep;

import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class JoinListener implements Listener {

    private final AutoStep plugin;

    public JoinListener(AutoStep plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        if (!plugin.getConfig().getBoolean("settings.enable_on_join", false)) {
            return;
        }

        Player player = event.getPlayer();

        if (player.hasPermission("autostep.use")) {
            Attribute stepAttribute = getStepHeightAttribute();
            if (stepAttribute != null) {
                AttributeInstance attributeInstance = player.getAttribute(stepAttribute);
                if (attributeInstance != null) {
                    double activeHeight = plugin.getConfig().getDouble("settings.step_height_active", 1.25);
                    attributeInstance.setBaseValue(activeHeight);
                }
            }
        }
    }

    @SuppressWarnings({"deprecation", "removal"})
    private Attribute getStepHeightAttribute() {
        try {
            return Attribute.valueOf("STEP_HEIGHT");
        } catch (IllegalArgumentException e1) {
            try {
                return Attribute.valueOf("GENERIC_STEP_HEIGHT");
            } catch (IllegalArgumentException e2) {
                return null;
            }
        }
    }
}