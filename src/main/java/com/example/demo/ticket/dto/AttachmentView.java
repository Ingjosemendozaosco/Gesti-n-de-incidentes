package com.example.demo.ticket.dto;

public class AttachmentView {

    private Long id;
    private String filename;
    private String sizeLabel;
    private String url;
    private String uploadedLabel;
    private String kind;
    private String extension;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFilename() {
        return filename;
    }

    public void setFilename(String filename) {
        this.filename = filename;
    }

    public String getSizeLabel() {
        return sizeLabel;
    }

    public void setSizeLabel(String sizeLabel) {
        this.sizeLabel = sizeLabel;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getUploadedLabel() {
        return uploadedLabel;
    }

    public void setUploadedLabel(String uploadedLabel) {
        this.uploadedLabel = uploadedLabel;
    }

    public String getKind() {
        return kind;
    }

    public void setKind(String kind) {
        this.kind = kind;
    }

    public String getExtension() {
        return extension;
    }

    public void setExtension(String extension) {
        this.extension = extension;
    }
}
