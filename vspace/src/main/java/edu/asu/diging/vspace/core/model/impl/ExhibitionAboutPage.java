package edu.asu.diging.vspace.core.model.impl;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.Lob;
import jakarta.persistence.OneToMany;

import org.commonmark.node.Node;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Parameter;

import edu.asu.diging.vspace.core.model.ILocalizedText;
import edu.asu.diging.vspace.core.model.LocalizedTexts;

/**
 * Model for Exhibition About Page
 * 
 * @author Avirup Biswas
 *
 */
@Entity
public class ExhibitionAboutPage extends VSpaceElement {
    @Id
    @GeneratedValue(generator = "exh_abtpg_id_generator")
    @GenericGenerator(name = "exh_abtpg_id_generator", parameters = @Parameter(name = "prefix", value = "EXHABT"), strategy = "edu.asu.diging.vspace.core.data.IdGenerator")
    private String id;
    
    @Lob
    private String title;
    
    @Lob
    private String aboutPageText;
    
    @OneToMany(targetEntity = LocalizedText.class, cascade={CascadeType.ALL})
    @JoinTable(name="AboutPage_LocText_titles",  
        joinColumns = @JoinColumn(name = "ExhibitionAboutPage_Id", referencedColumnName="id")
    )
    private List<ILocalizedText> localizedTitles = new ArrayList<ILocalizedText>();

    @OneToMany(targetEntity = LocalizedText.class, cascade={CascadeType.ALL})
    @JoinTable(name="AboutPage_LocText_descriptions",
        joinColumns = @JoinColumn(name = "ExhibitionAboutPage_Id", referencedColumnName="id")
    )
    private List<ILocalizedText> localizedDescriptions = new ArrayList<ILocalizedText>();

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }

    public String getAboutPageText() {
        return aboutPageText;
    }
    
    public void setAboutPageText(String aboutPageText) {
        this.aboutPageText = aboutPageText;
    }

    public List<ILocalizedText> getExhibitionTitles() {
        return localizedTitles;
    }

    public void setExhibitionTitles(List<ILocalizedText> exhibitionTitles) {
        this.localizedTitles = exhibitionTitles;
    }

    public List<ILocalizedText> getExhibitionTextDescriptions() {
        return localizedDescriptions;
    }

    public void setExhibitionTextDescriptions(List<ILocalizedText> exhibitionTextDescriptions) {
        this.localizedDescriptions = exhibitionTextDescriptions;
    }

    /*
     * (non-Javadoc)
     * 
     * @see
     * edu.asu.diging.vspace.core.model.impl.ITextBlock#htmlRenderedText()
     */
    public String htmlRenderedText() {
        Parser parser = Parser.builder().build();
        Node document = parser.parse(aboutPageText);
        HtmlRenderer renderer = HtmlRenderer.builder().build();
        return renderer.render(document);
    }

    /**
     * Get the title of the about page in the given language.
     * 
     * @param languageCode        The language code to get the title in
     * @param defaultLanguageCode The language code to fall back to
     * @return The title in the given language, else in the default language,
     *         else the about page's title
     */
    public String getLocalizedTitle(String languageCode, String defaultLanguageCode) {
        return LocalizedTexts.getText(localizedTitles, languageCode, defaultLanguageCode, title);
    }

    /**
     * Get the text of the about page in the given language, rendered as HTML.
     * 
     * @param languageCode        The language code to get the text in
     * @param defaultLanguageCode The language code to fall back to
     * @return The rendered text in the given language, else in the default
     *         language, else the about page's text
     */
    public String getLocalizedHtmlRenderedText(String languageCode, String defaultLanguageCode) {
        String text = LocalizedTexts.getText(localizedDescriptions, languageCode, defaultLanguageCode, aboutPageText);
        Parser parser = Parser.builder().build();
        Node document = parser.parse(text);
        HtmlRenderer renderer = HtmlRenderer.builder().build();
        return renderer.render(document);
    }
}