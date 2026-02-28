# AutoAnka

Fabric 1.20.1 mod for automatic cheater tracking.

## Commands
- `/autoanka on` - enable mod
- `/autoanka off` - disable mod

## How it works
1. Mod detects message: Copied nick and clicked cheater slot
2. Automatically runs `/find <NICK>`
3. Based on result determines server and runs join command:
   - lanarchy## -> /ln ##
   - l2anarchy# -> /ln120 #
   - anarchy# -> /cn #

All mod commands are hidden from chat.

## Build
Run: ./gradlew build

Output jar will be in build/libs/
