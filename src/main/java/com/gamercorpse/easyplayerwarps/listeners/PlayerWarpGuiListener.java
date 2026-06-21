package com.gamercorpse.easyplayerwarps.listeners;

import com.gamercorpse.easyplayerwarps.EasyPlayerWarps;
import com.gamercorpse.easyplayerwarps.gui.PlayerWarpGui;
import com.gamercorpse.easyplayerwarps.gui.PlayerWarpGuiHolder;
import com.gamercorpse.easyplayerwarps.managers.WarpManager;
import com.gamercorpse.easyplayerwarps.models.PlayerWarp;
import com.gamercorpse.easyplayerwarps.utils.ColorUtil;
import com.gamercorpse.easyplayerwarps.utils.FoliaUtil;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;

public class PlayerWarpGuiListener implements Listener {

    private final EasyPlayerWarps plugin;

    public PlayerWarpGuiListener(EasyPlayerWarps plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof PlayerWarpGuiHolder holder)) {
            return;
        }

        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        if (event.getCurrentItem() == null || event.getCurrentItem().getType().isAir()) {
            return;
        }

        int slot = event.getRawSlot();

        if (slot < 0 || slot >= event.getInventory().getSize()) {
            return;
        }

        switch (holder.getMenuType()) {
            case MAIN -> handleMainMenu(player, slot);
            case ALL_WARPS -> handleAllWarpsMenu(player, slot, getClickedItemName(event));
            case MY_WARPS -> handleMyWarpsMenu(player, slot, getClickedItemName(event));
            case EDIT_WARP -> handleEditWarpMenu(player, slot, holder.getWarpName());
        }
    }

    private void handleMainMenu(Player player, int slot) {
        if (slot == 11) {
            PlayerWarpGui.openAllWarpsMenu(plugin, player);
            return;
        }

        if (slot == 15) {
            PlayerWarpGui.openMyWarpsMenu(plugin, player);
        }
    }

    private void handleAllWarpsMenu(Player player, int slot, String warpName) {
        if (slot == 49) {
            PlayerWarpGui.openMainMenu(plugin, player);
            return;
        }

        if (warpName == null) {
            return;
        }

        PlayerWarp warp = plugin.getWarpManager().getWarp(warpName);

        if (warp == null) {
            send(player, "&cThat player warp no longer exists.");
            PlayerWarpGui.openAllWarpsMenu(plugin, player);
            return;
        }

        if (!player.hasPermission("easyplayerwarps.teleport")) {
            send(player, plugin.getMessageRaw("messages.no-permission", "&cYou do not have permission to do that."));
            return;
        }

        Location location = warp.toLocation();

        if (location == null) {
            send(player, plugin.getMessageRaw("messages.teleport-failed", "&cTeleport failed."));
            return;
        }

        player.closeInventory();
        send(player, plugin.getMessageRaw("messages.teleporting", "&aTeleporting to player warp &e%warp%&a...").replace("%warp%", warp.getName()));

        FoliaUtil.teleport(
                player,
                location,
                () -> {
                },
                () -> FoliaUtil.runGlobal(plugin, () -> send(player, plugin.getMessageRaw("messages.teleport-failed", "&cTeleport failed.")))
        );
    }

    private void handleMyWarpsMenu(Player player, int slot, String warpName) {
        if (slot == 49) {
            PlayerWarpGui.openMainMenu(plugin, player);
            return;
        }

        if (warpName == null) {
            return;
        }

        PlayerWarp warp = plugin.getWarpManager().getWarp(warpName);

        if (warp == null) {
            send(player, "&cThat player warp no longer exists.");
            PlayerWarpGui.openMyWarpsMenu(plugin, player);
            return;
        }

        if (!warp.getOwnerUuid().equals(player.getUniqueId())) {
            send(player, plugin.getMessageRaw("messages.not-your-warp", "&cYou can only edit your own player warps."));
            PlayerWarpGui.openMyWarpsMenu(plugin, player);
            return;
        }

        PlayerWarpGui.openEditWarpMenu(plugin, player, warp.getName());
    }

    private void handleEditWarpMenu(Player player, int slot, String warpName) {
        if (warpName == null || warpName.isBlank()) {
            PlayerWarpGui.openMyWarpsMenu(plugin, player);
            return;
        }

        PlayerWarp warp = plugin.getWarpManager().getWarp(warpName);

        if (warp == null) {
            send(player, "&cThat player warp no longer exists.");
            PlayerWarpGui.openMyWarpsMenu(plugin, player);
            return;
        }

        if (!warp.getOwnerUuid().equals(player.getUniqueId())) {
            send(player, plugin.getMessageRaw("messages.not-your-warp", "&cYou can only edit your own player warps."));
            PlayerWarpGui.openMyWarpsMenu(plugin, player);
            return;
        }

        if (slot == 10) {
            handleEditTeleport(player, warp);
            return;
        }

        if (slot == 13) {
            handleEditUpdateLocation(player, warp);
            return;
        }

        if (slot == 16) {
            handleEditDelete(player, warp);
            return;
        }

        if (slot == 22) {
            PlayerWarpGui.openMyWarpsMenu(plugin, player);
        }
    }

    private void handleEditTeleport(Player player, PlayerWarp warp) {
        if (!player.hasPermission("easyplayerwarps.teleport")) {
            send(player, plugin.getMessageRaw("messages.no-permission", "&cYou do not have permission to do that."));
            return;
        }

        Location location = warp.toLocation();

        if (location == null) {
            send(player, plugin.getMessageRaw("messages.teleport-failed", "&cTeleport failed."));
            return;
        }

        player.closeInventory();
        send(player, plugin.getMessageRaw("messages.teleporting", "&aTeleporting to player warp &e%warp%&a...").replace("%warp%", warp.getName()));

        FoliaUtil.teleport(
                player,
                location,
                () -> {
                },
                () -> FoliaUtil.runGlobal(plugin, () -> send(player, plugin.getMessageRaw("messages.teleport-failed", "&cTeleport failed.")))
        );
    }

    private void handleEditUpdateLocation(Player player, PlayerWarp warp) {
        if (!player.hasPermission("easyplayerwarps.set")) {
            send(player, plugin.getMessageRaw("messages.no-permission", "&cYou do not have permission to do that."));
            return;
        }

        WarpManager.SetResult result = plugin.getWarpManager().setWarp(player, warp.getName());

        if (result == WarpManager.SetResult.SUCCESS) {
            send(player, plugin.getMessageRaw("messages.warp-set", "&aPlayer warp &e%warp% &ahas been set.").replace("%warp%", warp.getName()));
            PlayerWarpGui.openEditWarpMenu(plugin, player, warp.getName());
            return;
        }

        send(player, "&cCould not update that player warp.");
    }

    private void handleEditDelete(Player player, PlayerWarp warp) {
        if (!player.hasPermission("easyplayerwarps.delete")) {
            send(player, plugin.getMessageRaw("messages.no-permission", "&cYou do not have permission to do that."));
            return;
        }

        plugin.getWarpManager().deleteWarp(warp.getName());
        send(player, plugin.getMessageRaw("messages.warp-deleted", "&aPlayer warp &e%warp% &ahas been deleted.").replace("%warp%", warp.getName()));
        PlayerWarpGui.openMyWarpsMenu(plugin, player);
    }

    private String getClickedItemName(InventoryClickEvent event) {
        if (event.getCurrentItem() == null || !event.getCurrentItem().hasItemMeta()) {
            return null;
        }

        if (event.getCurrentItem().getItemMeta().displayName() == null) {
            return null;
        }

        String plainName = PlainTextComponentSerializer.plainText().serialize(event.getCurrentItem().getItemMeta().displayName());

        if (plainName == null || plainName.isBlank()) {
            return null;
        }

        if (plainName.equalsIgnoreCase("Back")) {
            return null;
        }

        if (plainName.equalsIgnoreCase("No Player Warps")) {
            return null;
        }

        if (plainName.equalsIgnoreCase("No Warps")) {
            return null;
        }

        return plainName.trim();
    }

    private void send(Player player, String message) {
        String prefix = plugin.getMessageRaw("prefix", "");
        player.sendMessage(ColorUtil.color(prefix + message));
    }
}