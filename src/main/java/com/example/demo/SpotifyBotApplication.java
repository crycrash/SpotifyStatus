package com.example.demo;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

@EnableScheduling
@SpringBootApplication
public class SpotifyBotApplication implements CommandLineRunner {

	private final SpotifyStatusBot spotifyStatusBot;

	public SpotifyBotApplication(SpotifyStatusBot spotifyStatusBot) {
		this.spotifyStatusBot = spotifyStatusBot;
	}

	public static void main(String[] args) {
		SpringApplication.run(SpotifyBotApplication.class, args);
	}

	@Override
	public void run(String... args) throws Exception {
		TelegramBotsApi botsApi = new TelegramBotsApi(DefaultBotSession.class);
		botsApi.registerBot(spotifyStatusBot);
	}
}
