package com.helpdesk.smarthelpdesk.dto;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// DTO(Data transfer object) are the object which are used to transfer data in the application, either from frontend to backend or vice versa
// Applying validation to the requestDTO field

public class TicketRequest {

    @NotBlank
    @Size(min = 3, max = 100)
    private String ticketTitle;    // NotBlank --> ticketTitle field cannot be null, empty and string with only white space

    @NotBlank
    @Size(min = 10, max = 1000)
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
