package com.gamercorpse.easyplayerwarps.storage;

import com.gamercorpse.easyplayerwarps.EasyPlayerWarps;
import com.gamercorpse.easyplayerwarps.models.PlayerWarp;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.Collection;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

public class YamlWarpStorage implements WarpStorage {

    private final EasyPlayerWarps plugin;
    private final File file;

    public YamlWarpStorage(EasyPlayerWarps plugin) {
        this.plugin = plugin;

        String fileName = plugin.getConfig().getString("storage.yaml.file", "warps.yml");
        this.file = new File(plugin.getDataFolder(), fileName);

        if (!file.exists()) {
            try {
                plugin.getDataFolder().mkdirs();
                file.createNewFile();
            } catch (IOException exception) {
                plugin.getLogger().severe("Could not create " + fileName + ".");
                exception.printStackTrace();
            }
        }
    }

    @Override
    public Map<String, PlayerWarp> loadWarps() {
        Map<String, PlayerWarp> warps = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        YamlConfiguration config = YamlConfiguration.loadConfiguration(file);

        ConfigurationSection section = config.getConfigurationSection("warps");

        if (section == null) {
            return warps;
        }

        for (String key : section.getKeys(false)) {
            String path = "warps." + key;

            try {
                String name = config.getString(path + ".name", key);
                UUID ownerUuid = UUID.fromString(config.getString(path + ".owner-uuid"));
                String ownerName = config.getString(path + ".owner-name", "Unknown");
                String world = config.getString(path + ".world");

                double x = config.getDouble(path + ".x");
                double y = config.getDouble(path + ".y");
                double z = config.getDouble(path + ".z");
                float yaw = (float) config.getDouble(path + ".yaw");
                float pitch = (float) config.getDouble(path + ".pitch");

                PlayerWarp warp = new PlayerWarp(name, ownerUuid, ownerName, world, x, y, z, yaw, pitch);
                warps.put(normalizeName(name), warp);
            } catch (Exception exception) {
                plugin.getLogger().warning("Failed to load player warp: " + key);
            }
        }

        return warps;
    }

    @Override
    public void saveAll(Collection<PlayerWarp> warps) {
        YamlConfiguration saveConfig = new YamlConfiguration();

        for (PlayerWarp warp : warps) {
            String path = "warps." + normalizeName(warp.getName());

            saveConfig.set(path + ".name", warp.getName());
            saveConfig.set(path + ".owner-uuid", warp.getOwnerUuid().toString());
            saveConfig.set(path + ".owner-name", warp.getOwnerName());
            saveConfig.set(path + ".world", warp.getWorldName());
            saveConfig.set(path + ".x", warp.getX());
            saveConfig.set(path + ".y", warp.getY());
            saveConfig.set(path + ".z", warp.getZ());
            saveConfig.set(path + ".yaw", warp.getYaw());
            saveConfig.set(path + ".pitch", warp.getPitch());
        }

        try {
            saveConfig.save(file);
        } catch (IOException exception) {
            plugin.getLogger().severe("Could not save player warps.");
            exception.printStackTrace();
        }
    }

    @Override
    public void saveWarp(PlayerWarp warp) {
        Map<String, PlayerWarp> warps = loadWarps();
        warps.put(normalizeName(warp.getName()), warp);
        saveAll(warps.values());
    }

    @Override
    public void deleteWarp(String warpName) {
        Map<String, PlayerWarp> warps = loadWarps();
        warps.remove(normalizeName(warpName));
        saveAll(warps.values());
    }

    @Override
    public void close() {
        saveAll(loadWarps().values());
    }

    private String normalizeName(String name) {
        if (name == null) {
            return "";
        }

        return name.toLowerCase(Locale.ROOT);
    }
}