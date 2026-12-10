package edu.asu.diging.vspace.core.model.impl;

import static org.junit.Assert.assertEquals;

import java.util.ArrayList;
import java.util.List;

import org.junit.Before;
import org.junit.Test;

import edu.asu.diging.vspace.core.model.IContentBlock;

public class SlideTest {

    private Slide slide;

    @Before
    public void setUp() {
        slide = new Slide();
        slide.setContents(new ArrayList<>());
    }

    private TextBlock addTextBlock(String id, String languageCode) {
        TextBlock textBlock = new TextBlock();
        textBlock.setId(id);
        textBlock.setContentOrder(slide.getContents().size());
        if (languageCode != null) {
            textBlock.getLocalizedTexts().add(new LocalizedText(new ExhibitionLanguage(languageCode, languageCode, null), id));
        }
        slide.getContents().add(textBlock);
        return textBlock;
    }

    private ImageBlock addImageBlock(String id) {
        ImageBlock imageBlock = new ImageBlock();
        imageBlock.setId(id);
        imageBlock.setContentOrder(slide.getContents().size());
        slide.getContents().add(imageBlock);
        return imageBlock;
    }

    private List<String> ids(List<IContentBlock> blocks) {
        List<String> ids = new ArrayList<>();
        blocks.forEach(block -> ids.add(block.getId()));
        return ids;
    }

    @Test
    public void test_getContentsInLanguage_onlySelectedLanguage() {
        addTextBlock("EN", "en");
        addTextBlock("FR", "fr");
        addImageBlock("IMG");
        assertEquals(List.of("FR", "IMG"), ids(slide.getContentsInLanguage("fr", "en")));
        assertEquals(List.of("EN", "IMG"), ids(slide.getContentsInLanguage("en", "en")));
    }

    @Test
    public void test_getContentsInLanguage_noTextInSelectedLanguageShowsDefaultLanguage() {
        addTextBlock("EN", "en");
        addTextBlock("DE", "de");
        assertEquals(List.of("EN"), ids(slide.getContentsInLanguage("fr", "en")));
    }

    @Test
    public void test_getContentsInLanguage_noTextInSelectedOrDefaultLanguageShowsAll() {
        addTextBlock("DE", "de");
        addTextBlock("ES", "es");
        assertEquals(List.of("DE", "ES"), ids(slide.getContentsInLanguage("fr", "en")));
    }

    @Test
    public void test_getContentsInLanguage_textBlocksWithoutLanguageAlwaysShown() {
        addTextBlock("OLD", null);
        addTextBlock("EN", "en");
        addTextBlock("FR", "fr");
        assertEquals(List.of("OLD", "FR"), ids(slide.getContentsInLanguage("fr", "en")));
    }
}
