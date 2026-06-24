package com.stephanofer.proxysettings.settings;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.stephanofer.proxysettings.api.ProxySettingsApi;
import com.stephanofer.proxysettings.country.CountryAsset;
import com.stephanofer.proxysettings.country.CountryFlagService;
import com.stephanofer.proxysettings.language.Language;
import com.stephanofer.proxysettings.language.LanguageResolver;
import com.stephanofer.proxysettings.settings.storage.PlayerSettingsRepository;
import com.stephanofer.proxysettings.style.PlayerStyleService;
import com.stephanofer.proxysettings.style.StylePatternInfo;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

public final class DefaultProxySettingsApi implements ProxySettingsApi {

    private final PlayerSettingsRepository repository;
    private final LanguageResolver languageResolver;
    private final CountryFlagService countryFlags;
    private final PlayerStyleService styles;
    private final Cache<UUID, PlayerSettingsSnapshot> settingsCache;

    public DefaultProxySettingsApi(
        PlayerSettingsRepository repository,
        LanguageResolver languageResolver,
        CountryFlagService countryFlags,
        PlayerStyleService styles,
        long cacheMaximumSize
    ) {
        this.repository = Objects.requireNonNull(repository, "repository");
        this.languageResolver = Objects.requireNonNull(languageResolver, "languageResolver");
        this.countryFlags = Objects.requireNonNull(countryFlags, "countryFlags");
        this.styles = Objects.requireNonNull(styles, "styles");
        this.settingsCache = Caffeine.newBuilder().maximumSize(cacheMaximumSize).build();
    }

    @Override
    public CompletableFuture<PlayerSettingsSnapshot> load(UUID playerId) {
        Objects.requireNonNull(playerId, "playerId");
        PlayerSettingsSnapshot cached = this.settingsCache.getIfPresent(playerId);
        if (cached != null) {
            return CompletableFuture.completedFuture(cached);
        }
        return this.repository.load(playerId).thenApply(snapshot -> {
            this.settingsCache.put(playerId, snapshot);
            return snapshot;
        });
    }

    public CompletableFuture<PlayerSettingsSnapshot> refresh(UUID playerId) {
        Objects.requireNonNull(playerId, "playerId");
        return this.repository.load(playerId).thenApply(snapshot -> {
            this.settingsCache.put(playerId, snapshot);
            return snapshot;
        });
    }

    @Override
    public CompletableFuture<Map<UUID, PlayerSettingsSnapshot>> loadMany(Collection<UUID> playerIds) {
        Objects.requireNonNull(playerIds, "playerIds");
        List<UUID> missing = playerIds.stream()
            .filter(Objects::nonNull)
            .filter(playerId -> this.settingsCache.getIfPresent(playerId) == null)
            .distinct()
            .toList();
        CompletableFuture<Map<UUID, PlayerSettingsSnapshot>> loadMissing = missing.isEmpty()
            ? CompletableFuture.completedFuture(Map.of())
            : this.repository.loadMany(missing).thenApply(snapshots -> {
                snapshots.forEach(this.settingsCache::put);
                return snapshots;
            });
        return loadMissing.thenApply(ignored -> playerIds.stream()
            .filter(Objects::nonNull)
            .distinct()
            .collect(java.util.stream.Collectors.toMap(
                playerId -> playerId,
                this::getCachedOrDefault,
                (left, right) -> left,
                java.util.LinkedHashMap::new
            )));
    }

    @Override
    public Optional<PlayerSettingsSnapshot> cached(UUID playerId) {
        return Optional.ofNullable(this.settingsCache.getIfPresent(playerId));
    }

    @Override
    public PlayerSettingsSnapshot getCachedOrDefault(UUID playerId) {
        PlayerSettingsSnapshot cached = this.settingsCache.getIfPresent(playerId);
        return cached == null ? PlayerSettingsSnapshot.defaults(playerId) : cached;
    }

    @Override
    public Optional<String> setting(UUID playerId, SettingKey key) {
        return getCachedOrDefault(playerId).setting(key);
    }

    @Override
    public Language resolvedLanguage(UUID playerId, java.util.Locale clientLocale) {
        return this.languageResolver.resolve(getCachedOrDefault(playerId).languagePreference(), clientLocale);
    }

    @Override
    public String countryCode(UUID playerId) {
        return getCachedOrDefault(playerId).countryCode();
    }

    @Override
    public boolean showCountryFlag(UUID playerId) {
        return getCachedOrDefault(playerId).showCountryFlag();
    }

    @Override
    public CountryAsset countryAsset(UUID playerId) {
        return this.countryFlags.asset(playerId);
    }

    @Override
    public String countryHeadTexture(UUID playerId) {
        return this.countryFlags.headTextureValue(playerId);
    }

    @Override
    public Component countryFlag(UUID playerId) {
        return this.countryFlags.flag(playerId);
    }

    @Override
    public TagResolver countryFlagResolver(UUID playerId) {
        return this.countryFlags.resolver(playerId);
    }

    @Override
    public List<StylePatternInfo> nickPatterns() {
        return this.styles.nickPatterns();
    }

    @Override
    public List<StylePatternInfo> chatPatterns() {
        return this.styles.chatPatterns();
    }

    @Override
    public Optional<StylePatternInfo> nickPattern(String patternId) {
        return this.styles.nickPattern(patternId);
    }

    @Override
    public Optional<StylePatternInfo> chatPattern(String patternId) {
        return this.styles.chatPattern(patternId);
    }

    @Override
    public Optional<String> nickStyleId(UUID playerId) {
        return this.styles.nickStyleId(playerId);
    }

    @Override
    public Optional<String> chatStyleId(UUID playerId) {
        return this.styles.chatStyleId(playerId);
    }

    @Override
    public Component formattedNick(UUID playerId, String username) {
        return this.styles.formattedNick(playerId, username);
    }

    @Override
    public Optional<Component> formatChatMessage(UUID playerId, Component message) {
        return this.styles.formatChatMessage(playerId, message);
    }

    @Override
    public void invalidate(UUID playerId) {
        if (playerId != null) {
            this.settingsCache.invalidate(playerId);
        }
    }

    public void invalidateAll() {
        this.settingsCache.invalidateAll();
    }
}
