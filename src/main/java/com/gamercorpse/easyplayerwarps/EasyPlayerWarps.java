package com.gamercorpse.easyplayerwarps;

import com.gamercorpse.easyplayerwarps.commands.AdminCommand;
import com.gamercorpse.easyplayerwarps.commands.PlayerWarpCommand;
import com.gamercorpse.easyplayerwarps.listeners.PlayerWarpGuiListener;
import com.gamercorpse.easyplayerwarps.listeners.PlayerWarpListener;
import com.gamercorpse.easyplayerwarps.managers.WarpManager;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;

public final class EasyPlayerWarps extends JavaPlugin {

    private static EasyPlayerWarps instance;

    private WarpManager warpManager;
    private File messagesFile;

    @Override
    public void onEnable() {
        instance = this;

        saveDefaultConfig();
        saveResourceIfMissing("messages.yml");

        this.messagesFile = new File(getDataFolder(), "messages.yml");
        this.warpManager = new WarpManager(this);
        this.warpManager.load();

        registerCommands();

        getServer().getPluginManager().registerEvents(new PlayerWarpListener(this), this);
        getServer().getPluginManager().registerEvents(new PlayerWarpGuiListener(this), this);

        getLogger().info("EasyPlayerWarps enabled.");
    }

    @Override
    public void onDisable() {
        if (warpManager != null) {
            warpManager.close();
        }

        getLogger().info("EasyPlayerWarps disabled.");
    }

    public static EasyPlayerWarps getInstance() {
        return instance;
    }

    public WarpManager getWarpManager() {
        return warpManager;
    }

    public File getMessagesFile() {
        return messagesFile;
    }

    public void reloadPlugin() {
        reloadConfig();

        if (warpManager != null) {
            warpManager.close();
        }

        this.warpManager = new WarpManager(this);
        this.warpManager.load();
    }

    private void registerCommands() {
        PlayerWarpCommand playerWarpCommand = new PlayerWarpCommand(this);
        PluginCommand pwarp = getCommand("pwarp");

        if (pwarp != null) {
            pwarp.setExecutor(playerWarpCommand);
            pwarp.setTabCompleter(playerWarpCommand);
        }

        AdminCommand adminCommand = new AdminCommand(this);
        PluginCommand easyPlayerWarps = getCommand("easyplayerwarps");

        if (easyPlayerWarps != null) {
            easyPlayerWarps.setExecutor(adminCommand);
            easyPlayerWarps.setTabCompleter(adminCommand);
        }
    }

    private void saveResourceIfMissing(String resourceName) {
        File file = new File(getDataFolder(), resourceName);

        if (!file.exists()) {
            saveResource(resourceName, false);
        }
    }

    public String getPrefix() {
        return getMessageRaw("prefix", "<gradient:#00ff99:#00ccff>Easy Player Warps</gradient> &8» ");
    }

    public String getMessageRaw(String path, String fallback) {
        File file = new File(getDataFolder(), "messages.yml");

        if (!file.exists()) {
            saveResourceIfMissing("messages.yml");
        }

        org.bukkit.configuration.file.FileConfiguration config =
                org.bukkit.configuration.file.YamlConfiguration.loadConfiguration(file);

        return config.getString(path, fallback);
    }
}