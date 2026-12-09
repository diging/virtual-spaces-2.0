package edu.asu.diging.vspace.core.services.impl;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.commonmark.node.Node;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.text.TextContentRenderer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import edu.asu.diging.vspace.core.exception.FileStorageException;
import edu.asu.diging.vspace.core.exception.SequenceNotFoundException;
import edu.asu.diging.vspace.core.exception.SlideNotFoundException;
import edu.asu.diging.vspace.core.exception.SlidesInSequenceNotFoundException;
import edu.asu.diging.vspace.core.file.IStorageEngine;
import edu.asu.diging.vspace.core.file.IStorageManager;
import edu.asu.diging.vspace.core.model.IBranchingPoint;
import edu.asu.diging.vspace.core.model.IContentBlock;
import edu.asu.diging.vspace.core.model.IExhibition;
import edu.asu.diging.vspace.core.model.IModule;
import edu.asu.diging.vspace.core.model.IModuleLink;
import edu.asu.diging.vspace.core.model.ISequence;
import edu.asu.diging.vspace.core.model.ISlide;
import edu.asu.diging.vspace.core.model.ISpace;
import edu.asu.diging.vspace.core.model.ITextBlock;
import edu.asu.diging.vspace.core.model.IVSImage;
import edu.asu.diging.vspace.core.model.IVideoBlock;
import edu.asu.diging.vspace.core.model.display.DisplayType;
import edu.asu.diging.vspace.core.model.display.impl.SearchIndexEntry;
import edu.asu.diging.vspace.core.model.display.ExternalLinkDisplayMode;
import edu.asu.diging.vspace.core.model.display.IExternalLinkDisplay;
import edu.asu.diging.vspace.core.model.display.ILinkDisplay;
import edu.asu.diging.vspace.core.model.display.IModuleLinkDisplay;
import edu.asu.diging.vspace.core.model.display.ISpaceLinkDisplay;
import edu.asu.diging.vspace.core.model.impl.BranchingPoint;
import edu.asu.diging.vspace.core.model.impl.SequenceHistory;
import edu.asu.diging.vspace.core.model.impl.Space;
import edu.asu.diging.vspace.core.model.impl.SpaceStatus;
import edu.asu.diging.vspace.core.services.IExhibitionManager;
import edu.asu.diging.vspace.core.services.IExternalLinkManager;
import edu.asu.diging.vspace.core.services.IImageBlockManager;
import edu.asu.diging.vspace.core.services.IModuleLinkManager;
import edu.asu.diging.vspace.core.services.IModuleManager;
import edu.asu.diging.vspace.core.services.IRenderingManager;
import edu.asu.diging.vspace.core.services.ISequenceManager;
import edu.asu.diging.vspace.core.services.ISlideManager;
import edu.asu.diging.vspace.core.services.ISpaceDisplayManager;
import edu.asu.diging.vspace.core.services.ISpaceLinkManager;
import edu.asu.diging.vspace.core.services.ISpaceManager;
import edu.asu.diging.vspace.core.services.ISpaceTextBlockManager;
import edu.asu.diging.vspace.core.services.IVideoBlockManager;

@Service
public class RenderingManager implements IRenderingManager {
    
    private final Logger logger = LoggerFactory.getLogger(getClass());
       
    @Autowired
    private IModuleManager moduleManager;

    @Autowired
    private ISlideManager slideManager;

    @Autowired
    private ISequenceManager sequenceManager;
    
    @Autowired
    @Qualifier("storageEngineDownloads")
    private IStorageEngine storageEngineDownloads;
    
    @Autowired
    private SpringTemplateEngine springTemplateEngine;

    @Autowired
    private ISpaceDisplayManager spaceDisplayManager;

    @Autowired
    private IExhibitionManager exhibitManager;

    @Autowired
    private IModuleLinkManager moduleLinkManager;

    @Autowired
    private ISpaceLinkManager spaceLinkManager;

    @Autowired
    private IExternalLinkManager externalLinkManager;
    
