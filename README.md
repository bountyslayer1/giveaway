# Giveaway Manager (Fabric 26.3)

A client-side DonutSMP companion with giveaway setup, local profit tracking, and configurable market command helpers.

## Open the GUI
Press **Right Shift** by default. Rebind it under **Options → Controls → Key Binds → Giveaway Manager**.

## Features in v1.5.0
- **Giveaway Starter:** save a giveaway title, prize, estimated value, duration, description, add entrant names, draw a local winner, and copy an announcement.
- **Tracker:** record giveaway prize expenses and sales. For a giveaway, enter the value of one prize item; for a sale, enter total sale revenue and total item cost.
- **Market notes:** save /ah and /order prices and add planned item/quantity/price entries to a local listing queue.
- **Quick commands:** save separate exact AH and /sell command strings and send them from their own buttons.
- **Persistence:** data is saved in `.minecraft/config/giveaway-manager.json`.

## How to use the tracker
1. Open **Profit & Giveaway Tracker**.
2. Enter the item name and quantity.
3. For **Record giveaway expense**, enter the value of one prize item. The mod multiplies it by quantity.
4. For **Record sale**, enter the total revenue and total cost of all items in that sale.
5. The totals update in the local ledger. Example: 3 items sold for $150 with $60 total cost means $150 revenue and $60 cost.

## Market command setup
Open **Auction House & Quick Sell**. The AH command and /sell command are separate fields. Enter the exact command syntax accepted by your server, save it, then use the matching Send button. This version does not guess DonutSMP syntax, inspect inventory automatically, or auto-submit a batch. The local listing queue is an organizer, not a live server listing.

## Important limitations
This is a client-side companion, not a DonutSMP server plugin. Giveaway entries and winner draws are local; copying an announcement does not post it. Money and prices are manually recorded and are not verified against server transactions. The custom panels are styled, but some text inputs and buttons still use Minecraft's standard widget rendering; a complete custom-drawn control system is not yet implemented.

## Build
Requirements: Java 25 and Gradle 9.6. Run `gradle build`. The JAR is created in `build/libs/`. GitHub Actions builds on pushes to `main`; download the JAR from the workflow run's **Artifacts** section.
