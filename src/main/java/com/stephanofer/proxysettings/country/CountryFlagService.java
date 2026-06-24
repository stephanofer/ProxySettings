package com.stephanofer.proxysettings.country;

import com.stephanofer.proxysettings.settings.PlayerSettingsSnapshot;
import java.util.Objects;
import java.util.function.Function;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.Tag;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.kyori.adventure.text.object.ObjectContents;
import net.kyori.adventure.text.object.PlayerHeadObjectContents;

public final class CountryFlagService {

    public static final String COUNTRY_FLAG_TAG = "country_flag";

    private final CountryAssetCatalog catalog;
    private final Function<java.util.UUID, PlayerSettingsSnapshot> snapshotResolver;

    public CountryFlagService(CountryAssetCatalog catalog, Function<java.util.UUID, PlayerSettingsSnapshot> snapshotResolver) {
        this.catalog = Objects.requireNonNull(catalog, "catalog");
        this.snapshotResolver = Objects.requireNonNull(snapshotResolver, "snapshotResolver");
    }

    public CountryAsset asset(java.util.UUID playerId) {
        return this.catalog.find(this.snapshotResolver.apply(playerId).countryCode());
    }

    public String headTextureValue(java.util.UUID playerId) {
        PlayerSettingsSnapshot snapshot = this.snapshotResolver.apply(playerId);
        if (!snapshot.showCountryFlag()) {
            return "";
        }
        return this.catalog.find(snapshot.countryCode()).headTextureBase64();
    }

    public Component flag(java.util.UUID playerId) {
        String value = headTextureValue(playerId);
        if (value.isBlank()) {
            return Component.empty();
        }
        return Component.object(ObjectContents.playerHead()
            .profileProperty(PlayerHeadObjectContents.property("textures", value))
            .build());
    }

    public TagResolver resolver(java.util.UUID playerId) {
        return TagResolver.resolver(COUNTRY_FLAG_TAG, Tag.selfClosingInserting(flag(playerId)));
    }
}
