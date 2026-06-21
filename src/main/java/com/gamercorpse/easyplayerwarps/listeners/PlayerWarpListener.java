package com.gamercorpse.easyplayerwarps.listeners;

import com.gamercorpse.easyplayerwarps.EasyPlayerWarps;
import org.bukkit.event.Listener;

public class PlayerWarpListener implements Listener {

    private final EasyPlayerWarps plugin;

    public PlayerWarpListener(EasyPlayerWarps plugin) {
        this.plugin = plugin;
    }

    public EasyPlayerWarps getPlugin() {
        return plugin;
    }
}