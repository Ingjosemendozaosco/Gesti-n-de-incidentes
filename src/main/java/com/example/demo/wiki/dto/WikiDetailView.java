package com.example.demo.wiki.dto;

import java.util.ArrayList;
import java.util.List;

public class WikiDetailView {

    private Long id;
    private String slug;
    private String title;
    private String summary;
    private String contentHtml;
    private String typeLabel;
    private String typeKey;
    private String typeIcon;
    private String category;
    private Long linkedTicketId;
    private String linkedTicketCode;
    private String linkedTicketTitle;
    private String linkedTicketStatus;
    private String authorName;
    private String authorInitials;
    private String authorColor;
    private String authorRole;
    private int views;
    private String createdAtLabel;
    private String updatedLabel;
    private String readTime;
    private List<WikiCardView> related = new ArrayList<>();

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

    public String getContentHtml() {
        return contentHtml;
    }

    public void setContentHtml(String contentHtml) {
        this.contentHtml = contentHtml;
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

    public Long getLinkedTicketId() {
        return linkedTicketId;
    }

    public void setLinkedTicketId(Long linkedTicketId) {
        this.linkedTicketId = linkedTicketId;
    }

    public String getLinkedTicketCode() {
        return linkedTicketCode;
    }

    public void setLinkedTicketCode(String linkedTicketCode) {
        this.linkedTicketCode = linkedTicketCode;
    }

    public String getLinkedTicketTitle() {
        return linkedTicketTitle;
    }

    public void setLinkedTicketTitle(String linkedTicketTitle) {
        this.linkedTicketTitle = linkedTicketTitle;
    }

    public String getLinkedTicketStatus() {
        return linkedTicketStatus;
    }

    public void setLinkedTicketStatus(String linkedTicketStatus) {
        this.linkedTicketStatus = linkedTicketStatus;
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

    public String getAuthorRole() {
        return authorRole;
    }

    public void setAuthorRole(String authorRole) {
        this.authorRole = authorRole;
    }

    public int getViews() {
        return views;
    }

    public void setViews(int views) {
        this.views = views;
    }

    public String getCreatedAtLabel() {
        return createdAtLabel;
    }

    public void setCreatedAtLabel(String createdAtLabel) {
        this.createdAtLabel = createdAtLabel;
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

    public List<WikiCardView> getRelated() {
        return related;
    }

    public void setRelated(List<WikiCardView> related) {
        this.related = related;
    }
}