    @Autowired
    private ISpaceManager spaceManager;
    
    @Autowired
    private IStorageManager storageManager;
    
    @Autowired
    private IImageBlockManager imageBlockManager;

    @Autowired
    private IVideoBlockManager videoBlockManager;

    @Autowired
    private ISpaceTextBlockManager spaceTextBlockManager;

    private final String IMAGES_FOLDER_NAME = "images";

    private final String VIDEOS_FOLDER_NAME = "videos";

    private final String SEARCH_TYPE_SPACE = "Space";

    private final String SEARCH_TYPE_MODULE = "Module";

    private final String SEARCH_TYPE_SLIDE = "Slide";
       
    private final String SPACE_DOWNLOAD_TEMPLATE = "exhibition/downloads/spaceDownloadTemplate";
    
    private final String SLIDE_DOWNLOAD_TEMPLATE = "exhibition/downloads/slideDownloadTemplate";
    
    private final String PAGE_EXTENSION = ".html"; 
    
    private final String ERROR_PAGE_404 = "exhibition/downloads/page404Template";

    private static final String LINK_KIND_SPACE = "space";

    private static final String LINK_KIND_MODULE = "module";

    private static final String LINK_KIND_EXTERNAL = "external";
    
    /**
     * Creates a snapshot of the given space and related modules into exhibitionFolder.
     * 
     * @param space                the space object 
     * @param exhibitionFolderName the folder name of the exhibition where space contents will be stored           
     * @throws FileStorageException if an error occurs while storing files
     */
    @Override
    public void createSpaceSnapshot(Space space, String exhibitionFolderName) throws FileStorageException {
        createSpaceSnapshot(space, exhibitionFolderName, new LinkedHashMap<>());
    }

    /**
     * Creates a snapshot of the given space and related modules into exhibitionFolder
     * and adds an entry for the space and every exported module and slide to searchIndex.
     * A module or slide that is already in searchIndex (because it is also linked from
     * another space) gets a link to its page in this space instead of a second entry.
     * 
     * @param space                the space object 
     * @param exhibitionFolderName the folder name of the exhibition where space contents will be stored
     * @param searchIndex          the search entries of the exported pages, by type and id
     * @throws FileStorageException if an error occurs while storing files
     */
    @Override
    public void createSpaceSnapshot(Space space, String exhibitionFolderName, Map<String, SearchIndexEntry> searchIndex) throws FileStorageException {
        
        String spaceId = space.getId();
        String spaceFolderName = exhibitionFolderName + File.separator + spaceId;
        storageEngineDownloads.createFolder(spaceFolderName);
        
        byte[] fileContent = renderSpace(spaceId);
        storageEngineDownloads.storeFile(fileContent, spaceId + PAGE_EXTENSION, spaceFolderName );
        
        String imagesFolder = spaceFolderName + File.separator  + IMAGES_FOLDER_NAME;
        storageEngineDownloads.createFolder(imagesFolder); 

        // Copies the space image
        copyImage(space.getImage(), imagesFolder);

        // Copies the images used as link markers on the space
        List<ILinkDisplay> linkDisplays = new ArrayList<>();
        linkDisplays.addAll(spaceLinkManager.getLinkDisplays(spaceId));
        linkDisplays.addAll(moduleLinkManager.getLinkDisplays(spaceId));
        linkDisplays.addAll(externalLinkManager.getLinkDisplays(spaceId));
        for (ILinkDisplay linkDisplay : linkDisplays) {
            if (linkDisplay.getType() == DisplayType.IMAGE) {
                copyImage(linkDisplay.getImage(), imagesFolder);
            }
        }

        // Copies the exhibition's default link images, which are used for links without an own image
        IExhibition exhibition = exhibitManager.getStartExhibition();
        for (String kind : new String[] { LINK_KIND_SPACE, LINK_KIND_MODULE, LINK_KIND_EXTERNAL }) {
            IVSImage defaultImage = getDefaultLinkImage(exhibition, kind);
            if (defaultImage != null) {
                copyImage(defaultImage, imagesFolder);
            }
        }

        List<IModuleLink> moduleLinks = space.getModuleLinks();

        StringBuilder spaceText = new StringBuilder();
        spaceTextBlockManager.getSpaceTextBlockDisplays(spaceId).forEach(
                textBlock -> spaceText.append(markdownToPlainText(textBlock.getSpaceTextBlock().getText())).append(" "));
        addSearchEntry(searchIndex, SEARCH_TYPE_SPACE, spaceId, space.getName(), null,
                joinText(space.getDescription(), spaceText.toString()), spaceId + "/" + spaceId + PAGE_EXTENSION, null);

        moduleLinks.forEach(moduleLink -> {
            IModule module =   moduleLink.getModule();
            createModuleSnapshot(module, space,  imagesFolder, spaceFolderName, searchIndex);
        });
    }
    
