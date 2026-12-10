package edu.asu.diging.vspace.core.services.impl;

import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import edu.asu.diging.vspace.core.model.ExhibitionSpaceOrderMode;
import edu.asu.diging.vspace.core.model.IExhibition;
import edu.asu.diging.vspace.core.model.ISpace;
import edu.asu.diging.vspace.core.model.impl.SpacesCustomOrder;
import edu.asu.diging.vspace.core.services.IExhibitionManager;
import edu.asu.diging.vspace.core.services.IExhibitionSpaceOrderUtility;

/**
 * Utility class for Exhibition Spaces custom order
 * @author prachikharge
 *
 */
@Component
public class ExhibitionSpaceOrderUtility implements IExhibitionSpaceOrderUtility {
    
    @Autowired
    private  IExhibitionManager exhibitionManager;
    
    /**
     * Sorts the spaces in alphabetical order by name (case-insensitive).
     * This method sorts the spaces in place, so the passed-in list of spaces
     * will be sorted after the method is done.
     * 
     * @param publishedSpaces the list of spaces to be sorted alphabetically
     * @return the same list of spaces, now sorted alphabetically by name
     */
    private List<ISpace> sortSpacesAlphabetically(List<ISpace> publishedSpaces){
        Collections.sort(publishedSpaces, new Comparator<ISpace>() {
            @Override
            public int compare(ISpace space1, ISpace space2) {
                return (space1.getName().toLowerCase()).compareTo(space2.getName().toLowerCase());
            }
        });
        return publishedSpaces;
    }
    
    /**
     * Sorts the spaces based on their creation date in ascending order.
     * This method sorts the spaces in place, so the passed-in list of spaces
     * will be sorted after the method is done.
     * 
     * @param publishedSpaces the list of spaces to be sorted by creation date
     * @return the same list of spaces, now sorted by creation date
     */
    private List<ISpace> sortSpacesOnCreationDate(List<ISpace> publishedSpaces){
        Collections.sort(publishedSpaces, new Comparator<ISpace>() {
            @Override
            public int compare(ISpace space1, ISpace space2) {
                return (space1.getCreationDate()).compareTo(space2.getCreationDate());
            }
        });
        return publishedSpaces;
    }
    
    /**
     * Sorts the given spaces based on the custom order selected for the exhibition.
     * The custom order only determines the position of spaces; which spaces are
     * shown is always determined by the passed-in list, so the same spaces are
     * displayed regardless of the selected ordering mode. Spaces that are not part
     * of the custom order are appended at the end in alphabetical order. If no custom
     * order is selected, the spaces are sorted alphabetically.
     * 
     * @param spaces the list of spaces to be sorted
     * @return a new list containing the given spaces sorted by the custom order
     */
    private List<ISpace> sortSpacesByCustomOrder(List<ISpace> spaces){
        IExhibition exhibition = exhibitionManager.getStartExhibition();
        SpacesCustomOrder spacesCustomOrder = exhibition != null ? exhibition.getSpacesCustomOrder() : null;
        if(spacesCustomOrder == null || spacesCustomOrder.getCustomOrderedSpaces() == null) {
            return sortSpacesAlphabetically(spaces);
        }
        Map<String, Integer> positions = new HashMap<>();
        List<ISpace> customOrderedSpaces = spacesCustomOrder.getCustomOrderedSpaces();
        for (int i = 0; i < customOrderedSpaces.size(); i++) {
            ISpace space = customOrderedSpaces.get(i);
            if (space != null && space.getId() != null) {
                positions.putIfAbsent(space.getId(), i);
            }
        }
        List<ISpace> sortedSpaces = spaces.stream()
                .filter(space -> positions.containsKey(space.getId()))
                .sorted(Comparator.comparing(space -> positions.get(space.getId())))
                .collect(Collectors.toList());
        List<ISpace> remainingSpaces = spaces.stream()
                .filter(space -> !positions.containsKey(space.getId()))
                .collect(Collectors.toList());
        sortedSpaces.addAll(sortSpacesAlphabetically(remainingSpaces));
        return sortedSpaces;
    }
    
    /**
     * Sorts the spaces based on the specified ordering mode.
     * 
     * @param publishedSpaces the list of spaces to be sorted
     * @param mode the ordering mode to apply (ALPHABETICAL, CREATION_DATE, or CUSTOM).
     *             If null, defaults to ALPHABETICAL ordering
     * @return the sorted list of spaces according to the specified mode.
     *         Note: For ALPHABETICAL and CREATION_DATE modes, the original list is modified in place.
     *         For CUSTOM mode, a new list is returned - see sortSpacesByCustomOrder()
     */
    @Override
    public List<ISpace> sortSpaces(List<ISpace> publishedSpaces, ExhibitionSpaceOrderMode mode){
        if(mode == null || mode == ExhibitionSpaceOrderMode.ALPHABETICAL) {
            return sortSpacesAlphabetically(publishedSpaces);
        } else if(mode == ExhibitionSpaceOrderMode.CREATION_DATE) {
            return sortSpacesOnCreationDate(publishedSpaces);
        } else {
            return sortSpacesByCustomOrder(publishedSpaces);
        }
    }
}
