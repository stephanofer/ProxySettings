package com.stephanofer.proxysettings.settings;

import com.stephanofer.proxysettings.country.CountryFlag;
import com.stephanofer.proxysettings.language.LanguagePreference;
import java.util.Arrays;

public enum SettingKey {
    LANGUAGE("language", LanguagePreference.AUTO.storageValue()),
    DETECTED_COUNTRY("detected_country", CountryFlag.UNKNOWN_CODE),
    COUNTRY_OVERRIDE("country_override", ""),
    SHOW_COUNTRY_FLAG("show_country_flag", "true"),
    NICK_STYLE("nick_style", ""),
    CHAT_STYLE("chat_style", "");

    private final String storageKey;
    private final String defaultValue;

    SettingKey(String storageKey, String defaultValue) {
        this.storageKey = storageKey;
        this.defaultValue = defaultValue;
    }

    public String storageKey() {
        return this.storageKey;
    }

    public String defaultValue() {
        return this.defaultValue;
    }

    public static SettingKey fromStorageKey(String key) {
        return Arrays.stream(values())
            .filter(value -> value.storageKey.equalsIgnoreCase(key))
            .findFirst()
            .orElse(null);
    }
}
