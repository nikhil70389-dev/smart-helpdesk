package com.helpdesk.smarthelpdesk.controller;

import com.helpdesk.smarthelpdesk.dto.TicketRequest;
import com.helpdesk.smarthelpdesk.dto.TicketResponse;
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
    public TicketResponse createTicket(@RequestBody TicketRequest ticketRequest){

           String ticketTitle = ticketRequest.getTicketTitle();
           String ticketDescription = ticketRequest.getTicketDescription();

           Ticket ticket =  ticketService.createTicket(ticketTitle, ticketDescription);
           return new TicketResponse(ticket.getTicketId(), ticket.getTicketTitle(), ticket.getTicketDescription(), ticket.getTicketStatus());
    }

    @PutMapping("/api/tickets/{ticketId}/status")
    public ResponseEntity<Ticket> updateTicketStatus(@PathVariable("ticketId") Long ticketId, @RequestBody String newStatus){
        Ticket ticket = ticketService.updateTicketStatus(ticketId, newStatus);

        if(ticket == null) return ResponseEntity.notFound().build();

        return ResponseEntity.ok(ticket);
    }

    @DeleteMapping("/api/tickets/{ticketId}")
    public ResponseEntity<Void> deleteTicket(@PathVariable("ticketId") Long ticketId){
              boolean flag = ticketService.deleteTicket(ticketId);

              if(!flag) return ResponseEntity.notFound().build();

              return ResponseEntity.noContent().build();
    }
}
