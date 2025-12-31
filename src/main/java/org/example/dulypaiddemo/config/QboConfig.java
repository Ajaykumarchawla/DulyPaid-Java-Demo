package org.example.dulypaiddemo.config;


import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
@EnableConfigurationProperties(QboProps.class)
@RequiredArgsConstructor
public class QboConfig {
    private final QboProps props;

    @Bean
    public QboOAuthClient qboOAuthClient() {
        return new QboOAuthClient(props.getClientId(), props.getClientSecret(),
                props.getRedirectUri(), props.getEnvironment(),
                String.join(" ", props.getScopes()));
    }
}
