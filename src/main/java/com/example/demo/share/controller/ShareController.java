package com.example.demo.share.controller;

import com.example.demo.ticket.dto.TicketDetailView;
import com.example.demo.ticket.service.TicketService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Enlace público de solo lectura para el cliente. No usa el layout interno
 * porque la sesión no es obligatoria en esta ruta.
 */
@Controller
public class ShareController {

    private final TicketService ticketService;

    public ShareController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @GetMapping("/share/ticket/{token}")
    public String ticket(@PathVariable String token, Model model) {
        TicketDetailView ticket = ticketService.publicDetail(token);
        model.addAttribute("ticket", ticket);
        return "share/ticket";
    }
}
