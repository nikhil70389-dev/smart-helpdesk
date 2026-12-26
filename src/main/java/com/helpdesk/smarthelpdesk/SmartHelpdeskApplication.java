package com.helpdesk.smarthelpdesk;

import com.helpdesk.smarthelpdesk.config.AppInfo;
import com.helpdesk.smarthelpdesk.config.AppProperties;
import com.helpdesk.smarthelpdesk.dto.TicketResponse;
import com.helpdesk.smarthelpdesk.entity.Ticket;
import com.helpdesk.smarthelpdesk.entity.User;
import com.helpdesk.smarthelpdesk.enums.TicketStatus;
import com.helpdesk.smarthelpdesk.enums.UserRole;
import com.helpdesk.smarthelpdesk.repository.UserRepository;
import com.helpdesk.smarthelpdesk.service.NotificationService;
import com.helpdesk.smarthelpdesk.service.TicketService;
import com.helpdesk.smarthelpdesk.service.UserService;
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
    public CommandLineRunner testUserService(UserService userService, UserRepository userRepository) {
        return args -> {
            User adminUser = userService.createUser("Ravi Gupta", "hello123@gmail.com", "Hello@000");
            adminUser.setRole(UserRole.ADMIN);
            userRepository.save(adminUser);
        };
    }
}
