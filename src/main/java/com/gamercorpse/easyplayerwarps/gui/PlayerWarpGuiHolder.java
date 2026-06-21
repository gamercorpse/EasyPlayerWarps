package com.gamercorpse.easyplayerwarps.gui;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

public class PlayerWarpGuiHolder implements InventoryHolder {

    public enum MenuType {
        MAIN,
        ALL_WARPS,
        MY_WARPS,
        EDIT_WARP
    }

    private final MenuType menuType;
    private final String warpName;

    public PlayerWarpGuiHolder(MenuType menuType) {
        this(menuType, null);
    }

    public PlayerWarpGuiHolder(MenuType menuType, String warpName) {
        this.menuType = menuType;
        this.warpName = warpName;
    }

    public MenuType getMenuType() {
        return menuType;
    }

    public String getWarpName() {
        return warpName;
    }

    @Override
    public Inventory getInventory() {
        return null;
    }
}