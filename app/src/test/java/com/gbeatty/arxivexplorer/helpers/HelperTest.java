package com.gbeatty.arxivexplorer.helpers;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class HelperTest {

    @Test
    public void adjacentFormulasAreSeparated() {
        assertEquals("BD+45$^\\circ$598", Helper.separateFormulas("BD+45$^\\circ$598"));
        assertEquals("$a$\u200B$b$\u200B$c$", Helper.separateFormulas("$a$$b$$c$"));
        assertEquals("$\\times$\u200B$10^{-4}$, $x$", Helper.separateFormulas("$\\times$$10^{-4}$, $x$"));
    }

    @Test
    public void displayFormulasAreKept() {
        assertEquals("so $$x+y$$ and $a$\u200B$b$", Helper.separateFormulas("so $$x+y$$ and $a$$b$"));
        assertEquals("costs \\$5 for $$x$$", Helper.separateFormulas("costs \\$5 for $$x$$"));
        assertEquals("broken $$x", Helper.separateFormulas("broken $$x"));
    }

    @Test
    public void plainTextHasNoHtmlCodes() {
        assertEquals("a < b > c", Helper.toPlainText("a &lt; b &gt; c"));
        assertEquals("", Helper.toPlainText(null));
    }
}
