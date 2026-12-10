package edu.asu.diging.vspace.core.model.impl;

import java.util.ArrayList;

import java.util.List;

import jakarta.persistence.Access;
import jakarta.persistence.AccessType;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinTable;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Transient;

import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.NotFound;
import org.hibernate.annotations.NotFoundAction;
import org.hibernate.annotations.Parameter;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import edu.asu.diging.vspace.core.model.IExternalLink;
import edu.asu.diging.vspace.core.model.ILocalizedText;
import edu.asu.diging.vspace.core.model.IModuleLink;
import edu.asu.diging.vspace.core.model.IPrefix;
import edu.asu.diging.vspace.core.model.ISpace;
import edu.asu.diging.vspace.core.model.ISpaceLink;
import edu.asu.diging.vspace.core.model.IVSImage;

@Entity
public class Space extends VSpaceElement implements ISpace {

    @Id
    @GeneratedValue(generator = "space_id_generator")
    @GenericGenerator(name = "space_id_generator", parameters = @Parameter(name = "prefix", value = IPrefix.SPACE_PREFIX), strategy = "edu.asu.diging.vspace.core.data.IdGenerator")
    private String id;

    private SpaceStatus spaceStatus;
    @Access(AccessType.PROPERTY)
    private boolean showUnpublishedLinks;

    private boolean hideIncomingLinks;

    @JsonIgnore
    @OneToMany(mappedBy = "sourceSpace", targetEntity = SpaceLink.class)
    private List<ISpaceLink> spaceLinks;

    @JsonIgnore
    @OneToMany(mappedBy = "space", targetEntity = ModuleLink.class)
    private List<IModuleLink> moduleLinks;

    @JsonIgnore
    @OneToMany(mappedBy = "space", targetEntity = ExternalLink.class)
    private List<IExternalLink> externalLinks;

    @OneToOne(targetEntity = VSImage.class)
    @NotFound(action = NotFoundAction.IGNORE)
    private IVSImage image;
    
    @OneToMany(targetEntity = LocalizedText.class, cascade={CascadeType.ALL})
    @JoinTable(name="Space_LangObj_names",  
        joinColumns = @JoinColumn(name = "Space_Id", referencedColumnName="id"),
        inverseJoinColumns = @JoinColumn(name = "LocalizedText_Id", referencedColumnName="id"))
    @JsonManagedReference()
    private List<ILocalizedText> spaceNames = new ArrayList<ILocalizedText>();
    
    @OneToMany(targetEntity = LocalizedText.class, cascade={CascadeType.ALL})
    @JoinTable(name="Space_LangObj_descriptions",
        joinColumns = @JoinColumn(name = "Space_Id", referencedColumnName="id"),
        inverseJoinColumns = @JoinColumn(name = "LocalizedText_Id", referencedColumnName="id")
    )
    @JsonManagedReference()
    private List<ILocalizedText> spaceDescriptions = new ArrayList<ILocalizedText>();
       
    @Transient
    private Boolean incomingLinks;
    
    /*
     * (non-Javadoc)
     * 
     * @see edu.asu.diging.vspace.core.model.impl.ISpacee#getId()
     */
    @Override
    public String getId() {
        return id;
    }

    /*
     * (non-Javadoc)
     * 
     * @see edu.asu.diging.vspace.core.model.impl.ISpacee#setId(java.lang.String)
     */
    @Override
    public void setId(String id) {
        this.id = id;
    }

    /*
     * (non-Javadoc)
     * 
     * @see edu.asu.diging.vspace.core.model.impl.ISpacee#getSpaceLinks()
     */
    @Override
    public List<ISpaceLink> getSpaceLinks() {
        return spaceLinks;
    }

    /*
     * (non-Javadoc)
     * 
     * @see
     * edu.asu.diging.vspace.core.model.impl.ISpacee#setSpaceLinks(java.util.List)
     */
    @Override
    public void setSpaceLinks(List<ISpaceLink> spaceLinks) {
        this.spaceLinks = spaceLinks;
    }

