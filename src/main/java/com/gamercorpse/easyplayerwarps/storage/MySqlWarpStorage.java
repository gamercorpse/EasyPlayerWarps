package com.gamercorpse.easyplayerwarps.storage;

import com.gamercorpse.easyplayerwarps.EasyPlayerWarps;
import com.gamercorpse.easyplayerwarps.models.PlayerWarp;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Collection;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.TreeMap;
import java.util.UUID;

public class MySqlWarpStorage implements WarpStorage {

    private final EasyPlayerWarps plugin;
    private final String jdbcUrl;
    private final Properties properties;
    private final String table;

    public MySqlWarpStorage(EasyPlayerWarps plugin) {
        this.plugin = plugin;

        String host = plugin.getConfig().getString("storage.mysql.host", "localhost");
        int port = plugin.getConfig().getInt("storage.mysql.port", 3306);
        String database = plugin.getConfig().getString("storage.mysql.database", "easyplayerwarps");
        String username = plugin.getConfig().getString("storage.mysql.username", "root");
        String password = plugin.getConfig().getString("storage.mysql.password", "password");
        boolean useSsl = plugin.getConfig().getBoolean("storage.mysql.use-ssl", false);

        String configuredTable = plugin.getConfig().getString("storage.mysql.table", "player_warps");
        this.table = sanitizeTableName(configuredTable);

        this.jdbcUrl = "jdbc:mysql://" + host + ":" + port + "/" + database
                + "?useSSL=" + useSsl
                + "&allowPublicKeyRetrieval=true"
                + "&characterEncoding=utf8"
                + "&useUnicode=true"
                + "&serverTimezone=UTC";

        this.properties = new Properties();
        this.properties.setProperty("user", username);
        this.properties.setProperty("password", password);

        initialize();
    }

    @Override
    public Map<String, PlayerWarp> loadWarps() {
        Map<String, PlayerWarp> warps = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

        String sql = "SELECT name, owner_uuid, owner_name, world_name, x, y, z, yaw, pitch FROM " + table;

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                String name = resultSet.getString("name");
                UUID ownerUuid = UUID.fromString(resultSet.getString("owner_uuid"));
                String ownerName = resultSet.getString("owner_name");
                String worldName = resultSet.getString("world_name");

                double x = resultSet.getDouble("x");
                double y = resultSet.getDouble("y");
                double z = resultSet.getDouble("z");
                float yaw = resultSet.getFloat("yaw");
                float pitch = resultSet.getFloat("pitch");

                PlayerWarp warp = new PlayerWarp(name, ownerUuid, ownerName, worldName, x, y, z, yaw, pitch);
                warps.put(normalizeName(name), warp);
            }
        } catch (Exception exception) {
            plugin.getLogger().severe("Could not load player warps from MySQL.");
            exception.printStackTrace();
        }

        return warps;
    }

    @Override
    public void saveAll(Collection<PlayerWarp> warps) {
        String deleteSql = "DELETE FROM " + table;

        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {

            statement.executeUpdate(deleteSql);

            for (PlayerWarp warp : warps) {
                saveWarp(connection, warp);
            }
        } catch (Exception exception) {
            plugin.getLogger().severe("Could not save player warps to MySQL.");
            exception.printStackTrace();
        }
    }

    @Override
    public void saveWarp(PlayerWarp warp) {
        try (Connection connection = getConnection()) {
            saveWarp(connection, warp);
        } catch (Exception exception) {
            plugin.getLogger().severe("Could not save player warp to MySQL: " + warp.getName());
            exception.printStackTrace();
        }
    }

    @Override
    public void deleteWarp(String warpName) {
        String sql = "DELETE FROM " + table + " WHERE name_lower = ?";

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, normalizeName(warpName));
            statement.executeUpdate();
        } catch (Exception exception) {
            plugin.getLogger().severe("Could not delete player warp from MySQL: " + warpName);
            exception.printStackTrace();
        }
    }

    @Override
    public void close() {
    }

    private void initialize() {
        String sql = "CREATE TABLE IF NOT EXISTS " + table + " ("
                + "name_lower VARCHAR(64) NOT NULL PRIMARY KEY,"
                + "name VARCHAR(64) NOT NULL,"
                + "owner_uuid VARCHAR(36) NOT NULL,"
                + "owner_name VARCHAR(16) NOT NULL,"
                + "world_name VARCHAR(128) NOT NULL,"
                + "x DOUBLE NOT NULL,"
                + "y DOUBLE NOT NULL,"
                + "z DOUBLE NOT NULL,"
                + "yaw FLOAT NOT NULL,"
                + "pitch FLOAT NOT NULL,"
                + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,"
                + "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP"
                + ")";

        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {

            statement.executeUpdate(sql);
        } catch (Exception exception) {
            plugin.getLogger().severe("Could not initialize MySQL storage.");
            exception.printStackTrace();
        }
    }

    private void saveWarp(Connection connection, PlayerWarp warp) throws Exception {
        String sql = "INSERT INTO " + table + " "
                + "(name_lower, name, owner_uuid, owner_name, world_name, x, y, z, yaw, pitch) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE "
                + "name = VALUES(name), "
                + "owner_uuid = VALUES(owner_uuid), "
                + "owner_name = VALUES(owner_name), "
                + "world_name = VALUES(world_name), "
                + "x = VALUES(x), "
                + "y = VALUES(y), "
                + "z = VALUES(z), "
                + "yaw = VALUES(yaw), "
                + "pitch = VALUES(pitch)";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, normalizeName(warp.getName()));
            statement.setString(2, warp.getName());
            statement.setString(3, warp.getOwnerUuid().toString());
            statement.setString(4, warp.getOwnerName());
            statement.setString(5, warp.getWorldName());
            statement.setDouble(6, warp.getX());
            statement.setDouble(7, warp.getY());
            statement.setDouble(8, warp.getZ());
            statement.setFloat(9, warp.getYaw());
            statement.setFloat(10, warp.getPitch());
            statement.executeUpdate();
        }
    }

    private Connection getConnection() throws Exception {
        return DriverManager.getConnection(jdbcUrl, properties);
    }

    private String sanitizeTableName(String input) {
        if (input == null || input.isBlank()) {
            return "player_warps";
        }

        String sanitized = input.replaceAll("[^A-Za-z0-9_]", "");

        if (sanitized.isBlank()) {
            return "player_warps";
        }

        return sanitized;
    }

    private String normalizeName(String name) {
        if (name == null) {
            return "";
        }

        return name.toLowerCase(Locale.ROOT);
    }
}