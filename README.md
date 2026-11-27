# StaffMode Plugin (Spigot / Paper 1.21.11)

Staff Mode plugin for **Maghreb SMP** built with Java 21 and the Paper 1.21.11 API (compatible with Spigot/Paper 1.21.11).

## Features

- **Staff Mode (`/staff`)**:
  - Saves and restores full player state (storage inventory, armor, offhand, gamemode, flight state, health, food, saturation).
  - Automatically restores inventory & state on quit (`PlayerQuitEvent`) and server shutdown (`onDisable`).
  - Automatically enables vanish on entry and disables it on exit.
  - Prevents item drops, item pickups, inventory tampering, hunger loss, and all incoming damage while in Staff Mode.
- **Special Staff Tools** (PDC-tagged, configurable slots/materials/names):
  - **Random Teleport** (`COMPASS`): Right-click to teleport to a random online player.
  - **Inspect Inventory** (`BOOK`): Right-click a player to open a live-updating 45-slot view of their inventory, armor, and offhand.
  - **Freeze Player** (`PACKED_ICE`): Right-click a player to freeze/unfreeze them.
  - **Vanish Toggle** (`LIME_DYE` / `GRAY_DYE`): Right-click to toggle vanish.
  - **Exit Staff Mode** (`RED_DYE`): Right-click to exit Staff Mode and restore your original state.
- **Vanish (`/vanish`)**: Hides staff from non-staff players, including newly joining players.
- **Freeze (`/freeze <player>`)**: Blocks movement (while allowing head rotation), block breaking/placing, interactions, damage, drops/pickups, and commands; alerts staff if a frozen player disconnects.
- **Inventory Inspection (`/invsee <player>`)**: Live-refreshing 45-slot GUI showing all 36 inventory slots, armor, and offhand.

## Commands & Permissions

| Command | Description | Permission |
| --- | --- | --- |
| `/staff` | Toggle Staff Mode | `staffmode.use` |
| `/staff reload` | Reload `config.yml` | `staffmode.admin` |
| `/vanish` | Toggle invisibility | `staffmode.vanish` |
| `/freeze <player>` | Freeze or unfreeze a player | `staffmode.freeze` |
| `/invsee <player>` | Inspect a player's inventory | `staffmode.invsee` |

## Building

Requires Java 21 and Maven 3.9+:

```bash
mvn clean package
```

The compiled JAR is generated at `target/StaffMode-1.0.0.jar`.
