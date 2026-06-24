package com.stephanofer.proxysettings.language;

public enum LanguagePreference {
    AUTO("auto"),
    SPANISH("es"),
    ENGLISH("en");

    private final String storageValue;

    LanguagePreference(String storageValue) {
        this.storageValue = storageValue;
    }

    public String storageValue() {
        return this.storageValue;
    }

    public static LanguagePreference fromStorage(String value) {
        if (value == null || value.isBlank()) {
            return AUTO;
        }
        return switch (value.trim().toLowerCase(java.util.Locale.ROOT)) {
            case "es" -> SPANISH;
            case "en" -> ENGLISH;
            default -> AUTO;
        };
    }
}
