package com.gamercorpse.easyplayerwarps.storage;

import com.gamercorpse.easyplayerwarps.models.PlayerWarp;

import java.util.Collection;
import java.util.Map;

public interface WarpStorage {

    Map<String, PlayerWarp> loadWarps();

    void saveAll(Collection<PlayerWarp> warps);

    void saveWarp(PlayerWarp warp);

    void deleteWarp(String warpName);

    void close();
}