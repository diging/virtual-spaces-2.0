package edu.asu.diging.vspace.core.factory.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import edu.asu.diging.vspace.core.factory.ITextBlockFactory;
import edu.asu.diging.vspace.core.model.IExhibitionLanguage;
import edu.asu.diging.vspace.core.model.ISlide;
import edu.asu.diging.vspace.core.model.ITextBlock;
import edu.asu.diging.vspace.core.model.impl.ExhibitionLanguage;
import edu.asu.diging.vspace.core.model.impl.LocalizedText;
import edu.asu.diging.vspace.core.model.impl.TextBlock;
import edu.asu.diging.vspace.core.services.ILanguageService;

@Service
public class TextBlockFactory implements ITextBlockFactory {

    @Autowired
    private ILanguageService languageService;

    @Override
    public ITextBlock createTextBlock(ISlide slide, String text) {
        ITextBlock textBlock = new TextBlock();
        textBlock.setText(text);
        textBlock.setSlide(slide);

        return textBlock;
    }
    
    @Override
    public ITextBlock createTextBlockWithLanguage(ISlide slide, String text, String languageCode) {
        ITextBlock textBlock = new TextBlock();
        textBlock.setText(text);
        textBlock.setSlide(slide);
        
        // look the language up in the current exhibition: other exhibitions can have a language with the same code
        for (IExhibitionLanguage language : languageService.getAvailableLanguages()) {
            if (language.getCode() != null && language.getCode().equals(languageCode)) {
                textBlock.getLocalizedTexts().add(new LocalizedText((ExhibitionLanguage) language, text));
                break;
            }
        }

        return textBlock;
    }

}
