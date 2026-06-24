package com.stephanofer.proxysettings.country;

import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

public record CountryAsset(String code, String displayName, String headTextureBase64, Set<String> aliases) {

    public CountryAsset {
        code = CountryFlag.normalizeCode(code);
        if (!CountryFlag.isIsoAlpha2(code)) {
            throw new IllegalArgumentException("code must be ISO alpha-2");
        }
        displayName = requireNotBlank(displayName, "displayName");
        headTextureBase64 = requireNotBlank(headTextureBase64, "headTextureBase64");
        LinkedHashSet<String> normalizedAliases = new LinkedHashSet<>();
        if (aliases != null) {
            for (String alias : aliases) {
                String normalized = requireNotBlank(alias, "alias").toLowerCase(Locale.ROOT);
                normalizedAliases.add(normalized);
            }
        }
        aliases = Set.copyOf(normalizedAliases);
    }

    private static String requireNotBlank(String value, String field) {
        String normalized = Objects.requireNonNull(value, field).trim();
        if (normalized.isEmpty()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return normalized;
    }
}
