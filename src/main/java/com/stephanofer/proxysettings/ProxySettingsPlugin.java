package com.stephanofer.proxysettings;

import com.google.inject.Inject;
import com.hera.craftkit.database.Database;
import com.hera.craftkit.database.Databases;
import com.stephanofer.proxysettings.api.ProxySettingsProvider;
import com.stephanofer.proxysettings.config.ProxySettingsConfig;
import com.stephanofer.proxysettings.config.ProxySettingsYamlLoader;
import com.stephanofer.proxysettings.country.CountryAssetCatalog;
import com.stephanofer.proxysettings.country.CountryAssetLoader;
import com.stephanofer.proxysettings.country.CountryFlagService;
import com.stephanofer.proxysettings.language.LanguageResolver;
import com.stephanofer.proxysettings.platform.velocity.VelocityConnectionListener;
import com.stephanofer.proxysettings.settings.DefaultProxySettingsApi;
import com.stephanofer.proxysettings.settings.storage.SqlPlayerSettingsRepository;
import com.stephanofer.proxysettings.style.PlayerStyleService;
import com.stephanofer.proxysettings.style.StylePatternCatalog;
import com.stephanofer.proxysettings.style.StylePatternCatalogLoader;
import com.stephanofer.proxysettings.style.StylePatternRenderer;
import com.stephanofer.proxysettings.style.StylePatternType;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.event.proxy.ProxyShutdownEvent;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.proxy.ProxyServer;
import java.nio.file.Path;
import org.slf4j.Logger;

@Plugin(
    id = "proxysettings",
    name = "ProxySettings",
    version = BuildConstants.VERSION,
    description = "Velocity companion API for NetworkPlayerSettings"
)
public final class ProxySettingsPlugin {

    private final ProxyServer server;
    private final Logger logger;
    private final Path dataDirectory;

    private Database database;
    private DefaultProxySettingsApi api;

    @Inject
    public ProxySettingsPlugin(ProxyServer server, Logger logger, @com.velocitypowered.api.plugin.annotation.DataDirectory Path dataDirectory) {
        this.server = server;
        this.logger = logger;
        this.dataDirectory = dataDirectory;
    }

    @Subscribe
    public void onProxyInitialization(ProxyInitializeEvent event) {
        try {
            ProxySettingsYamlLoader yaml = new ProxySettingsYamlLoader(this.dataDirectory, getClass().getClassLoader());
            ProxySettingsConfig config = yaml.loadConfig();
            CountryAssetCatalog countries = new CountryAssetLoader().load(yaml.loadCountryAssets());
            StylePatternCatalog nickPatterns = new StylePatternCatalogLoader(StylePatternType.NICK).load(yaml.loadNickPatterns());
            StylePatternCatalog chatPatterns = new StylePatternCatalogLoader(StylePatternType.CHAT).load(yaml.loadChatPatterns());

            this.database = Databases.mysql(config.database());

            SqlPlayerSettingsRepository repository = new SqlPlayerSettingsRepository(this.database);
            LanguageResolver languageResolver = new LanguageResolver(config.settings().defaultLanguage(), config.settings().detectClientLocale());
            CountryFlagService countryFlags = new CountryFlagService(countries, playerId -> this.api.getCachedOrDefault(playerId));
            PlayerStyleService styles = new PlayerStyleService(
                nickPatterns,
                chatPatterns,
                new StylePatternRenderer(),
                playerId -> this.api.getCachedOrDefault(playerId)
            );
            this.api = new DefaultProxySettingsApi(
                repository,
                languageResolver,
                countryFlags,
                styles,
                config.settings().cacheMaximumSize()
            );

            ProxySettingsProvider.register(this.api);
            this.server.getEventManager().register(this, new VelocityConnectionListener(this.api, config, this.logger));

            // Future upgrade path: Paper-side NetworkPlayerSettings can publish setting-change events
            // through Redis. When that exists, invalidate and reload the affected snapshot here without
            // requiring a proxy reconnect. For now, Velocity settings are session-scoped and refresh on reconnect.
            this.logger.info(
                "ProxySettings enabled with {} nick patterns, {} chat patterns and {} country assets",
                nickPatterns.infos().size(),
                chatPatterns.infos().size(),
                countries.countryAssets().size()
            );
        } catch (Exception exception) {
            this.logger.error("Could not enable ProxySettings", exception);
            closeDatabase();
        }
    }

    @Subscribe
    public void onProxyShutdown(ProxyShutdownEvent event) {
        if (this.api != null) {
            ProxySettingsProvider.unregister(this.api);
            this.api.invalidateAll();
        }
        closeDatabase();
    }

    private void closeDatabase() {
        if (this.database != null) {
            this.database.close();
            this.database = null;
        }
    }
}
