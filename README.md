# CarvixScoreboard

A lightweight, configurable sidebar scoreboard for Paper servers.

## Requirements
- Paper 1.21.11 (compiled against Paper API 1.21.11)
- Java 21 for building and running the server.

## Build on GitHub (no local Gradle setup)
1. Create a new GitHub repository.
2. Upload the contents of this folder to the repository (the `.github` folder must be included).
3. Open **Actions** → **Build CarvixScoreboard**.
4. Click **Run workflow** → **Run workflow**.
5. Open the completed workflow run and download the **CarvixScoreboard** artifact.
6. Put the downloaded JAR into your server's `plugins` folder and restart the server.

A push to `main` or `master` also starts a build automatically.

## Commands
- `/scoreboard` or `/sb` — toggle your personal sidebar.

## Configuration
Edit `plugins/CarvixScoreboard/config.yml`, then restart the server.
Supported placeholders: `%player%`, `%online%`, `%max_players%`, `%world%`, `%ping%`,
`%kills%`, `%deaths%`, `%x%`, `%y%`, `%z%`, `%server%`, `%website%`.

The scoreboard uses vanilla Bukkit/Paper scoreboard APIs and has no mandatory third-party plugin dependencies.
