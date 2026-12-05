package com.helpdesk.smarthelpdesk.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private String name;
    private String supportEmail;
    private String defaultTicketStatus;
    private int maxTicketsPerPage;
    private boolean allowTicketDeletion;
    private String environment;

    public String getEnvironment() {
        return environment;
    }

    public void setEnvironment(String environment) {
        this.environment = environment;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSupportEmail() {
        return supportEmail;
    }

    public void setSupportEmail(String supportEmail) {
        this.supportEmail = supportEmail;
    }

    public String getDefaultTicketStatus() {
        return defaultTicketStatus;
    }

    public void setDefaultTicketStatus(String defaultTicketStatus) {
        this.defaultTicketStatus = defaultTicketStatus;
    }

    public int getMaxTicketsPerPage() {
        return maxTicketsPerPage;
    }

    public void setMaxTicketsPerPage(int maxTicketsPerPage) {
        this.maxTicketsPerPage = maxTicketsPerPage;
    }

    public boolean isAllowTicketDeletion() {
        return allowTicketDeletion;
    }

    public void setAllowTicketDeletion(boolean allowTicketDeletion) {
        this.allowTicketDeletion = allowTicketDeletion;
    }
}
