package com.gamercorpse.easyplayerwarps.managers;

import com.gamercorpse.easyplayerwarps.EasyPlayerWarps;
import com.gamercorpse.easyplayerwarps.models.PlayerWarp;
import com.gamercorpse.easyplayerwarps.storage.MySqlWarpStorage;
import com.gamercorpse.easyplayerwarps.storage.WarpStorage;
import com.gamercorpse.easyplayerwarps.storage.YamlWarpStorage;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.permissions.PermissionAttachmentInfo;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import java.util.regex.Pattern;

public class WarpManager {

    private static final Pattern VALID_NAME_PATTERN = Pattern.compile("^[A-Za-z0-9_-]+$");
    private static final String LIMIT_PERMISSION_PREFIX = "easyplayerwarps.warps.amount.";

    private final EasyPlayerWarps plugin;
    private final Map<String, PlayerWarp> warps;

    private WarpStorage storage;

    public WarpManager(EasyPlayerWarps plugin) {
        this.plugin = plugin;
        this.warps = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
    }

    public void load() {
        this.warps.clear();

        String storageType = plugin.getConfig().getString("storage.type", "yaml").toLowerCase(Locale.ROOT);

        if (storageType.equals("mysql")) {
            this.storage = new MySqlWarpStorage(plugin);
            plugin.getLogger().info("Using MySQL storage.");
        } else {
            this.storage = new YamlWarpStorage(plugin);
            plugin.getLogger().info("Using YAML storage.");
        }

        this.warps.putAll(storage.loadWarps());
    }

    public void save() {
        if (storage != null) {
            storage.saveAll(warps.values());
        }
    }

    public void close() {
        save();

        if (storage != null) {
            storage.close();
        }
    }

    public boolean isValidName(String name) {
        return name != null && VALID_NAME_PATTERN.matcher(name).matches();
    }

    public boolean isNameTooLong(String name) {
        int maxLength = plugin.getConfig().getInt("settings.max-warp-name-length", 24);
        return name != null && name.length() > maxLength;
    }

    public int getMaxNameLength() {
        return plugin.getConfig().getInt("settings.max-warp-name-length", 24);
    }

    public boolean exists(String name) {
        return warps.containsKey(normalizeName(name));
    }

    public PlayerWarp getWarp(String name) {
        return warps.get(normalizeName(name));
    }

    public Collection<PlayerWarp> getWarps() {
        return Collections.unmodifiableCollection(warps.values());
    }

    public List<String> getWarpNames() {
        return new ArrayList<>(warps.keySet());
    }

    public int getOwnedWarpCount(UUID uuid) {
        int count = 0;

        for (PlayerWarp warp : warps.values()) {
            if (warp.getOwnerUuid().equals(uuid)) {
                count++;
            }
        }

        return count;
    }

    public int getWarpLimit(Player player) {
        int highest = plugin.getConfig().getInt("settings.default-warp-limit", 0);

        for (PermissionAttachmentInfo permission : player.getEffectivePermissions()) {
            if (!permission.getValue()) {
                continue;
            }

            String permissionName = permission.getPermission().toLowerCase(Locale.ROOT);

            if (!permissionName.startsWith(LIMIT_PERMISSION_PREFIX)) {
                continue;
            }

            String amountString = permissionName.substring(LIMIT_PERMISSION_PREFIX.length());

            try {
                int amount = Integer.parseInt(amountString);

                if (amount > highest) {
                    highest = amount;
                }
            } catch (NumberFormatException ignored) {
            }
        }

        return highest;
    }

    public SetResult setWarp(Player player, String name) {
        if (!isValidName(name)) {
            return SetResult.INVALID_NAME;
        }

        if (isNameTooLong(name)) {
            return SetResult.NAME_TOO_LONG;
        }

        String normalized = normalizeName(name);
        boolean exists = warps.containsKey(normalized);
        boolean overwrite = plugin.getConfig().getBoolean("settings.allow-overwrite-own-warps", true);

        if (exists) {
            PlayerWarp existing = warps.get(normalized);

            if (!existing.getOwnerUuid().equals(player.getUniqueId())) {
                return SetResult.NAME_TAKEN;
            }

            if (!overwrite) {
                return SetResult.NAME_TAKEN;
            }
        }

        int limit = getWarpLimit(player);
        int owned = getOwnedWarpCount(player.getUniqueId());

        if (!exists && owned >= limit) {
            return SetResult.LIMIT_REACHED;
        }

        Location location = player.getLocation();

        PlayerWarp warp = new PlayerWarp(
                name,
                player.getUniqueId(),
                player.getName(),
                location.getWorld().getName(),
                location.getX(),
                location.getY(),
                location.getZ(),
                location.getYaw(),
                location.getPitch()
        );

        warps.put(normalized, warp);

        if (storage != null) {
            storage.saveWarp(warp);
        }

        return SetResult.SUCCESS;
    }

    public boolean deleteWarp(String name) {
        PlayerWarp removed = warps.remove(normalizeName(name));

        if (removed != null) {
            if (storage != null) {
                storage.deleteWarp(name);
            }

            return true;
        }

        return false;
    }

    private String normalizeName(String name) {
        if (name == null) {
            return "";
        }

        return name.toLowerCase(Locale.ROOT);
    }

    public enum SetResult {
        SUCCESS,
        INVALID_NAME,
        NAME_TOO_LONG,
        LIMIT_REACHED,
        NAME_TAKEN
    }
}