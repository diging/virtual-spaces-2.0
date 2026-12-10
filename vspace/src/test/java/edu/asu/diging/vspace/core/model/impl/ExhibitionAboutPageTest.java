package edu.asu.diging.vspace.core.model.impl;

import static org.junit.Assert.assertEquals;

import org.junit.Before;
import org.junit.Test;

public class ExhibitionAboutPageTest {

    private ExhibitionAboutPage aboutPage;

    @Before
    public void setUp() {
        aboutPage = new ExhibitionAboutPage();
        aboutPage.setTitle("About");
        aboutPage.setAboutPageText("About text");
        ExhibitionLanguage french = new ExhibitionLanguage("French", "fr", null);
        aboutPage.getExhibitionTitles().add(new LocalizedText(french, "A propos"));
        aboutPage.getExhibitionTextDescriptions().add(new LocalizedText(french, "Texte a propos"));
    }

    @Test
    public void test_getLocalizedTitle_requestedLanguage() {
        assertEquals("A propos", aboutPage.getLocalizedTitle("fr", "en"));
    }

    @Test
    public void test_getLocalizedTitle_noTranslationUsesTitle() {
        assertEquals("About", aboutPage.getLocalizedTitle("de", "en"));
    }

    @Test
    public void test_getLocalizedHtmlRenderedText_requestedLanguage() {
        assertEquals("<p>Texte a propos</p>\n", aboutPage.getLocalizedHtmlRenderedText("fr", "en"));
    }

    @Test
    public void test_getLocalizedHtmlRenderedText_noTranslationUsesText() {
        assertEquals("<p>About text</p>\n", aboutPage.getLocalizedHtmlRenderedText("de", "en"));
    }
}
