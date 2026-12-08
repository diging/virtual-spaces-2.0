package edu.asu.diging.vspace.web.staff;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import edu.asu.diging.vspace.core.model.ISpace;
import edu.asu.diging.vspace.core.model.ISpacesCustomOrder;
import edu.asu.diging.vspace.core.services.ISpaceManager;
import edu.asu.diging.vspace.core.services.ISpacesCustomOrderManager;

/**
 * SpacesCustomOrderController is the controller
 * to allow custom ordering of spaces
 * @author Glen D'souza
 *
 */

@Controller
public class SpacesCustomOrderController {

    @Autowired
    private ISpacesCustomOrderManager spacesCustomOrderManager;

    @Autowired
    private ISpaceManager spaceManager;

    @RequestMapping(value = "/staff/space/order/{orderId}", method = RequestMethod.GET)
    public String displaySpacesCustomOrder(Model model, @PathVariable("orderId") String customSpaceOrderId) {
        ISpacesCustomOrder spacesCustomOrder = spacesCustomOrderManager.get(customSpaceOrderId);
        if (spacesCustomOrder == null) {
            return "redirect:/staff/space/order";
        }
        model.addAttribute("customSpaceOrder", spacesCustomOrder);
        model.addAttribute("selectedSpaces", getSpacesForOrder(spacesCustomOrder));
        return "/staff/spaces/customorder/order";
    }

    /**
     * Returns the spaces of the custom order followed by all spaces that are
     * not part of it yet (alphabetically), so that every space can be arranged.
     * This mirrors how spaces are ordered in the exhibition.
     */
    private List<ISpace> getSpacesForOrder(ISpacesCustomOrder spacesCustomOrder) {
        List<ISpace> spaces = new ArrayList<>();
        if (spacesCustomOrder.getCustomOrderedSpaces() != null) {
            spacesCustomOrder.getCustomOrderedSpaces().stream()
                .filter(Objects::nonNull)
                .forEach(spaces::add);
        }
        Set<String> orderedIds = spaces.stream().map(ISpace::getId).collect(Collectors.toSet());
        spaceManager.getAllSpaces().stream()
            .filter(space -> !orderedIds.contains(space.getId()))
            .sorted(Comparator.comparing(space -> space.getName() == null ? "" : space.getName().toLowerCase()))
            .forEach(spaces::add);
        return spaces;
    }

}
