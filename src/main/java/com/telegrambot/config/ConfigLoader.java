package com.telegrambot.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ConfigLoader {
    private static Properties properties = new Properties();

    static {
        try {
            // Carica dal classpath (da src/main/resources/)
            InputStream input = ConfigLoader.class.getClassLoader().getResourceAsStream("config.properties");

            if (input != null) {
                properties.load(input);
                System.out.println("✅ File config.properties caricato correttamente!");
                input.close();
            } else {
                System.err.println("❌ File config.properties non trovato in resources!");
                System.err.println("💡 Assicurati che il file sia in src/main/resources/config.properties");
            }

        } catch (IOException e) {
            System.err.println("❌ Errore nel caricamento del file config.properties");
            e.printStackTrace();
        }
    }

    public static String get(String key) {
        String value = properties.getProperty(key);
        if (value == null || value.isEmpty()) {
            System.err.println("⚠️ Attenzione: chiave '" + key + "' non trovata o vuota in config.properties");
        }
        return value;
    }
}
