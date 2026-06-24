package com.stephanofer.proxysettings.language;

import java.util.Locale;

public enum Language {
    SPANISH("es", "Español", "Spanish"),
    ENGLISH("en", "Inglés", "English");

    private final String code;
    private final String spanishName;
    private final String englishName;

    Language(String code, String spanishName, String englishName) {
        this.code = code;
        this.spanishName = spanishName;
        this.englishName = englishName;
    }

    public String code() {
        return this.code;
    }

    public String displayName(Language viewerLanguage) {
        return viewerLanguage == SPANISH ? this.spanishName : this.englishName;
    }

    public static Language fromCode(String raw) {
        return "es".equalsIgnoreCase(raw == null ? "" : raw.trim()) ? SPANISH : ENGLISH;
    }

    public static Language fromLocale(Locale locale, Language defaultLanguage) {
        if (locale == null) {
            return defaultLanguage;
        }
        String language = locale.getLanguage().toLowerCase(Locale.ROOT);
        if ("es".equals(language)) {
            return SPANISH;
        }
        if ("en".equals(language)) {
            return ENGLISH;
        }
        return defaultLanguage;
    }
}
