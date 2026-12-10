package edu.asu.diging.vspace.web.publicpages;

import jakarta.servlet.http.HttpSession;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import edu.asu.diging.vspace.core.services.IExhibitionAboutPageManager;
import edu.asu.diging.vspace.core.services.ILanguageService;

@Controller
public class ExhibitionPublicAboutPageController {
    
    private Logger logger = LoggerFactory.getLogger(ExhibitionPublicAboutPageController.class);
    
    @Autowired
    private IExhibitionAboutPageManager aboutPageManager;
    
    @Autowired
    private ILanguageService languageService;
    
    @RequestMapping(value = "/exhibit/about")
    public String showPublicAboutPage(Model model,
            @RequestParam(value = "lang", required = false) String languageCode, HttpSession session) {
        // use the language picked on the exhibition pages, as the space and slide pages do
        if (languageCode != null) {
            session.setAttribute("selectedLanguage", languageCode);
        } else {
            languageCode = (String) session.getAttribute("selectedLanguage");
            if (languageCode == null) {
                languageCode = languageService.getDefaultLanguageCode();
            }
        }
        model.addAttribute("selectedLanguage", languageCode);
        model.addAttribute("defaultLanguageCode", languageService.getDefaultLanguageCode());
        model.addAttribute("exhibitionAboutPage", aboutPageManager.getExhibitionAboutPage());
        model.addAttribute("aboutPageConfigured", true);
        return "exhibition/aboutPagePublic";
    }

}
