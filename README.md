# CANEPARI Telegram Bot - Enhanced Synonym Finder

Bot Telegram intelligente che fornisce sinonimi, antonimi, definizioni, esempi e immagini per parole inglesi.

## 📋 Descrizione Progetto

Questo bot Telegram utilizza l'API di WordsAPI per offrire un'esperienza completa di apprendimento della lingua inglese. Non si limita a fornire un semplice sinonimo, ma offre un'analisi completa della parola richiesta.

### Funzionalità Principali

- **🔄 Sinonimi Multipli**: Mostra fino a 5 sinonimi invece di uno solo
- **↔️ Antonimi**: Fornisce i contrari della parola
- **💡 Definizioni**: Spiega il significato della parola
- **📝 Esempi d'Uso**: Mostra frasi reali che utilizzano la parola
- **🗣 Pronuncia**: Indica la pronuncia IPA
- **🎨 Tipo di Parola**: Specifica se è noun, verb, adjective, ecc.
- **📸 Immagini**: Mostra foto correlate tramite Unsplash API
- **🆚 Confronto Parole**: Permette di confrontare due parole e trovare sinonimi comuni
- **🎲 Parola Casuale**: Suggerisce parole interessanti da imparare
- **📊 Statistiche**: Traccia l'utilizzo del bot e le parole più cercate

## 🛠️ Tecnologie Utilizzate

