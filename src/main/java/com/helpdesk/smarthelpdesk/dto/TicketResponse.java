package com.helpdesk.smarthelpdesk.dto;

import com.helpdesk.smarthelpdesk.enums.TicketStatus;

public class TicketResponse {
   // this is data response object which will be used to send data to the client so making field final is a good design habit.

    private  final Long ticketId;
    private final String ticketTitle;
    private final String ticketDescription;
    private final TicketStatus ticketStatus;

    public TicketResponse(Long ticketId, String ticketTitle, String ticketDescription, TicketStatus ticketStatus) {
        this.ticketId = ticketId;
        this.ticketTitle = ticketTitle;
        this.ticketDescription = ticketDescription;
        this.ticketStatus = ticketStatus;
    }

    public Long getTicketId() {
        return ticketId;
    }

    public TicketStatus getTicketStatus() {
        return ticketStatus;
    }


    public String getTicketDescription() {
        return ticketDescription;
    }


    public String getTicketTitle() {
        return ticketTitle;
    }

}
