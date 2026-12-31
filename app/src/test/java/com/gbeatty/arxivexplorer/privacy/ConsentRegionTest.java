package com.gbeatty.arxivexplorer.privacy;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ConsentRegionTest {

    @Test
    public void regionOrTimeZoneIsEnough() {
        assertTrue(ConsentRegion.isEurope("DE", "America/New_York"));
        assertTrue(ConsentRegion.isEurope("US", "Europe/Berlin"));
        assertTrue(ConsentRegion.isEurope("US", "Atlantic/Canary"));
        assertFalse(ConsentRegion.isEurope("US", "America/New_York"));
    }

    @Test
    public void unknownPlaceNeedsConsent() {
        assertTrue(ConsentRegion.isEurope("", "GMT"));
        assertFalse(ConsentRegion.isEurope("", "America/New_York"));
    }

    @Test
    public void someCountriesNeedItForStatisticsOnly() {
        assertTrue(ConsentRegion.statisticsNeedConsent("BR", "America/Sao_Paulo"));
        assertFalse(ConsentRegion.isEurope("BR", "America/Sao_Paulo"));
        assertTrue(ConsentRegion.statisticsNeedConsent("FR", "Europe/Paris"));
        assertFalse(ConsentRegion.statisticsNeedConsent("US", "America/New_York"));
    }
}
