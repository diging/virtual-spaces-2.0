package edu.asu.diging.vspace.core.model.display.impl;

import java.util.ArrayList;
import java.util.List;

/**
 * An entry of the search index of an exported exhibition. A module or slide
 * that can be reached from several spaces has one entry, with a link for every
 * space it can be reached from.
 */
public class SearchIndexEntry {

    private String id;
    private String type;
    private String title;
    private String context;
    private String text;
    private List<SearchIndexLink> links = new ArrayList<>();

    public SearchIndexEntry(String id, String type, String title, String context, String text) {
        this.id = id;
        this.type = type;
        this.title = title != null ? title : "";
        this.context = context != null ? context : "";
        this.text = text != null ? text.replaceAll("\\s+", " ").trim() : "";
    }

    /**
     * Adds a link to the exported page, unless the entry already links to it.
     *
     * @param href  the path of the page relative to the exhibition folder
     * @param label where the page is linked from, or null if it is not linked from anywhere
     */
    public void addLink(String href, String label) {
        if (links.stream().noneMatch(link -> link.getHref().equals(href))) {
            links.add(new SearchIndexLink(href, label));
        }
    }

    public String getId() {
        return id;
    }

    public String getType() {
        return type;
    }

    public String getTitle() {
        return title;
    }

    public String getContext() {
        return context;
    }

    public String getText() {
        return text;
    }

    public List<SearchIndexLink> getLinks() {
        return links;
    }

    public static class SearchIndexLink {

        private String href;
        private String label;

        public SearchIndexLink(String href, String label) {
            this.href = href;
            this.label = label != null ? label : "";
        }

        public String getHref() {
            return href;
        }

        public String getLabel() {
            return label;
        }
    }
}