    /**
     * Copies an image into the snapshot. A missing image file is logged and skipped, so that one
     * broken image does not stop the whole exhibition from being exported.
     *
     * @param image        the image to copy
     * @param imagesFolder the folder the image is copied to
     */
    private void copyImage(IVSImage image, String imagesFolder) {
        try {
            storageManager.copyImage(image, imagesFolder);
        } catch (FileStorageException e) {
            logger.error("Failed to copy image " + image.getId() + " to folder: " + imagesFolder, e);
        }
    }

    /**
     * Renders the given space.
     * 
     * @param spaceId                the space id to be rendered
     * @return byte array as a rendered space content
     * @throws FileStorageException 
     */
    private byte[] renderSpace(String spaceId) throws FileStorageException {

        Context thymeleafContext = new Context();
        populateContextForSpace(thymeleafContext, spaceId);
        String response = springTemplateEngine.process(SPACE_DOWNLOAD_TEMPLATE, thymeleafContext);
        return response.getBytes();
    }

    /**
     * 
     * Creates a snapshot of the given module and related slides into space folder path.
     * 
     * @param module            the {@link IModule} object indicating the module
     * @param space             the {@link ISpace} object 
     * @param imagesFolder      the folder where the module's images will be stored
     * @param spaceFolderName   the folder where the module's content will be stored
     * @param searchIndex       the list the search entries of the exported pages are added to
     * 
     */
    private void createModuleSnapshot(IModule module, ISpace space, String imagesFolder, String spaceFolderName,
            Map<String, SearchIndexEntry> searchIndex) {
        ISequence startSequence = module.getStartSequence();
        String moduleStartPage = getModuleStartPage(module);
        if (moduleStartPage != null) {
            addSearchEntry(searchIndex, SEARCH_TYPE_MODULE, module.getId(), module.getName(), null,
                    module.getDescription(), space.getId() + "/" + moduleStartPage, space.getName());
        }
        if (startSequence != null) {
            try {
                Set<String> visitedSequences = new HashSet<String>();
                createSequencesSnapshot(startSequence, module, space, spaceFolderName, imagesFolder, visitedSequences, searchIndex);
            } catch (FileStorageException e) {
                logger.error("Could not download Module: " + module.getId() + " in Space: " + space.getId(), e);
                // Note: This error occurs during async snapshot generation. Users are notified
                // through the SnapshotTask completion status if the overall snapshot fails.
                // Individual module failures are logged for admin review.
            }
        }
    }
       