    /*
     * (non-Javadoc)
     * 
     * @see edu.asu.diging.vspace.core.model.impl.ISpacee#getModuleLinks()
     */
    @Override
    public List<IModuleLink> getModuleLinks() {
        return moduleLinks;
    }

    /*
     * (non-Javadoc)
     * 
     * @see
     * edu.asu.diging.vspace.core.model.impl.ISpacee#setModuleLinks(java.util.List)
     */
    @Override
    public void setModuleLinks(List<IModuleLink> moduleLinks) {
        this.moduleLinks = moduleLinks;
    }

    /*
     * (non-Javadoc)
     * 
     * @see edu.asu.diging.vspace.core.model.impl.ISpacee#getExternalLinks()
     */
    @Override
    public List<IExternalLink> getExternalLinks() {
        return externalLinks;
    }

    /*
     * (non-Javadoc)
     * 
     * @see
     * edu.asu.diging.vspace.core.model.impl.ISpacee#setExternalLinks(java.util.
     * List)
     */
    @Override
    public void setExternalLinks(List<IExternalLink> externalLinks) {
        this.externalLinks = externalLinks;
    }

    public IVSImage getImage() {
        return image;
    }

    public void setImage(IVSImage image) {
        this.image = image;
    }

    /*
     * (non-Javadoc)
     * 
     * @see edu.asu.diging.vspace.core.model.impl.Space#getSpaceStatus()
     */
    @Override
    public SpaceStatus getSpaceStatus() {
        return spaceStatus;
    }

    /*
     * (non-Javadoc)
     * 
     * @see
     * edu.asu.diging.vspace.core.model.impl.Space#setSpaceStatus(edu.asu.diging.
     * vspace.core.model.impl.SpaceStatus)
     */
    @Override
    public void setSpaceStatus(SpaceStatus spaceStatus) {
        this.spaceStatus = spaceStatus;
    }

    @Override
    public boolean isShowUnpublishedLinks() {
        return showUnpublishedLinks;
    }

    @Override
    @Access(AccessType.PROPERTY)
    public void setShowUnpublishedLinks(Boolean showUnpublishedLinks) {
        if (showUnpublishedLinks == null) {
            this.showUnpublishedLinks = false;
            return;
        }
        this.showUnpublishedLinks = showUnpublishedLinks;
    }

    public Boolean hasIncomingLinks() {
        return incomingLinks;
    }

    public void setIncomingLinks(Boolean incomingLinks) {
        this.incomingLinks = incomingLinks;
    }

    @Override
    public boolean isHideIncomingLinks() {
        return hideIncomingLinks;
    }

    @Override
    public void setHideIncomingLinks(boolean hideIncomingLinks) {
        this.hideIncomingLinks = hideIncomingLinks;
    }
    
    public List<ILocalizedText> getSpaceNames() {
        return spaceNames;
    }

    public void setSpaceNames(List<ILocalizedText> spaceNames) {
        this.spaceNames = spaceNames;
    }

    @Override
    public String getLocalizedName(String languageCode, String defaultLanguageCode) {
        return getLocalizedText(spaceNames, languageCode, defaultLanguageCode, getName());
    }

    @Override
    public String getLocalizedDescription(String languageCode, String defaultLanguageCode) {
        return getLocalizedText(spaceDescriptions, languageCode, defaultLanguageCode, getDescription());
    }

    private String getLocalizedText(List<ILocalizedText> localizedTexts, String languageCode,
            String defaultLanguageCode, String fallback) {
        String localizedText = findLocalizedText(localizedTexts, languageCode);
        if (localizedText == null) {
            localizedText = findLocalizedText(localizedTexts, defaultLanguageCode);
        }
        if (localizedText != null) {
            return localizedText;
        }
        return fallback != null ? fallback : "";
    }

    private String findLocalizedText(List<ILocalizedText> localizedTexts, String languageCode) {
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

    public List<ILocalizedText> getSpaceDescriptions() {
        return spaceDescriptions;
    }

    public void setSpaceDescriptions(List<ILocalizedText> spaceDescriptions) {
        this.spaceDescriptions = spaceDescriptions;
    }
}