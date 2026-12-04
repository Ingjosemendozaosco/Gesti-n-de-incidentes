package com.example.demo.project.mapper;

import com.example.demo.project.dto.ProjectView;
import com.example.demo.project.entity.Project;
import org.springframework.stereotype.Component;

@Component
public class ProjectMapper {

    public ProjectView toView(Project project) {
        if (project == null) {
            return null;
        }
        ProjectView view = new ProjectView();
        view.setId(project.getId());
        view.setName(project.getName());
        view.setProjectKey(project.getProjectKey());
        view.setDescription(project.getDescription());
        view.setColor(project.getColor());
        view.setIcon(project.getIcon());
        view.setActive(project.isActive());
        return view;
    }
}
