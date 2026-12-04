package com.example.demo.ticket.dto;

import com.example.demo.shared.domain.CommentVisibility;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CommentForm {

    @NotBlank(message = "Escribe un comentario")
    @Size(max = 8000)
    private String body;

    private CommentVisibility visibility = CommentVisibility.PUBLIC;

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public CommentVisibility getVisibility() {
        return visibility;
    }

    public void setVisibility(CommentVisibility visibility) {
        this.visibility = visibility;
    }
}
