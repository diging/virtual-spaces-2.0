package edu.asu.diging.vspace.core.aspects;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.ui.Model;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.servlet.HandlerMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import edu.asu.diging.vspace.core.auth.impl.AuthenticationFacade;
import edu.asu.diging.vspace.core.model.ExhibitionModes;
import edu.asu.diging.vspace.core.model.IModule;
import edu.asu.diging.vspace.core.model.ISpace;
import edu.asu.diging.vspace.core.model.IdPrefix;
import edu.asu.diging.vspace.core.model.IExhibition;
import edu.asu.diging.vspace.core.model.IVSImage;
import edu.asu.diging.vspace.core.model.impl.Exhibition;
import edu.asu.diging.vspace.core.model.impl.SpaceStatus;
import edu.asu.diging.vspace.core.services.IExhibitionManager;
import edu.asu.diging.vspace.core.services.IExhibitionSpaceOrderUtility;
import edu.asu.diging.vspace.core.services.IModuleManager;
import edu.asu.diging.vspace.core.services.ISpaceManager;
import edu.asu.diging.vspace.core.services.ILanguageService;
import edu.asu.diging.vspace.web.exhibit.view.ExhibitionConstants;

@Component
@Aspect
public class ExhibitionDataAspect {

    @Autowired
    private IExhibitionManager exhibitionManager;

    @Autowired
    private ISpaceManager spaceManager;

    @Autowired
    private IModuleManager moduleManager;

    @Autowired
    private AuthenticationFacade authFacade;
    
    @Autowired
    private ILanguageService languageService;

    
    @Autowired
    private IExhibitionSpaceOrderUtility exhibitionSpaceOrderUtility;


    @After("execution(public * edu.asu.diging.vspace.web..*Controller.*(..))")
    public void setExhibition(JoinPoint jp) {
        Object[] args = jp.getArgs();
        MethodSignature signature = (MethodSignature) jp.getSignature();
        Class<?> returnType = signature.getReturnType();
        // only if there is a model object injected and if we're returning a string
        // (assuming that returning a string implies rendering of a view afterwards
        if (args != null && returnType == String.class) {
            for (Object obj : args) {
                if (obj instanceof Model && !(obj instanceof RedirectAttributes)) {
                    IExhibition exhibition = exhibitionManager.getStartExhibition();
                    if (!((Model) obj).containsAttribute("exhibition")) {
                        ((Model) obj).addAttribute("exhibition", exhibition);
                    }
                    if (!((Model) obj).containsAttribute("publishedSpaces")) {
                        List<ISpace> publishedSpaces = spaceManager.getSpacesWithStatus(SpaceStatus.PUBLISHED);
                        /*
                         * (non-Javadoc) Added to show spaces with null status and accommodate existing
                         * spaces with null space status
                         */
                        publishedSpaces.addAll(spaceManager.getSpacesWithStatus(null));
                        
                        // Apply language localization to published spaces for navigation
                        try {
                            HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
                            String selectedLanguage = request.getParameter("lang");
                            if (selectedLanguage == null && request.getSession() != null) {
                                selectedLanguage = (String) request.getSession().getAttribute("selectedLanguage");
                            }
                            if (selectedLanguage == null) {
                                selectedLanguage = languageService.getDefaultLanguageCode();
                            }
                            
                            // Localize space names for navigation
                            for (ISpace space : publishedSpaces) {
                                String localizedName = languageService.getLocalizedText(space.getSpaceNames(), selectedLanguage, languageService.getDefaultLanguageCode());
                                if (!localizedName.isEmpty()) {
                                    space.setName(localizedName);
                                }
                            }
                        } catch (Exception e) {
                            // If language localization fails, continue with original names
                        }
                        
                        publishedSpaces = spaceManager.sortPublishedSpacesByGivenOrder(publishedSpaces);
                        ((Model) obj).addAttribute("publishedSpaces", publishedSpaces);
                    }
                    // Add default link image flags (true = show the default image)
                    // Only check for showDefaultSpaceLinkImage as a guard - all three attributes
                    // are always added together, so checking one is sufficient to avoid re-adding
                    if (!((Model) obj).containsAttribute("showDefaultSpaceLinkImage") && exhibition != null) {
                        IVSImage spaceImg = exhibition.getSpaceLinkDefaultImage();
                        ((Model) obj).addAttribute("showDefaultSpaceLinkImage", spaceImg != null && !exhibition.isSpaceLinkDefaultImageDisabled());

                        IVSImage moduleImg = exhibition.getModuleLinkDefaultImage();
                        ((Model) obj).addAttribute("showDefaultModuleLinkImage", moduleImg != null && !exhibition.isModuleLinkDefaultImageDisabled());

                        IVSImage externalImg = exhibition.getExternalLinkDefaultImage();
                        ((Model) obj).addAttribute("showDefaultExternalLinkImage", externalImg != null && !exhibition.isExternalLinkDefaultImageDisabled());
                    }
                }
            }
        }
    }

