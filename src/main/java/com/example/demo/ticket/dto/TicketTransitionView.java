package com.example.demo.ticket.dto;

/** Acción de flujo disponible para el usuario actual sobre un ticket. */
public class TicketTransitionView {

    private String key;
    private String label;
    private String target;
    private String tone;
    private boolean needsComment;
    private String commentLabel;
    private String hint;

    public TicketTransitionView() {
    }

    public TicketTransitionView(String key, String label, String target, String tone,
                                boolean needsComment, String commentLabel, String hint) {
        this.key = key;
        this.label = label;
        this.target = target;
        this.tone = tone;
        this.needsComment = needsComment;
        this.commentLabel = commentLabel;
        this.hint = hint;
    }

    public String getKey() { return key; }
    public void setKey(String key) { this.key = key; }

    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }

    public String getTarget() { return target; }
    public void setTarget(String target) { this.target = target; }

    public String getTone() { return tone; }
    public void setTone(String tone) { this.tone = tone; }

    public boolean isNeedsComment() { return needsComment; }
    public void setNeedsComment(boolean needsComment) { this.needsComment = needsComment; }

    public String getCommentLabel() { return commentLabel; }
    public void setCommentLabel(String commentLabel) { this.commentLabel = commentLabel; }

    public String getHint() { return hint; }
    public void setHint(String hint) { this.hint = hint; }
}
