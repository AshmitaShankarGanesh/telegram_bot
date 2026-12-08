# Telegram AI Bot

A Telegram chatbot that answers messages with Google Gemini. Built with Spring Boot and Spring AI.

```
Telegram user ──► Telegram servers ──► (webhook, HTTPS) ──► this app ──► Gemini
       ▲                                                        │
       └──────────────── reply via Telegram Bot API ◄───────────┘
```

When a user messages the bot, Telegram forwards the message to this app's `/telegram/webhook` endpoint. The app asks Gemini for an answer and sends it back through the Telegram Bot API.

---

## Contents

1. [Prerequisites](#1-prerequisites)
2. [Get your keys](#2-get-your-keys)
3. [Configure the project](#3-configure-the-project)
4. [Run the app](#4-run-the-app)
5. [Expose the app with ngrok](#5-expose-the-app-with-ngrok)
6. [Connect Telegram (set the webhook)](#6-connect-telegram-set-the-webhook)
7. [Test in Telegram](#7-test-in-telegram)
8. [Daily workflow](#8-daily-workflow)
9. [Troubleshooting](#9-troubleshooting)
10. [Project structure](#10-project-structure)
11. [Configuration reference](#11-configuration-reference)

---

## 1. Prerequisites

| Requirement | Why | Check |
|---|---|---|
| **Java 25 (JDK)** | Runs the app | `java -version` |
| **A Telegram account** | To create and talk to the bot | Telegram app on phone or desktop |
| **A Google account** | To get a Gemini API key | |
| **ngrok** + free ngrok account | Gives your computer a public HTTPS URL so Telegram can reach it | `ngrok version` |
| **curl** | To register the webhook (comes with Git Bash, macOS and Linux) | `curl --version` |

You do **not** need to install Maven. The project includes the Maven wrapper (`mvnw` / `mvnw.cmd`), which downloads the right version on first run.

### Install Java 25
Download from <https://www.oracle.com/java/technologies/downloads/> or <https://adoptium.net/>, or:
```bash
winget install Oracle.JDK.25      # Windows
brew install openjdk@25           # macOS
```

### Install ngrok
```bash
winget install ngrok.ngrok        # Windows
brew install ngrok                # macOS
```
Or download from <https://ngrok.com/download>.

> **Windows:** after installing, **restart VS Code / your terminal completely** so the new `PATH` is picked up. Otherwise you'll get `ngrok: command not found`.
>
> If the installed version is old, run `ngrok update`.

Then connect ngrok to your account (one time only):
1. Sign up at <https://dashboard.ngrok.com/signup>.
2. Copy your token from **Your Authtoken** in the dashboard.
3. Run:
   ```bash
   ngrok config add-authtoken <your-ngrok-authtoken>
   ```

---

## 2. Get your keys

You need two keys.

### Gemini API key
1. Go to <https://aistudio.google.com/apikey>.
2. Sign in with your Google account and click **Create API key**.
3. Copy the key.

### Telegram bot token
1. In Telegram, search for **@BotFather** (the official one, with the blue check mark).
2. Send `/newbot`.
3. Choose a display name, for example `My AI Assistant`.
4. Choose a username that ends in `bot`, for example `my_ai_assistant_bot`.
5. BotFather replies with a token like `1234567890:AAH...`. Copy it.

> Keep both keys private. Anyone with the bot token can control your bot, and anyone with the Gemini key can use your quota.

---

## 3. Configure the project

Keys are read from a `.env` file in the project root. This file is git-ignored, so your keys are never committed.

```bash
cp .env.example .env
```

Open `.env` and fill in your values:

```properties
GEMINI_API_KEY=your-gemini-key
TELEGRAM_BOT_TOKEN=1234567890:AAH...
TELEGRAM_WEBHOOK_SECRET=
```

`TELEGRAM_WEBHOOK_SECRET` is optional. See [Securing the webhook](#optional-securing-the-webhook).

> You can also set these as real environment variables instead of using `.env`. Environment variables take precedence.

---

## 4. Run the app

From the project root:

| Terminal | Command |
|---|---|
| Git Bash / macOS / Linux | `./mvnw spring-boot:run` |
| PowerShell | `.\mvnw.cmd spring-boot:run` |
| Command Prompt | `mvnw.cmd spring-boot:run` |

The first run downloads dependencies and takes a few minutes. It's ready when you see:

```
Tomcat started on port 5050 (http)
Started TelegramBotApplication in 3.6 seconds
```

**Leave this terminal running.**

> In Git Bash, `mvnw.cmd spring-boot:run` fails with `command not found`. Use `./mvnw` instead.

### Run the tests (optional)
```bash
./mvnw test
```

---

## 5. Expose the app with ngrok

Telegram can't reach `localhost`. ngrok creates a public HTTPS address that forwards to your app.

Open a **second terminal** and run:

```bash
ngrok http 5050
```

You'll see something like:

```
Session Status    online
Forwarding        https://carat-scallop-resort.ngrok-free.dev -> http://localhost:5050
```

Copy the `https://...` address. **Leave this terminal running.**

> If the address is cut off in a narrow terminal, open <http://127.0.0.1:4040> in your browser to see it in full.

---

## 6. Connect Telegram (set the webhook)

This tells Telegram where to send your bot's messages. Open a **third terminal** and run it with your bot token and ngrok address:

```bash
curl -X POST "https://api.telegram.org/bot<BOT_TOKEN>/setWebhook" \
     -d "url=https://<your-ngrok-address>/telegram/webhook"
```

Example:
```bash
curl -X POST "https://api.telegram.org/bot1234567890:AAH.../setWebhook" \
     -d "url=https://carat-scallop-resort.ngrok-free.dev/telegram/webhook"
```

Expected response:
```json
{"ok":true,"result":true,"description":"Webhook was set"}
```

> Note the token goes right after `bot` with no space: `bot1234567890:AAH...`.
>
> In PowerShell, use `curl.exe` instead of `curl`, and put the command on one line.

### Check the webhook
```bash
curl "https://api.telegram.org/bot<BOT_TOKEN>/getWebhookInfo"
```
- `url` should be your ngrok address + `/telegram/webhook`.
- `last_error_message`, if present, tells you why Telegram couldn't deliver messages.

---

## 7. Test in Telegram

1. Open Telegram and search for your bot's username (for example `@my_ai_assistant_bot`).
2. Tap **Start**.
3. Send a message, for example:
   ```
   Explain microservices in simple terms
   ```
4. You should get a Gemini-generated reply within a few seconds.

What you'll see in your terminals:
- **ngrok terminal:** `POST /telegram/webhook 200 OK`
- **App terminal:** errors are logged here if something fails.

---

## 8. Daily workflow

Each time you want to work on the bot:

```bash
# Terminal 1
./mvnw spring-boot:run

# Terminal 2
ngrok http 5050

# Terminal 3 - only if the ngrok address changed
curl -X POST "https://api.telegram.org/bot<BOT_TOKEN>/setWebhook" \
     -d "url=https://<new-ngrok-address>/telegram/webhook"
```

> On the free ngrok plan the address may change when you restart ngrok. If it changes, run the `setWebhook` command again.

To stop, press `Ctrl+C` in the app and ngrok terminals.

To disconnect Telegram from your app completely:
```bash
curl "https://api.telegram.org/bot<BOT_TOKEN>/deleteWebhook"
```

---

## 9. Troubleshooting

| Problem | Cause | Fix |
|---|---|---|
| `Port 5050 was already in use` | Another copy of the app is still running | Stop it with `Ctrl+C` in its terminal, or close that terminal. Or change `server.port`. |
| `Could not resolve placeholder 'GEMINI_API_KEY'` | `.env` missing or empty | Create `.env` from `.env.example` in the **project root** and run the app from the project root. |
| `telegram.bot.token must be set` | `TELEGRAM_BOT_TOKEN` is empty | Add the token to `.env`. |
| `bash: mvnw.cmd: command not found` | Using Git Bash | Use `./mvnw spring-boot:run`. |
| `bash: ngrok: command not found` after installing | Terminal has the old `PATH` | Restart VS Code / the terminal completely. |
| `ngrok` asks for authentication | Authtoken not set | `ngrok config add-authtoken <token>` |
| Bot doesn't reply and the ngrok terminal shows nothing | Webhook not set, or it points to an old ngrok address | Run `getWebhookInfo`, then `setWebhook` again with the current address. |
| ngrok shows `POST /telegram/webhook 401` | Webhook secret mismatch | Make sure `TELEGRAM_WEBHOOK_SECRET` in `.env` equals the `secret_token` you passed to `setWebhook`, or clear both. |
| Bot replies "Sorry, something went wrong" | Gemini call failed | Check the app terminal for the error. Common causes are below. |
| `This model ... is no longer available` | The Gemini model was retired | Change `spring.ai.google.genai.chat.model` in `application.properties` to a current model. See <https://ai.google.dev/gemini-api/docs/models>. |
| `This model is currently experiencing high demand` | Gemini is overloaded | Try again later or switch to a `-lite` model. |
| `API key not valid` / `403` | Wrong or disabled Gemini key | Create a new key in AI Studio and update `.env`. |
| `429 Too Many Requests` | Free-tier quota exceeded | Wait, or use a different key or model. |

---

## 10. Project structure

```
telegram-ai-bot/
├── .env.example                  # Template for your local secrets (copy to .env)
├── .env                          # Your keys - git-ignored, never commit
├── pom.xml                       # Maven build (Spring Boot 4.2, Spring AI 2.1, Java 25)
├── mvnw, mvnw.cmd                # Maven wrapper
└── src/
    ├── main/java/com/example/bot/
    │   ├── TelegramBotApplication.java       # Entry point
    │   ├── config/TelegramProperties.java    # Binds telegram.bot.* settings
    │   ├── controller/TelegramController.java# POST /telegram/webhook
    │   ├── dto/TelegramUpdate.java           # Incoming Telegram JSON
    │   └── service/
    │       ├── AiService.java                # Calls Gemini via Spring AI ChatClient
    │       └── TelegramService.java          # Sends replies via Telegram Bot API
    ├── main/resources/application.properties
    └── test/java/...                         # Tests
```

### How a message is handled
1. Telegram POSTs the update to `/telegram/webhook`.
2. `TelegramController` checks the optional webhook secret, then returns `200 OK` straight away. If it doesn't answer quickly, Telegram sends the same message again.
3. In the background, it asks Gemini (`AiService`) for an answer.
4. `TelegramService` sends the answer back. Replies longer than Telegram's 4096-character limit are split into several messages.
5. If Gemini fails, the user gets a short "Sorry, something went wrong" message and the error is logged.

---

## 11. Configuration reference

`src/main/resources/application.properties`:

| Property | Default | Description |
|---|---|---|
| `server.port` | `5050` | Port the app listens on. Use the same port in `ngrok http <port>`. |
| `spring.ai.google.genai.api-key` | `${GEMINI_API_KEY}` | Gemini API key. |
| `spring.ai.google.genai.chat.model` | `gemini-3.5-flash-lite` | Gemini model to use. |
| `telegram.bot.token` | `${TELEGRAM_BOT_TOKEN}` | Bot token from @BotFather. |
| `telegram.bot.webhook-secret` | empty | Optional shared secret for the webhook. |

### Optional: securing the webhook

Without a secret, anyone who learns your webhook URL can send fake messages to your app and use up your Gemini quota. To prevent this:

1. Choose a random string using letters, numbers, `_` and `-` only, for example `k3J9x_Qw7-aZ`.
2. Put it in `.env`:
   ```properties
   TELEGRAM_WEBHOOK_SECRET=k3J9x_Qw7-aZ
   ```
3. Restart the app.
4. Set the webhook with the same secret:
   ```bash
   curl -X POST "https://api.telegram.org/bot<BOT_TOKEN>/setWebhook" \
        -d "url=https://<your-ngrok-address>/telegram/webhook" \
        -d "secret_token=k3J9x_Qw7-aZ"
   ```

Telegram then includes the secret in every request, and the app rejects requests without it (`401`).

---

## Useful links

- Telegram Bot API: <https://core.telegram.org/bots/api>
- Spring AI Google GenAI: <https://docs.spring.io/spring-ai/reference/api/chat/google-genai-chat.html>
- Gemini models: <https://ai.google.dev/gemini-api/docs/models>
- ngrok docs: <https://ngrok.com/docs>