    /**
     *
     * Recursively creates snapshots of the given sequence and any branching sequences.
     * This method processes slides within a sequence and follows branching points to
     * recursively process connected sequences, using visitedSequences to prevent infinite loops.
     *
     * @param sequence           the {@link ISequence} object to process
     * @param module             the {@link IModule} object
     * @param space              the {@link ISpace} object
     * @param spaceFolderName    the space folder name where space content will be stored
     * @param imagesFolderName   the images folder name where images will be stored
     * @param visitedSequences   set of already processed sequence IDs to prevent infinite recursion
     * @param searchIndex        the list the search entries of the exported pages are added to
     * @throws FileStorageException if an error occurs while storing snapshot files
     *
     */
    private void createSequencesSnapshot(ISequence sequence, IModule module, ISpace space, String spaceFolderName,
            String imagesFolderName, Set<String> visitedSequences, Map<String, SearchIndexEntry> searchIndex) throws FileStorageException {
        List<ISlide> slides = sequence.getSlides();
        visitedSequences.add(sequence.getId());
        slides.forEach(slide -> {
            createSlideSnapshot(slide, sequence, module, space, spaceFolderName, imagesFolderName, searchIndex);
            if(slide instanceof BranchingPoint) {              
                ((BranchingPoint) slide).getChoices().forEach(choice -> {
                    //to prevent infinite loop because of branching to previous sequences 
                    if(!visitedSequences.contains(choice.getSequence().getId())) {
                        try {
                            createSequencesSnapshot(choice.getSequence(), module, space, spaceFolderName, imagesFolderName, visitedSequences, searchIndex);
                        } catch (FileStorageException e) {
                            logger.error("Could not download Sequence",e);
                        } 
                    }
                });
            }
        });
    }
    
    private void createSlideSnapshot(ISlide slide, ISequence sequence, IModule module, ISpace space, String spaceFolderName,
            String imagesFolderName, Map<String, SearchIndexEntry> searchIndex){
        List<IContentBlock> contentBlocks = slide.getContents();
        StringBuilder slideText = new StringBuilder();
        contentBlocks.forEach(contentBlock -> {
            if(contentBlock!= null) {
                if(contentBlock instanceof ITextBlock) {
                    slideText.append(markdownToPlainText(((ITextBlock) contentBlock).getText())).append(" ");
                }
                if(imageBlockManager.getContentBlock(contentBlock.getId())!= null) {
                    IVSImage image = imageBlockManager.getContentBlock(contentBlock.getId()).getImage();
                    try {
                        storageManager.copyImage(image, imagesFolderName);
                    } catch (FileStorageException e) {
                        logger.error("Failed to copy image to folder: " + imagesFolderName, e);
                    }
                }
                IVideoBlock videoBlock = videoBlockManager.getContentBlock(contentBlock.getId());
                if(videoBlock != null) {
                    if(videoBlock.getVideo() != null && videoBlock.getVideo().getTitle() != null) {
                        slideText.append(videoBlock.getVideo().getTitle()).append(" ");
                    }
                    String videosFolderName = spaceFolderName + File.separator + VIDEOS_FOLDER_NAME;
                    try {
                        storageEngineDownloads.createFolder(videosFolderName);
                        storageManager.copyVideo(videoBlock.getVideo(), videosFolderName);
                    } catch (FileStorageException e) {
                        logger.error("Failed to copy video to folder: " + videosFolderName, e);
                    }
                }
                
            }
        });
        try {
            String slideId = slide.getId();
            byte[] fileContent = renderSlide(slideId, space.getId(), module.getId(), sequence.getId());
            storageEngineDownloads.storeFile(fileContent, slideId + PAGE_EXTENSION,spaceFolderName );
            addSearchEntry(searchIndex, SEARCH_TYPE_SLIDE, slideId, slide.getName(), module.getName(),
                    joinText(slide.getDescription(), slideText.toString()), space.getId() + "/" + slideId + PAGE_EXTENSION,
                    space.getName());
        } catch (FileStorageException e) {
            logger.error("Could not store template for the slide", e);
        }
    }

    /**
     * 
     * Renders a slide to a byte array.
     * 
     * @param slideId                the slide id       
     * @param spaceId                the id of the space to be rendered 
     * @param moduleId               the id of the module containing the slide
     * @param sequenceId             the id of the sequence containing the slide
     * @throws FileStorageException 
     */
    private byte[] renderSlide(String slideId, String spaceId, String moduleId, String sequenceId ) throws FileStorageException {
        Context thymeleafContext = new Context();
        try {
            populateContextForSlide(thymeleafContext, spaceId, moduleId, sequenceId, slideId );            
            return springTemplateEngine.process(SLIDE_DOWNLOAD_TEMPLATE, thymeleafContext).getBytes();
        } catch (SlidesInSequenceNotFoundException  | SequenceNotFoundException | SlideNotFoundException e ) {
            logger.error("Could not add html page for slide" , e);
            return springTemplateEngine.process(ERROR_PAGE_404, thymeleafContext).getBytes();
        }
    }
    
