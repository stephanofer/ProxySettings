package com.stephanofer.proxysettings.settings;

import com.stephanofer.proxysettings.country.CountryFlag;
import com.stephanofer.proxysettings.language.LanguagePreference;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public final class PlayerSettingsSnapshot {

    private final UUID playerId;
    private final Map<SettingKey, String> values;

    public PlayerSettingsSnapshot(UUID playerId, Map<SettingKey, String> values) {
        this.playerId = Objects.requireNonNull(playerId, "playerId");
        EnumMap<SettingKey, String> copy = new EnumMap<>(SettingKey.class);
        for (SettingKey key : SettingKey.values()) {
            copy.put(key, key.defaultValue());
        }
        values.forEach((key, value) -> copy.put(Objects.requireNonNull(key, "key"), value == null ? "" : value.trim()));
        this.values = Collections.unmodifiableMap(copy);
    }

    public static PlayerSettingsSnapshot defaults(UUID playerId) {
        return new PlayerSettingsSnapshot(playerId, Map.of());
    }

    public UUID playerId() {
        return this.playerId;
    }

    public Map<SettingKey, String> values() {
        return this.values;
    }

    public Optional<String> setting(SettingKey key) {
        return Optional.ofNullable(this.values.get(key)).filter(value -> !value.isBlank());
    }

    public String valueOrDefault(SettingKey key) {
        return this.values.getOrDefault(key, key.defaultValue());
    }

    public LanguagePreference languagePreference() {
        return LanguagePreference.fromStorage(valueOrDefault(SettingKey.LANGUAGE));
    }

    public String detectedCountryCode() {
        return CountryFlag.normalizeCode(valueOrDefault(SettingKey.DETECTED_COUNTRY));
    }

    public Optional<String> countryOverride() {
        return setting(SettingKey.COUNTRY_OVERRIDE)
            .filter(CountryFlag::isIsoAlpha2)
            .map(CountryFlag::normalizeCode)
            .filter(code -> !CountryFlag.UNKNOWN_CODE.equals(code));
    }

    public String countryCode() {
        return countryOverride().orElseGet(this::detectedCountryCode);
    }

    public boolean showCountryFlag() {
        return Boolean.parseBoolean(valueOrDefault(SettingKey.SHOW_COUNTRY_FLAG));
    }
}
