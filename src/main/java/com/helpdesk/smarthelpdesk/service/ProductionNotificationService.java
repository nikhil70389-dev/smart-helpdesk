package com.helpdesk.smarthelpdesk.service;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("prod")
public class ProductionNotificationService implements NotificationService{
    public void sendNotification(String message){
        System.out.println("PROD NOTIFICATION: " + message);
    }
}
