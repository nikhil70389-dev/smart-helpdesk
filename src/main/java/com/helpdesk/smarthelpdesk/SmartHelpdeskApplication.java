package com.helpdesk.smarthelpdesk;

import com.helpdesk.smarthelpdesk.config.AppInfo;
import com.helpdesk.smarthelpdesk.config.AppProperties;
import com.helpdesk.smarthelpdesk.dto.TicketResponse;
import com.helpdesk.smarthelpdesk.entity.Ticket;
import com.helpdesk.smarthelpdesk.enums.TicketStatus;
import com.helpdesk.smarthelpdesk.service.NotificationService;
import com.helpdesk.smarthelpdesk.service.TicketService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.List;

@SpringBootApplication
public class SmartHelpdeskApplication {

    public static void main(String[] args) {

        SpringApplication.run(SmartHelpdeskApplication.class, args);
    }
     @Bean
    public CommandLineRunner testTicketService(TicketService ticketService){
       return args -> {
          Ticket ticket1 =  ticketService.createTicket("Login Issue", "Unable to log into my account");
          Ticket ticket2 =  ticketService.createTicket("Payment Issue", "Payment generated but ticket not generated");

           List<Ticket> dummyList = ticketService.getAllTickets();

           for(var v : dummyList){
               System.out.println(v.getTicketId());
               System.out.println(v.getTicketTitle());
               System.out.println(v.getTicketDescription());
               System.out.println(v.getTicketStatus());
           }

           Ticket foundTicket = ticketService.getTicketById(1L);

           if (foundTicket != null) {
               System.out.println("Ticket found: " + foundTicket.getTicketTitle() + ": " + foundTicket.getTicketStatus());
           } else {
               System.out.println("Ticket not found");
           }

           ticketService.updateTicketStatus(foundTicket.getTicketId(), TicketStatus.IN_PROGRESS);


           Ticket foundTicket1 = ticketService.getTicketById(1L);

           if (foundTicket1 != null) {
               System.out.println("Ticket found: " + foundTicket1.getTicketTitle() +": " +  foundTicket1.getTicketStatus());
           } else {
               System.out.println("Ticket not found");
           }


       };

//    @Bean
//    public CommandLineRunner testAppInfo(AppInfo appInfo) {
//      return args -> {
//         System.out.println("Application Name: " + appInfo.getAppName());
//         System.out.println("Support Email: " + appInfo.getSupportEmail());
//      };
//    }
//    @Bean
//    public CommandLineRunner testAppProperties(AppProperties appProperties){
//        return args -> {
//            System.out.println("Application Name: " + appProperties.getName());
//            System.out.println("Support Email: " + appProperties.getSupportEmail());
//            System.out.println("Default Ticket Status: " + appProperties.getDefaultTicketStatus());
//            System.out.println("Max Ticket Per Page: " + appProperties.getMaxTicketsPerPage());
//            System.out.println("Ticket Deletion Allowed: " + appProperties.isAllowTicketDeletion());
//            System.out.println("Environment: " + appProperties.getEnvironment());
//
//        };
//    }

//    @Bean
//    public CommandLineRunner testAppProperties(NotificationService notificationService){
//        return args -> {
//           notificationService.sendNotification("New Ticket Created");
//        };
        }
}
