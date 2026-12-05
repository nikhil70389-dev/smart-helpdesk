    package com.helpdesk.smarthelpdesk.entity;

    public class Ticket {

        private Long ticketId;
        private String ticketTitle;
        private String ticketDescription;
        private String ticketStatus;

        public Ticket(Long ticketId, String ticketTitle,
                      String ticketDescription, String ticketStatus) {
            this.ticketId = ticketId;
            this.ticketTitle = ticketTitle;
            this.ticketDescription = ticketDescription;
            this.ticketStatus = ticketStatus;
        }

        public Long getTicketId() {
            return ticketId;
        }

        public void setTicketId(Long ticketId) {
            this.ticketId = ticketId;
        }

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

        public String getTicketStatus() {
            return ticketStatus;
        }

        public void setTicketStatus(String ticketStatus) {
            this.ticketStatus = ticketStatus;
        }
    }
