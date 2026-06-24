package com.stephanofer.proxysettings.country;

import java.util.Locale;

public final class CountryFlag {

    public static final String UNKNOWN_CODE = "XX";

    private CountryFlag() {
    }

    public static String normalizeCode(String raw) {
        if (raw == null) {
            return UNKNOWN_CODE;
        }
        String normalized = raw.trim().toUpperCase(Locale.ROOT);
        return isIsoAlpha2(normalized) ? normalized : UNKNOWN_CODE;
    }

    public static boolean isIsoAlpha2(String code) {
        return code != null && code.matches("[A-Z]{2}");
    }
}
