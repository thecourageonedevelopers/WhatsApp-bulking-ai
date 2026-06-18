package com.covwhatsapp.platform.whatsapp.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "whatsapp")
@Getter
@Setter
public class WhatsAppProperties {
    private String verifyToken = "your-verify-token";
    private String apiVersion = "v19.0";
    private String baseUrl = "https://graph.facebook.com";
    private String appSecret;
}
