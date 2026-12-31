package com.gbeatty.arxivexplorer.privacy;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class StatisticsTest {

    @Test
    public void everyNeededPurposeMustBeAllowed() {
        assertTrue(Statistics.coversStatistics("11111111111"));
        assertTrue(Statistics.coversStatistics("10000001100"));
        assertFalse(Statistics.coversStatistics("01111111111"));
        assertFalse(Statistics.coversStatistics("11111110111"));
        assertFalse(Statistics.coversStatistics("11111111011"));
    }

    @Test
    public void noAnswerMeansNo() {
        assertFalse(Statistics.coversStatistics(""));
        assertFalse(Statistics.coversStatistics("00000000000"));
        assertFalse(Statistics.coversStatistics("11111111"));
    }
}
