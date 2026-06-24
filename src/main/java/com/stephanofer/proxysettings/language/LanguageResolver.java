package com.stephanofer.proxysettings.language;

import java.util.Locale;
import java.util.Objects;

public final class LanguageResolver {

    private final Language defaultLanguage;
    private final boolean detectClientLocale;

    public LanguageResolver(Language defaultLanguage, boolean detectClientLocale) {
        this.defaultLanguage = Objects.requireNonNull(defaultLanguage, "defaultLanguage");
        this.detectClientLocale = detectClientLocale;
    }

    public Language resolve(LanguagePreference preference, Locale clientLocale) {
        return switch (Objects.requireNonNull(preference, "preference")) {
            case SPANISH -> Language.SPANISH;
            case ENGLISH -> Language.ENGLISH;
            case AUTO -> this.detectClientLocale
                ? Language.fromLocale(clientLocale, this.defaultLanguage)
                : this.defaultLanguage;
        };
    }
}
