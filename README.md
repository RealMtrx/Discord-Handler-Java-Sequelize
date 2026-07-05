<div align="center">
  <h1>Discord Handler — Java (SQL Edition)</h1>
  <p><strong>A production-ready Discord bot framework built with JDA v5 and Hibernate ORM — supports SQLite, PostgreSQL, and MySQL with a modular src/ architecture.</strong></p>

  <p>
    <a href="https://github.com/RealMtrx/Discord-Handler-Java-Sequelize/blob/main/LICENSE"><img src="https://img.shields.io/badge/license-MIT-blue.svg" alt="License"></a>
    <a href="https://github.com/RealMtrx/Discord-Handler-Java-Sequelize/releases"><img src="https://img.shields.io/badge/version-0.9.0--beta-yellow" alt="Version 0.9.0 Beta"></a>
    <a href="https://github.com/RealMtrx/Discord-Handler-Java-Sequelize/stargazers"><img src="https://img.shields.io/github/stars/RealMtrx/Discord-Handler-Java-Sequelize" alt="Stars"></a>
    <a href="https://github.com/RealMtrx/Discord-Handler-Java-Sequelize/issues"><img src="https://img.shields.io/github/issues/RealMtrx/Discord-Handler-Java-Sequelize" alt="Issues"></a>
    <a href="https://github.com/RealMtrx/Discord-Handler-Java-Sequelize/network"><img src="https://img.shields.io/github/forks/RealMtrx/Discord-Handler-Java-Sequelize" alt="Forks"></a>
    <a href="https://github.com/RealMtrx/Discord-Handler/graphs/contributors"><img src="https://img.shields.io/badge/ecosystem-26%20repos-brightgreen" alt="26 Repos"></a>
    <a href="https://discord.gg/0hu2"><img src="https://img.shields.io/badge/discord-0hu2-5865F2" alt="Discord"></a>
  </p>

  <br>

  <p>
    <a href="#-features">Features</a> •
    <a href="#-quick-start">Quick Start</a> •
    <a href="#-project-structure">Structure</a> •
    <a href="#-database-configuration">Database Config</a> •
    <a href="#-api-reference">API</a> •
    <a href="#-mongodb-edition">MongoDB Edition</a> •
    <a href="#-related-repositories">Ecosystem</a>
  </p>
</div>

---

## Overview

Discord Handler Java (SQL Edition) is the **Java Sequelize variant** of the multi-language Discord Handler ecosystem. Built on **JDA v5** with **Hibernate ORM**, it provides an event-driven foundation for Discord bots with dual command support (slash + prefix), relational database persistence, webhook-based logging, and a comprehensive anti-crash layer.

The entry point (`Main.java`) boots in a predictable sequence: initialize the anti-crash handler, configure the Hibernate `SessionFactory`, load slash commands, prefix commands, events, and JPA entities, present a startup report, and finally log in. A graceful shutdown hook for `SIGINT`/`SIGTERM` is also registered.

## Features

- **Dual Command System** — Slash commands via JDA's `SlashCommandInteractionEvent` and prefix commands via `MessageReceivedEvent`
- **Modular Architecture** — Separated concerns across `core/`, `database/`, `events/`, `handlers/`, `models/`, and `commands/`
- **Java 21** — Built on modern Java with records and sealed classes
- **Anti-Crash** — Global `Thread.setDefaultUncaughtExceptionHandler` interception via `AntiCrash.java`
- **Webhook Logging** — Six dedicated webhooks: errors, slash commands, prefix commands, guild join, guild leave, and ready
- **Hibernate ORM** — Persistent storage via Hibernate 6.3 with JPA annotations, supporting SQLite, PostgreSQL, and MySQL
- **Cooldown System** — Per-command cooldown tracked in `core/CommandUtils.java`
- **Environment Configuration** — All secrets managed via `dotenv-java` in `Config.java`
- **Maven Build** — Dependency management and packaging via Maven with shade plugin

## Quick Start

```bash
git clone https://github.com/RealMtrx/Discord-Handler-Java-Sequelize.git
cd Discord-Handler-Java-Sequelize
mvn clean compile
```

Copy `.env.example` to `.env` and fill in your values:

