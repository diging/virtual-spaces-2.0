package edu.asu.diging.vspace.core.model.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;

import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.NotFound;
import org.hibernate.annotations.NotFoundAction;
import org.hibernate.annotations.Parameter;
import org.springframework.data.jpa.repository.Query;

import com.fasterxml.jackson.annotation.JsonBackReference;

import edu.asu.diging.vspace.core.model.ExhibitionModes;
import edu.asu.diging.vspace.core.model.ExhibitionSpaceOrderMode;
import edu.asu.diging.vspace.core.model.IExhibition;
import edu.asu.diging.vspace.core.model.IExhibitionLanguage;
import edu.asu.diging.vspace.core.model.ISpace;
import edu.asu.diging.vspace.core.model.IVSImage;

/**
 * Represents an exhibition that can have a default start space.
 * 
 * @see edu.asu.diging.vspace.core.model.IExhibition
 * @author Namratha
 */
@Entity
public class Exhibition extends VSpaceElement implements IExhibition {

    @Id
    @GeneratedValue(generator = "exhibit_id_generator")
    @GenericGenerator(name = "exhibit_id_generator", parameters = @Parameter(name = "prefix", value = "EXH"), strategy = "edu.asu.diging.vspace.core.data.IdGenerator")
    private String id;
    
    @JsonBackReference()
    @OneToOne(targetEntity = Space.class)
    private ISpace startSpace;

    private String title;

    @Enumerated(EnumType.STRING)
    private ExhibitionModes mode;

    private String customMessage;
    
    @Enumerated(EnumType.STRING)
    private ExhibitionSpaceOrderMode spaceOrderMode;
    
    @OneToOne(targetEntity = SpacesCustomOrder.class)
    @JoinColumn(name = "Space_Custom_Order_Id", referencedColumnName = "id")
    private SpacesCustomOrder spacesCustomOrder;
    
    @OneToOne(targetEntity = VSImage.class)
    @NotFound(action = NotFoundAction.IGNORE)
    private IVSImage spaceLinkDefaultImage;
    
    @OneToOne(targetEntity = VSImage.class)
    @NotFound(action = NotFoundAction.IGNORE)
    private IVSImage moduleLinkDefaultImage;
    
    @OneToOne(targetEntity = VSImage.class)
    @NotFound(action = NotFoundAction.IGNORE)
    private IVSImage externalLinkDefaultImage;

    @Column(name = "space_link_default_image_disabled", nullable = false)
    private boolean spaceLinkDefaultImageDisabled = false;

    @Column(name = "module_link_default_image_disabled", nullable = false)
    private boolean moduleLinkDefaultImageDisabled = false;

    @Column(name = "external_link_default_image_disabled", nullable = false)
    private boolean externalLinkDefaultImageDisabled = false;

    private boolean aboutPageConfigured;
    
    @OneToMany(targetEntity = ExhibitionLanguage.class, mappedBy = "exhibition", cascade = CascadeType.ALL, orphanRemoval=true)
    private List<IExhibitionLanguage> languages = new ArrayList<IExhibitionLanguage>();

    private String previewId;

    /*
     * (non-Javadoc)
     * 
     * @see edu.asu.diging.vspace.core.model.IVSpaceElement#getId()
     */
    @Override
    public String getId() {
        return id;
    }

    /*
     * (non-Javadoc)
     * 
     * @see edu.asu.diging.vspace.core.model.IVSpaceElement#setId(java.lang.String)
     */
    @Override
    public void setId(String id) {
        this.id = id;
    }

    /*
     * (non-Javadoc)
     * 
     * @see edu.asu.diging.vspace.core.model.IExhibition#getSpace()
     */
    @Override
    public ISpace getStartSpace() {
        return this.startSpace;
    }

    /*
     * (non-Javadoc)
     * 
     * @see
     * edu.asu.diging.vspace.core.model.IExhibition#setSpace(edu.asu.diging.vspace.
     * core.model.ISpace)
     */
    @Override
    public void setStartSpace(ISpace space) {
        this.startSpace = space;
    }

