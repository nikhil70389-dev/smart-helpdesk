package com.helpdesk.smarthelpdesk.controller;

import com.helpdesk.smarthelpdesk.dto.TicketRequest;
import com.helpdesk.smarthelpdesk.dto.TicketResponse;
import com.helpdesk.smarthelpdesk.entity.Ticket;
import com.helpdesk.smarthelpdesk.entity.User;
import com.helpdesk.smarthelpdesk.enums.TicketStatus;
import com.helpdesk.smarthelpdesk.enums.UserRole;
import com.helpdesk.smarthelpdesk.service.TicketService;
import com.helpdesk.smarthelpdesk.service.UserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
public class TicketController {

    private final TicketService ticketService;
    private final UserService userService;

    public TicketController(TicketService ticketService, UserService userService){
        this.ticketService = ticketService;
        this.userService = userService;
    }

    @GetMapping("/api/tickets")
    public Page<TicketResponse> getAllTickets(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Page<Ticket> ticketPage;

        User user = retrieveCurrentUserFromAuthentication();

        if (user == null) {
            throw new UsernameNotFoundException("Authenticated user not found");
        }

        if (user.getRole() == UserRole.ADMIN) {
            ticketPage = ticketService.getAllPageTickets(page, size);
        } else {
            ticketPage = ticketService.getUserPageTickets(page, size);
        }

        return ticketPage.map(
                ticket -> ticketEntityToTicketResponseConverter(ticket)
        );
    }

    @GetMapping("/api/tickets/{ticketId}")
    public ResponseEntity<TicketResponse> getTicketById(@PathVariable("ticketId") Long ticketId){

        Ticket ticket = ticketService.getTicket(ticketId);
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
    public ResponseEntity<TicketResponse> createTicket(@RequestBody @Valid TicketRequest ticketRequest){    // here annotation order doesnt matter and multiple annotations can be applied on same parameter. Here the @valid is commanding spring to first check the validation rules for the request fields and if they are correct then only let the controller execute otherwise throw exception

        // @RequestBody is tells spring to convert the incoming json into TicketRequest object

           String ticketTitle = ticketRequest.getTicketTitle();
           String ticketDescription = ticketRequest.getTicketDescription();

           Ticket ticket =  ticketService.createTicket(ticketTitle, ticketDescription);

          return  ResponseEntity.status(HttpStatus.CREATED)
                  .body( new TicketResponse(
                          ticket.getTicketId(),
                          ticket.getTicketTitle(),
                          ticket.getTicketDescription(),
                          ticket.getTicketStatus()
           ));
    }

    @PutMapping("/api/tickets/{ticketId}/status")
    public ResponseEntity<TicketResponse> updateTicketStatus(@PathVariable("ticketId") Long ticketId, @RequestBody TicketStatus newStatus){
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
              boolean isDeleted = ticketService.deleteTicket(ticketId);

              if(!isDeleted) return ResponseEntity.notFound().build();

              return ResponseEntity.noContent().build(); // here status code 204 no content is used which is telling system that do not send any data in response body
    }

    @GetMapping("/api/tickets/status/{ticketStatus}")
    public ResponseEntity<List<TicketResponse>> findTicketByStatus(@PathVariable("ticketStatus") TicketStatus ticketStatus) {

       List<Ticket> ticketList =  ticketService.findTicketsByStatus(ticketStatus);

       List<TicketResponse> ticketResponseList = ticketEntityToTicketResponseConverter(ticketList);

       return ResponseEntity.ok(ticketResponseList);
    }

    @GetMapping("/api/tickets/search")
    public ResponseEntity<List<TicketResponse>> searchTicketByTitleHintController(@RequestParam("keyword") String ticketHint){
        List<Ticket> ticketList = ticketService.searchTicketsByTitleHint(ticketHint);

        List<TicketResponse> ticketResponseList = ticketEntityToTicketResponseConverter(ticketList);
        return ResponseEntity.ok(ticketResponseList);
    }

    private List<TicketResponse> ticketEntityToTicketResponseConverter(List<Ticket> ticketList){
        List<TicketResponse> ticketResponseList = new ArrayList<>();

        for(Ticket ticket : ticketList){
            TicketResponse ticketResponse =  new TicketResponse(
                    ticket.getTicketId(),
                    ticket.getTicketTitle(),
                    ticket.getTicketDescription(),
                    ticket.getTicketStatus()
            );
            ticketResponseList.add(ticketResponse);
        }
        return ticketResponseList;
    }

    private TicketResponse ticketEntityToTicketResponseConverter(Ticket ticket) {
        return new TicketResponse(
                ticket.getTicketId(),
                ticket.getTicketTitle(),
                ticket.getTicketDescription(),
                ticket.getTicketStatus()
        );
    }

    private User retrieveCurrentUserFromAuthentication(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if(authentication == null) return null;
        String email = authentication.getName();
        if(email == null) return null;
        return userService.findUserByEmail(email);
    }

}
