package net.aquiles.autostep;

import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.bukkit.WorldGuardPlugin;
import com.sk89q.worldguard.protection.flags.StateFlag;
import com.sk89q.worldguard.protection.flags.registry.FlagConflictException;
import com.sk89q.worldguard.protection.flags.registry.FlagRegistry;
import com.sk89q.worldguard.protection.regions.RegionContainer;
import com.sk89q.worldguard.protection.regions.RegionQuery;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

public class AutoStep extends JavaPlugin {

    private StateFlag autoStepFlag;
    private NamespacedKey pdcKey;
    private boolean hasWorldGuard = false;

    @Override
    public void onLoad() {
        if (getServer().getPluginManager().getPlugin("WorldGuard") != null) {
            hasWorldGuard = true;
            FlagRegistry registry = WorldGuard.getInstance().getFlagRegistry();
            try {
                StateFlag flag = new StateFlag("autostep", true);
                registry.register(flag);
                autoStepFlag = flag;
                getLogger().info("WorldGuard flag 'autostep' registered.");
            } catch (FlagConflictException e) {
                autoStepFlag = (StateFlag) registry.get("autostep");
            }
        }
    }

    @Override
    public void onEnable() {
        saveDefaultConfig();
        pdcKey = new NamespacedKey(this, "autostep_enabled");

        AutoStepCommand comando = new AutoStepCommand(this);
        getCommand("autostep").setExecutor(comando);
        getCommand("autostep").setTabCompleter(comando);

        getServer().getPluginManager().registerEvents(new AutoStepListener(this), this);
        getLogger().info("AutoStep has been successfully activated.");
    }
    public boolean quiereAutoStep(Player p) {
        Byte valor = p.getPersistentDataContainer().get(pdcKey, PersistentDataType.BYTE);
        if (valor == null) {
            return getConfig().getBoolean("settings.enable_on_join", false);
        }
        return valor == (byte) 1;
    }

    public void setQuiereAutoStep(Player p, boolean quiere) {
        p.getPersistentDataContainer().set(pdcKey, PersistentDataType.BYTE, (byte) (quiere ? 1 : 0));
        actualizarPaso(p);
    }

    public void actualizarPaso(Player p) {
        Attribute stepAttribute = getStepHeightAttribute();
        if (stepAttribute == null) return;
        AttributeInstance attr = p.getAttribute(stepAttribute);
        if (attr == null) return;

        double activeHeight = getConfig().getDouble("settings.step_height_active", 1.25);
        double vanillaHeight = getConfig().getDouble("settings.step_height_vanilla", 0.6);

        boolean quiere = quiereAutoStep(p);

        boolean isSneaking = p.isSneaking();

        boolean wgAllowed = true;
        boolean useWorldGuard = getConfig().getBoolean("settings.use_worldguard", true);

        if (useWorldGuard && hasWorldGuard && autoStepFlag != null) {
            RegionContainer container = WorldGuard.getInstance().getPlatform().getRegionContainer();
            RegionQuery query = container.createQuery();
            wgAllowed = query.testState(BukkitAdapter.adapt(p.getLocation()), WorldGuardPlugin.inst().wrapPlayer(p), autoStepFlag);
        }

        if (quiere && !isSneaking && wgAllowed) {
            attr.setBaseValue(activeHeight);
        } else {
            attr.setBaseValue(vanillaHeight);
        }
    }

    @SuppressWarnings({"deprecation", "removal"})
    private Attribute getStepHeightAttribute() {
        try { return Attribute.valueOf("STEP_HEIGHT"); }
        catch (IllegalArgumentException e1) {
            try { return Attribute.valueOf("GENERIC_STEP_HEIGHT"); }
            catch (IllegalArgumentException e2) { return null; }
        }
    }
}