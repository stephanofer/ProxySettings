package com.stephanofer.proxysettings.style;

public enum StylePatternType {
    NICK("name"),
    CHAT("message");

    private final String requiredPlaceholder;

    StylePatternType(String requiredPlaceholder) {
        this.requiredPlaceholder = requiredPlaceholder;
    }

    public String requiredPlaceholder() {
        return this.requiredPlaceholder;
    }
}
