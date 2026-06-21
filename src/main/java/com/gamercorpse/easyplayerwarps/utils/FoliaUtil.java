package com.gamercorpse.easyplayerwarps.utils;

import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.plugin.Plugin;

import java.lang.reflect.Method;

public final class FoliaUtil {

    private FoliaUtil() {
    }

    public static void runGlobal(Plugin plugin, Runnable runnable) {
        try {
            Object server = plugin.getServer();
            Method getGlobalRegionScheduler = server.getClass().getMethod("getGlobalRegionScheduler");
            Object scheduler = getGlobalRegionScheduler.invoke(server);

            Method execute = scheduler.getClass().getMethod("execute", Plugin.class, Runnable.class);
            execute.invoke(scheduler, plugin, runnable);
        } catch (Exception ignored) {
            plugin.getServer().getScheduler().runTask(plugin, runnable);
        }
    }

    public static void runAtLocation(Plugin plugin, Location location, Runnable runnable) {
        if (location == null || location.getWorld() == null) {
            runGlobal(plugin, runnable);
            return;
        }

        try {
            Object server = plugin.getServer();
            Method getRegionScheduler = server.getClass().getMethod("getRegionScheduler");
            Object scheduler = getRegionScheduler.invoke(server);

            Method execute = scheduler.getClass().getMethod(
                    "execute",
                    Plugin.class,
                    org.bukkit.World.class,
                    int.class,
                    int.class,
                    Runnable.class
            );

            execute.invoke(
                    scheduler,
                    plugin,
                    location.getWorld(),
                    location.getBlockX() >> 4,
                    location.getBlockZ() >> 4,
                    runnable
            );
        } catch (Exception ignored) {
            plugin.getServer().getScheduler().runTask(plugin, runnable);
        }
    }

    public static void teleport(Entity entity, Location location, Runnable success, Runnable failure) {
        if (entity == null || location == null) {
            if (failure != null) {
                failure.run();
            }

            return;
        }

        entity.teleportAsync(location).thenAccept(result -> {
            if (result) {
                if (success != null) {
                    success.run();
                }
            } else {
                if (failure != null) {
                    failure.run();
                }
            }
        });
    }
}