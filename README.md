# Telegram Bot Starter With Java Servlets

This Project is a small Java web application that implements a Telegram bot using a servlet-based webhook handler. It was created with NetBeans and uses Ant to build a WAR file suitable for deployment to a Java EE servlet container (for example GlassFish, Tomcat, or any Servlet 3.x compatible server).

This README documents the project layout, how to configure the bot, build and deploy the application, and recommended production considerations.

## Project overview

- Language: Java 8
- Build tool: Apache Ant (NetBeans project)
- Web framework: Java Servlets (annotation-based `@WebServlet`)
- JSON library: Gson (bundled in `lib/gson-2.12.1.jar`)

Key source files
- `src/java/Servlet/TelegramBotServlet.java` — servlet that receives Telegram webhook updates and replies using the Bot API
- `src/java/util/ConfigLoader.java` — loads configuration from a `.env` file placed on the classpath (copied to `WEB-INF/classes` by `build.xml`)
- `src/java/util/WebhookSetup.java` — helper utility with a `main` method to call Telegram's `setWebhook`, `getWebhookInfo`, or `deleteWebhook` endpoints

NetBeans / build files
- `build.xml`, `nbproject/project.properties` — Ant build and project configuration
- `web/WEB-INF/glassfish-web.xml` — GlassFish deployment descriptor (optional)

## Configuration

This project expects a `.env` file on the classpath. The Ant build already copies a `.env` at build time into `WEB-INF/classes` so the runtime code can load it using `ConfigLoader`.

Required environment properties (in `.env`):

- `BOT_TOKEN` — your Telegram bot token (from BotFather)
- `WEBHOOK_URL` — the publicly reachable HTTPS URL for your servlet webhook (for example `https://example.com/telegram-webhook`)

Example `.env` file (do NOT commit secrets to source control):

```
BOT_TOKEN=123456:ABC-DEF1234ghIkl-zyx57W2v1u123ew11
WEBHOOK_URL=https://your-domain.example.com/telegram-webhook
```

Security note: keep the `.env` file private. Add `.env` to `.gitignore` before committing. Consider using environment variables or a secrets manager in production instead of filesystem files.

## Build and run (development)

Open the project in NetBeans and use the usual Run/Deploy actions. NetBeans will compile and deploy the WAR to the configured GlassFish/Tomcat server and copy `.env` into `WEB-INF/classes` automatically.

Command-line (Ant) build

1. Ensure you have JDK 8 and Ant installed.
2. From the project root run:

```powershell
ant clean build
```

This produces `dist/project.war` which can be deployed to any Servlet container.

Run `WebhookSetup` to register the webhook (once the app is deployed and reachable):

```powershell
# from project root or after building
java -cp build/web/WEB-INF/classes;lib/gson-2.12.1.jar util.WebhookSetup
```

Or run the `main` method in `src/java/util/WebhookSetup.java` from your IDE (it reads `WEBHOOK_URL` from `.env` and calls Telegram's `setWebhook`).

## Endpoints

- `POST /telegram-webhook` — configured by `@WebServlet("/telegram-webhook")`. Telegram will POST updates here when the webhook is registered.
- `GET /telegram-webhook` — lightweight health check provided by the servlet.

Behavior: the servlet parses incoming updates (using Gson) and responds to commands such as `/start`, `/help`, `/time`, and `/info`. Messages that are not commands are echoed back.

## Deployment recommendations (production-ready)

- Use HTTPS for the webhook URL — Telegram requires a public HTTPS endpoint reachable by Telegram servers.
- Don’t hardcode tokens. In production prefer environment variables, container secrets, or a vault instead of a `.env` file placed in the repo.
- Run behind a reverse proxy or load balancer that terminates TLS (e.g., Nginx) and forwards requests to the servlet container on localhost.
- Enable logging and monitoring. Replace `System.out`/`e.printStackTrace()` with a proper logging framework (SLF4J + Logback or java.util.logging) and capture request/response metrics.
- Validate and restrict incoming requests if you want extra security (IP allow-listing is possible but delicate because Telegram uses many IPs). Instead, verify messages by other means or keep the bot token secret.
- Use connection timeouts and retry logic for outbound API calls. Consider using an HTTP client (HttpClient, OkHttp) instead of raw `HttpURLConnection` for better resiliency and performance.

## Testing

- Unit tests: none included in the project. Add JUnit tests for `ConfigLoader` and message-processing logic.
- Manual test: deploy the app, register the webhook with `WebhookSetup`, then send messages to your bot in Telegram and observe replies.

## Suggested improvements

- Add comprehensive logging and configuration via a standard framework (e.g., Apache Commons Configuration or MicroProfile Config).
- Replace raw HTTP calls with an HTTP client library and centralize Telegram API calls in a small client class.
- Add automated CI that runs `ant build` and fails on compile/lint issues, and a secrets/credential rotation policy.

## License

This repository does not contain a license file. If you intend to publish publicly, add a license (for example MIT, Apache 2.0) by creating a `LICENSE` file.

## Contributing

1. Open an issue describing the change you want to make.
2. Create a feature branch, make your changes, and open a pull request.

Keep secrets out of commits. Use `.gitignore` to ignore `.env` and other secret files.

---
