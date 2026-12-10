package edu.asu.diging.vspace.core.model.impl;

import static org.junit.Assert.assertEquals;

import org.junit.Before;
import org.junit.Test;

public class SpaceTest {

    private Space space;

    @Before
    public void setUp() {
        space = new Space();
        space.setName("Second Room");
    }

    private void addName(String languageCode, String text) {
        space.getSpaceNames().add(new LocalizedText(new ExhibitionLanguage(languageCode, languageCode, null), text));
    }

    @Test
    public void test_getLocalizedName_requestedLanguage() {
        addName("en", "Second Room");
        addName("fr", "Deuxieme salle");
        assertEquals("Deuxieme salle", space.getLocalizedName("fr", "en"));
    }

    @Test
    public void test_getLocalizedName_fallsBackToDefaultLanguage() {
        addName("en", "Second Room (en)");
        assertEquals("Second Room (en)", space.getLocalizedName("fr", "en"));
    }

    @Test
    public void test_getLocalizedName_blankTranslationFallsBackToDefaultLanguage() {
        addName("en", "Second Room (en)");
        addName("fr", " ");
        assertEquals("Second Room (en)", space.getLocalizedName("fr", "en"));
    }

    @Test
    public void test_getLocalizedName_noLocalizedNamesUsesName() {
        assertEquals("Second Room", space.getLocalizedName("fr", "en"));
    }

    @Test
    public void test_getLocalizedName_nullLanguagesUsesName() {
        addName("fr", "Deuxieme salle");
        assertEquals("Second Room", space.getLocalizedName(null, null));
    }

    @Test
    public void test_getLocalizedDescription_requestedLanguage() {
        space.setDescription("The second room");
        space.getSpaceDescriptions().add(new LocalizedText(new ExhibitionLanguage("fr", "fr", null), "La deuxieme salle"));
        assertEquals("La deuxieme salle", space.getLocalizedDescription("fr", "en"));
    }

    @Test
    public void test_getLocalizedDescription_noTranslationUsesDescription() {
        space.setDescription("The second room");
        assertEquals("The second room", space.getLocalizedDescription("fr", "en"));
    }

    @Test
    public void test_getLocalizedName_doesNotChangeName() {
        addName("fr", "Deuxieme salle");
        space.getLocalizedName("fr", "en");
        assertEquals("Second Room", space.getName());
    }
}
