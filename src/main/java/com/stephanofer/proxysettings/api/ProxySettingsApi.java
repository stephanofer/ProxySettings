package com.stephanofer.proxysettings.api;

import com.stephanofer.proxysettings.country.CountryAsset;
import com.stephanofer.proxysettings.language.Language;
import com.stephanofer.proxysettings.settings.PlayerSettingsSnapshot;
import com.stephanofer.proxysettings.settings.SettingKey;
import com.stephanofer.proxysettings.style.StylePatternInfo;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

public interface ProxySettingsApi {

    CompletableFuture<PlayerSettingsSnapshot> load(UUID playerId);

    CompletableFuture<Map<UUID, PlayerSettingsSnapshot>> loadMany(Collection<UUID> playerIds);

    Optional<PlayerSettingsSnapshot> cached(UUID playerId);

    PlayerSettingsSnapshot getCachedOrDefault(UUID playerId);

    Optional<String> setting(UUID playerId, SettingKey key);

    Language resolvedLanguage(UUID playerId, java.util.Locale clientLocale);

    String countryCode(UUID playerId);

    boolean showCountryFlag(UUID playerId);

    CountryAsset countryAsset(UUID playerId);

    String countryHeadTexture(UUID playerId);

    Component countryFlag(UUID playerId);

    TagResolver countryFlagResolver(UUID playerId);

    List<StylePatternInfo> nickPatterns();

    List<StylePatternInfo> chatPatterns();

    Optional<StylePatternInfo> nickPattern(String patternId);

    Optional<StylePatternInfo> chatPattern(String patternId);

    Optional<String> nickStyleId(UUID playerId);

    Optional<String> chatStyleId(UUID playerId);

    Component formattedNick(UUID playerId, String username);

    Optional<Component> formatChatMessage(UUID playerId, Component message);

    void invalidate(UUID playerId);
}
