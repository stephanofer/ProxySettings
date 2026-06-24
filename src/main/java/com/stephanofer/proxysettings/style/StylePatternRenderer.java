package com.stephanofer.proxysettings.style;

import java.util.Objects;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;

public final class StylePatternRenderer {

    private final MiniMessage miniMessage = MiniMessage.miniMessage();

    public Component renderNick(StylePattern pattern, String playerName) {
        Objects.requireNonNull(pattern, "pattern");
        return this.miniMessage.deserialize(
            pattern.miniMessage(),
            Placeholder.component("name", Component.text(playerName == null ? "" : playerName))
        );
    }

    public Component renderChat(StylePattern pattern, Component message) {
        Objects.requireNonNull(pattern, "pattern");
        return this.miniMessage.deserialize(
            pattern.miniMessage(),
            Placeholder.component("message", message == null ? Component.empty() : message)
        );
    }
}
