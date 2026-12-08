package edu.asu.diging.vspace.web.staff;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import edu.asu.diging.vspace.core.model.ExhibitionSpaceOrderMode;
import edu.asu.diging.vspace.core.services.IExhibitionManager;


@Controller
public class UpdateStaffSpaceOrderModeController {
    
    @Autowired
    private IExhibitionManager exhibitionManager;
    
    @RequestMapping(value = "/staff/space/order/mode", method = RequestMethod.POST)
    public String updateSpaceOrderMode(@RequestParam ExhibitionSpaceOrderMode spaceOrderMode, RedirectAttributes attributes) {
        exhibitionManager.updateSpaceOrderMode(spaceOrderMode);
        attributes.addFlashAttribute("alertType", "success");
        attributes.addFlashAttribute("message", "Space display order has been updated.");
        attributes.addFlashAttribute("showAlert", "true");
        return "redirect:/staff/exhibit/config";
    }
}
