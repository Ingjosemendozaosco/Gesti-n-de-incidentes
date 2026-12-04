package com.example.demo.wiki.dto;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class WikiIndexView {

    private List<WikiCardView> all = new ArrayList<>();
    private List<WikiCardView> runbooks = new ArrayList<>();
    private List<WikiCardView> postmortems = new ArrayList<>();
    private List<WikiCardView> popular = new ArrayList<>();
    private Map<String, Long> categories = new LinkedHashMap<>();
    private long runbookCount;
    private long postmortemCount;
    private long linkedCount;
    private int totalViews;

    public List<WikiCardView> getAll() {
        return all;
    }

    public void setAll(List<WikiCardView> all) {
        this.all = all;
    }

    public List<WikiCardView> getRunbooks() {
        return runbooks;
    }

    public void setRunbooks(List<WikiCardView> runbooks) {
        this.runbooks = runbooks;
    }

    public List<WikiCardView> getPostmortems() {
        return postmortems;
    }

    public void setPostmortems(List<WikiCardView> postmortems) {
        this.postmortems = postmortems;
    }

    public List<WikiCardView> getPopular() {
        return popular;
    }

    public void setPopular(List<WikiCardView> popular) {
        this.popular = popular;
    }

    public Map<String, Long> getCategories() {
        return categories;
    }

    public void setCategories(Map<String, Long> categories) {
        this.categories = categories;
    }

    public long getRunbookCount() {
        return runbookCount;
    }

    public void setRunbookCount(long runbookCount) {
        this.runbookCount = runbookCount;
    }

    public long getPostmortemCount() {
        return postmortemCount;
    }

    public void setPostmortemCount(long postmortemCount) {
        this.postmortemCount = postmortemCount;
    }

    public long getLinkedCount() {
        return linkedCount;
    }

    public void setLinkedCount(long linkedCount) {
        this.linkedCount = linkedCount;
    }

    public int getTotalViews() {
        return totalViews;
    }

    public void setTotalViews(int totalViews) {
        this.totalViews = totalViews;
    }
}
