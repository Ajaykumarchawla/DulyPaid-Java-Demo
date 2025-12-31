package org.example.dulypaiddemo.token;

import com.intuit.oauth2.data.BearerTokenResponse;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;

@Component
public class InMemoryTokenStore implements TokenStore {
    private final ConcurrentHashMap<String, BearerTokenResponse> tokens = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, String> realms = new ConcurrentHashMap<>();

    @Override
    public void save(String key, BearerTokenResponse t, String realmId) {
        tokens.put(key, t);
        if (realmId != null) realms.put(key, realmId);
    }

    @Override
    public BearerTokenResponse getTokens(String key) { return tokens.get(key); }

    @Override
    public String getRealmId(String key) { return realms.get(key); }
}