    /**
     *@see IRenderingManager#populateContextForSlide(Context, String, String, String, String)
     */
    private void populateContextForSlide(Context context, String spaceId, String moduleId, String sequenceId, String slideId) 
            throws SlidesInSequenceNotFoundException, SequenceNotFoundException, SlideNotFoundException {
        IModule module = moduleManager.getModule(moduleId);
        context.setVariable("module", module);
        // shown in the navbar
        context.setVariable("exhibition", exhibitManager.getStartExhibition());
        
        String startSequenceId = module.getStartSequence().getId();
        context.setVariable("startSequenceId", startSequenceId);
        
        ISequence sequenceExist=moduleManager.checkIfSequenceExists(moduleId, sequenceId);
        if (sequenceExist==null) {
            throw new SequenceNotFoundException(sequenceId);
        }
        
        List<ISlide> sequenceSlides = sequenceManager.getSequence(sequenceId).getSlides();
        boolean slideExist = sequenceSlides.stream().anyMatch(slide -> slide.getId().equals(slideId));
        if (!slideExist) {
            throw new SlideNotFoundException(slideId);
        }

        if (sequenceSlides.size() == 0) {
            throw new SlidesInSequenceNotFoundException();
        }
        context.setVariable("firstSlide", module.getStartSequence().getSlides().get(0).getId());
        
        ISlide currentSlide = slideManager.getSlide(slideId);
        int slideIndex = sequenceSlides.indexOf(currentSlide);

        int slideSize = sequenceSlides.size();
        
        String prevSlideId = (slideIndex > 0) ? sequenceSlides.get(slideIndex - 1).getId() : "";
        String nextSlideId = (slideSize > slideIndex + 1) ? sequenceSlides.get(slideIndex + 1).getId() : "";

        context.setVariable("sequences",moduleManager.getModuleSequences(moduleId));
        context.setVariable("sequence",sequenceExist);
        context.setVariable("slides", sequenceSlides);
        context.setVariable("currentSequenceId", sequenceId);
        context.setVariable("nextSlide", nextSlideId);
        context.setVariable("prevSlide", prevSlideId);
        context.setVariable("currentSlideCon", currentSlide);
        context.setVariable("numOfSlides", sequenceSlides.size());
        context.setVariable("currentNumOfSlide", slideIndex + 1);
        context.setVariable("spaceId", spaceId);
        context.setVariable("spaceName", spaceManager.getSpace(spaceId).getName());
        if(currentSlide instanceof BranchingPoint) {
            context.setVariable("choices", ((IBranchingPoint)currentSlide).getChoices());
        } 
    }
    
