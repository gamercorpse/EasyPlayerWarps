package com.gamercorpse.easyplayerwarps.gui;

import com.gamercorpse.easyplayerwarps.EasyPlayerWarps;
import com.gamercorpse.easyplayerwarps.models.PlayerWarp;
import com.gamercorpse.easyplayerwarps.utils.ColorUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class PlayerWarpGui {

    private PlayerWarpGui() {
    }

    public static void openMainMenu(EasyPlayerWarps plugin, Player player) {
        Inventory inventory = Bukkit.createInventory(
                new PlayerWarpGuiHolder(PlayerWarpGuiHolder.MenuType.MAIN),
                27,
                ColorUtil.color("<gradient:#00ff99:#00ccff>Player Warps</gradient>")
        );

        fillBorder(inventory);

        inventory.setItem(11, createItem(
                Material.ENDER_PEARL,
                "&bAll Player Warps",
                List.of(
                        "&7View every player warp",
                        "&7that has been created.",
                        "",
                        "&eClick to open."
                )
        ));

        inventory.setItem(15, createPlayerHeadItem(
                player,
                "&aMy Warps",
                List.of(
                        "&7View and edit your",
                        "&7own player warps.",
                        "",
                        "&eClick to open."
                )
        ));

        player.openInventory(inventory);
    }

    public static void openAllWarpsMenu(EasyPlayerWarps plugin, Player player) {
        Inventory inventory = Bukkit.createInventory(
                new PlayerWarpGuiHolder(PlayerWarpGuiHolder.MenuType.ALL_WARPS),
                54,
                ColorUtil.color("<gradient:#00ff99:#00ccff>All Player Warps</gradient>")
        );

        fillBorder(inventory);

        List<PlayerWarp> warps = new ArrayList<>(plugin.getWarpManager().getWarps());
        warps.sort(Comparator.comparing(PlayerWarp::getName, String.CASE_INSENSITIVE_ORDER));

        int slot = 10;

        for (PlayerWarp warp : warps) {
            while (isBorderSlot(slot) && slot < 44) {
                slot++;
            }

            if (slot >= 44) {
                break;
            }

            inventory.setItem(slot, createPlayerHeadItem(
                    warp,
                    "&b" + warp.getName(),
                    List.of(
                            "&7Owner: &f" + warp.getOwnerName(),
                            "",
                            "&eClick to teleport."
                    )
            ));

            slot++;
        }

        if (warps.isEmpty()) {
            inventory.setItem(22, createItem(
                    Material.BARRIER,
                    "&cNo Player Warps",
                    List.of("&7No player warps have been created yet.")
            ));
        }

        inventory.setItem(49, createItem(
                Material.ARROW,
                "&eBack",
                List.of("&7Return to the main menu.")
        ));

        player.openInventory(inventory);
    }

    public static void openMyWarpsMenu(EasyPlayerWarps plugin, Player player) {
        Inventory inventory = Bukkit.createInventory(
                new PlayerWarpGuiHolder(PlayerWarpGuiHolder.MenuType.MY_WARPS),
                54,
                ColorUtil.color("<gradient:#00ff99:#00ccff>My Warps</gradient>")
        );

        fillBorder(inventory);

        List<PlayerWarp> warps = new ArrayList<>();

        for (PlayerWarp warp : plugin.getWarpManager().getWarps()) {
            if (warp.getOwnerUuid().equals(player.getUniqueId())) {
                warps.add(warp);
            }
        }

        warps.sort(Comparator.comparing(PlayerWarp::getName, String.CASE_INSENSITIVE_ORDER));

        int slot = 10;

        for (PlayerWarp warp : warps) {
            while (isBorderSlot(slot) && slot < 44) {
                slot++;
            }

            if (slot >= 44) {
                break;
            }

            inventory.setItem(slot, createPlayerHeadItem(
                    warp,
                    "&a" + warp.getName(),
                    List.of(
                            "&7Owner: &f" + warp.getOwnerName(),
                            "",
                            "&eClick to edit."
                    )
            ));

            slot++;
        }

        if (warps.isEmpty()) {
            inventory.setItem(22, createItem(
                    Material.BARRIER,
                    "&cNo Warps",
                    List.of(
                            "&7You have not created",
                            "&7any player warps yet.",
                            "",
                            "&eUse /pwarp set <name>"
                    )
            ));
        }

        inventory.setItem(49, createItem(
                Material.ARROW,
                "&eBack",
                List.of("&7Return to the main menu.")
        ));

        player.openInventory(inventory);
    }

    public static void openEditWarpMenu(EasyPlayerWarps plugin, Player player, String warpName) {
        PlayerWarp warp = plugin.getWarpManager().getWarp(warpName);

        if (warp == null) {
            openMyWarpsMenu(plugin, player);
            return;
        }

        Inventory inventory = Bukkit.createInventory(
                new PlayerWarpGuiHolder(PlayerWarpGuiHolder.MenuType.EDIT_WARP, warp.getName()),
                27,
                ColorUtil.color("<gradient:#00ff99:#00ccff>Edit Warp</gradient>")
        );

        fillBorder(inventory);

        inventory.setItem(10, createPlayerHeadItem(
                warp,
                "&bTeleport",
                List.of(
                        "&7Teleport to:",
                        "&f" + warp.getName(),
                        "",
                        "&eClick to teleport."
                )
        ));

        inventory.setItem(13, createItem(
                Material.COMPASS,
                "&aUpdate Location",
                List.of(
                        "&7Move this warp to",
                        "&7your current location.",
                        "",
                        "&eClick to update."
                )
        ));

        inventory.setItem(16, createItem(
                Material.REDSTONE_BLOCK,
                "&cDelete Warp",
                List.of(
                        "&7Delete this player warp.",
                        "",
                        "&cThis cannot be undone."
                )
        ));

        inventory.setItem(22, createItem(
                Material.ARROW,
                "&eBack",
                List.of("&7Return to My Warps.")
        ));

        player.openInventory(inventory);
    }

    public static ItemStack createItem(Material material, String name, List<String> lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();

        if (meta != null) {
            meta.displayName(ColorUtil.color(name));

            List<Component> components = new ArrayList<>();

            for (String line : lore) {
                components.add(ColorUtil.color(line));
            }

            meta.lore(components);
            meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
            item.setItemMeta(meta);
        }

        return item;
    }

    private static ItemStack createPlayerHeadItem(Player player, String name, List<String> lore) {
        ItemStack item = new ItemStack(Material.PLAYER_HEAD);
        ItemMeta itemMeta = item.getItemMeta();

        if (itemMeta instanceof SkullMeta skullMeta) {
            skullMeta.setOwningPlayer(player);
            applyMeta(skullMeta, name, lore);
            item.setItemMeta(skullMeta);
        }

        return item;
    }

    private static ItemStack createPlayerHeadItem(PlayerWarp warp, String name, List<String> lore) {
        ItemStack item = new ItemStack(Material.PLAYER_HEAD);
        ItemMeta itemMeta = item.getItemMeta();

        if (itemMeta instanceof SkullMeta skullMeta) {
            OfflinePlayer owner = Bukkit.getOfflinePlayer(warp.getOwnerUuid());
            skullMeta.setOwningPlayer(owner);
            applyMeta(skullMeta, name, lore);
            item.setItemMeta(skullMeta);
        }

        return item;
    }

    private static void applyMeta(ItemMeta meta, String name, List<String> lore) {
        meta.displayName(ColorUtil.color(name));

        List<Component> components = new ArrayList<>();

        for (String line : lore) {
            components.add(ColorUtil.color(line));
        }

        meta.lore(components);
        meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
    }

    private static void fillBorder(Inventory inventory) {
        ItemStack filler = createItem(Material.GRAY_STAINED_GLASS_PANE, " ", List.of());

        for (int i = 0; i < inventory.getSize(); i++) {
            if (isBorderSlot(i)) {
                inventory.setItem(i, filler);
            }
        }
    }

    private static boolean isBorderSlot(int slot) {
        if (slot < 9) {
            return true;
        }

        if (slot % 9 == 0) {
            return true;
        }

        if (slot % 9 == 8) {
            return true;
        }

        return slot >= 45;
    }
}