package com.example.demo.wiki.controller;

import com.example.demo.auth.service.AuthService;
import com.example.demo.team.service.UserService;
import com.example.demo.ticket.dto.TicketCardView;
import com.example.demo.ticket.service.TicketService;
import com.example.demo.wiki.dto.WikiDetailView;
import com.example.demo.wiki.dto.WikiForm;
import com.example.demo.wiki.entity.WikiArticle;
import com.example.demo.wiki.service.WikiService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class WikiController {

    private final WikiService wikiService;
    private final TicketService ticketService;
    private final UserService userService;
    private final AuthService authService;

    public WikiController(WikiService wikiService, TicketService ticketService, UserService userService, AuthService authService) {
        this.wikiService = wikiService;
        this.ticketService = ticketService;
        this.userService = userService;
        this.authService = authService;
    }

    @GetMapping("/wiki")
    public String index(Model model) {
        model.addAttribute("wiki", wikiService.index());
        return "wiki/index";
    }

    @GetMapping("/wiki/new")
    public String createForm(@RequestParam(name = "linked", required = false) Long linkedTicketId, Model model,
                             RedirectAttributes redirectAttributes) {
        if (!authService.isAdmin()) {
            redirectAttributes.addFlashAttribute("toastError",
                    "Solo el administrador puede crear artículos en la base de conocimiento.");
            return "redirect:/wiki";
        }
        WikiForm form = new WikiForm();
        form.setLinkedTicketId(linkedTicketId);
        model.addAttribute("wikiForm", form);
        List<TicketCardView> tickets = ticketService.filter("all", null, null, null, null, null);
        model.addAttribute("linkableTickets", tickets);
        return "wiki/form";
    }

    @PostMapping("/wiki/from-ticket/{ticketId}")
    public String postmortemFromTicket(@PathVariable Long ticketId, RedirectAttributes redirectAttributes) {
        if (!authService.isAdmin()) {
            redirectAttributes.addFlashAttribute("toastError",
                    "Solo el administrador puede generar post-mortems en la base de conocimiento.");
            return "redirect:/tickets/" + ticketId;
        }
        WikiArticle article = wikiService.createFromTicket(ticketId, userService.currentUser());
        redirectAttributes.addFlashAttribute("toast", "Post-mortem generado con la auditoría y la última nota técnica");
        return "redirect:/wiki/" + article.getSlug();
    }

    @GetMapping("/wiki/{slug}")
    public String detail(@PathVariable String slug, Model model) {
        WikiDetailView article = wikiService.detail(slug);
        model.addAttribute("article", article);
        return "wiki/detail";
    }

    @PostMapping("/wiki")
    public String create(@Valid @ModelAttribute("wikiForm") WikiForm form, BindingResult bindingResult,
                         Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("wikiForm", form);
            model.addAttribute("formError", bindingResult.getAllErrors().get(0).getDefaultMessage());
            model.addAttribute("isAdmin", authService.isAdmin());
            model.addAttribute("linkableTickets",
                    ticketService.filter("all", null, null, null, null, null));
            return "wiki/form";
        }
        if (!authService.isAdmin()) {
            model.addAttribute("toastError", "Solo el administrador puede crear artículos en la base de conocimiento.");
            return "redirect:/wiki";
        }
        WikiArticle article = wikiService.create(form, userService.currentUser());
        redirectAttributes.addFlashAttribute("toast", "Artículo publicado en la base de conocimiento");
        return "redirect:/wiki/" + article.getSlug();
    }
}
