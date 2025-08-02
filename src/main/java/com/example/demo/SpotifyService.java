package com.example.demo;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import se.michaelthelin.spotify.SpotifyApi;
import se.michaelthelin.spotify.exceptions.detailed.UnauthorizedException;
import se.michaelthelin.spotify.model_objects.credentials.AuthorizationCodeCredentials;
import se.michaelthelin.spotify.model_objects.specification.ArtistSimplified;
import se.michaelthelin.spotify.model_objects.miscellaneous.CurrentlyPlaying;
import se.michaelthelin.spotify.model_objects.specification.Track;
import se.michaelthelin.spotify.requests.authorization.authorization_code.AuthorizationCodeRequest;
import se.michaelthelin.spotify.requests.authorization.authorization_code.AuthorizationCodeRefreshRequest;

import java.net.URI;
import java.util.Arrays;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class SpotifyService {

    private final SpotifyConfig config;

    private SpotifyApi spotifyApi;
    private String accessToken;

    public void exchangeCodeForToken(String code) {
        spotifyApi = new SpotifyApi.Builder()
                .setClientId(config.getClientId())
                .setClientSecret(config.getClientSecret())
                .setRedirectUri(URI.create(config.getRedirectUri()))
                .build();

        try {
            AuthorizationCodeRequest request = spotifyApi.authorizationCode(code).build();
            AuthorizationCodeCredentials credentials = request.execute();

            this.accessToken = credentials.getAccessToken();
            String refreshToken = credentials.getRefreshToken();

            spotifyApi.setAccessToken(accessToken);
            spotifyApi.setRefreshToken(refreshToken);

        } catch (Exception e) {
            throw new RuntimeException("Ошибка получения токена", e);
        }
    }

    public String getCurrentTrack() {
        try {
            System.out.println("getCurrentTrack 1");
            System.out.println(accessToken);
            spotifyApi.setAccessToken(accessToken);
            CurrentlyPlaying context = spotifyApi.getUsersCurrentlyPlayingTrack().build().execute();
            System.out.println("getCurrentTrack 2");

            if (context == null || context.getItem() == null) return "Сейчас ничего не слушаю";

            Track track = (Track) context.getItem();
            System.out.println("getCurrentTrack 3");
            String name = track.getName();
            String artist = Arrays.stream(track.getArtists())
                    .map(ArtistSimplified::getName)
                    .collect(Collectors.joining(", "));

            return "Сейчас слушаю: " + name + " — " + artist;

        } catch (UnauthorizedException ex) {
            refreshAccessToken();
            return getCurrentTrack();
        } catch (Exception e) {
            return "Ошибка при получении трека";
        }
    }

    private void refreshAccessToken() {
        try {
            AuthorizationCodeRefreshRequest refreshRequest = spotifyApi.authorizationCodeRefresh().build();
            AuthorizationCodeCredentials credentials = refreshRequest.execute();
            this.accessToken = credentials.getAccessToken();
            spotifyApi.setAccessToken(accessToken);
        } catch (Exception e) {
            throw new RuntimeException("Ошибка при обновлении токена", e);
        }
    }
}
