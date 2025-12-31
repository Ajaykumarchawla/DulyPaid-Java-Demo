package org.example.dulypaiddemo.token;

import com.intuit.oauth2.data.BearerTokenResponse;

public interface TokenStore {
    void save(String key, BearerTokenResponse tokens, String realmId);
    BearerTokenResponse getTokens(String key);
    String getRealmId(String key);
}