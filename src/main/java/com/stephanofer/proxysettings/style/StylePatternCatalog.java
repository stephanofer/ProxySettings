package com.stephanofer.proxysettings.style;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public final class StylePatternCatalog {

    private final StylePatternType type;
    private final Map<String, StylePattern> patterns;
    private final List<StylePatternInfo> infos;

    public StylePatternCatalog(StylePatternType type, List<StylePattern> patterns) {
        this.type = java.util.Objects.requireNonNull(type, "type");
        if (patterns == null || patterns.isEmpty()) {
            throw new IllegalArgumentException(type + " catalog must contain at least one pattern");
        }
        Map<String, StylePattern> byId = new LinkedHashMap<>();
        for (StylePattern pattern : patterns) {
            if (pattern.type() != type) {
                throw new IllegalArgumentException(pattern.id() + ": pattern type does not match catalog type");
            }
            if (byId.putIfAbsent(pattern.id(), pattern) != null) {
                throw new IllegalArgumentException("duplicate pattern id: " + pattern.id());
            }
        }
        this.patterns = Collections.unmodifiableMap(byId);
        this.infos = List.copyOf(byId.values().stream().map(StylePattern::toInfo).collect(Collectors.toCollection(ArrayList::new)));
    }

    public Optional<StylePattern> find(String patternId) {
        if (patternId == null || patternId.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(this.patterns.get(patternId.trim().toLowerCase(Locale.ROOT)));
    }

    public List<StylePatternInfo> infos() {
        return this.infos;
    }
}
