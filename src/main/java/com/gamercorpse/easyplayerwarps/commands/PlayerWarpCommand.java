package com.gamercorpse.easyplayerwarps.commands;

import com.gamercorpse.easyplayerwarps.EasyPlayerWarps;
import com.gamercorpse.easyplayerwarps.gui.PlayerWarpGui;
import com.gamercorpse.easyplayerwarps.managers.WarpManager;
import com.gamercorpse.easyplayerwarps.models.PlayerWarp;
import com.gamercorpse.easyplayerwarps.utils.ColorUtil;
import com.gamercorpse.easyplayerwarps.utils.FoliaUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PlayerWarpCommand implements CommandExecutor, TabCompleter {

    private final EasyPlayerWarps plugin;

    public PlayerWarpCommand(EasyPlayerWarps plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("easyplayerwarps.use")) {
            send(sender, "messages.no-permission");
            return true;
        }

        if (args.length == 0) {
            if (!(sender instanceof Player player)) {
                send(sender, "messages.player-only");
                return true;
            }

            PlayerWarpGui.openMainMenu(plugin, player);
            return true;
        }

        String subCommand = args[0].toLowerCase();

        switch (subCommand) {
            case "set" -> handleSet(sender, args);
            case "delete", "del", "remove" -> handleDelete(sender, args);
            case "tp", "teleport", "go", "warp" -> handleTeleport(sender, args);
            case "list" -> handleList(sender);
            default -> sendUsage(sender);
        }

        return true;
    }

    private void handleSet(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            send(sender, "messages.player-only");
            return;
        }

        if (!player.hasPermission("easyplayerwarps.set")) {
            send(player, "messages.no-permission");
            return;
        }

        if (args.length < 2) {
            sendRaw(player, "&cUsage: /pwarp set <name>");
            return;
        }

        String name = args[1];
        WarpManager.SetResult result = plugin.getWarpManager().setWarp(player, name);

        switch (result) {
            case SUCCESS -> send(player, "messages.warp-set", "%warp%", name);
            case INVALID_NAME -> send(player, "messages.invalid-name");
            case NAME_TOO_LONG -> send(player, "messages.name-too-long", "%max%", String.valueOf(plugin.getWarpManager().getMaxNameLength()));
            case LIMIT_REACHED -> send(player, "messages.warp-limit-reached", "%limit%", String.valueOf(plugin.getWarpManager().getWarpLimit(player)));
            case NAME_TAKEN -> sendRaw(player, "&cThat player warp name is already taken.");
        }
    }

    private void handleDelete(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            send(sender, "messages.player-only");
            return;
        }

        if (!player.hasPermission("easyplayerwarps.delete")) {
            send(player, "messages.no-permission");
            return;
        }

        if (args.length < 2) {
            sendRaw(player, "&cUsage: /pwarp delete <name>");
            return;
        }

        String name = args[1];
        PlayerWarp warp = plugin.getWarpManager().getWarp(name);

        if (warp == null) {
            send(player, "messages.warp-not-found", "%warp%", name);
            return;
        }

        if (!warp.getOwnerUuid().equals(player.getUniqueId())) {
            send(player, "messages.not-your-warp");
            return;
        }

        plugin.getWarpManager().deleteWarp(name);
        send(player, "messages.warp-deleted", "%warp%", name);
    }

    private void handleTeleport(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            send(sender, "messages.player-only");
            return;
        }

        if (!player.hasPermission("easyplayerwarps.teleport")) {
            send(player, "messages.no-permission");
            return;
        }

        if (args.length < 2) {
            sendRaw(player, "&cUsage: /pwarp tp <name>");
            return;
        }

        String name = args[1];
        PlayerWarp warp = plugin.getWarpManager().getWarp(name);

        if (warp == null) {
            send(player, "messages.warp-not-found", "%warp%", name);
            return;
        }

        Location location = warp.toLocation();

        if (location == null) {
            send(player, "messages.teleport-failed");
            return;
        }

        send(player, "messages.teleporting", "%warp%", warp.getName());

        FoliaUtil.teleport(
                player,
                location,
                () -> {
                },
                () -> FoliaUtil.runGlobal(plugin, () -> send(player, "messages.teleport-failed"))
        );
    }

    private void handleList(CommandSender sender) {
        if (!sender.hasPermission("easyplayerwarps.list")) {
            send(sender, "messages.no-permission");
            return;
        }

        List<String> names = plugin.getWarpManager().getWarpNames();

        if (names.isEmpty()) {
            send(sender, "messages.no-warps");
            return;
        }

        Collections.sort(names);
        send(sender, "messages.warp-list-header", "%warps%", String.join("&7, &f", names));
    }

    private void sendUsage(CommandSender sender) {
        YamlConfiguration messages = getMessages();
        List<String> lines = messages.getStringList("messages.usage-player");

        if (lines.isEmpty()) {
            sendRaw(sender, "&7/pwarp set <name>");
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
            completions.add("set");
            completions.add("delete");
            completions.add("tp");
            completions.add("list");
            return filter(completions, args[0]);
        }

        if (args.length == 2) {
            String sub = args[0].toLowerCase();

            if (sub.equals("delete") || sub.equals("del") || sub.equals("remove") || sub.equals("tp") || sub.equals("teleport") || sub.equals("go") || sub.equals("warp")) {
                completions.addAll(plugin.getWarpManager().getWarpNames());
            }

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