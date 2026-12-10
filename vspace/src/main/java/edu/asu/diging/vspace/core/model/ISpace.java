package edu.asu.diging.vspace.core.model;

import java.util.List;

import edu.asu.diging.vspace.core.model.impl.SpaceStatus;

public interface ISpace extends IVSpaceElement {

    List<ISpaceLink> getSpaceLinks();

    void setSpaceLinks(List<ISpaceLink> spaceLinks);

    List<IModuleLink> getModuleLinks();

    void setModuleLinks(List<IModuleLink> moduleLinks);

    List<IExternalLink> getExternalLinks();

    void setExternalLinks(List<IExternalLink> externalLinks);

    IVSImage getImage();

    void setImage(IVSImage image);

    SpaceStatus getSpaceStatus();

    void setSpaceStatus(SpaceStatus status);

    boolean isShowUnpublishedLinks();
    
    boolean isHideIncomingLinks();

    void setShowUnpublishedLinks(Boolean showUnpublishedLinks);
    
    void setHideIncomingLinks(boolean hideIncomingLinks);
    
    List<ILocalizedText> getSpaceNames();
    
    void setSpaceNames(List<ILocalizedText> spaceNames);
    
    void setSpaceDescriptions(List<ILocalizedText> spaceDescriptions);
    
    List<ILocalizedText> getSpaceDescriptions() ;

    /**
     * Get the name of the space in the given language.
     * @param languageCode The language code to get the name in
     * @param defaultLanguageCode The language code to fall back to if there is no name in the given language
     * @return The name in the given language, else the name in the default language, else the space's name
     */
    String getLocalizedName(String languageCode, String defaultLanguageCode);

    /**
     * Get the description of the space in the given language.
     * @param languageCode The language code to get the description in
     * @param defaultLanguageCode The language code to fall back to if there is no description in the given language
     * @return The description in the given language, else the description in the default language, else the space's description
     */
    String getLocalizedDescription(String languageCode, String defaultLanguageCode);

}