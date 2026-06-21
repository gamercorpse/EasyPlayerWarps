package com.gamercorpse.easyplayerwarps.commands;

import com.gamercorpse.easyplayerwarps.EasyPlayerWarps;
import com.gamercorpse.easyplayerwarps.utils.ColorUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class AdminCommand implements CommandExecutor, TabCompleter {

    private final EasyPlayerWarps plugin;

    public AdminCommand(EasyPlayerWarps plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("easyplayerwarps.admin")) {
            send(sender, "messages.no-permission");
            return true;
        }

        if (args.length == 0) {
            sendUsage(sender);
            return true;
        }

        String subCommand = args[0].toLowerCase();

        switch (subCommand) {
            case "reload" -> handleReload(sender);
            case "delete", "del", "remove" -> handleDelete(sender, args);
            default -> sendUsage(sender);
        }

        return true;
    }

    private void handleReload(CommandSender sender) {
        if (!sender.hasPermission("easyplayerwarps.admin.reload")) {
            send(sender, "messages.no-permission");
            return;
        }

        plugin.reloadPlugin();
        send(sender, "messages.reload");
    }

    private void handleDelete(CommandSender sender, String[] args) {
        if (!sender.hasPermission("easyplayerwarps.admin.delete")) {
            send(sender, "messages.no-permission");
            return;
        }

        if (args.length < 2) {
            sendRaw(sender, "&cUsage: /easyplayerwarps delete <name>");
            return;
        }

        String name = args[1];

        if (!plugin.getWarpManager().exists(name)) {
            send(sender, "messages.warp-not-found", "%warp%", name);
            return;
        }

        plugin.getWarpManager().deleteWarp(name);
        send(sender, "messages.warp-deleted", "%warp%", name);
    }

    private void sendUsage(CommandSender sender) {
        List<String> lines = getMessages().getStringList("messages.usage-admin");

        if (lines.isEmpty()) {
            sendRaw(sender, "&7/easyplayerwarps reload");
            return;
        }

        for (String line : lines) {
            sendRaw(sender, line);
        }
    }

    private void send(CommandSender sender, String path, String... replacements) {
        String message = getMessages().getString(path, "&cMissing message: " + path);

        for (int i = 0; i + 1 < replacements.length; i += 2) {
            message = message.replace(replacements[i], replacements[i + 1]);
        }

        sendRaw(sender, message);
    }

    private void sendRaw(CommandSender sender, String message) {
        String prefix = getMessages().getString("prefix", "");
        Component component = ColorUtil.color(prefix + message);
        sender.sendMessage(component);
    }

    private YamlConfiguration getMessages() {
        return YamlConfiguration.loadConfiguration(new File(plugin.getDataFolder(), "messages.yml"));
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            completions.add("reload");
            completions.add("delete");
            return filter(completions, args[0]);
        }

        if (args.length == 2 && args[0].equalsIgnoreCase("delete")) {
            completions.addAll(plugin.getWarpManager().getWarpNames());
            return filter(completions, args[1]);
        }

        return completions;
    }

    private List<String> filter(List<String> input, String token) {
        String lower = token.toLowerCase();
        List<String> output = new ArrayList<>();

        for (String value : input) {
            if (value.toLowerCase().startsWith(lower)) {
                output.add(value);
            }
        }

        return output;
    }
}