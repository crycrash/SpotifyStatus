package com.example.demo;

import com.example.demo.TelegramBotProperties;
import org.springframework.beans.factory.annotation.Autowired;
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
    private String lastSentStatus;

    private final SpotifyService spotifyService;
    private final TelegramBotProperties botProperties;

    @Autowired
    public SpotifyStatusBot(SpotifyService spotifyService, TelegramBotProperties botProperties) {
        this.spotifyService = spotifyService;
        this.botProperties = botProperties;
    }

    @Override
    public String getBotUsername() {
        return botProperties.getBotUsername();
    }

    @Override
    public String getBotToken() {
        return botProperties.getBotToken();
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            String text = update.getMessage().getText();
            if ("/start".equals(text)) {
                chatId = update.getMessage().getChatId();
                SendMessage message = new SendMessage();
                message.setChatId(chatId.toString());
                message.setText("Получаю текущий статус Spotify...");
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

        String status = spotifyService.getCurrentTrack();

        if (status != null && status.equals(lastSentStatus)) {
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
