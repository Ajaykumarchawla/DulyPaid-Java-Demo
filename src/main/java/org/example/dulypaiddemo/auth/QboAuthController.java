package org.example.dulypaiddemo.auth;


import com.intuit.oauth2.exception.InvalidRequestException;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.example.dulypaiddemo.config.QboOAuthClient;
import org.example.dulypaiddemo.token.TokenStore;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.UUID;

@RestController
@RequestMapping("/qbo")
@RequiredArgsConstructor
public class QboAuthController {

    private final QboOAuthClient oauth;
    private final TokenStore tokenStore;

    @GetMapping("/connect")
    public void connect(HttpServletResponse response) throws IOException, InvalidRequestException {
        String state = UUID.randomUUID().toString();
        System.out.println(oauth.buildAuthorizeUrl());
        response.sendRedirect(oauth.buildAuthorizeUrl());
    }

    @GetMapping("/callback")
    public String callback(@RequestParam String code,
                           @RequestParam(required = false, name = "realmId") String realmId) throws Exception {
        System.out.println( "code: " + code + ", realmId: " + realmId);
        var tokens = oauth.exchangeCodeForTokens(code);
        tokenStore.save("default", tokens, realmId);
        return "Connected to QuickBooks company. realmId=" + realmId;
    }

    @GetMapping("/debug/clear")
    public String clear() { tokenStore.save("default", null, null); return "cleared"; }
}