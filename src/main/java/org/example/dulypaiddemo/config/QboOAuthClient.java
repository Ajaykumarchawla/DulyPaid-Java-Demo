package org.example.dulypaiddemo.config;
import com.intuit.oauth2.client.OAuth2PlatformClient;
import com.intuit.oauth2.config.Environment;
import com.intuit.oauth2.config.OAuth2Config;
import com.intuit.oauth2.config.Scope;
import com.intuit.oauth2.data.BearerTokenResponse;
import com.intuit.oauth2.exception.InvalidRequestException;

import java.util.ArrayList;
import java.util.List;

public class QboOAuthClient {
    private final OAuth2PlatformClient platformClient;
    private final OAuth2Config oauthConfig;
    private final String redirectUri;
    private final String scopesCsv;

    public QboOAuthClient(String clientId, String clientSecret, String redirectUri, String env, String scopesCsv) {
        this.redirectUri = redirectUri;
        this.scopesCsv = scopesCsv;

        Environment environment = "sandbox".equalsIgnoreCase(env)
                ? Environment.SANDBOX
                : Environment.PRODUCTION;

        this.oauthConfig = new OAuth2Config.OAuth2ConfigBuilder(clientId, clientSecret)
                .callDiscoveryAPI(environment)               // ← enum, not boolean
                .buildConfig();

        this.platformClient = new OAuth2PlatformClient(oauthConfig);
    }

    public String buildAuthorizeUrl() throws InvalidRequestException {
        String csrf = this.oauthConfig.generateCSRFToken();

        // Map common scopes to SDK enum; keep others (e.g., OIDC) via discovery if needed
        List<Scope> scopes = new ArrayList<>();
        System.out.println( "scopesCsv: " + scopesCsv);
        for (String s : scopesCsv.split("\\s+")) {
            if ("com.intuit.quickbooks.accounting".equals(s)) scopes.add(Scope.Accounting);
            if ("com.intuit.quickbooks.payment".equals(s))    scopes.add(Scope.Payments);
        }
        System.out.println( "scopes: " + scopes);
        return oauthConfig.prepareUrl(scopes, redirectUri, csrf);  // ← include redirectUri + state
    }

    public BearerTokenResponse exchangeCodeForTokens(String code) throws Exception {
        return platformClient.retrieveBearerTokens(code, redirectUri); // ← pass redirectUri
    }

    public BearerTokenResponse refresh(String refreshToken) throws Exception {
        return platformClient.refreshToken(refreshToken);
    }
}