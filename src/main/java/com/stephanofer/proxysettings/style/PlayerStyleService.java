package com.stephanofer.proxysettings.style;

import com.stephanofer.proxysettings.settings.PlayerSettingsSnapshot;
import com.stephanofer.proxysettings.settings.SettingKey;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import net.kyori.adventure.text.Component;

public final class PlayerStyleService {

    private final StylePatternCatalog nickCatalog;
    private final StylePatternCatalog chatCatalog;
    private final StylePatternRenderer renderer;
    private final Function<UUID, PlayerSettingsSnapshot> snapshotResolver;

    public PlayerStyleService(
        StylePatternCatalog nickCatalog,
        StylePatternCatalog chatCatalog,
        StylePatternRenderer renderer,
        Function<UUID, PlayerSettingsSnapshot> snapshotResolver
    ) {
        this.nickCatalog = Objects.requireNonNull(nickCatalog, "nickCatalog");
        this.chatCatalog = Objects.requireNonNull(chatCatalog, "chatCatalog");
        this.renderer = Objects.requireNonNull(renderer, "renderer");
        this.snapshotResolver = Objects.requireNonNull(snapshotResolver, "snapshotResolver");
    }

    public List<StylePatternInfo> nickPatterns() {
        return this.nickCatalog.infos();
    }

    public List<StylePatternInfo> chatPatterns() {
        return this.chatCatalog.infos();
    }

    public Optional<StylePatternInfo> nickPattern(String patternId) {
        return this.nickCatalog.find(patternId).map(StylePattern::toInfo);
    }

    public Optional<StylePatternInfo> chatPattern(String patternId) {
        return this.chatCatalog.find(patternId).map(StylePattern::toInfo);
    }

    public Optional<String> nickStyleId(UUID playerId) {
        return this.snapshotResolver.apply(playerId).setting(SettingKey.NICK_STYLE);
    }

    public Optional<String> chatStyleId(UUID playerId) {
        return this.snapshotResolver.apply(playerId).setting(SettingKey.CHAT_STYLE);
    }

    public Component formattedNick(UUID playerId, String username) {
        return nickStyleId(playerId)
            .flatMap(this.nickCatalog::find)
            .map(pattern -> this.renderer.renderNick(pattern, username))
            .orElseGet(() -> Component.text(username == null ? "" : username));
    }

    public Optional<Component> formatChatMessage(UUID playerId, Component message) {
        return chatStyleId(playerId)
            .flatMap(this.chatCatalog::find)
            .map(pattern -> this.renderer.renderChat(pattern, message));
    }
}