    /**
     * Populates context with variables to process space template
     * 
     * @param context the Thymeleaf context to populate
     * @param id the space id
     */
    private void populateContextForSpace(Context context, String id) {

        ISpace space = spaceManager.getSpace(id);
        IExhibition exhibition = exhibitManager.getStartExhibition();
        List<IModuleLinkDisplay> moduleLinks = moduleLinkManager.getLinkDisplays(id);
        List<IExternalLinkDisplay> externalLinks = externalLinkManager.getLinkDisplays(id);
        context.setVariable("isSpacePublished", true);
        context.setVariable("exhibitionConfig", exhibition);
        // shown in the navbar
        context.setVariable("exhibition", exhibition);
        context.setVariable("space", space);
        context.setVariable("moduleList", moduleLinks);
        // Only published spaces are part of the snapshot, so links to any other space would be broken.
        // Links whose target space was deleted have no target and are skipped as well.
        List<ISpaceLinkDisplay> filteredSpaceLinks = spaceLinkManager.getLinkDisplays(id).stream()
                .filter(spaceLinkDisplayObj -> {
                    ISpace targetSpace = spaceLinkDisplayObj.getLink().getTargetSpace();
                    return targetSpace != null && SpaceStatus.PUBLISHED.equals(targetSpace.getSpaceStatus())
                            && !targetSpace.isHideIncomingLinks();
                })
                .collect(Collectors.toList());
        context.setVariable("spaceLinks", filteredSpaceLinks);
        context.setVariable("display", spaceDisplayManager.getBySpace(space));
        context.setVariable("externalLinkList", externalLinks);

        List<Map<String, Object>> linkMarkers = new ArrayList<>();
        filteredSpaceLinks.forEach(spaceLink -> {
            String targetSpaceId = spaceLink.getLink().getTargetSpace().getId();
            linkMarkers.add(createLinkMarker(spaceLink, LINK_KIND_SPACE, spaceLink.getLink().getName(),
                    "../" + targetSpaceId + "/" + targetSpaceId + PAGE_EXTENSION, false,
                    getDefaultLinkImage(exhibition, LINK_KIND_SPACE)));
        });
        moduleLinks.forEach(moduleLink -> {
            String moduleStartPage = getModuleStartPage(moduleLink.getLink().getModule());
            if (moduleStartPage != null) {
                linkMarkers.add(createLinkMarker(moduleLink, LINK_KIND_MODULE, moduleLink.getLink().getName(),
                        moduleStartPage, false, getDefaultLinkImage(exhibition, LINK_KIND_MODULE)));
            }
        });
        externalLinks.forEach(externalLink -> linkMarkers.add(createLinkMarker(externalLink, LINK_KIND_EXTERNAL,
                externalLink.getExternalLink().getName(), externalLink.getExternalLink().getExternalLink(),
                externalLink.getHowToOpen() != ExternalLinkDisplayMode.SAMEWINDOW,
                getDefaultLinkImage(exhibition, LINK_KIND_EXTERNAL))));
        context.setVariable("linkMarkers", linkMarkers);

        List<Map<String, Object>> spaceTextBlocks = spaceTextBlockManager.getSpaceTextBlockDisplays(id).stream()
                .map(textBlock -> {
                    Map<String, Object> block = new HashMap<>();
                    block.put("text", textBlock.getSpaceTextBlock().getText());
                    block.put("x", textBlock.getPositionX());
                    block.put("y", textBlock.getPositionY());
                    block.put("width", textBlock.getWidth());
                    block.put("height", textBlock.getHeight());
                    block.put("textColor", textBlock.getTextColor());
                    block.put("borderColor", textBlock.getBorderColor());
                    return block;
                }).collect(Collectors.toList());
        context.setVariable("spaceTextBlocks", spaceTextBlocks);

        List<Map<String, String>> publishedSpaces = spaceManager.getSpacesWithStatus(SpaceStatus.PUBLISHED).stream()
                .map(publishedSpace -> {
                    Map<String, String> spaceEntry = new HashMap<>();
                    spaceEntry.put("name", publishedSpace.getName());
                    spaceEntry.put("href", "../" + publishedSpace.getId() + "/" + publishedSpace.getId() + PAGE_EXTENSION);
                    return spaceEntry;
                }).collect(Collectors.toList());
        context.setVariable("publishedSpaces", publishedSpaces);
    }

