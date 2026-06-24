package com.stephanofer.proxysettings.api;

import java.util.Objects;
import java.util.Optional;

public final class ProxySettingsProvider {

    private static volatile ProxySettingsApi api;

    private ProxySettingsProvider() {
    }

    public static ProxySettingsApi api() {
        ProxySettingsApi current = api;
        if (current == null) {
            throw new IllegalStateException("ProxySettings API is not available");
        }
        return current;
    }

    public static Optional<ProxySettingsApi> optional() {
        return Optional.ofNullable(api);
    }

    public static void register(ProxySettingsApi api) {
        ProxySettingsProvider.api = Objects.requireNonNull(api, "api");
    }

    public static void unregister(ProxySettingsApi api) {
        if (ProxySettingsProvider.api == api) {
            ProxySettingsProvider.api = null;
        }
    }
}
