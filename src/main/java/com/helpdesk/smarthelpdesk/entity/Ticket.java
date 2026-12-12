    package com.helpdesk.smarthelpdesk.entity;

    import com.helpdesk.smarthelpdesk.enums.TicketStatus;
    import jakarta.persistence.*;

    @Entity
    @Table(name = "tickets")
    public class Ticket {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        @Column(name = "ticket_id")
        private Long ticketId;
        @Column(name = "ticket_title")
        private String ticketTitle;
        @Column(name = "ticket_description")
        private String ticketDescription;

        @Enumerated(EnumType.STRING)
        @Column(name = "ticket_status")
        private TicketStatus ticketStatus;

        public Ticket() {
        }

        public Ticket(String ticketTitle,
                      String ticketDescription, TicketStatus ticketStatus) {
            this.ticketTitle = ticketTitle;
            this.ticketDescription = ticketDescription;
            this.ticketStatus = ticketStatus;
        }

        public Long getTicketId() {
            return ticketId;
        }

//        public void setTicketId(Long ticketId) {
//            this.ticketId = ticketId;
//        }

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

        public TicketStatus getTicketStatus() {
            return ticketStatus;
        }

        public void setTicketStatus(TicketStatus ticketStatus) {
            this.ticketStatus = ticketStatus;
        }
    }
