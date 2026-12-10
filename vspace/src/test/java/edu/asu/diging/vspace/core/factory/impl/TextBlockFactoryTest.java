package edu.asu.diging.vspace.core.factory.impl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

import java.util.List;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

import edu.asu.diging.vspace.core.model.IExhibitionLanguage;
import edu.asu.diging.vspace.core.model.ISlide;
import edu.asu.diging.vspace.core.model.ITextBlock;
import edu.asu.diging.vspace.core.model.impl.ExhibitionLanguage;
import edu.asu.diging.vspace.core.services.ILanguageService;

@RunWith(MockitoJUnitRunner.class)
public class TextBlockFactoryTest {

    @InjectMocks
    private TextBlockFactory textBlockFactoryTest = new TextBlockFactory();

    @Mock
    private ISlide slide;

    @Mock
    private ILanguageService languageService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void test_createSpaceLink_success() {

        String text = "Test SlideTextBlock";
        ITextBlock textBlock  = textBlockFactoryTest.createTextBlock(slide, text);

        assertEquals(text, textBlock.getText());
        assertEquals(slide, textBlock.getSlide());
    }

    @Test
    public void test_createTextBlockWithLanguage_usesLanguageOfCurrentExhibition() {
        ExhibitionLanguage english = new ExhibitionLanguage("English", "en", null);
        ExhibitionLanguage french = new ExhibitionLanguage("French", "fr", null);
        Mockito.when(languageService.getAvailableLanguages()).thenReturn(List.<IExhibitionLanguage>of(english, french));

        ITextBlock textBlock = textBlockFactoryTest.createTextBlockWithLanguage(slide, "Bonjour", "fr");

        assertEquals("Bonjour", textBlock.getText());
        assertEquals(1, textBlock.getLocalizedTexts().size());
        assertSame(french, textBlock.getLocalizedTexts().get(0).getExhibitionLanguage());
        assertEquals("fr", textBlock.getLanguageCode());
    }

    @Test
    public void test_createTextBlockWithLanguage_unknownLanguageHasNoLanguage() {
        Mockito.when(languageService.getAvailableLanguages()).thenReturn(List.<IExhibitionLanguage>of(new ExhibitionLanguage("English", "en", null)));

        ITextBlock textBlock = textBlockFactoryTest.createTextBlockWithLanguage(slide, "Hallo", "de");

        assertEquals(0, textBlock.getLocalizedTexts().size());
        assertNull(textBlock.getLanguageCode());
    }
}
