package com.example.demo;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "spotify")
@Data
public class SpotifyConfig {
    private String clientId;
    private String clientSecret;
    private String redirectUri;
}

