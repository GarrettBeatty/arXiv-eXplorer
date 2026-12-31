package com.gbeatty.arxivexplorer.network;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class ArxivAPITest {

    @Test
    public void searchAsksForAllWords() {
        assertEquals("all:federated AND all:learning", ArxivAPI.allWordsQuery(" federated  learning "));
        assertEquals("all:quantum", ArxivAPI.allWordsQuery("quantum"));
    }

    @Test
    public void ownSearchSyntaxIsKept() {
        assertEquals("all:\"dark matter\"", ArxivAPI.allWordsQuery("\"dark matter\""));
        assertEquals("all:cats OR dogs", ArxivAPI.allWordsQuery("cats OR dogs"));
    }
}
