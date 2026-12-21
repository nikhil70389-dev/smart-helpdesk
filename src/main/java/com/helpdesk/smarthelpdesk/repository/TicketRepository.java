package com.helpdesk.smarthelpdesk.repository;

import com.helpdesk.smarthelpdesk.entity.Ticket;
import com.helpdesk.smarthelpdesk.entity.User;
import com.helpdesk.smarthelpdesk.enums.TicketStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    List<Ticket> findByTicketStatus(TicketStatus status);

    @Query( " Select t From Ticket t Where t.ticketTitle Like  CONCAT('%', :titleHint, '%') ")
    List<Ticket> searchTicketsByTitleHint(@Param("titleHint") String titleHint);

    @Query(" Select t From Ticket t Where t.user = :user")
    List<Ticket> searchTicketsByUser(@Param("user") User  user);
}
