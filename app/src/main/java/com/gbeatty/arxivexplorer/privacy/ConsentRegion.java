package com.gbeatty.arxivexplorer.privacy;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.TimeZone;

/**
 * Where people must say yes first, judged from the region and time zone set on the device.
 * Google's own answer is not enough: it says "not required" in Europe too while no consent message
 * is published in AdMob. If either setting points to such a place, or neither is known, a yes is needed.
 */
public final class ConsentRegion {

    private static final Set<String> EUROPE = new HashSet<>(Arrays.asList(
            // EU and its outer regions
            "AT", "BE", "BG", "HR", "CY", "CZ", "DK", "EE", "FI", "FR", "DE", "GR", "HU", "IE", "IT", "LV", "LT",
            "LU", "MT", "NL", "PL", "PT", "RO", "SK", "SI", "ES", "SE", "AX", "GF", "GP", "MF", "MQ", "RE", "YT",
            // Iceland, Liechtenstein, Norway, United Kingdom and its islands, Switzerland
            "IS", "LI", "NO", "GB", "GG", "GI", "IM", "JE", "CH"));

    /**
     * Need a yes for statistics, but have no consent message for ads.
     */
    private static final Set<String> STATISTICS_ONLY = new HashSet<>(Arrays.asList("BR", "CN", "KR"));

    /**
     * Places in Europe's rules whose time zone does not start with Europe/.
     */
    private static final Set<String> OTHER_ZONES = new HashSet<>(Arrays.asList(
            "Atlantic/Azores", "Atlantic/Canary", "Atlantic/Madeira", "Atlantic/Reykjavik", "Africa/Ceuta",
            "Arctic/Longyearbyen", "Asia/Nicosia", "Asia/Famagusta"));

    private ConsentRegion() {
    }

    public static boolean adsNeedConsent() {
        return isEurope(Locale.getDefault().getCountry(), TimeZone.getDefault().getID());
    }

    static boolean statisticsNeedConsent() {
        return statisticsNeedConsent(Locale.getDefault().getCountry(), TimeZone.getDefault().getID());
    }

    static boolean statisticsNeedConsent(String region, String timeZone) {
        return STATISTICS_ONLY.contains(region) || isEurope(region, timeZone);
    }

    static boolean isEurope(String region, String timeZone) {
        boolean zoneKnown = timeZone.contains("/");
        if (region.isEmpty() && !zoneKnown) return true;
        return EUROPE.contains(region) || timeZone.startsWith("Europe/") || OTHER_ZONES.contains(timeZone);
    }
}
