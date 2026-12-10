package edu.asu.diging.vspace.core.model;

import java.util.List;

/**
 * Picks the text in a given language from a list of localized texts.
 */
public final class LocalizedTexts {

    private LocalizedTexts() {
    }

    /**
     * Returns the text in the given language, else the text in the default
     * language, else the fallback. Blank texts count as missing.
     *
     * @param localizedTexts      the localized texts to choose from
     * @param languageCode        the language code to get the text in
     * @param defaultLanguageCode the language code to fall back to
     * @param fallback            the text to use if neither language has a text
     * @return the text in the given language, the default language, or the
     *         fallback (never null)
     */
    public static String getText(List<ILocalizedText> localizedTexts, String languageCode,
            String defaultLanguageCode, String fallback) {
        String text = findText(localizedTexts, languageCode);
        if (text == null) {
            text = findText(localizedTexts, defaultLanguageCode);
        }
        if (text != null) {
            return text;
        }
        return fallback != null ? fallback : "";
    }

    private static String findText(List<ILocalizedText> localizedTexts, String languageCode) {
        if (localizedTexts == null || languageCode == null || languageCode.trim().isEmpty()) {
            return null;
        }
        for (ILocalizedText localizedText : localizedTexts) {
            if (localizedText.getExhibitionLanguage() != null
                    && languageCode.equals(localizedText.getExhibitionLanguage().getCode())
                    && localizedText.getText() != null && !localizedText.getText().trim().isEmpty()) {
                return localizedText.getText();
            }
        }
        return null;
    }
}
