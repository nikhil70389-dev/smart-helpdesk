package com.helpdesk.smarthelpdesk.service;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("dev")
public class DevelopmentNotificationService implements NotificationService{
    public void sendNotification(String message){
        System.out.println("DEV NOTIFICATION: " + message);
    }
}
