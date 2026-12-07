package com.helpdesk.smarthelpdesk.service;

import com.helpdesk.smarthelpdesk.dto.TicketResponse;
import com.helpdesk.smarthelpdesk.entity.Ticket;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

//    application has three distinct responsibilities:
//        - Entity (Ticket): Represents the application's ticket data.
//        - Request DTO (TicketRequest): Controls which ticket fields the user can submit during ticket creation.
//        - Response DTO (TicketResponse): Controls which ticket fields the application sends back.
//    This separation becomes useful during database persistence

@Service
public class TicketService {

    private static final Logger log = LoggerFactory.getLogger(TicketService.class);

    private final List<Ticket> tickets = new ArrayList<>();
    private Long nextTicketId = 1L;

    public TicketService(){
        log.info("Ticket Service bean has been created");
    }

    public Ticket createTicket(String ticketTitle, String ticketDescription){
        log.info("Creating a new ticket: {}", ticketTitle);

        Ticket ticket =  new Ticket(nextTicketId, ticketTitle, ticketDescription, "OPEN");
        nextTicketId++;
        tickets.add(ticket);
        return ticket;

    }

    public List<Ticket> getAllTickets(){
          return new ArrayList<>(tickets);
    }

    public Ticket getTicketById(Long ticketId){
          if(ticketId == null) return null;

          for(Ticket ticket : tickets){
              if(Objects.equals(ticket.getTicketId(), ticketId)) return ticket;
          }
          return null;
    }

    public Ticket updateTicketStatus(Long ticketId, String newStatus){
          Ticket ticket = getTicketById(ticketId);
          if(ticket != null){
              ticket.setTicketStatus(newStatus);
              return ticket;
          }
          return ticket;
    }

    public boolean deleteTicket(Long ticketId){
        if(ticketId == null) return false;
        Ticket ticket = getTicketById(ticketId);

        if(ticket == null) return false;

        tickets.remove(ticket);
        log.info("Ticket deleted successfully. ID: {}", ticketId);
        return true;
    }
}
