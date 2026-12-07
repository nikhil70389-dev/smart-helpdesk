package com.helpdesk.smarthelpdesk.dto;


// DTO(Data transfer object) are the object which are used to transfer data in the application, either from frontend to backend or vice versa

public class TicketRequest {

    private String ticketTitle;
    private String ticketDescription;

    public String getTicketTitle() {
        return ticketTitle;
    }

    public void setTicketTitle(String ticketTitle) {
        this.ticketTitle = ticketTitle;
    }

    public String getTicketDescription() {
        return ticketDescription;
    }

    public void setTicketDescription(String ticketDescription) {
        this.ticketDescription = ticketDescription;
    }
}
