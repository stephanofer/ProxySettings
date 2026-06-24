package com.stephanofer.proxysettings.country;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

public final class CountryAssetCatalog {

    private final Map<String, CountryAsset> canonicalAssets;
    private final Map<String, CountryAsset> aliasAssets;
    private final CountryAsset unknownCountryAsset;

    public CountryAssetCatalog(Collection<CountryAsset> assets) {
        Objects.requireNonNull(assets, "assets");
        Map<String, CountryAsset> canonical = new LinkedHashMap<>();
        Map<String, CountryAsset> aliases = new LinkedHashMap<>();
        for (CountryAsset asset : assets) {
            CountryAsset previous = canonical.putIfAbsent(asset.code(), asset);
            if (previous != null) {
                throw new IllegalArgumentException("Duplicate country code: " + asset.code());
            }
        }
        for (CountryAsset asset : assets) {
            for (String alias : asset.aliases()) {
                if (canonical.containsKey(alias.toUpperCase(Locale.ROOT))) {
                    throw new IllegalArgumentException("Alias collides with country code: " + alias);
                }
                CountryAsset previous = aliases.putIfAbsent(alias, asset);
                if (previous != null) {
                    throw new IllegalArgumentException("Duplicate country alias: " + alias);
                }
            }
        }
        this.unknownCountryAsset = canonical.get(CountryFlag.UNKNOWN_CODE);
        if (this.unknownCountryAsset == null) {
            throw new IllegalArgumentException("Country catalog requires XX fallback asset");
        }
        this.canonicalAssets = Map.copyOf(canonical);
        this.aliasAssets = Map.copyOf(aliases);
    }

    public CountryAsset find(String codeOrAlias) {
        if (codeOrAlias == null || codeOrAlias.isBlank()) {
            return this.unknownCountryAsset;
        }
        String trimmed = codeOrAlias.trim();
        CountryAsset byCode = this.canonicalAssets.get(trimmed.toUpperCase(Locale.ROOT));
        if (byCode != null) {
            return byCode;
        }
        return this.aliasAssets.getOrDefault(trimmed.toLowerCase(Locale.ROOT), this.unknownCountryAsset);
    }

    public CountryAsset unknownCountryAsset() {
        return this.unknownCountryAsset;
    }

    public Map<String, CountryAsset> countryAssets() {
        return this.canonicalAssets;
    }
}
