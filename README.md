# MysticWands Plugin

A Paper 1.21+ plugin that adds fully customizable magic wands with unique abilities such as fireball, ice, lightning, and teleport.

## Features
- Custom wand definitions stored in `config.yml`.
- Configurable damage, radius, cooldown, mana cost, sounds, particles, and custom model data.
- Per-player mana pool and cooldown tracking.
- Item giving command `/wand give <player> <type>`.
- Tab‑complete support and permission nodes (`mysticwands.use`, `mysticwands.give`, `mysticwands.list`, `mysticwands.reload`).
- Optional WorldGuard region compatibility (`magic` region).
- Particle and sound effects on activation.
- Modular Java structure for easy expansion.

## Installation
1. Build the plugin using Maven (`mvn clean package`).
2. Place the generated `MysticWands.jar` into your server's `plugins/` folder.
3. Restart or reload the server.
4. Edit `config.yml` under `plugins/MysticWands/` to define or modify wands.
5. Reload configuration with `/wand reload` (requires `mysticwands.reload`).

## Usage
| Command | Description |
|---------|-------------|
| `/wand give <player> <type>` | Gives the specified wand to a player. |
| `/wand list` | Shows all registered wand IDs and names. |
| `/wand reload` | Reloads wand definitions from config. |

### Permissions
- `mysticwands.use` – basic access (automatically granted to OP).
- `mysticwands.give` – ability to give wands.
- `mysticwands.list` – view wand list.
- `mysticwands.reload` – reload config.

## Configuration (`config.yml`)