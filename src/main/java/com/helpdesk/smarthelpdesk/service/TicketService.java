package com.helpdesk.smarthelpdesk.service;

import com.helpdesk.smarthelpdesk.entity.Ticket;
import com.helpdesk.smarthelpdesk.entity.User;
import com.helpdesk.smarthelpdesk.enums.TicketStatus;
import com.helpdesk.smarthelpdesk.enums.UserRole;
import com.helpdesk.smarthelpdesk.repository.TicketRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    private final TicketRepository ticketRepository;
    private final UserService userService;


    public TicketService(TicketRepository ticketRepository, UserService userService){
        this.ticketRepository = ticketRepository;
        log.info("Ticket Service bean has been created");
        this.userService = userService;
    }

    @Transactional
    public Ticket createTicket(String ticketTitle, String ticketDescription){
        log.info("Creating a new ticket: {}", ticketTitle);

        Ticket ticket =  new Ticket(ticketTitle, ticketDescription, TicketStatus.OPEN);
        User user = retrieveCurrentUserFromAuthentication();
        if(user == null) return null;
        ticket.setUser(user);
        return ticketRepository.save(ticket);  // save returns the persisted entity
    }

    @Transactional(readOnly = true)
    public List<Ticket> getAllTickets() {
        User user = retrieveCurrentUserFromAuthentication();
        if(user == null) return List.of();
        if(user.getRole() == UserRole.ADMIN) return ticketRepository.findAll();
        return ticketRepository.searchTicketsByUser(user);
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
        User user = retrieveCurrentUserFromAuthentication();
          if(user == null) return null;

          if(ticket != null && user.getRole() == UserRole.ADMIN){
              ticket.setTicketStatus(newStatus);
              ticketRepository.save(ticket);
              return ticket;
          }
          return null;
    }

    @Transactional
    public boolean deleteTicket(Long ticketId){
        if(ticketId == null) return false;
        User user = retrieveCurrentUserFromAuthentication();
        if(user == null) return false;

        if (user.getRole() == UserRole.ADMIN && ticketRepository.existsById(ticketId)) {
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

    @Transactional(readOnly = true)
    public Ticket getTicket(Long ticketId){
        // retrieve the ticket using given ticket id
        Ticket ticket = getTicketById(ticketId);  // return null if ticketId is faulty or ticket doesn't exist
        if(ticket == null) return null;
        // retrieve current user details using logged in details
        User user = retrieveCurrentUserFromAuthentication();
        if(user == null) return null;

        // checking if request is from admin
        if(user.getRole() == UserRole.ADMIN) return ticket;
        // compare both and return specific response
        if(ticket.getUser() == null) return null;
        if(Objects.equals(ticket.getUser().getUserId(), user.getUserId())) return ticket;
        return null;
    }

    @Transactional(readOnly = true)
    public Page<Ticket> getAllPageTickets(int page, int size){
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by("ticketId").descending()
        );

        return  ticketRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Page<Ticket> getUserPageTickets(int page, int size){
        User user = retrieveCurrentUserFromAuthentication();
        if(user == null) throw new UsernameNotFoundException("Something went wrong! please try again!!!");

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by("ticketId").descending()
        );
        return  ticketRepository.searchTicketsByUser(user, pageable);
    }

    private User retrieveCurrentUserFromAuthentication(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if(authentication == null) return null;
        String email = authentication.getName();
        if(email == null) return null;
        return userService.findUserByEmail(email);
    }
}
