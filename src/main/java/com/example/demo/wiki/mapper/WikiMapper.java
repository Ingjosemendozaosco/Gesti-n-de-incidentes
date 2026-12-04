package com.example.demo.wiki.mapper;

import com.example.demo.shared.util.MarkdownUtils;
import com.example.demo.shared.util.TimeUtils;
import com.example.demo.wiki.dto.WikiCardView;
import com.example.demo.wiki.dto.WikiDetailView;
import com.example.demo.wiki.entity.WikiArticle;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class WikiMapper {

    public WikiCardView toCard(WikiArticle article) {
        WikiCardView view = new WikiCardView();
        view.setId(article.getId());
        view.setSlug(article.getSlug());
        view.setTitle(article.getTitle());
        view.setSummary(article.getSummary());
        view.setTypeLabel(article.getType().getLabel());
        view.setTypeKey(article.getType().getKey());
        view.setTypeIcon(article.getType().getIcon());
        view.setCategory(article.getCategory());
        view.setViews(article.getViews());
        view.setUpdatedLabel(TimeUtils.relative(article.getUpdatedAt()));
        view.setReadTime(readTime(article.getContent()));
        if (article.getLinkedTicket() != null) {
            view.setLinkedCode(article.getLinkedTicket().getCode());
            view.setLinkedId(article.getLinkedTicket().getId());
        }
        if (article.getAuthor() != null) {
            view.setAuthorName(article.getAuthor().getName());
            view.setAuthorInitials(article.getAuthor().getInitials());
            view.setAuthorColor(article.getAuthor().getAvatarColor());
        }
        return view;
    }

    public WikiDetailView toDetail(WikiArticle article, List<WikiArticle> related) {
        WikiDetailView view = new WikiDetailView();
        view.setId(article.getId());
        view.setSlug(article.getSlug());
        view.setTitle(article.getTitle());
        view.setSummary(article.getSummary());
        view.setContentHtml(MarkdownUtils.toHtml(article.getContent()));
        view.setTypeLabel(article.getType().getLabel());
        view.setTypeKey(article.getType().getKey());
        view.setTypeIcon(article.getType().getIcon());
        view.setCategory(article.getCategory());
        view.setViews(article.getViews());
        view.setReadTime(readTime(article.getContent()));
        view.setCreatedAtLabel(TimeUtils.humanDate(article.getCreatedAt().toLocalDate()));
        view.setUpdatedLabel(TimeUtils.relative(article.getUpdatedAt()));
        if (article.getLinkedTicket() != null) {
            view.setLinkedTicketId(article.getLinkedTicket().getId());
            view.setLinkedTicketCode(article.getLinkedTicket().getCode());
            view.setLinkedTicketTitle(article.getLinkedTicket().getTitle());
            view.setLinkedTicketStatus(article.getLinkedTicket().getStatus().getShortLabel());
        }
        if (article.getAuthor() != null) {
            view.setAuthorName(article.getAuthor().getName());
            view.setAuthorInitials(article.getAuthor().getInitials());
            view.setAuthorColor(article.getAuthor().getAvatarColor());
            view.setAuthorRole(article.getAuthor().getSpecialty().getLabel());
        }
        view.setRelated(related.stream().map(this::toCard).collect(Collectors.toList()));
        return view;
    }

    private String readTime(String content) {
        int words = content == null ? 0 : content.replaceAll("[#*`>\\-]", " ").trim().split("\\s+").length;
        int minutes = Math.max(1, (int) Math.ceil(words / 200.0));
        return minutes + " min de lectura";
    }
}
