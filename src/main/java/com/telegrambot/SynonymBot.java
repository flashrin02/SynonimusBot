package com.telegrambot;

import com.telegrambot.api.UnsplashAPIClient;
import com.telegrambot.api.WordsAPIClient;
import com.telegrambot.config.ConfigLoader;
import com.telegrambot.database.DatabaseManager;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.send.SendPhoto;
import org.telegram.telegrambots.meta.api.objects.InputFile;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.util.ArrayList;
import java.util.List;

public class SynonymBot extends TelegramLongPollingBot {
    private final DatabaseManager dbManager;
    private final WordsAPIClient wordsAPI;
    private final UnsplashAPIClient unsplashAPI;

    public SynonymBot() {
        this.dbManager = new DatabaseManager();
        this.wordsAPI = new WordsAPIClient();
        this.unsplashAPI = new UnsplashAPIClient();
    }

    @Override
    public String getBotUsername() {
        return ConfigLoader.get("BOT_USERNAME");
    }

    @Override
    public String getBotToken() {
        return ConfigLoader.get("BOT_TOKEN");
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            String messageText = update.getMessage().getText();
            long chatId = update.getMessage().getChatId();
            long userId = update.getMessage().getFrom().getId();
            String username = update.getMessage().getFrom().getUserName();
            String firstName = update.getMessage().getFrom().getFirstName();
            String lastName = update.getMessage().getFrom().getLastName();

            dbManager.addOrUpdateUser(userId, username, firstName, lastName);

            if (messageText.startsWith("/")) {
                handleCommand(messageText, chatId, userId);
            } else {
                handleWordQuery(messageText, chatId, userId);
            }
        }
    }

    private void handleCommand(String command, long chatId, long userId) {
        switch (command.toLowerCase()) {
            case "/start":
                sendMessage(chatId, """
                    👋 Welcome to Enhanced Synonym Bot!
                    
                    Send me an English word and I'll give you:
                    ✅ Multiple synonyms (not just one!)
                    ✅ Antonyms (opposites)
                    ✅ Definition
                    ✅ Example sentences
                    ✅ Pronunciation
                    ✅ Related image
                    
                    Commands:
                    /help - Show this message
                    /stats - Bot statistics
                    /compare <word1> <word2> - Compare two words
                    /random - Get a random word of the day
                    /about - About this bot
                    """);
                break;

            case "/help":
                sendMessage(chatId, """
                    ℹ️ How to use:
                    
                    📝 Simple search:
                    Just send: happy
                    
                    🆚 Compare words:
                    Send: /compare big large
                    
                    🎲 Random word:
                    Send: /random
                    
                    The bot will show you synonyms, antonyms, definitions, and examples!
                    """);
                break;

            case "/stats":
                String stats = dbManager.getStatistics();
                sendMessage(chatId, stats);
                break;

            case "/random":
                handleRandomWord(chatId, userId);
                break;

            case "/about":
                sendMessage(chatId, """
                    🤖 Enhanced Synonym Bot v2.0
                    
                    Features:
                    • Multiple synonyms (top 5)
                    • Antonyms
                    • Definitions
                    • Example sentences
                    • Pronunciation guide
                    • Related images
                    • Statistics tracking
                    
                    Built with:
                    • Java 21
                    • TelegramBots Library
                    • WordsAPI
                    • Unsplash API
                    • SQLite Database
                    """);
                break;

            default:
                if (command.startsWith("/compare ")) {
                    String[] words = command.substring(9).trim().split("\\s+");
                    if (words.length == 2) {
                        handleCompareWords(words[0], words[1], chatId, userId);
                    } else {
                        sendMessage(chatId, "Usage: /compare <word1> <word2>");
                    }
                } else {
                    sendMessage(chatId, "Unknown command. Use /help to see available commands.");
                }
        }
    }

    private void handleWordQuery(String word, long chatId, long userId) {
        word = word.trim().toLowerCase();
        sendMessage(chatId, "🔍 Analyzing: " + word);

        List<String> synonyms = wordsAPI.getSynonyms(word);

        if (synonyms != null && !synonyms.isEmpty()) {
            StringBuilder response = new StringBuilder();
            response.append("📖 Word: ").append(word).append("\n\n");

            // Pronuncia
            String pronunciation = wordsAPI.getPronunciation(word);
            if (pronunciation != null) {
                response.append("🗣 Pronunciation: /").append(pronunciation).append("/\n\n");
            }

            // Tipo di parola
            String partOfSpeech = wordsAPI.getPartOfSpeech(word);
            if (partOfSpeech != null) {
                String emoji = getEmojiForPartOfSpeech(partOfSpeech);
                response.append(emoji).append(" Type: ").append(partOfSpeech).append("\n\n");
            }

            // Sinonimi (multipli!)
            response.append("🔄 Synonyms:\n");
            for (int i = 0; i < synonyms.size(); i++) {
                response.append("  ").append(i + 1).append(". ").append(synonyms.get(i)).append("\n");
            }
            response.append("\n");

            // Salva nel database il primo sinonimo
            dbManager.saveQuery(userId, word, synonyms.get(0));

            // Antonimi
            List<String> antonyms = wordsAPI.getAntonyms(word);
            if (antonyms != null && !antonyms.isEmpty()) {
                response.append("↔️ Antonyms:\n");
                for (int i = 0; i < antonyms.size(); i++) {
                    response.append("  ").append(i + 1).append(". ").append(antonyms.get(i)).append("\n");
                }
                response.append("\n");
            }

            // Definizione
            String definition = wordsAPI.getDefinition(word);
            if (definition != null) {
                response.append("💡 Definition:\n").append(definition).append("\n\n");
            }

            // Esempi
            List<String> examples = wordsAPI.getExamples(word);
            if (examples != null && !examples.isEmpty()) {
                response.append("📝 Examples:\n");
                for (String example : examples) {
                    response.append("  • \"").append(example).append("\"\n");
                }
            }

            sendMessage(chatId, response.toString());

            // Immagine
            String imageUrl = unsplashAPI.getImageUrl(word);
            if (imageUrl != null) {
                sendPhoto(chatId, imageUrl, "Visual representation of: " + word);
            }
        } else {
            sendMessage(chatId,
                    "❌ Sorry, I couldn't find information about this word.\n\n" +
                            "Tips:\n" +
                            "• Make sure it's an English word\n" +
                            "• Try the base form (e.g., 'run' instead of 'running')\n" +
                            "• Check the spelling");
        }
    }

    private void handleCompareWords(String word1, String word2, long chatId, long userId) {
        sendMessage(chatId, "🆚 Comparing: " + word1 + " vs " + word2);

        List<String> syn1 = wordsAPI.getSynonyms(word1);
        List<String> syn2 = wordsAPI.getSynonyms(word2);

        StringBuilder comparison = new StringBuilder();
        comparison.append("📊 Comparison Results\n\n");

        comparison.append("🔵 ").append(word1).append(":\n");
        if (syn1 != null && !syn1.isEmpty()) {
            comparison.append("  Synonyms: ");
            for (int i = 0; i < Math.min(3, syn1.size()); i++) {
                comparison.append(syn1.get(i));
                if (i < Math.min(2, syn1.size() - 1)) comparison.append(", ");
            }
            comparison.append("\n");
        }

        String def1 = wordsAPI.getDefinition(word1);
        if (def1 != null) {
            comparison.append("  Meaning: ").append(def1).append("\n");
        }

        comparison.append("\n🔴 ").append(word2).append(":\n");
        if (syn2 != null && !syn2.isEmpty()) {
            comparison.append("  Synonyms: ");
            for (int i = 0; i < Math.min(3, syn2.size()); i++) {
                comparison.append(syn2.get(i));
                if (i < Math.min(2, syn2.size() - 1)) comparison.append(", ");
            }
            comparison.append("\n");
        }

        String def2 = wordsAPI.getDefinition(word2);
        if (def2 != null) {
            comparison.append("  Meaning: ").append(def2).append("\n");
        }

        // Trova sinonimi in comune
        if (syn1 != null && syn2 != null) {
            List<String> commonSynonyms = new ArrayList<>();
            for (String s : syn1) {
                if (syn2.contains(s)) {
                    commonSynonyms.add(s);
                }
            }

            if (!commonSynonyms.isEmpty()) {
                comparison.append("\n✨ Common synonyms: ");
                comparison.append(String.join(", ", commonSynonyms));
            }
        }

        sendMessage(chatId, comparison.toString());

        if (syn1 != null && !syn1.isEmpty()) {
            dbManager.saveQuery(userId, word1, syn1.get(0));
        }
        if (syn2 != null && !syn2.isEmpty()) {
            dbManager.saveQuery(userId, word2, syn2.get(0));
        }
    }

    private void handleRandomWord(long chatId, long userId) {
        String[] commonWords = {
                "serendipity", "ephemeral", "mellifluous", "eloquent", "luminous",
                "resilient", "ethereal", "vivacious", "tenacious", "magnificent"
        };

        String randomWord = commonWords[(int) (Math.random() * commonWords.length)];
        sendMessage(chatId, "🎲 Word of the moment: " + randomWord + "\n\nLet me analyze it for you...");

        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        handleWordQuery(randomWord, chatId, userId);
    }

    private String getEmojiForPartOfSpeech(String pos) {
        return switch (pos.toLowerCase()) {
            case "noun" -> "📦";
            case "verb" -> "⚡";
            case "adjective" -> "🎨";
            case "adverb" -> "🔄";
            case "pronoun" -> "👤";
            case "preposition" -> "🔗";
            case "conjunction" -> "➕";
            case "interjection" -> "❗";
            default -> "📝";
        };
    }

    private void sendMessage(long chatId, String text) {
        SendMessage message = new SendMessage();
        message.setChatId(String.valueOf(chatId));
        message.setText(text);

        try {
            execute(message);
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }

    private void sendPhoto(long chatId, String photoUrl, String caption) {
        SendPhoto photo = new SendPhoto();
        photo.setChatId(String.valueOf(chatId));
        photo.setPhoto(new InputFile(photoUrl));
        photo.setCaption(caption);

        try {
            execute(photo);
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }

    public void shutdown() {
        dbManager.close();
    }
}