```env
TOKEN=your_bot_token
CLIENT_ID=your_client_id
BOT_NAME=Discord Handler
OWNER_IDS=owner_id_1,owner_id_2
PREFIX=$
DB_DIALECT=SQLITE
DB_URL=jdbc:sqlite:discord_bot.db
ERROR_WEBHOOK=your_webhook_url
SLASH_WEBHOOK=your_webhook_url
PREFIX_WEBHOOK=your_webhook_url
JOIN_WEBHOOK=your_webhook_url
LEAVE_WEBHOOK=your_webhook_url
READY_WEBHOOK=your_webhook_url
```

```bash
mvn exec:java -Dexec.mainClass="Main"
# or package and run
mvn clean package
java -jar target/discord-handler-sequelize-1.0.0.jar
```

### Dependencies

| Package | Version | Purpose |
|---------|---------|---------|
| `JDA` | 5.2.0 | Discord API wrapper |
| `hibernate-core` | 6.3.1.Final | Hibernate ORM |
| `hibernate-community-dialects` | 6.3.1.Final | SQLite dialect support |
| `sqlite-jdbc` | 3.45.1.0 | SQLite database driver |
| `dotenv-java` | 3.1.0 | Environment variable management |
| `gson` | 2.11.0 | JSON parsing for webhooks |

## Project Structure

```
Discord-Handler-Java-Sequelize/
├── pom.xml                       # Maven project configuration
├── src/
│   ├── Main.java                 # Entry point — async boot sequence
│   ├── Config.java               # Bot configuration (token, prefixes, webhooks)
│   ├── Bot.java                  # Bot initialization and client setup
│   ├── core/
│   │   ├── CommandUtils.java     # Cooldown and utility helpers
│   │   ├── Emojis.java           # Centralized emoji definitions
│   │   └── WebhookUtil.java      # Webhook utility
│   ├── database/
│   │   └── HibernateUtil.java    # Hibernate SessionFactory setup
│   ├── events/
│   │   ├── GuildCreate.java      # Handler when bot joins a server
│   │   ├── GuildDelete.java      # Handler when bot leaves a server
│   │   ├── InteractionCreate.java# Handles slash command interactions
│   │   ├── MessageCreate.java    # Handles prefix commands
│   │   └── Ready.java            # Bot ready event
│   ├── handlers/
│   │   ├── AntiCrash.java        # Global error interception
│   │   └── Logger.java           # Logger for bot activity
│   ├── models/
│   │   └── User.java             # JPA entity for user data
│   └── commands/
│       ├── prefix/PingCommand.java  # Example prefix ping command
│       └── slash/PingCommand.java   # Example slash ping command
```

## Database Configuration

Set `DB_DIALECT` to one of the following:

| Dialect | `DB_URL` Example |
|---------|------------------|
| `SQLITE` | `jdbc:sqlite:discord_bot.db` |
| `POSTGRESQL` | `jdbc:postgresql://localhost:5432/discord_bot` |
| `MYSQL` | `jdbc:mysql://localhost:3306/discord_bot` |

The `HibernateUtil.java` file dynamically configures the Hibernate `SessionFactory` based on `DB_DIALECT`:

```java
public class HibernateUtil {
    private static SessionFactory sessionFactory;

    public static SessionFactory getSessionFactory() {
        if (sessionFactory == null) {
            var config = new Configuration();
            String dialect = Config.get("DB_DIALECT");

            switch (dialect.toUpperCase()) {
                case "SQLITE":
                    config.setProperty("hibernate.dialect", "org.hibernate.community.dialect.SQLiteDialect");
                    config.setProperty("hibernate.connection.url", Config.get("DB_URL"));
                    config.setProperty("hibernate.connection.driver_class", "org.sqlite.JDBC");
                    break;
                case "POSTGRESQL":
                    config.setProperty("hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect");
                    config.setProperty("hibernate.connection.url", Config.get("DB_URL"));
                    config.setProperty("hibernate.connection.driver_class", "org.postgresql.Driver");
                    break;
                case "MYSQL":
                    config.setProperty("hibernate.dialect", "org.hibernate.dialect.MySQLDialect");
                    config.setProperty("hibernate.connection.url", Config.get("DB_URL"));
                    config.setProperty("hibernate.connection.driver_class", "com.mysql.cj.jdbc.Driver");
                    break;
            }

            config.setProperty("hibernate.connection.username", Config.get("DB_USERNAME"));
            config.setProperty("hibernate.connection.password", Config.get("DB_PASSWORD"));
            config.setProperty("hibernate.hbm2ddl.auto", "update");
            config.addAnnotatedClass(User.class);
            sessionFactory = config.buildSessionFactory();
        }
        return sessionFactory;
    }
}
```

