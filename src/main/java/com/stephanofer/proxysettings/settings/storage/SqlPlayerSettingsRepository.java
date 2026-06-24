package com.stephanofer.proxysettings.settings.storage;

import com.hera.craftkit.database.Database;
import com.stephanofer.proxysettings.settings.PlayerSettingsSnapshot;
import com.stephanofer.proxysettings.settings.SettingKey;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Collection;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

public final class SqlPlayerSettingsRepository implements PlayerSettingsRepository {

    private final Database database;

    public SqlPlayerSettingsRepository(Database database) {
        this.database = Objects.requireNonNull(database, "database");
    }

    @Override
    public CompletableFuture<PlayerSettingsSnapshot> load(UUID playerId) {
        Objects.requireNonNull(playerId, "playerId");
        return this.database.query(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(
                "SELECT setting_key, setting_value FROM " + this.database.table("player_settings") + " WHERE player_uuid = ?"
            )) {
                statement.setBytes(1, SqlUuid.toBytes(playerId));
                try (ResultSet result = statement.executeQuery()) {
                    return new PlayerSettingsSnapshot(playerId, readValues(result));
                }
            }
        });
    }

    @Override
    public CompletableFuture<Map<UUID, PlayerSettingsSnapshot>> loadMany(Collection<UUID> playerIds) {
        Objects.requireNonNull(playerIds, "playerIds");
        LinkedHashMap<UUID, UUID> unique = playerIds.stream()
            .filter(Objects::nonNull)
            .collect(Collectors.toMap(uuid -> uuid, uuid -> uuid, (left, right) -> left, LinkedHashMap::new));
        if (unique.isEmpty()) {
            return CompletableFuture.completedFuture(Map.of());
        }
        return this.database.query(connection -> {
            String placeholders = unique.keySet().stream().map(playerId -> "?").collect(Collectors.joining(","));
            String sql = "SELECT player_uuid, setting_key, setting_value FROM "
                + this.database.table("player_settings")
                + " WHERE player_uuid IN (" + placeholders + ")";
            Map<UUID, EnumMap<SettingKey, String>> values = new HashMap<>();
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                int index = 1;
                for (UUID playerId : unique.keySet()) {
                    statement.setBytes(index++, SqlUuid.toBytes(playerId));
                }
                try (ResultSet result = statement.executeQuery()) {
                    while (result.next()) {
                        UUID playerId = SqlUuid.fromBytes(result.getBytes("player_uuid"));
                        SettingKey key = SettingKey.fromStorageKey(result.getString("setting_key"));
                        if (key == null) {
                            continue;
                        }
                        values.computeIfAbsent(playerId, ignored -> new EnumMap<>(SettingKey.class))
                            .put(key, result.getString("setting_value"));
                    }
                }
            }
            Map<UUID, PlayerSettingsSnapshot> snapshots = new LinkedHashMap<>();
            for (UUID playerId : unique.keySet()) {
                snapshots.put(playerId, new PlayerSettingsSnapshot(playerId, values.getOrDefault(playerId, new EnumMap<>(SettingKey.class))));
            }
            return Map.copyOf(snapshots);
        });
    }

    private static EnumMap<SettingKey, String> readValues(ResultSet result) throws java.sql.SQLException {
        EnumMap<SettingKey, String> values = new EnumMap<>(SettingKey.class);
        while (result.next()) {
            SettingKey key = SettingKey.fromStorageKey(result.getString("setting_key"));
            if (key != null) {
                values.put(key, result.getString("setting_value"));
            }
        }
        return values;
    }
}