    /**
     * Creates the data needed to draw a link marker on the space image of a static page.
     *
     * @param linkDisplay the display information of the link
     * @param kind        "space", "module" or "external"
     * @param name        the label of the link
     * @param href        the relative or absolute url the link points to
     * @param newWindow   true if the link should be opened in a new window
     * @param defaultImage the exhibition's default image for this kind of link, or null if there is none
     * @return map with the marker data
     */
    private Map<String, Object> createLinkMarker(ILinkDisplay linkDisplay, String kind, String name, String href,
            boolean newWindow, IVSImage defaultImage) {
        Map<String, Object> marker = new HashMap<>();
        marker.put("kind", kind);
        marker.put("name", name);
        marker.put("href", href);
        marker.put("newWindow", newWindow);
        marker.put("x", linkDisplay.getPositionX());
        marker.put("y", linkDisplay.getPositionY());
        marker.put("rotation", linkDisplay.getRotation());
        marker.put("type", linkDisplay.getType() != null ? linkDisplay.getType().name() : null);
        IVSImage image = linkDisplay.getImage();
        if (linkDisplay.getType() == DisplayType.IMAGE && image != null) {
            marker.put("imageSrc", getImageSrc(image));
        }
        if (defaultImage != null) {
            marker.put("defaultImageSrc", getImageSrc(defaultImage));
        }
        return marker;
    }

    private String getImageSrc(IVSImage image) {
        return "./" + IMAGES_FOLDER_NAME + "/" + image.getId() + "/" + image.getFilename();
    }

    /**
     * Returns the default image the exhibition shows for links of the given kind, the same way the
     * live exhibition does: only if one was uploaded and it was not disabled.
     *
     * @param exhibition the exhibition, may be null
     * @param kind       "space", "module" or "external"
     * @return the default image or null if links of this kind have no default image
     */
    private IVSImage getDefaultLinkImage(IExhibition exhibition, String kind) {
        if (exhibition == null) {
            return null;
        }
        switch (kind) {
            case LINK_KIND_SPACE:
                return exhibition.isSpaceLinkDefaultImageDisabled() ? null : exhibition.getSpaceLinkDefaultImage();
            case LINK_KIND_MODULE:
                return exhibition.isModuleLinkDefaultImageDisabled() ? null : exhibition.getModuleLinkDefaultImage();
            case LINK_KIND_EXTERNAL:
                return exhibition.isExternalLinkDefaultImageDisabled() ? null : exhibition.getExternalLinkDefaultImage();
            default:
                return null;
        }
    }

    /**
     * Returns the page of the first slide of the module's start sequence.
     *
     * @param module the module
     * @return the file name of the first slide page or null if the module has no slides to show
     */
    private String getModuleStartPage(IModule module) {
        if (module == null || module.getStartSequence() == null) {
            return null;
        }
        List<ISlide> slides = module.getStartSequence().getSlides();
        if (slides == null || slides.isEmpty()) {
            return null;
        }
        return slides.get(0).getId() + PAGE_EXTENSION;
    }

    /**
     * Adds an exported page to the search index of the snapshot. A module or slide
     * is exported once for every space it is linked from, so if it is already in the
     * index only the link to its page in this space is added.
     * 
     * @param searchIndex the search entries, by type and id
     * @param type        the kind of page
     * @param id          the id of the space, module or slide
     * @param title       the title of the page
     * @param context     what the page belongs to; shown but not searched
     * @param text        the searchable text of the page
     * @param href        the path of the page relative to the exhibition folder
     * @param linkedFrom  the name of the space the page is linked from, or null
     */
    private void addSearchEntry(Map<String, SearchIndexEntry> searchIndex, String type, String id, String title,
            String context, String text, String href, String linkedFrom) {
        searchIndex.computeIfAbsent(type + ":" + id, key -> new SearchIndexEntry(id, type, title, context, text))
                .addLink(href, linkedFrom);
    }

    /**
     * Converts markdown to plain text, so markup does not show up in search results.
     * 
     * @param markdown the markdown text
     * @return the plain text
     */
    private String markdownToPlainText(String markdown) {
        if (markdown == null) {
            return "";
        }
        Node document = Parser.builder().build().parse(markdown);
        // HTML written into the markdown is kept as text by the renderer, so its tags are removed here
        return TextContentRenderer.builder().build().render(document)
                .replaceAll("(?is)<(script|style)[^>]*>.*?</\\1>", " ")
                .replaceAll("<[^>]*>", " ");
    }

    private String joinText(String first, String second) {
        return (first != null ? first : "") + " " + (second != null ? second : "");
    }
}