## API Reference

### Entry Point — `src/Main.java`

```java
public static void main(String[] args) throws Exception
```

Creates a `JDABuilder` with `GatewayIntent.GUILD_MESSAGES` and `GatewayIntent.MESSAGE_CONTENT`. Loads handlers sequentially: AntiCrash → Hibernate → slash commands → prefix commands → events → models. Logs in via `jda.build()`. Registers a `Runtime.getRuntime().addShutdownHook` for graceful shutdown.

### Configuration — `src/Config.java`

| Key | Type | Description |
|-----|------|-------------|
| `TOKEN` | `String` | Discord bot token |
| `CLIENT_ID` | `String` | Discord application client ID |
| `BOT_NAME` | `String` | Display name for startup report |
| `PREFIX` | `String` | Prefix for text commands |
| `OWNER_IDS` | `String[]` | Array of bot owner Discord IDs |
| `DB_DIALECT` | `String` | Database dialect (`SQLITE`, `POSTGRESQL`, `MYSQL`) |
| `ERROR_WEBHOOK` | `String` | Webhook URL for error reports |
| `SLASH_WEBHOOK` | `String` | Webhook URL for slash command usage |
| `PREFIX_WEBHOOK` | `String` | Webhook URL for prefix command usage |
| `JOIN_WEBHOOK` | `String` | Webhook URL for guild joins |
| `LEAVE_WEBHOOK` | `String` | Webhook URL for guild leaves |
| `READY_WEBHOOK` | `String` | Webhook URL for ready notifications |

### Events

| Event | File | Trigger |
|-------|------|---------|
| `Ready` | `events/Ready.java` | Bot goes online — logs startup, sends ready webhook |
| `GuildJoin` | `events/GuildCreate.java` | Bot joins a server — sends join webhook |
| `GuildLeave` | `events/GuildDelete.java` | Bot leaves a server — sends leave webhook |
| `SlashCommandInteraction` | `events/InteractionCreate.java` | Slash command used — routes to command module |
| `MessageReceived` | `events/MessageCreate.java` | Message sent — checks prefix, routes to prefix command |

### Handlers

- **AntiCrash** — Registers `Thread.setDefaultUncaughtExceptionHandler` for global exception interception
- **Logger** — Writes a startup report with command/event counts, database status, and anti-crash status

### Core Utilities

- **CommandUtils** — `checkCooldown` helper and error formatting utilities
- **Emojis** — Centralized emoji constants for consistent bot responses
- **WebhookUtil** — `sendError`, `sendSlash`, `sendPrefix`, `sendJoin`, `sendLeave`, `sendReady` methods via Discord webhooks

## Adding Commands

### Slash Command

Create `src/commands/slash/[Name]Command.java`:

```java
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;

public class PingCommand {
    public static String name = "ping";
    public static String description = "Replies with Pong!";

    public static void execute(SlashCommandInteractionEvent event) {
        event.reply("Pong! 🏓").queue();
    }
}
```

### Prefix Command

Create `src/commands/prefix/[Name]Command.java`:

```java
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;

public class PingCommand {
    public static String name = "ping";

    public static void execute(MessageReceivedEvent event, String[] args) {
        event.getChannel().sendMessage("Pong! 🏓").queue();
    }
}
```

The `InteractionCreate` and `MessageCreate` event handlers automatically discover and register new commands via reflection on the next restart. No manual wiring is needed.

## MongoDB Edition

A **MongoDB** variant of this handler is available for teams that prefer a document database:

