package edu.asu.diging.vspace.core.services;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import edu.asu.diging.vspace.core.exception.BlockDoesNotExistException;
import edu.asu.diging.vspace.core.model.IBranchingPoint;
import edu.asu.diging.vspace.core.model.IChoice;
import edu.asu.diging.vspace.core.model.IExhibitionLanguage;
import edu.asu.diging.vspace.core.model.ILocalizedText;
import edu.asu.diging.vspace.core.model.IModule;
import edu.asu.diging.vspace.core.model.ISlide;
import edu.asu.diging.vspace.core.model.ISpace;
import edu.asu.diging.vspace.core.model.display.SlideType;
import edu.asu.diging.vspace.core.model.impl.LocalizedText;
import edu.asu.diging.vspace.core.model.impl.ContentBlock;
import edu.asu.diging.vspace.core.model.impl.Sequence;
import edu.asu.diging.vspace.core.model.impl.Slide;
import edu.asu.diging.vspace.web.staff.forms.LocalizedTextForm;
import edu.asu.diging.vspace.web.staff.forms.SlideForm;

public interface ISlideManager {

    ISlide getSlide(String slideId);

    ISlide createSlide(IModule module, SlideForm slideForm, SlideType type);

    ISlide updateSlide(ISlide slide);

    IBranchingPoint createBranchingPoint(IModule module, SlideForm slideForm, SlideType type);

    void updateBranchingPoint(IBranchingPoint branchingPoint, List<String> editedChoices);

    IChoice getChoice(String choiceId);

    void deleteSlideById(String slideId, String moduleId);

    List<Sequence> getSlideSequences(String slideId, String moduleId);
    
    Page<ISlide> findByNameOrDescription(Pageable requestedPage,String searchText);

    void updateNameAndDescription(ISlide slide, SlideForm slideForm);

    void addSlideLocalizedText(ISlide slide, LocalizedTextForm localizedTextFormData, List<ILocalizedText> localizedTextList);

    SlideForm getSlideForm(String slideId);

    LocalizedText getLanguageLocalizedSlideName(ISlide slide, IExhibitionLanguage language);

    LocalizedText getLanguageLocalizedSlideDescription(ISlide slide, IExhibitionLanguage language);

    /**
     * Adjusting the content order of the blocks of slide once it is dragged and
     * changed position.
     * 
     * @param contentBlockList - The list contains the blocks and the updated
     *                         content order corresponding to each blocks.
     */
    void updateContentOrder(List<ContentBlock> contentBlockList) throws BlockDoesNotExistException;
}
