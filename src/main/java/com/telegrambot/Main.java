package com.telegrambot;

import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

public class Main {
    public static void main(String[] args) {
        System.out.println("🚀 Avvio Synonym Bot...");

        try {
            TelegramBotsApi botsApi = new TelegramBotsApi(DefaultBotSession.class);
            SynonymBot bot = new SynonymBot();
            botsApi.registerBot(bot);

            System.out.println("✅ Bot avviato con successo!");
            System.out.println("📱 Il bot è ora online e pronto a rispondere");
            System.out.println("Press Ctrl+C to stop");

            // Gestione chiusura
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                System.out.println("\n👋 Chiusura bot...");
                bot.shutdown();
            }));

        } catch (TelegramApiException e) {
            System.err.println("❌ Errore nell'avvio del bot:");
            e.printStackTrace();
        }
    }
}