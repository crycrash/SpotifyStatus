package com.example.demo;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/")
@RequiredArgsConstructor
public class AuthController {

    private final SpotifyConfig config;
    private final SpotifyService spotifyService;

    @GetMapping("/login")
    public ResponseEntity<Void> login() {
        String scopes = "user-read-currently-playing";
        String redirectUri = config.getRedirectUri();
        System.out.println(redirectUri);

        String url = "https://accounts.spotify.com/authorize?" +
                "client_id=" + config.getClientId() +
                "&response_type=code" +
                "&redirect_uri=" + URLEncoder.encode(redirectUri, StandardCharsets.UTF_8) +
                "&scope=" + scopes;

        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(url))
                .build();
    }

    @GetMapping("/callback")
    public String callback(@RequestParam String code) {
        spotifyService.exchangeCodeForToken(code);
        return "Авторизация прошла успешно";
    }
}

