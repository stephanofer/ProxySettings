package com.stephanofer.proxysettings.country;

import dev.dejvokep.boostedyaml.YamlDocument;
import dev.dejvokep.boostedyaml.block.implementation.Section;
import java.util.Base64;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public final class CountryAssetLoader {

    public CountryAssetCatalog load(YamlDocument document) {
        Objects.requireNonNull(document, "document");
        Section countriesSection = document.getSection("countries");
        if (countriesSection == null || countriesSection.getKeys().isEmpty()) {
            throw invalidCatalog(document, "missing countries section");
        }
        List<CountryAsset> assets = countriesSection.getKeys().stream()
            .map(countryKey -> mapCountryAsset(document, countriesSection, String.valueOf(countryKey)))
            .toList();
        try {
            return new CountryAssetCatalog(assets);
        } catch (IllegalArgumentException exception) {
            throw invalidCatalog(document, exception.getMessage(), exception);
        }
    }

    private static CountryAsset mapCountryAsset(YamlDocument document, Section countriesSection, String countryKey) {
        Section countrySection = countriesSection.getSection(countryKey);
        if (countrySection == null) {
            throw invalidCatalog(document, "country entry is malformed: " + countryKey);
        }
        String normalizedCode = CountryFlag.normalizeCode(countryKey);
        if (!CountryFlag.isIsoAlpha2(normalizedCode)) {
            throw invalidCatalog(document, "invalid country code: " + countryKey);
        }
        String displayName = countrySection.getString("name", "");
        String base64 = countrySection.getString("head-texture-base64", "");
        validateBase64(base64, normalizedCode, document);
        Set<String> aliases = new LinkedHashSet<>(countrySection.getStringList("aliases"));
        try {
            return new CountryAsset(normalizedCode, displayName, base64, aliases);
        } catch (IllegalArgumentException exception) {
            throw invalidCatalog(document, normalizedCode + ": " + exception.getMessage(), exception);
        }
    }

    private static void validateBase64(String base64, String code, YamlDocument document) {
        if (base64 == null || base64.trim().isEmpty()) {
            throw invalidCatalog(document, code + ": head-texture-base64 must not be blank");
        }
        try {
            Base64.getDecoder().decode(base64.trim());
        } catch (IllegalArgumentException exception) {
            throw invalidCatalog(document, code + ": invalid base64 head texture", exception);
        }
    }

    private static IllegalStateException invalidCatalog(YamlDocument document, String rule) {
        return new IllegalStateException("Invalid country catalog at " + document.getFile().toPath() + ": " + rule);
    }

    private static IllegalStateException invalidCatalog(YamlDocument document, String rule, Exception cause) {
        return new IllegalStateException("Invalid country catalog at " + document.getFile().toPath() + ": " + rule, cause);
    }
}
