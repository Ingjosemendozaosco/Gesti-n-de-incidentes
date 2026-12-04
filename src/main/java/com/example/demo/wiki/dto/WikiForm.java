package com.example.demo.wiki.dto;

import com.example.demo.shared.domain.WikiArticleType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class WikiForm {

    @NotBlank(message = "El título es obligatorio")
    @Size(max = 220)
    private String title;

    @NotBlank(message = "El resumen es obligatorio")
    @Size(max = 600)
    private String summary;

    @NotBlank(message = "El contenido es obligatorio")
    @Size(max = 15000)
    private String content;

    @NotNull(message = "Selecciona el tipo de artículo")
    private WikiArticleType type = WikiArticleType.RUNBOOK;

    @NotBlank(message = "Indica una categoría")
    @Size(max = 60)
    private String category;

    private Long linkedTicketId;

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

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public WikiArticleType getType() {
        return type;
    }

    public void setType(WikiArticleType type) {
        this.type = type;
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
}
