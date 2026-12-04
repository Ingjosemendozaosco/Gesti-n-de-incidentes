package com.example.demo.wiki.dto;

public class WikiCardView {

    private Long id;
    private String slug;
    private String title;
    private String summary;
    private String typeLabel;
    private String typeKey;
    private String typeIcon;
    private String category;
    private String linkedCode;
    private Long linkedId;
    private String authorName;
    private String authorInitials;
    private String authorColor;
    private int views;
    private String updatedLabel;
    private String readTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getTypeLabel() {
        return typeLabel;
    }

    public void setTypeLabel(String typeLabel) {
        this.typeLabel = typeLabel;
    }

    public String getTypeKey() {
        return typeKey;
    }

    public void setTypeKey(String typeKey) {
        this.typeKey = typeKey;
    }

    public String getTypeIcon() {
        return typeIcon;
    }

    public void setTypeIcon(String typeIcon) {
        this.typeIcon = typeIcon;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getLinkedCode() {
        return linkedCode;
    }

    public void setLinkedCode(String linkedCode) {
        this.linkedCode = linkedCode;
    }

    public Long getLinkedId() {
        return linkedId;
    }

    public void setLinkedId(Long linkedId) {
        this.linkedId = linkedId;
    }

    public String getAuthorName() {
        return authorName;
    }

    public void setAuthorName(String authorName) {
        this.authorName = authorName;
    }

    public String getAuthorInitials() {
        return authorInitials;
    }

    public void setAuthorInitials(String authorInitials) {
        this.authorInitials = authorInitials;
    }

    public String getAuthorColor() {
        return authorColor;
    }

    public void setAuthorColor(String authorColor) {
        this.authorColor = authorColor;
    }

    public int getViews() {
        return views;
    }

    public void setViews(int views) {
        this.views = views;
    }

    public String getUpdatedLabel() {
        return updatedLabel;
    }

    public void setUpdatedLabel(String updatedLabel) {
        this.updatedLabel = updatedLabel;
    }

    public String getReadTime() {
        return readTime;
    }

    public void setReadTime(String readTime) {
        this.readTime = readTime;
    }
}
