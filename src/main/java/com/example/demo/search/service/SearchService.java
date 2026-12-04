package com.example.demo.search.service;

import com.example.demo.search.dto.SearchItemView;
import com.example.demo.search.dto.SearchResultView;
import com.example.demo.ticket.entity.Ticket;
import com.example.demo.ticket.repository.TicketRepository;
import com.example.demo.wiki.mapper.WikiMapper;
import com.example.demo.wiki.repository.WikiArticleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class SearchService {

    private final TicketRepository ticketRepository;
    private final WikiArticleRepository articleRepository;
    private final WikiMapper wikiMapper;

    public SearchService(TicketRepository ticketRepository, WikiArticleRepository articleRepository,
                         WikiMapper wikiMapper) {
        this.ticketRepository = ticketRepository;
        this.articleRepository = articleRepository;
        this.wikiMapper = wikiMapper;
    }

    @Transactional(readOnly = true)
    public SearchResultView search(String query) {
        SearchResultView result = new SearchResultView();
        if (query == null || query.isBlank()) {
            return result;
        }
        String q = query.trim().toLowerCase(Locale.ROOT);
        List<Ticket> tickets = ticketRepository.findAllByOrderByUpdatedAtDesc().stream()
                .filter(ticket -> matches(ticket, q))
                .limit(6)
                .toList();
        result.setTickets(tickets.stream().map(this::ticketItem).toList());
        result.setArticles(articleRepository.search(q).stream().limit(4)
                .map(article -> {
                    var card = wikiMapper.toCard(article);
                    SearchItemView item = new SearchItemView();
                    item.setId(card.getId());
                    item.setTitle(card.getTitle());
                    item.setSubtitle(card.getTypeLabel() + " · " + card.getCategory());
                    item.setUrl("/wiki/" + card.getSlug());
                    item.setIcon(card.getTypeIcon());
                    item.setKind("wiki");
                    item.setBadge(card.getCategory());
                    item.setBadgeKey("wiki");
                    return item;
                }).toList());
        result.setTotal(result.getTickets().size() + result.getArticles().size());
        return result;
    }

    private boolean matches(Ticket ticket, String q) {
        if (ticket.getCode().toLowerCase(Locale.ROOT).contains(q)
                || ticket.getTitle().toLowerCase(Locale.ROOT).contains(q)
                || (ticket.getDescription() != null && ticket.getDescription().toLowerCase(Locale.ROOT).contains(q))
                || (ticket.getClient() != null && ticket.getClient().toLowerCase(Locale.ROOT).contains(q))) {
            return true;
        }
        if (ticket.getAssignee() != null && (ticket.getAssignee().getName().toLowerCase(Locale.ROOT).contains(q)
                || ticket.getAssignee().getDisplayName().toLowerCase(Locale.ROOT).contains(q))) {
            return true;
        }
        return ticket.getTags().stream().anyMatch(tag -> tag.getName().toLowerCase(Locale.ROOT).contains(q));
    }

    private SearchItemView ticketItem(Ticket ticket) {
        SearchItemView item = new SearchItemView();
        item.setId(ticket.getId());
        item.setCode(ticket.getCode());
        item.setTitle(ticket.getTitle());
        String projectName = ticket.getProject() == null ? "Sin proyecto" : ticket.getProject().getName();
        item.setSubtitle(ticket.getCode() + " · " + projectName
                + " · " + ticket.getStatus().getShortLabel());
        item.setUrl("/tickets/" + ticket.getId());
        item.setIcon(ticket.getType().getIcon());
        item.setKind("ticket");
        item.setBadge(ticket.getPriority().getLabel());
        item.setBadgeKey("priority-" + ticket.getPriority().getKey());
        return item;
    }
}
