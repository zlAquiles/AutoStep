package net.aquiles.autostep;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class AutoStepCommand implements CommandExecutor, TabCompleter {

    private final AutoStep plugin;

    public AutoStepCommand(AutoStep plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        String prefix = plugin.getConfig().getString("messages.prefix", "&8[&eAutoStep&8] ");

        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("autostep.admin")) {
                String msg = plugin.getConfig().getString("messages.no_permission", "&cNo permission.");
                sender.sendMessage(ChatColor.translateAlternateColorCodes('&', prefix + msg));
                return true;
            }
            plugin.reloadConfig();
            String msg = plugin.getConfig().getString("messages.reloaded", "&aConfiguration successfully reloaded.");
            sender.sendMessage(ChatColor.translateAlternateColorCodes('&', prefix + msg));
            return true;
        }

        Player target;

        if (args.length == 1) {
            if (!sender.hasPermission("autostep.admin")) {
                String msg = plugin.getConfig().getString("messages.no_permission", "&cNo permission.");
                sender.sendMessage(ChatColor.translateAlternateColorCodes('&', prefix + msg));
                return true;
            }
            target = Bukkit.getPlayer(args[0]);
            if (target == null) {
                String msg = plugin.getConfig().getString("messages.player_not_found", "&cPlayer not found or offline.");
                sender.sendMessage(ChatColor.translateAlternateColorCodes('&', prefix + msg));
                return true;
            }
        } else {
            if (!(sender instanceof Player)) {
                String msg = plugin.getConfig().getString("messages.only_players", "&cOnly players.");
                sender.sendMessage(ChatColor.translateAlternateColorCodes('&', msg));
                return true;
            }
            target = (Player) sender;
            if (!target.hasPermission("autostep.use")) {
                String msg = plugin.getConfig().getString("messages.no_permission", "&cNo permission.");
                target.sendMessage(ChatColor.translateAlternateColorCodes('&', prefix + msg));
                return true;
            }
        }

        boolean currentState = plugin.quiereAutoStep(target);
        plugin.setQuiereAutoStep(target, !currentState);

        if (!currentState) {
            String enabledMsg = plugin.getConfig().getString("messages.enabled", "&aSmooth step enabled!");
            target.sendMessage(ChatColor.translateAlternateColorCodes('&', prefix + enabledMsg));

            if (!sender.equals(target)) {
                String enabledOther = plugin.getConfig().getString("messages.enabled_other", "&aEnabled for %player%.").replace("%player%", target.getName());
                sender.sendMessage(ChatColor.translateAlternateColorCodes('&', prefix + enabledOther));
            }
        } else {
            String disabledMsg = plugin.getConfig().getString("messages.disabled", "&cSmooth step disabled!");
            target.sendMessage(ChatColor.translateAlternateColorCodes('&', prefix + disabledMsg));

            if (!sender.equals(target)) {
                String disabledOther = plugin.getConfig().getString("messages.disabled_other", "&cDisabled for %player%.").replace("%player%", target.getName());
                sender.sendMessage(ChatColor.translateAlternateColorCodes('&', prefix + disabledOther));
            }
        }

        return true;
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        List<String> completions = new ArrayList<>();
        if (args.length == 1 && sender.hasPermission("autostep.admin")) {
            completions.add("reload");
            for (Player p : Bukkit.getOnlinePlayers()) completions.add(p.getName());
        }

        List<String> result = new ArrayList<>();
        for (String c : completions) {
            if (c.toLowerCase().startsWith(args[0].toLowerCase())) result.add(c);
        }
        return result;
    }
}