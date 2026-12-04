package com.example.demo.project.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ProjectForm {

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 80)
    private String name;

    @NotBlank(message = "La clave es obligatoria")
    @Size(max = 12)
    private String projectKey;

    @Size(max = 250)
    private String description;

    private String color = "#1D63ED";
    private String icon = "folder";

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getProjectKey() {
        return projectKey;
    }

    public void setProjectKey(String projectKey) {
        this.projectKey = projectKey;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }
}
