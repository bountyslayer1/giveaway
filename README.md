# Giveaway Manager (Fabric 26.3)

A client-side DonutSMP companion with a custom GUI for giveaways, a local profit ledger, and Auction House / order price tracking.

## Open the GUI

Press **Right Shift** by default. Rebind it under **Options → Controls → Key Binds → Giveaway Manager**.

## Features

- **Giveaways:** edit giveaway details, add/remove entrants, draw a local random winner, and copy an announcement.
- **Profit tracker:** record giveaway prize expenses and sales with revenue and item cost.
- **Win/loss totals:** profitable and unprofitable sale counts, total giveaway value, revenue, costs, and net profit.
- **AH / Orders:** save item prices for Auction House and order references.
- **Listing batch:** keep a local list of multiple item/quantity/price entries.
- **Quick-sell template:** save and copy a command template from the GUI without opening chat.
- **Persistence:** data is saved in `.minecraft/config/giveaway-manager.json`.

## Build

Requirements: Java 25 and Gradle 9.6.

```sh
gradle build
```

The JAR is created in `build/libs/`. GitHub Actions also builds the project on pushes to `main`; download the JAR from the workflow run's **Artifacts** section.

Install the JAR together with Fabric Loader 0.19.5+ and Fabric API 0.161.0+26.3 in a Minecraft 26.3 client.

## DonutSMP limitations

This is a **client-side companion**, not a server plugin. The giveaway draw and all money / price records are local. DonutSMP does not provide this mod with a trusted transaction feed, so enter confirmed prices and sales yourself. The mod does not claim a listing or sale succeeded just because it was added to the local tracker.

The GUI does not print announcements or status messages into chat. The announcement and command-template buttons only copy text to the clipboard. The sell template is intentionally configurable because server command syntax can change; the mod does not guess a DonutSMP command or silently send an unverified command.

The batch list organizes multiple planned listings, but it does not submit them to the server automatically. Actual server-side listings must use a supported DonutSMP interface or command.
