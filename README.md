# Jordy Client

A Minecraft Fabric 26.3 client mod designed for DonutSMP featuring:
- **Payment Alerts**: Detects incoming payments (such as `Claude paid you 1`) and displays a top-center popup banner with sound and recent history.
- **Custom Screen Text**: Configure custom text, color, and X/Y screen coordinates directly from the GUI or `/jordy text`.
- **Auction Tracker**: Track highest payers or total accumulated payments during auctions via `/pay` and auction chat messages.
- **Timers**: Create, preset, and track countdown timers with alerts when finished.

## Controls & Commands
- **Open GUI**: `Right Shift` (configurable in Controls) or `/jordy`
- **Test Payment Popup**: `/jordy testpay`
- **Set HUD Text**: `/jordy text <message>`
- **Auction Controls**: `/jordy auction start <item>` or `/jordy auction stop`
- **Timer Controls**: `/jordy timer <seconds> <label>`

## Building
Requires **Java 25** and **Minecraft Fabric 26.3**:
```bash
gradle wrapper --gradle-version 9.9.2
./gradlew build
```
