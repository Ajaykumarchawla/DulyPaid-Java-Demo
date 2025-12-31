package org.example.dulypaiddemo.config;


import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@Data
@ConfigurationProperties(prefix = "qbo")
public class QboProps {
    private String clientId;
    private String clientSecret;
    private String redirectUri;
    private String environment;   // "sandbox" or "production"
    private String apiHost;
    private List<String> scopes;  // e.g. ["com.intuit.quickbooks.accounting", ...]
}
