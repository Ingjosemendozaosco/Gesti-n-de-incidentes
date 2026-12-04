package com.example.demo.ticket.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * Acciones en lote desde la lista y el Kanban.
 * assigneeId = 0 significa "quitar asignatario".
 */
public class BulkActionForm {

    private List<Long> ids = new ArrayList<>();
    private Long assigneeId;
    private String tags;

    public List<Long> getIds() {
        return ids;
    }

    public void setIds(List<Long> ids) {
        this.ids = ids == null ? new ArrayList<>() : ids;
    }

    public Long getAssigneeId() {
        return assigneeId;
    }

    public void setAssigneeId(Long assigneeId) {
        this.assigneeId = assigneeId;
    }

    public String getTags() {
        return tags;
    }

    public void setTags(String tags) {
        this.tags = tags;
    }
}
