package com.stephanofer.proxysettings.config;

import com.hera.craftkit.database.DatabaseConfig;
import com.hera.craftkit.database.ExecutorConfig;
import com.hera.craftkit.database.MigrationConfig;
import com.hera.craftkit.database.PoolConfig;
import com.stephanofer.proxysettings.language.Language;

public record ProxySettingsConfig(DatabaseConfig database, Settings settings) {

    public record Settings(
        Language defaultLanguage,
        boolean detectClientLocale,
        boolean cacheCleanupOnDisconnect,
        long cacheMaximumSize
    ) {
    }

    static DatabaseConfig databaseConfig(
        String host,
        int port,
        String database,
        String username,
        String password,
        String tablePrefix,
        int maximumPoolSize,
        Integer minimumIdle,
        ClassLoader classLoader
    ) {
        PoolConfig pool = PoolConfig.builder()
            .maximumPoolSize(maximumPoolSize)
            .minimumIdle(minimumIdle)
            .build();
        MigrationConfig migration = MigrationConfig.builder()
            .enabled(false)
            .classLoader(classLoader)
            .build();
        return DatabaseConfig.builder()
            .host(host)
            .port(port)
            .database(database)
            .username(username)
            .password(password)
            .tablePrefix(tablePrefix)
            .pool(pool)
            .executor(ExecutorConfig.builder().threadNamePrefix("proxysettings-db"))
            .migration(migration)
            .build();
    }
}
