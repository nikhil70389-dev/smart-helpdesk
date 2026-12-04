package com.helpdesk.smarthelpdesk.service;

import com.helpdesk.smarthelpdesk.entity.Ticket;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class TicketService {

    private final List<Ticket> tickets = new ArrayList<>();
    private Long nextTicketId = 1L;

    public TicketService(){
        System.out.println("Ticket Service bean has been created");
    }

    public Ticket createTicket(String ticketTitle, String ticketDescription){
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

        return true;
    }
}
