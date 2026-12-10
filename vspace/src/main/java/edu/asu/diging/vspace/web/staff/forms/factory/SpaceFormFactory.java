package edu.asu.diging.vspace.web.staff.forms.factory;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Service;

import edu.asu.diging.vspace.core.factory.ISpaceFormFactory;
import edu.asu.diging.vspace.core.model.IExhibition;
import edu.asu.diging.vspace.core.model.ISpace;
import edu.asu.diging.vspace.core.services.IExhibitionManager;
import edu.asu.diging.vspace.web.staff.forms.LocalizedTextForm;
import edu.asu.diging.vspace.web.staff.forms.SpaceForm;

@Service
public class SpaceFormFactory implements ISpaceFormFactory {
    
    @Autowired
    private LocalizedTextFormFactory localizedTextFormCreation;
    
    @Autowired
    private IExhibitionManager exhibitionManager;

    /**
     * 
     * Creates new space form object
     * @param space
     * @return
     */
    @Override
    public SpaceForm createNewSpaceForm(ISpace space, IExhibition startExhibition) {
        SpaceForm spaceForm = new SpaceForm();
        spaceForm.setName(space.getName());
        spaceForm.setDescription(space.getDescription());
        
        if (startExhibition != null && startExhibition.getLanguages() != null && !startExhibition.getLanguages().isEmpty()) {
            startExhibition.getLanguages().forEach(language -> {
                if(language.isDefault()) {
                    spaceForm.setDefaultName(localizedTextFormCreation.createLocalizedTextForm(language, space.getSpaceNames()));
                    spaceForm.setDefaultDescription(localizedTextFormCreation.createLocalizedTextForm(language, space.getSpaceDescriptions()));                
                }
                else {
                    spaceForm.getNames().add(localizedTextFormCreation.createLocalizedTextForm(language, space.getSpaceNames()));               
                    spaceForm.getDescriptions().add(localizedTextFormCreation.createLocalizedTextForm(language, space.getSpaceDescriptions())); 
                }
            });
        } else {
            spaceForm.setDefaultName(new edu.asu.diging.vspace.web.staff.forms.LocalizedTextForm("", null, null, "Default"));
            spaceForm.setDefaultDescription(new edu.asu.diging.vspace.web.staff.forms.LocalizedTextForm("", null, null, "Default"));
        }
        
        // spaces created before texts could be given per language have no text in the default language yet
        useIfEmpty(spaceForm.getDefaultName(), space.getName());
        useIfEmpty(spaceForm.getDefaultDescription(), space.getDescription());
        return spaceForm;      
    }

    private void useIfEmpty(LocalizedTextForm localizedTextForm, String text) {
        if (localizedTextForm != null && (localizedTextForm.getText() == null || localizedTextForm.getText().isEmpty())) {
            localizedTextForm.setText(text);
        }
    }
}