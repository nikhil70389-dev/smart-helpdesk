package com.helpdesk.smarthelpdesk.controller;

import com.helpdesk.smarthelpdesk.dto.TicketRequest;
import com.helpdesk.smarthelpdesk.dto.TicketResponse;
import com.helpdesk.smarthelpdesk.entity.Ticket;
import com.helpdesk.smarthelpdesk.service.TicketService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService){
        this.ticketService = ticketService;
    }

    @GetMapping("/api/tickets")
    public List<TicketResponse>  getAllTickets(){

        List<Ticket> tickets = ticketService.getAllTickets();

        List<TicketResponse> ticketResponseList = new ArrayList<>();
        for(Ticket ticket : tickets){
            TicketResponse ticketResponse = new TicketResponse(
                    ticket.getTicketId(),
                    ticket.getTicketTitle(),
                    ticket.getTicketDescription(),
                    ticket.getTicketStatus()
            );
            ticketResponseList.add(ticketResponse);
        }
        return ticketResponseList;
    }

    @GetMapping("/api/tickets/{ticketId}")
    public ResponseEntity<TicketResponse> getTicketById(@PathVariable("ticketId") Long ticketId){

        Ticket ticket = ticketService.getTicketById(ticketId);
        if(ticket == null) return ResponseEntity.notFound().build();

        TicketResponse ticketResponse = new TicketResponse(
                                               ticket.getTicketId(),
                                               ticket.getTicketTitle(),
                                               ticket.getTicketDescription(),
                                               ticket.getTicketStatus()
                                            );



        return ResponseEntity.ok(ticketResponse);
    }

    @PostMapping("/api/tickets")
    public TicketResponse createTicket(@RequestBody TicketRequest ticketRequest){

           String ticketTitle = ticketRequest.getTicketTitle();
           String ticketDescription = ticketRequest.getTicketDescription();

           Ticket ticket =  ticketService.createTicket(ticketTitle, ticketDescription);

           return new TicketResponse(
                   ticket.getTicketId(),
                   ticket.getTicketTitle(),
                   ticket.getTicketDescription(),
                   ticket.getTicketStatus()
           );
    }

    @PutMapping("/api/tickets/{ticketId}/status")
    public ResponseEntity<TicketResponse> updateTicketStatus(@PathVariable("ticketId") Long ticketId, @RequestBody String newStatus){
        Ticket ticket = ticketService.updateTicketStatus(ticketId, newStatus);

        if(ticket == null) return ResponseEntity.notFound().build();

        TicketResponse ticketResponse =  new TicketResponse(
                                                ticket.getTicketId(),
                                                ticket.getTicketTitle(),
                                                ticket.getTicketDescription(),
                                                ticket.getTicketStatus()
                                             );


        return ResponseEntity.ok(ticketResponse);
    }

    @DeleteMapping("/api/tickets/{ticketId}")
    public ResponseEntity<Void> deleteTicket(@PathVariable("ticketId") Long ticketId){
              boolean flag = ticketService.deleteTicket(ticketId);

              if(!flag) return ResponseEntity.notFound().build();

              return ResponseEntity.noContent().build();
    }
}