    @Override
    public String getTitle() {
        return title;
    }

    @Override
    public void setTitle(String title) {
        this.title = title;
    }

    public ExhibitionModes getMode() {
        return mode;
    }

    public void setMode(ExhibitionModes mode) {
        this.mode = mode;
    }

    public String getCustomMessage() {
        return customMessage;
    }

    public void setCustomMessage(String customMessage) {
        this.customMessage = customMessage;
    }
    
    @Override
    public IVSImage getSpaceLinkDefaultImage() {
        return spaceLinkDefaultImage;
    }
    
    @Override
    public void setSpaceLinkDefaultImage(IVSImage spaceLinkDefaultImage) {
        this.spaceLinkDefaultImage = spaceLinkDefaultImage;
    }
    
    @Override
    public void deleteSpaceLinkDefaultImage() {
        this.spaceLinkDefaultImage = null;
    }
    
    @Override
    public void disableSpaceLinkDefaultImage() {
        this.spaceLinkDefaultImageDisabled = !this.spaceLinkDefaultImageDisabled;
    }
    
    @Override
    public IVSImage getModuleLinkDefaultImage() {
        return moduleLinkDefaultImage;
    }
    
    @Override
    public void setModuleLinkDefaultImage(IVSImage moduleLinkDefaultImage) {
        this.moduleLinkDefaultImage = moduleLinkDefaultImage;
    }
    
    @Override
    public void deleteModuleLinkDefaultImage() {
        this.moduleLinkDefaultImage = null;
    }
    
    @Override
    public void disableModuleLinkDefaultImage() {
        this.moduleLinkDefaultImageDisabled = !this.moduleLinkDefaultImageDisabled;
    }
    
    @Override
    public IVSImage getExternalLinkDefaultImage() {
        return externalLinkDefaultImage;
    }
    
    @Override
    public void setExternalLinkDefaultImage(IVSImage externalLinkDefaultImage) {
        this.externalLinkDefaultImage = externalLinkDefaultImage;
    }
    
    @Override
    public void deleteExternalLinkDefaultImage() {
        this.externalLinkDefaultImage = null;
    }
    
    @Override
    public void disableExternalLinkDefaultImage() {
        this.externalLinkDefaultImageDisabled = !this.externalLinkDefaultImageDisabled;
    }

    @Override
    public boolean isSpaceLinkDefaultImageDisabled() {
        return spaceLinkDefaultImageDisabled;
    }

    @Override
    public boolean isModuleLinkDefaultImageDisabled() {
        return moduleLinkDefaultImageDisabled;
    }

    @Override
    public boolean isExternalLinkDefaultImageDisabled() {
        return externalLinkDefaultImageDisabled;
    }

    @Override
    public ExhibitionSpaceOrderMode getSpaceOrderMode() {
        return spaceOrderMode;
    }

    @Override
    public void setSpaceOrderMode(ExhibitionSpaceOrderMode spaceOrderMode) {
        this.spaceOrderMode = spaceOrderMode;
    }
    
    @Override
    public SpacesCustomOrder getSpacesCustomOrder() {
        return spacesCustomOrder;
    }

    @Override
    public void setSpacesCustomOrder(SpacesCustomOrder spacesCustomOrder) {
        this.spacesCustomOrder = spacesCustomOrder;
    }
        
        
    public boolean isAboutPageConfigured() {
        return aboutPageConfigured;
    }
    
    @Override
    public void setAboutPageConfigured(boolean aboutPageConfigured) {
        this.aboutPageConfigured = aboutPageConfigured;
    }
    
    public List<IExhibitionLanguage> getLanguages() {
        return languages;
    }

    public void setLanguages(List<IExhibitionLanguage> languages) {
        this.languages = languages;
    }
   
    public String getPreviewId() {
        return previewId;
    }

    public void setPreviewId(String previewId) {
        this.previewId = previewId;
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        return Objects.equals(id, ((Exhibition) obj).id);
    }

}
