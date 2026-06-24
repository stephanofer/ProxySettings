package com.stephanofer.proxysettings.settings.storage;

import com.stephanofer.proxysettings.settings.PlayerSettingsSnapshot;
import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public interface PlayerSettingsRepository {

    CompletableFuture<PlayerSettingsSnapshot> load(UUID playerId);

    CompletableFuture<Map<UUID, PlayerSettingsSnapshot>> loadMany(Collection<UUID> playerIds);
}
