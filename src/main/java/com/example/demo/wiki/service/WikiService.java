package com.example.demo.wiki.service;

import com.example.demo.shared.domain.CommentVisibility;
import com.example.demo.shared.domain.WikiArticleType;
import com.example.demo.shared.util.TimeUtils;
import com.example.demo.team.entity.User;
import com.example.demo.ticket.entity.AuditEntry;
import com.example.demo.ticket.entity.Ticket;
import com.example.demo.ticket.entity.TicketComment;
import com.example.demo.ticket.repository.AuditEntryRepository;
import com.example.demo.ticket.repository.TicketCommentRepository;
import com.example.demo.ticket.repository.TicketRepository;
import com.example.demo.wiki.dto.WikiCardView;
import com.example.demo.wiki.dto.WikiDetailView;
import com.example.demo.wiki.dto.WikiForm;
import com.example.demo.wiki.dto.WikiIndexView;
import com.example.demo.wiki.entity.WikiArticle;
import com.example.demo.wiki.mapper.WikiMapper;
import com.example.demo.wiki.repository.WikiArticleRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class WikiService {

    private final WikiArticleRepository articleRepository;
    private final TicketRepository ticketRepository;
    private final TicketCommentRepository ticketCommentRepository;
    private final AuditEntryRepository auditEntryRepository;
    private final WikiMapper wikiMapper;

    public WikiService(WikiArticleRepository articleRepository, TicketRepository ticketRepository,
                       TicketCommentRepository ticketCommentRepository, AuditEntryRepository auditEntryRepository,
                       WikiMapper wikiMapper) {
        this.articleRepository = articleRepository;
        this.ticketRepository = ticketRepository;
        this.ticketCommentRepository = ticketCommentRepository;
        this.auditEntryRepository = auditEntryRepository;
        this.wikiMapper = wikiMapper;
    }

    @Transactional(readOnly = true)
    public WikiIndexView index() {
        List<WikiArticle> articles = articleRepository.findAllByOrderByUpdatedAtDesc();
        List<WikiCardView> cards = articles.stream().map(wikiMapper::toCard).toList();
        WikiIndexView view = new WikiIndexView();
        view.setAll(cards);
        view.setRunbooks(cards.stream().filter(c -> "runbook".equals(c.getTypeKey())).toList());
        view.setPostmortems(cards.stream().filter(c -> "postmortem".equals(c.getTypeKey())).toList());
        view.setPopular(articleRepository.findTop4ByOrderByViewsDesc().stream()
                .map(wikiMapper::toCard).toList());
        view.setRunbookCount(articleRepository.countByType(WikiArticleType.RUNBOOK));
        view.setPostmortemCount(articleRepository.countByType(WikiArticleType.POSTMORTEM));
        view.setLinkedCount(articles.stream().filter(a -> a.getLinkedTicket() != null).count());
        view.setTotalViews(articles.stream().mapToInt(WikiArticle::getViews).sum());

        Map<String, Long> categories = articles.stream()
                .collect(Collectors.groupingBy(WikiArticle::getCategory, Collectors.counting()));
        Map<String, Long> sorted = new LinkedHashMap<>();
        categories.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .forEach(entry -> sorted.put(entry.getKey(), entry.getValue()));
        view.setCategories(sorted);
        return view;
    }

    @Transactional
    public WikiDetailView detail(String slug) {
        WikiArticle article = articleRepository.findBySlug(slug)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Artículo no encontrado"));
        article.setViews(article.getViews() + 1);
        articleRepository.save(article);
        List<WikiArticle> related = articleRepository
                .findTop3ByCategoryAndIdNotOrderByUpdatedAtDesc(article.getCategory(), article.getId());
        if (related.size() < 3) {
            related = articleRepository.findTop3ByTypeAndIdNotOrderByUpdatedAtDesc(article.getType(), article.getId());
        }
        return wikiMapper.toDetail(article, related);
    }

    @Transactional(readOnly = true)
    public List<WikiCardView> search(String query) {
        return articleRepository.search(query).stream().map(wikiMapper::toCard).toList();
    }

    @Transactional(readOnly = true)
    public List<WikiCardView> allCards() {
        return articleRepository.findAllByOrderByUpdatedAtDesc().stream().map(wikiMapper::toCard).toList();
    }

    @Transactional
    public WikiArticle create(WikiForm form, User author) {
        WikiArticle article = new WikiArticle();
        article.setSlug(uniqueSlug(TimeUtils.slugify(form.getTitle())));
        article.setTitle(form.getTitle().trim());
        article.setSummary(form.getSummary().trim());
        article.setContent(form.getContent().trim());
        article.setType(form.getType());
        article.setCategory(form.getCategory().trim());
        article.setAuthor(author);
        article.setViews(0);
        article.setCreatedAt(LocalDateTime.now());
        article.setUpdatedAt(LocalDateTime.now());
        if (form.getLinkedTicketId() != null) {
            Ticket ticket = ticketRepository.findById(form.getLinkedTicketId()).orElse(null);
            article.setLinkedTicket(ticket);
        }
        return articleRepository.save(article);
    }

    /**
     * Post-mortem en 1 clic: usa la auditoría del ticket y la última nota técnica
     * como causa raíz. Solo se ofrece para tickets críticos resueltos.
     */
    @Transactional
    public WikiArticle createFromTicket(Long ticketId, User author) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ticket no encontrado"));

        TicketComment rootCause = null;
        List<TicketComment> comments = ticketCommentRepository.findByTicketIdOrderByCreatedAtAsc(ticketId);
        for (int i = comments.size() - 1; i >= 0; i--) {
            if (comments.get(i).getVisibility() == CommentVisibility.INTERNAL) {
                rootCause = comments.get(i);
                break;
            }
        }

        StringBuilder content = new StringBuilder();
        content.append("## Resumen\n\n")
                .append(ticket.getDescription() == null ? "Sin descripción." : ticket.getDescription())
                .append("\n\n");
        content.append("## Causa raíz (última nota técnica)\n\n")
                .append(rootCause == null || rootCause.getBody() == null
                        ? "Sin nota técnica registrada. Revisar la línea de tiempo."
                        : rootCause.getBody())
                .append("\n\n");
        if (ticket.getImpactSummary() != null && !ticket.getImpactSummary().isBlank()) {
            content.append("## Impacto\n\n").append(ticket.getImpactSummary()).append("\n\n");
        }
        content.append("## Línea de tiempo\n\n");
        List<AuditEntry> audit = auditEntryRepository.findByTicketIdOrderByCreatedAtDesc(ticketId);
        for (AuditEntry entry : audit) {
            content.append("- **").append(TimeUtils.dateTime(entry.getCreatedAt())).append("** · ")
                    .append(entry.getActor().getName()).append(" ").append(entry.getAction());
            if (entry.getDetail() != null && !entry.getDetail().isBlank()) {
                content.append(" — ").append(entry.getDetail());
            }
            content.append("\n");
        }
        content.append("\n## Acciones correctivas\n\n")
                .append("- Confirmar la corrección en el entorno de pruebas.\n")
                .append("- Añadir una prueba de regresión al pipeline.\n")
                .append("- Revisar este post-mortem en la próxima retrospectiva.\n");

        WikiForm form = new WikiForm();
        String title = "Post-mortem · " + ticket.getCode() + " — " + ticket.getTitle();
        form.setTitle(title.length() <= 220 ? title : title.substring(0, 220));
        String summary = ticket.getCode() + " · " + ticket.getTitle();
        form.setSummary(summary.length() <= 600 ? summary : summary.substring(0, 600));
        form.setContent(content.toString());
        form.setType(WikiArticleType.POSTMORTEM);
        form.setCategory(ticket.getProject() == null ? "Incidentes" : ticket.getProject().getName());
        form.setLinkedTicketId(ticket.getId());
        return create(form, author);
    }

    private String uniqueSlug(String base) {
        String slug = base.isBlank() ? "articulo" : base;
        String candidate = slug;
        int suffix = 2;
        while (articleRepository.existsBySlug(candidate)) {
            candidate = slug + "-" + suffix;
            suffix++;
        }
        return candidate;
    }
}
