package com.stephanofer.proxysettings.platform.velocity;

import com.stephanofer.proxysettings.config.ProxySettingsConfig;
import com.stephanofer.proxysettings.settings.DefaultProxySettingsApi;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.DisconnectEvent;
import com.velocitypowered.api.event.connection.PostLoginEvent;
import org.slf4j.Logger;

public final class VelocityConnectionListener {

    private final DefaultProxySettingsApi api;
    private final ProxySettingsConfig config;
    private final Logger logger;

    public VelocityConnectionListener(DefaultProxySettingsApi api, ProxySettingsConfig config, Logger logger) {
        this.api = api;
        this.config = config;
        this.logger = logger;
    }

    @Subscribe
    public void onPostLogin(PostLoginEvent event) {
        this.api.refresh(event.getPlayer().getUniqueId()).exceptionally(throwable -> {
            this.logger.warn("Could not load ProxySettings snapshot for {}", event.getPlayer().getUniqueId(), throwable);
            return null;
        });
    }

    @Subscribe
    public void onDisconnect(DisconnectEvent event) {
        if (this.config.settings().cacheCleanupOnDisconnect()) {
            this.api.invalidate(event.getPlayer().getUniqueId());
        }
    }
}
