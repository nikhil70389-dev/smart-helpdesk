package com.helpdesk.smarthelpdesk.service;

import com.helpdesk.smarthelpdesk.entity.Ticket;
import com.helpdesk.smarthelpdesk.enums.TicketStatus;
import com.helpdesk.smarthelpdesk.repository.TicketRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

//    application has three distinct responsibilities:
//        - Entity (Ticket): Represents the application's ticket data.
//        - Request DTO (TicketRequest): Controls which ticket fields the user can submit during ticket creation.
//        - Response DTO (TicketResponse): Controls which ticket fields the application sends back.
//    This separation becomes useful during database persistence

@Service
public class TicketService {

    private static final Logger log = LoggerFactory.getLogger(TicketService.class);

    private final TicketRepository ticketRepository;

    public TicketService(TicketRepository ticketRepository){
        this.ticketRepository = ticketRepository;
        log.info("Ticket Service bean has been created");
    }

    @Transactional
    public Ticket createTicket(String ticketTitle, String ticketDescription){
        log.info("Creating a new ticket: {}", ticketTitle);

        Ticket ticket =  new Ticket(ticketTitle, ticketDescription, TicketStatus.OPEN);
        return ticketRepository.save(ticket);  // save returns the persisted entity
    }

    @Transactional(readOnly = true)
    public List<Ticket> getAllTickets() {
        return ticketRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Ticket getTicketById(Long ticketId){
          if(ticketId == null) return null;

          return ticketRepository.findById(ticketId).orElse(null);
    }

    @Transactional
    public Ticket updateTicketStatus(Long ticketId, TicketStatus newStatus){
        if(ticketId == null) return null;
        if(newStatus == null) return null;

        Ticket ticket = getTicketById(ticketId);
          if(ticket != null){
              ticket.setTicketStatus(newStatus);
              ticketRepository.save(ticket);
              return ticket;
          }
          return null;
    }

    @Transactional
    public boolean deleteTicket(Long ticketId){
        if(ticketId == null) return false;

        if(ticketRepository.existsById(ticketId))  {
            ticketRepository.deleteById(ticketId);
            log.info("Ticket deleted successfully. ID: {}", ticketId);
            return true;
        }

        return false;
    }

    @Transactional(readOnly = true)
    public List<Ticket> findTicketsByStatus(TicketStatus status){
          if(status == null) return List.of();  // returning empty list

          return ticketRepository.findByTicketStatus(status);
    }

    @Transactional(readOnly = true)
    public List<Ticket> searchTicketsByTitleHint(String titleHint) {
        if (titleHint == null || titleHint.isBlank()) return List.of();

        return ticketRepository.searchTicketsByTitleHint(titleHint);
    }
}