[RealMtrx/Discord-Handler-Java](https://github.com/RealMtrx/Discord-Handler-Java)

It replaces `database/HibernateUtil.java` with a MongoDB driver connection (via `mongodb-driver-sync`) and swaps JPA entities for BSON documents. All other modules — events, commands, handlers, core utilities — remain identical.

## Related Repositories

The Discord Handler ecosystem spans **26 repositories** across 13 languages, each available in both MongoDB and Sequelize editions.

### Base Repositories (MongoDB)

| Language | Repository |
|----------|------------|
| C++ | [RealMtrx/Discord-Handler-Cpp](https://github.com/RealMtrx/Discord-Handler-Cpp) |
| C# | [RealMtrx/Discord-Handler-Cs](https://github.com/RealMtrx/Discord-Handler-Cs) |
| Dart | [RealMtrx/Discord-Handler-Dart](https://github.com/RealMtrx/Discord-Handler-Dart) |
| Go | [RealMtrx/Discord-Handler-Go](https://github.com/RealMtrx/Discord-Handler-Go) |
| Java | [RealMtrx/Discord-Handler-Java](https://github.com/RealMtrx/Discord-Handler-Java) |
| JavaScript | [RealMtrx/Discord-Handler-Js](https://github.com/RealMtrx/Discord-Handler-Js) |
| Kotlin | [RealMtrx/Discord-Handler-Kt](https://github.com/RealMtrx/Discord-Handler-Kt) |
| Lua | [RealMtrx/Discord-Handler-Lua](https://github.com/RealMtrx/Discord-Handler-Lua) |
| PHP | [RealMtrx/Discord-Handler-Php](https://github.com/RealMtrx/Discord-Handler-Php) |
| Python | [RealMtrx/Discord-Handler-Py](https://github.com/RealMtrx/Discord-Handler-Py) |
| Ruby | [RealMtrx/Discord-Handler-Rb](https://github.com/RealMtrx/Discord-Handler-Rb) |
| Rust | [RealMtrx/Discord-Handler-Rs](https://github.com/RealMtrx/Discord-Handler-Rs) |
| TypeScript | [RealMtrx/Discord-Handler](https://github.com/RealMtrx/Discord-Handler) ← hub |

### Sequelize (SQL) Editions

| Language | Repository |
|----------|------------|
| C++ | [RealMtrx/Discord-Handler-Cpp-Sequelize](https://github.com/RealMtrx/Discord-Handler-Cpp-Sequelize) |
| C# | [RealMtrx/Discord-Handler-Cs-Sequelize](https://github.com/RealMtrx/Discord-Handler-Cs-Sequelize) |
| Dart | [RealMtrx/Discord-Handler-Dart-Sequelize](https://github.com/RealMtrx/Discord-Handler-Dart-Sequelize) |
| Go | [RealMtrx/Discord-Handler-Go-Sequelize](https://github.com/RealMtrx/Discord-Handler-Go-Sequelize) |
| Java | [RealMtrx/Discord-Handler-Java-Sequelize](https://github.com/RealMtrx/Discord-Handler-Java-Sequelize) |
| JavaScript | [RealMtrx/Discord-Handler-Js-Sequelize](https://github.com/RealMtrx/Discord-Handler-Js-Sequelize) |
| Kotlin | [RealMtrx/Discord-Handler-Kt-Sequelize](https://github.com/RealMtrx/Discord-Handler-Kt-Sequelize) |
| Lua | [RealMtrx/Discord-Handler-Lua-Sequelize](https://github.com/RealMtrx/Discord-Handler-Lua-Sequelize) |
| PHP | [RealMtrx/Discord-Handler-Php-Sequelize](https://github.com/RealMtrx/Discord-Handler-Php-Sequelize) |
| Python | [RealMtrx/Discord-Handler-Py-Sequelize](https://github.com/RealMtrx/Discord-Handler-Py-Sequelize) |
| Ruby | [RealMtrx/Discord-Handler-Rb-Sequelize](https://github.com/RealMtrx/Discord-Handler-Rb-Sequelize) |
| Rust | [RealMtrx/Discord-Handler-Rs-Sequelize](https://github.com/RealMtrx/Discord-Handler-Rs-Sequelize) |
| TypeScript | [RealMtrx/Discord-Handler-Ts-Sequelize](https://github.com/RealMtrx/Discord-Handler-Ts-Sequelize) |

> **[RealMtrx/Discord-Handler](https://github.com/RealMtrx/Discord-Handler)** — the TypeScript hub and flagship repository. Star it to support the ecosystem.

## License

Distributed under the MIT License. See `LICENSE` for more information.

---

Built by **Mtrx** — Discord: **0hu2** — [RealMtrx/Discord-Handler](https://github.com/RealMtrx/Discord-Handler)
