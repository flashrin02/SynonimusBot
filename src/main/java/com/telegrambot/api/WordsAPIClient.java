package com.telegrambot.api;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.telegrambot.config.ConfigLoader;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class WordsAPIClient {
    private static final String API_URL = "https://wordsapiv1.p.rapidapi.com/words/";
    private final OkHttpClient client;
    private final String apiKey;

    public WordsAPIClient() {
        this.client = new OkHttpClient();
        this.apiKey = ConfigLoader.get("WORDS_API_KEY");
    }

    // Restituisce LISTA di sinonimi (migliore!)
    public List<String> getSynonyms(String word) {
        List<String> synonyms = new ArrayList<>();
        try {
            Request request = new Request.Builder()
                    .url(API_URL + word.toLowerCase() + "/synonyms")
                    .addHeader("X-RapidAPI-Key", apiKey)
                    .addHeader("X-RapidAPI-Host", "wordsapiv1.p.rapidapi.com")
                    .build();

            try (Response response = client.newCall(request).execute()) {
                if (response.isSuccessful() && response.body() != null) {
                    String jsonResponse = response.body().string();
                    JsonObject jsonObject = JsonParser.parseString(jsonResponse).getAsJsonObject();

                    if (jsonObject.has("synonyms")) {
                        JsonArray synonymsArray = jsonObject.getAsJsonArray("synonyms");
                        int limit = Math.min(5, synonymsArray.size()); // Max 5 sinonimi
                        for (int i = 0; i < limit; i++) {
                            synonyms.add(synonymsArray.get(i).getAsString());
                        }
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return synonyms;
    }

    public String getDefinition(String word) {
        try {
            Request request = new Request.Builder()
                    .url(API_URL + word.toLowerCase() + "/definitions")
                    .addHeader("X-RapidAPI-Key", apiKey)
                    .addHeader("X-RapidAPI-Host", "wordsapiv1.p.rapidapi.com")
                    .build();

            try (Response response = client.newCall(request).execute()) {
                if (response.isSuccessful() && response.body() != null) {
                    String jsonResponse = response.body().string();
                    JsonObject jsonObject = JsonParser.parseString(jsonResponse).getAsJsonObject();

                    if (jsonObject.has("definitions")) {
                        JsonArray definitions = jsonObject.getAsJsonArray("definitions");
                        if (definitions.size() > 0) {
                            JsonObject firstDef = definitions.get(0).getAsJsonObject();
                            return firstDef.get("definition").getAsString();
                        }
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return null;
    }

    // NUOVO: Ottieni antonimi (contrari)
    public List<String> getAntonyms(String word) {
        List<String> antonyms = new ArrayList<>();
        try {
            Request request = new Request.Builder()
                    .url(API_URL + word.toLowerCase() + "/antonyms")
                    .addHeader("X-RapidAPI-Key", apiKey)
                    .addHeader("X-RapidAPI-Host", "wordsapiv1.p.rapidapi.com")
                    .build();

            try (Response response = client.newCall(request).execute()) {
                if (response.isSuccessful() && response.body() != null) {
                    String jsonResponse = response.body().string();
                    JsonObject jsonObject = JsonParser.parseString(jsonResponse).getAsJsonObject();

                    if (jsonObject.has("antonyms")) {
                        JsonArray antonymsArray = jsonObject.getAsJsonArray("antonyms");
                        int limit = Math.min(3, antonymsArray.size());
                        for (int i = 0; i < limit; i++) {
                            antonyms.add(antonymsArray.get(i).getAsString());
                        }
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return antonyms;
    }

    // NUOVO: Ottieni esempi di utilizzo
    public List<String> getExamples(String word) {
        List<String> examples = new ArrayList<>();
        try {
            Request request = new Request.Builder()
                    .url(API_URL + word.toLowerCase() + "/examples")
                    .addHeader("X-RapidAPI-Key", apiKey)
                    .addHeader("X-RapidAPI-Host", "wordsapiv1.p.rapidapi.com")
                    .build();

            try (Response response = client.newCall(request).execute()) {
                if (response.isSuccessful() && response.body() != null) {
                    String jsonResponse = response.body().string();
                    JsonObject jsonObject = JsonParser.parseString(jsonResponse).getAsJsonObject();

                    if (jsonObject.has("examples")) {
                        JsonArray examplesArray = jsonObject.getAsJsonArray("examples");
                        int limit = Math.min(2, examplesArray.size());
                        for (int i = 0; i < limit; i++) {
                            examples.add(examplesArray.get(i).getAsString());
                        }
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return examples;
    }

    // NUOVO: Ottieni pronuncia
    public String getPronunciation(String word) {
        try {
            Request request = new Request.Builder()
                    .url(API_URL + word.toLowerCase() + "/pronunciation")
                    .addHeader("X-RapidAPI-Key", apiKey)
                    .addHeader("X-RapidAPI-Host", "wordsapiv1.p.rapidapi.com")
                    .build();

            try (Response response = client.newCall(request).execute()) {
                if (response.isSuccessful() && response.body() != null) {
                    String jsonResponse = response.body().string();
                    JsonObject jsonObject = JsonParser.parseString(jsonResponse).getAsJsonObject();

                    if (jsonObject.has("pronunciation")) {
                        JsonObject pronObj = jsonObject.getAsJsonObject("pronunciation");
                        if (pronObj.has("all")) {
                            return pronObj.get("all").getAsString();
                        }
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return null;
    }

    // NUOVO: Ottieni tipo di parola (noun, verb, adjective, etc.)
    public String getPartOfSpeech(String word) {
        try {
            Request request = new Request.Builder()
                    .url(API_URL + word.toLowerCase())
                    .addHeader("X-RapidAPI-Key", apiKey)
                    .addHeader("X-RapidAPI-Host", "wordsapiv1.p.rapidapi.com")
                    .build();

            try (Response response = client.newCall(request).execute()) {
                if (response.isSuccessful() && response.body() != null) {
                    String jsonResponse = response.body().string();
                    JsonObject jsonObject = JsonParser.parseString(jsonResponse).getAsJsonObject();

                    if (jsonObject.has("results")) {
                        JsonArray results = jsonObject.getAsJsonArray("results");
                        if (results.size() > 0) {
                            JsonObject firstResult = results.get(0).getAsJsonObject();
                            if (firstResult.has("partOfSpeech")) {
                                return firstResult.get("partOfSpeech").getAsString();
                            }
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