- **Linguaggio**: Java 21
- **Build Tool**: Maven
- **Bot Framework**: TelegramBots Java Library (v6.9.7.1)
- **Database**: SQLite (JDBC v3.45.0.0)
- **API Esterne**:
    - [WordsAPI](https://www.wordsapi.com/) - Dizionario e sinonimi
    - [Unsplash API](https://unsplash.com/developers) - Immagini (opzionale)
- **Librerie**:
    - OkHttp (v4.12.0) - Client HTTP
    - Gson (v2.10.1) - JSON parsing

## 📁 Struttura del Progetto
```
CANEPARI_Telegram_Bot/
├── src/
│   └── main/
│       ├── java/
│       │   └── com/telegrambot/
│       │       ├── Main.java                 # Entry point
│       │       ├── SynonymBot.java           # Logica principale del bot
│       │       ├── config/
│       │       │   └── ConfigLoader.java     # Gestione configurazioni
│       │       ├── api/
│       │       │   ├── WordsAPIClient.java   # Client WordsAPI
│       │       │   └── UnsplashAPIClient.java # Client Unsplash
│       │       └── database/
│       │           └── DatabaseManager.java  # Gestione database
│       └── resources/
│           └── config.properties             # Configurazioni (non in repo)
├── pom.xml                                   # Dipendenze Maven
├── .gitignore                                # File da ignorare
├── config.properties.example                 # Template configurazioni
└── README.md                                 # Questo file
```

## 💾 Schema Database

Il bot utilizza SQLite con le seguenti tabelle:

### Tabella `users`
Memorizza informazioni sugli utenti del bot.

| Campo | Tipo | Descrizione |
|-------|------|-------------|
| user_id | INTEGER (PK) | ID univoco utente Telegram |
| username | TEXT | Username Telegram |
| first_name | TEXT | Nome |
| last_name | TEXT | Cognome |
| first_interaction | TEXT | Data prima interazione |
| total_queries | INTEGER | Numero totale di ricerche |

### Tabella `queries`
Registra ogni ricerca effettuata.

| Campo | Tipo | Descrizione |
|-------|------|-------------|
| id | INTEGER (PK) | ID univoco query |
| user_id | INTEGER (FK) | Riferimento all'utente |
| word | TEXT | Parola cercata |
| synonym | TEXT | Sinonimo trovato |
| timestamp | TEXT | Data e ora della ricerca |

### Tabella `statistics`
Memorizza statistiche aggregate.

| Campo | Tipo | Descrizione |
|-------|------|-------------|
| id | INTEGER (PK) | ID univoco |
| date | TEXT | Data |
| total_queries | INTEGER | Totale query giornaliere |
| unique_users | INTEGER | Utenti unici |
| most_searched_word | TEXT | Parola più cercata |

## 🚀 Installazione e Setup

### Prerequisiti

- **Java JDK 21** o superiore
- **Maven** (incluso in IntelliJ IDEA)
- Account **Telegram**
- **API Key** di WordsAPI (RapidAPI)
- **Access Key** di Unsplash (opzionale, per le immagini)

### 1. Clona il Repository
```bash
git clone https://github.com/flashrin02/CANEPARI_Telegram_Bot.git
cd CANEPARI_Telegram_Bot
```

### 2. Ottieni le Credenziali Necessarie

#### A. Token del Bot Telegram

1. Apri Telegram e cerca **@BotFather**
2. Invia il comando `/newbot`
3. Segui le istruzioni per scegliere nome e username
4. **Salva il token** che ti viene fornito

#### B. API Key di WordsAPI

1. Vai su [RapidAPI - WordsAPI](https://rapidapi.com/dpventures/api/wordsapi)
2. Registrati o effettua il login
3. Clicca su **"Subscribe to Test"**
4. Scegli il piano **"Basic"** (gratuito - 2500 richieste/giorno)
5. **Copia la X-RapidAPI-Key**

#### C. Access Key di Unsplash (Opzionale)

1. Vai su [Unsplash Developers](https://unsplash.com/developers)
2. Registrati come developer
3. Crea una nuova applicazione
4. **Copia l'Access Key**

### 3. Configura il File di Configurazione

1. Copia il file template:
```bash
   cp config.properties.example src/main/resources/config.properties
```

2. Apri `src/main/resources/config.properties` e inserisci le tue credenziali:
```properties
   BOT_TOKEN=il_tuo_token_di_botfather
   BOT_USERNAME=il_tuo_username_bot
   WORDS_API_KEY=la_tua_rapidapi_key
   UNSPLASH_ACCESS_KEY=la_tua_unsplash_key_opzionale
```

### 4. Installa le Dipendenze
```bash
mvn clean install
```

### 5. Avvia il Bot
```bash
mvn exec:java -Dexec.mainClass="com.telegrambot.Main"
```

Oppure da IntelliJ:
- Apri `Main.java`
- Clicca sulla freccia verde accanto a `public static void main`
- Seleziona "Run 'Main.main()'"

Se tutto è configurato correttamente, dovresti vedere:
```
🚀 Avvio Synonym Bot...
Database inizializzato correttamente!
✅ File config.properties caricato correttamente!
✅ Bot avviato con successo!
📱 Il bot è ora online e pronto a rispondere
```

## 🎮 Utilizzo del Bot

### Comandi Disponibili

| Comando | Descrizione |
|---------|-------------|
| `/start` | Avvia il bot e mostra il messaggio di benvenuto |
| `/help` | Mostra le istruzioni d'uso |
| `/stats` | Visualizza statistiche di utilizzo del bot |
| `/compare <word1> <word2>` | Confronta due parole e trova sinonimi comuni |
| `/random` | Mostra una parola casuale interessante |
| `/about` | Informazioni sul bot |

### Esempi di Utilizzo

#### Ricerca Semplice
```
Utente: happy

Bot: 🔍 Analyzing: happy

📖 Word: happy

🗣 Pronunciation: /ˈhæpi/

🎨 Type: adjective

🔄 Synonyms:
  1. joyful
  2. cheerful
  3. glad
  4. pleased
  5. content

↔️ Antonyms:
  1. sad
  2. unhappy
  3. miserable

💡 Definition:
feeling or showing pleasure or contentment

📝 Examples:
  • "I'm so happy today"
  • "Happy birthday!"

[Immagine correlata]
```

#### Confronto di Parole
```
Utente: /compare big large

Bot: 🆚 Comparing: big vs large

📊 Comparison Results

🔵 big:
  Synonyms: large, huge, enormous
  Meaning: of considerable size or extent

🔴 large:
  Synonyms: big, huge, enormous
  Meaning: of considerable or relatively great size

✨ Common synonyms: huge, enormous, immense
```

#### Statistiche
```
Utente: /stats

Bot: 📊 Statistiche Bot:

👥 Utenti totali: 42
🔍 Query totali: 387
🏆 Parola più cercata: happy (23 volte)
⭐ Utente più attivo: @username (45 query)
```

## 📊 Esempi di Query Database

Il bot permette di generare varie statistiche. Alcuni esempi di query implementate:
```sql
-- Parola più cercata
SELECT word, COUNT(*) as count 
FROM queries 
GROUP BY word 
ORDER BY count DESC 
LIMIT 1;

-- Utente più attivo
SELECT username, total_queries 
FROM users 
ORDER BY total_queries DESC 
LIMIT 1;

-- Totale ricerche per utente
SELECT u.username, COUNT(q.id) as searches
FROM users u
LEFT JOIN queries q ON u.user_id = q.user_id
GROUP BY u.user_id;
```

## ⚠️ Note Importanti

### Sicurezza

- **MAI** committare il file `config.properties` con le tue credenziali
- Il file `.gitignore` è configurato per escluderlo automaticamente
- Se per errore hai pushato le credenziali, **cambia immediatamente** API keys e token

### Limiti API Gratuita

- **WordsAPI (piano Basic)**: 2500 richieste/giorno
- **Unsplash**: 50 richieste/ora
- Se superi i limiti, il bot restituirà errori

### Database

- Il database SQLite (`synonym_bot.db`) viene creato automaticamente al primo avvio
- Si trova nella cartella principale del progetto
- Non viene committato su GitHub (escluso dal `.gitignore`)

## 🐛 Risoluzione Problemi

### Il bot non si avvia

- Verifica che il file `config.properties` sia in `src/main/resources/`
- Controlla che tutte le credenziali siano inserite correttamente
- Assicurati di aver installato le dipendenze Maven

### Il bot non trova sinonimi

- Verifica che la API Key di WordsAPI sia valida
- Controlla di non aver superato il limite di richieste giornaliere
- Assicurati di cercare parole inglesi valide

### Errore "FileNotFoundException: config.properties"

- Il file deve essere in `src/main/resources/config.properties`
- Dopo averlo creato, fai **Build → Rebuild Project** in IntelliJ

## 🤝 Contributi

Questo è un progetto didattico. Suggerimenti e miglioramenti sono benvenuti!

## 📄 Licenza

Progetto realizzato per scopo educativo.

## 👨‍💻 Autore

**Alessio Canepari**
- GitHub: [@flashrin02](https://github.com/flashrin02)
- Classe: 5BII
- Anno Scolastico: 2025/2026

## 🙏 Ringraziamenti

- [WordsAPI](https://www.wordsapi.com/) per l'API del dizionario
- [Unsplash](https://unsplash.com/) per le immagini
- [TelegramBots](https://github.com/rubenlagus/TelegramBots) per la libreria Java




![img.png](img.png)


![img_1.png](img_1.png)