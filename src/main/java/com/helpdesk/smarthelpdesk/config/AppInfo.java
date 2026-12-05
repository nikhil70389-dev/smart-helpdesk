package com.helpdesk.smarthelpdesk.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class AppInfo {

    @Value("${app.name}")
    private String appName;

    @Value("${app.support-email}")
    private String supportEmail;

    public String getAppName() {
        return appName;
    }

    public String getSupportEmail() {
        return supportEmail;
    }
}
