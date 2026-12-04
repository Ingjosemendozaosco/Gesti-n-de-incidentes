package com.example.demo.project.service;

import com.example.demo.project.dto.ProjectForm;
import com.example.demo.project.dto.ProjectView;
import com.example.demo.project.entity.Project;
import com.example.demo.project.mapper.ProjectMapper;
import com.example.demo.project.repository.ProjectRepository;
import com.example.demo.shared.domain.Priority;
import com.example.demo.shared.domain.TicketStatus;
import com.example.demo.shared.util.TimeUtils;
import com.example.demo.ticket.repository.TicketRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final TicketRepository ticketRepository;
    private final ProjectMapper projectMapper;

    public ProjectService(ProjectRepository projectRepository, TicketRepository ticketRepository,
                          ProjectMapper projectMapper) {
        this.projectRepository = projectRepository;
        this.ticketRepository = ticketRepository;
        this.projectMapper = projectMapper;
    }

    @Transactional(readOnly = true)
    public List<ProjectView> findAllViews() {
        return projectRepository.findAllByOrderByNameAsc().stream().map(this::withStats).toList();
    }

    @Transactional(readOnly = true)
    public List<ProjectView> findActiveViews() {
        return projectRepository.findByActiveTrueOrderByNameAsc().stream().map(this::withStats).toList();
    }

    @Transactional(readOnly = true)
    public ProjectView findView(Long id) {
        return projectRepository.findById(id).map(this::withStats).orElse(null);
    }

    @Transactional(readOnly = true)
    public Project findById(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Proyecto no encontrado"));
    }

    private ProjectView withStats(Project project) {
        ProjectView view = projectMapper.toView(project);
        long total = ticketRepository.countByProjectId(project.getId());
        long open = ticketRepository.countByProjectIdAndStatusNot(project.getId(), TicketStatus.RESOLVED);
        long resolved = ticketRepository.countByProjectIdAndStatus(project.getId(), TicketStatus.RESOLVED);
        long critical = ticketRepository.countByProjectIdAndPriorityAndStatusNot(
                project.getId(), Priority.CRITICAL, TicketStatus.RESOLVED);
        view.setTotalTickets(total);
        view.setOpenTickets(open);
        view.setResolvedTickets(resolved);
        view.setCriticalTickets(critical);
        view.setResolvedPercent(TimeUtils.percent(resolved, total));
        return view;
    }

    @Transactional
    public void create(ProjectForm form) {
        String key = form.getProjectKey().trim().toUpperCase();
        if (projectRepository.existsByProjectKeyIgnoreCase(key)) {
            throw new IllegalArgumentException("Ya existe un proyecto con la clave " + key);
        }
        Project project = new Project();
        project.setName(form.getName().trim());
        project.setProjectKey(key);
        project.setDescription(form.getDescription());
        project.setColor(form.getColor() == null || form.getColor().isBlank() ? "#1D63ED" : form.getColor());
        project.setIcon(form.getIcon() == null || form.getIcon().isBlank() ? "folder" : form.getIcon());
        projectRepository.save(project);
    }

    @Transactional
    public void toggleActive(Long id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Proyecto no encontrado"));
        project.setActive(!project.isActive());
        projectRepository.save(project);
    }
}
