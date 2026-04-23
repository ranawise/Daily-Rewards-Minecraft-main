# DailyRewardsPlus

DailyRewardsPlus is a Paper plugin that delivers daily rewards with a modern, player-friendly UI and streak progression system.

## Owner

Project owner: `ranawise`

## Features

- Daily reward claiming with cooldown support
- Streak tracking with optional grace and reset rules
- Tiered reward configuration by streak day
- Modern in-game reward dashboard GUI
- YAML player data storage with clean architecture for extensions
- PlaceholderAPI and Vault soft dependency support

## Modern UI

The rewards menu was designed to look cleaner and feel more premium than a basic chest GUI.

- **Dashboard title styling** for a polished first impression
- **Progress card** that clearly shows current streak, next reward day, and timer
- **Smart claim button states** (`Claim Reward` / `On Cooldown`) with clear feedback
- **Status-highlighted reward timeline** with milestone emphasis
- **Modern framed layout** using accent panes for better visual hierarchy

UI behavior:

- When reward is ready, the interface switches to a green success state.
- When on cooldown, the interface shows a timed wait state with clear messaging.
- Reward preview cards show whether a day is already claimed, up next, or upcoming.

## Commands

- `/rewards` - Open the rewards dashboard
- `/rewards claim` - Try to claim current reward
- `/rewards streak` - Show streak and next availability
- `/rewards reload` - Reload plugin configuration (admin)

## Permissions

- `dailyrewards.use` - Use reward commands and GUI
- `dailyrewards.admin` - Access admin actions

## Build

Requirements:

- Java 21
- Maven 3.9+

Build command:

```bash
mvn clean package
```

Output jar will be generated in `target/`.

## Install

1. Build the project or download the jar artifact.
2. Place the jar into your server `plugins/` folder.
3. Start or restart your Paper server.
4. Edit `config.yml` as needed, then run `/rewards reload`.

## Configuration

Main settings are in `src/main/resources/config.yml`:

- `claim-cooldown-hours`
- `streak-grace-hours`
- `streak-reset-on-miss`
- `max-streak`
- `rewards`
- `milestone-days`
- `preview-days`

Tune these values to match your economy and gameplay balance.
