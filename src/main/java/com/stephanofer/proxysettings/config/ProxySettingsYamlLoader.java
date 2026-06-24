package com.stephanofer.proxysettings.config;

import com.stephanofer.proxysettings.language.Language;
import dev.dejvokep.boostedyaml.YamlDocument;
import dev.dejvokep.boostedyaml.dvs.versioning.BasicVersioning;
import dev.dejvokep.boostedyaml.settings.general.GeneralSettings;
import dev.dejvokep.boostedyaml.settings.loader.LoaderSettings;
import dev.dejvokep.boostedyaml.settings.updater.UpdaterSettings;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

public final class ProxySettingsYamlLoader {

    private static final String CONFIG_VERSION_ROUTE = "config-version";
    private static final String FILE_VERSION_ROUTE = "file-version";
    private static final GeneralSettings SETTINGS = GeneralSettings.builder().setRouteSeparator('.').build();
    private static final LoaderSettings LOADER_SETTINGS = LoaderSettings.builder().setAutoUpdate(true).build();

    private final Path dataDirectory;
    private final ClassLoader classLoader;

    public ProxySettingsYamlLoader(Path dataDirectory, ClassLoader classLoader) {
        this.dataDirectory = Objects.requireNonNull(dataDirectory, "dataDirectory");
        this.classLoader = Objects.requireNonNull(classLoader, "classLoader");
    }

    public ProxySettingsConfig loadConfig() throws IOException {
        Files.createDirectories(this.dataDirectory);
        YamlDocument document = loadDocument(this.dataDirectory.resolve("config.yml"), "/config.yml", CONFIG_VERSION_ROUTE);
        int maximumPoolSize = Math.max(1, document.getInt("database.pool.maximum-pool-size", 6));
        int minimumIdleRaw = document.getInt("database.pool.minimum-idle", 1);
        Integer minimumIdle = Math.max(0, Math.min(minimumIdleRaw, maximumPoolSize));
        return new ProxySettingsConfig(
            ProxySettingsConfig.databaseConfig(
                document.getString("database.host", "127.0.0.1"),
                document.getInt("database.port", 3306),
                document.getString("database.database", "hera_network"),
                document.getString("database.username", "root"),
                document.getString("database.password", ""),
                document.getString("database.table-prefix", "nps_"),
                maximumPoolSize,
                minimumIdle,
                this.classLoader
            ),
            new ProxySettingsConfig.Settings(
                Language.fromCode(document.getString("settings.default-language", "es")),
                document.getBoolean("settings.detect-client-locale", true),
                document.getBoolean("settings.cache-cleanup-on-disconnect", true),
                Math.max(1L, document.getLong("settings.cache-maximum-size", 50000L))
            )
        );
    }

    public YamlDocument loadCountryAssets() throws IOException {
        return loadDocument(this.dataDirectory.resolve("assets").resolve("countries.yml"), "/assets/countries.yml", FILE_VERSION_ROUTE);
    }

    public YamlDocument loadNickPatterns() throws IOException {
        return loadDocument(this.dataDirectory.resolve("styles").resolve("nick-patterns.yml"), "/styles/nick-patterns.yml", FILE_VERSION_ROUTE);
    }

    public YamlDocument loadChatPatterns() throws IOException {
        return loadDocument(this.dataDirectory.resolve("styles").resolve("chat-patterns.yml"), "/styles/chat-patterns.yml", FILE_VERSION_ROUTE);
    }

    private YamlDocument loadDocument(Path path, String resourcePath, String versionRoute) throws IOException {
        Path parent = path.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        try (InputStream defaults = bundledResource(resourcePath)) {
            UpdaterSettings updaterSettings = UpdaterSettings.builder()
                .setVersioning(new BasicVersioning(versionRoute))
                .build();
            return YamlDocument.create(path.toFile(), defaults, SETTINGS, LOADER_SETTINGS, updaterSettings);
        }
    }

    private InputStream bundledResource(String path) {
        return Objects.requireNonNull(ProxySettingsYamlLoader.class.getResourceAsStream(path), () -> "Missing bundled resource: " + path);
    }
}
