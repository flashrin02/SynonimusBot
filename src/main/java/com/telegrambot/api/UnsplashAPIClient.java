package com.telegrambot.api;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.telegrambot.config.ConfigLoader;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import java.io.IOException;

public class UnsplashAPIClient {
    private static final String API_URL = "https://api.unsplash.com/search/photos";
    private final OkHttpClient client;
    private final String accessKey;

    public UnsplashAPIClient() {
        this.client = new OkHttpClient();
        this.accessKey = ConfigLoader.get("UNSPLASH_ACCESS_KEY");
    }

    public String getImageUrl(String query) {
        if (accessKey == null || accessKey.isEmpty()) {
            return null;
        }

        try {
            Request request = new Request.Builder()
                    .url(API_URL + "?query=" + query + "&per_page=1")
                    .addHeader("Authorization", "Client-ID " + accessKey)
                    .build();

            try (Response response = client.newCall(request).execute()) {
                if (response.isSuccessful() && response.body() != null) {
                    String jsonResponse = response.body().string();
                    JsonObject jsonObject = JsonParser.parseString(jsonResponse).getAsJsonObject();

                    if (jsonObject.has("results")) {
                        JsonArray results = jsonObject.getAsJsonArray("results");
                        if (results.size() > 0) {
                            JsonObject firstResult = results.get(0).getAsJsonObject();
                            return firstResult.getAsJsonObject("urls").get("regular").getAsString();
                        }
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return null;
    }
}