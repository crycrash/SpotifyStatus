package com.example.demo;

import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@EnableScheduling
public class SpotifyStatusUpdater {

    private final SpotifyStatusBot spotifyStatusBot;

    public SpotifyStatusUpdater(SpotifyStatusBot spotifyStatusBot) {
        this.spotifyStatusBot = spotifyStatusBot;
    }

    @Scheduled(fixedRate = 3000)
    public void updateStatus() {
        spotifyStatusBot.updateSpotifyStatus();
    }
}
