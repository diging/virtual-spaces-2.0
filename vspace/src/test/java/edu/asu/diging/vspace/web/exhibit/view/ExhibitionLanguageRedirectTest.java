package edu.asu.diging.vspace.web.exhibit.view;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.ui.ExtendedModelMap;

import edu.asu.diging.vspace.core.model.IExhibition;
import edu.asu.diging.vspace.core.model.IExhibitionLanguage;
import edu.asu.diging.vspace.core.model.IModule;
import edu.asu.diging.vspace.core.model.ISequence;
import edu.asu.diging.vspace.core.model.ISlide;
import edu.asu.diging.vspace.core.model.ISpace;
import edu.asu.diging.vspace.core.model.impl.SequenceHistory;
import edu.asu.diging.vspace.core.services.IExhibitionManager;
import edu.asu.diging.vspace.core.services.IModuleManager;
import edu.asu.diging.vspace.core.services.ISequenceManager;
import edu.asu.diging.vspace.core.services.ISpaceManager;

/**
 * Checks that the language selected in the public exhibition is kept when a
 * visitor enters a module, and that the default language is used otherwise.
 */
public class ExhibitionLanguageRedirectTest {

    private static final String SPACE_ID = "SPA000000001";
    private static final String MODULE_ID = "MOD000000001";
    private static final String SEQUENCE_ID = "SEQ000000001";
    private static final String SLIDE_ID = "SLI000000001";

    @Mock
    private IModuleManager moduleManager;

    @Mock
    private ISpaceManager spaceManager;

    @Mock
    private ISequenceManager sequenceManager;

    @Mock
    private IExhibitionManager exhibitionManager;

    @Mock
    private SequenceHistory sequenceHistory;

    @InjectMocks
    private ExhibitionModuleController moduleController;

    @InjectMocks
    private ExhibitionSequencesController sequencesController;

    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);

        ISpace space = mock(ISpace.class);
        ISequence sequence = mock(ISequence.class);
        ISlide slide = mock(ISlide.class);
        IModule module = mock(IModule.class);
        IExhibition exhibition = mock(IExhibition.class);
        IExhibitionLanguage english = mock(IExhibitionLanguage.class);

        when(spaceManager.getSpace(SPACE_ID)).thenReturn(space);
        when(moduleManager.getModule(MODULE_ID)).thenReturn(module);
        when(module.getStartSequence()).thenReturn(sequence);
        when(sequence.getId()).thenReturn(SEQUENCE_ID);
        when(moduleManager.checkIfSequenceExists(MODULE_ID, SEQUENCE_ID)).thenReturn(sequence);
        when(sequenceManager.getSequence(SEQUENCE_ID)).thenReturn(sequence);
        when(sequence.getSlides()).thenReturn(List.of(slide));
        when(slide.getId()).thenReturn(SLIDE_ID);
        when(exhibitionManager.getStartExhibition()).thenReturn(exhibition);
        when(exhibitionManager.getDefaultLanguage(exhibition)).thenReturn(english);
        when(english.getCode()).thenReturn("en");
    }

    @Test
    public void test_module_keepsSelectedLanguage() throws Exception {
        String view = moduleController.module(MODULE_ID, SPACE_ID, null, "fr", new ExtendedModelMap());
        assertEquals("redirect:/exhibit/" + SPACE_ID + "/module/" + MODULE_ID + "/sequence/" + SEQUENCE_ID + "/fr", view);
    }

    @Test
    public void test_module_withoutLanguage() throws Exception {
        String view = moduleController.module(MODULE_ID, SPACE_ID, null, null, new ExtendedModelMap());
        assertEquals("redirect:/exhibit/" + SPACE_ID + "/module/" + MODULE_ID + "/sequence/" + SEQUENCE_ID, view);
    }

    @Test
    public void test_module_previewKeepsSelectedLanguage() throws Exception {
        String view = moduleController.module(MODULE_ID, SPACE_ID, "EXH_PREVIEW_1", "fr", new ExtendedModelMap());
        assertEquals("redirect:/preview/EXH_PREVIEW_1/" + SPACE_ID + "/module/" + MODULE_ID + "/sequence/" + SEQUENCE_ID + "/fr", view);
    }

    @Test
    public void test_sequence_keepsSelectedLanguage() throws Exception {
        String view = sequencesController.sequence(new ExtendedModelMap(), SEQUENCE_ID, MODULE_ID, SPACE_ID, null, "fr",
                null, null, null);
        assertEquals("redirect:/exhibit/{spaceId}/module/{moduleId}/sequence/{sequenceId}/slide/" + SLIDE_ID
                + "/fr?branchingPoint=&previousSequenceId=", view);
    }

    @Test
    public void test_sequence_withoutLanguageUsesDefault() throws Exception {
        String view = sequencesController.sequence(new ExtendedModelMap(), SEQUENCE_ID, MODULE_ID, SPACE_ID, null, null,
                null, null, null);
        assertEquals("redirect:/exhibit/{spaceId}/module/{moduleId}/sequence/{sequenceId}/slide/" + SLIDE_ID
                + "/en?branchingPoint=&previousSequenceId=", view);
    }
}