    @Around("execution(public * edu.asu.diging.vspace.web.exhibit..*Controller.*(..))")
    public Object showExhibition(ProceedingJoinPoint jp) throws Throwable {
        Object[] args = jp.getArgs();
        MethodSignature signature = (MethodSignature) jp.getSignature();
        int indexOfModel = (Arrays.asList(signature.getParameterTypes())).indexOf(Model.class);
        Exhibition exhibition = (Exhibition) exhibitionManager.getStartExhibition();
        // If there is no exhibition, we go back to root url page.
        if (exhibition == null) {
            return "redirect:/";
        }
        // If no exhibition mode has been setup for existing exhibition, we skip modes
        // and aspects.
        if (exhibition.getMode() == null) {
            return jp.proceed();
        }
        Map<IdPrefix, String> ids = getIds(args, signature);
        String spaceId = ids.getOrDefault(IdPrefix.SPACEID, "");
        String moduleId = ids.getOrDefault(IdPrefix.MODULEID, "");
        return redirectRequest(jp, spaceId, moduleId, indexOfModel, exhibition);
    }

    /**
     * Based on exhibition mode, get the redirect page or pass control to
     * controller.
     * 
     * @param jp         The joinpoint variable, used to fetch request parameters
     *                   and proceed with the request.
     * @param spaceId    Current spaceId that is requested to be viewed by user.
     * @param moduleId   The moduleId that the user has requested to view.
     * @param modelIndex Index of the model information in the reuest parameters.
     * @param exhibition Current exhibition that is being shown to user.
     * @return returns the page to load upon aspect completion.
     * @throws Throwable
     */
    private Object redirectRequest(ProceedingJoinPoint jp, String spaceId, String moduleId, int modelIndex,
            Exhibition exhibition) throws Throwable {
        ISpace space = spaceManager.getSpace(spaceId);
        IModule module = moduleManager.getModule(moduleId);
        Object[] args = jp.getArgs();
        ExhibitionModes exhibitionMode = exhibition.getMode();
        // If exhibition is set to offline, set the custom message or default message.
        if (exhibitionMode.equals(ExhibitionModes.OFFLINE)) {
            String modeValue = exhibition.getCustomMessage().equals("") == false ? exhibition.getCustomMessage()
                    : exhibitionMode.getValue();
            ((Model) args[modelIndex]).addAttribute("modeValue", modeValue);
        }
        if (exhibition.isAboutPageConfigured()) {
            ((Model) args[modelIndex]).addAttribute("aboutPageConfigured", true);
        } else {
            ((Model) args[modelIndex]).addAttribute("aboutPageConfigured", false);
        }
        // If exhibition is set to maintenance, set the default message.
        if (exhibitionMode.equals(ExhibitionModes.MAINTENANCE)) {
            ((Model) args[modelIndex]).addAttribute("modeValue", exhibitionMode.getValue());
        }
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes())
                .getRequest();
        Map pathVariables = (Map) request.getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE);
        String previewId = (String) pathVariables.get(ExhibitionConstants.PREVIEW_ID);
        // If user is not logged in and exhibition is not active, show maintenance page.
        if (authFacade.getAuthenticatedUser() == null && !exhibitionMode.equals(ExhibitionModes.ACTIVE) && previewId==null) {
            return "/exhibition/maintenance";
        }
        // If the space and module Id is not found, show message on screen.
        if (space == null && module == null) {
            return "redirect:/exhibit/404";
        }
        // If user is logged in and exhibition is not active, show exhibition with pop
        // up message.
        if (authFacade.getAuthenticatedUser() != null && !exhibitionMode.equals(ExhibitionModes.ACTIVE)) {
            return jp.proceed();
        }
        return jp.proceed();
    }

    /**
     * Method to get the space or module id's from the request body.
     * 
     * @param args      The request parameters from the original request.
     * @param signature Contains the information about the arguments present in
     *                  args.
     * @return A map with spaceId and moduleId from the request args.
     */
    private Map<IdPrefix, String> getIds(Object[] args, MethodSignature signature) {
        Map<IdPrefix, String> res = new HashMap<>();
        for (int i = 0; i < signature.getParameterTypes().length; ++i) {
            if (signature.getParameterTypes()[i].equals(String.class)) {
                if (args[i] != null && ((String) args[i]).length() > 2) {
                    String prefix = ((String) args[i]).substring(0, 3);
                    if (prefix.equalsIgnoreCase(IdPrefix.SPACEID.getValue())) {
                        res.put(IdPrefix.SPACEID, (String) args[i]);
                    }
                    if (prefix.equalsIgnoreCase(IdPrefix.MODULEID.getValue())) {
                        res.put(IdPrefix.MODULEID, (String) args[i]);
                    }
                }
            }
        }
        return res;
    }
}
