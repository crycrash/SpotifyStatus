package com.example.demo;

import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.util.Objects;

@Component
public class SpotifyStatusBot extends TelegramLongPollingBot {

    private Long chatId = null;
    private Integer messageId = null;

    private final SpotifyService spotifyService;

    private String lastSentStatus;

    public SpotifyStatusBot(SpotifyService spotifyService) {
        this.spotifyService = spotifyService;
    }

    @Override
    public String getBotUsername() {
        return "Spotify Status Bot";  // замени на своего
    }

    @Override
    public String getBotToken() {
        return "8333223991:AAH1JpZx409L9i_iW0QbzxRBmMmxg1Qq2pc"; // замени на своего
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            String text = update.getMessage().getText();
            if ("/start".equals(text)) {
                chatId = update.getMessage().getChatId();
                SendMessage message = new SendMessage();
                message.setChatId(chatId.toString());
                message.setText("⏳ Получаю текущий статус Spotify...");
                try {
                    Message sentMessage = execute(message);
                    messageId = sentMessage.getMessageId();
                } catch (TelegramApiException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public void updateSpotifyStatus() {
        if (chatId == null || messageId == null) return;

        System.out.println(">>> updateSpotifyStatus triggered");

        String status = spotifyService.getCurrentTrack();

        if (status != null && status.equals(lastSentStatus)) {
            System.out.println(">>> Status not changed, skipping update");
            return;
        }

        EditMessageText editMessage = new EditMessageText();
        editMessage.setChatId(chatId.toString());
        editMessage.setMessageId(messageId);
        editMessage.setText(Objects.requireNonNull(status));

        try {
            execute(editMessage);
            lastSentStatus = status;
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }
}
