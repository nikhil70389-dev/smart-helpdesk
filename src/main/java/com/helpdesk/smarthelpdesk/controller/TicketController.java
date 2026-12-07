package com.helpdesk.smarthelpdesk.controller;

import com.helpdesk.smarthelpdesk.entity.Ticket;
import com.helpdesk.smarthelpdesk.service.TicketService;
import org.springframework.http.RequestEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService){
        this.ticketService = ticketService;
    }

    @GetMapping("/api/tickets")
    public List<Ticket>  getAllTickets(){
        return ticketService.getAllTickets();
    }

    @GetMapping("/api/tickets/{ticketId}")
    public ResponseEntity<Ticket> getTicketById(@PathVariable("ticketId") Long ticketId){

        Ticket ticket = ticketService.getTicketById(ticketId);

        if(ticket == null) return ResponseEntity.notFound().build();

        return ResponseEntity.ok(ticket);
    }

    @PostMapping("/api/tickets")
    public Ticket createTicket(@RequestBody Ticket ticket){

           String ticketTitle = ticket.getTicketTitle();
           String ticketDescription = ticket.getTicketDescription();

           return ticketService.createTicket(ticketTitle, ticketDescription);
    }
}
