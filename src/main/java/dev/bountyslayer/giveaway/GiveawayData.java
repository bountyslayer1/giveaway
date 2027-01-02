package dev.bountyslayer.giveaway;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

public final class GiveawayData {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("giveaway-manager.json");

    public String title = "Weekend Giveaway";
    public String prize = "Add your prize here";
    public String description = "Enter below to join!";
    public double prizeValue = 0;
    public String duration = "24 hours";
    public String host = "";
    public List<String> entrants = new ArrayList<>();
    public String winner = "";
    public String status = "Ready";

    // Local ledger. Values are entered by the player; they are not verified by DonutSMP.
    public List<LedgerEntry> ledger = new ArrayList<>();
    public List<PriceEntry> prices = new ArrayList<>();
    public List<String> listingBatch = new ArrayList<>();
    public String ahCommandTemplate = "";
    public String orderCommandTemplate = "";
    public String sellCommandTemplate = "";

    public static final class LedgerEntry {
        public String type;
        public String item;
        public int quantity;
        public double amount;
        public String note;
        public long timestamp;

        public LedgerEntry(String type, String item, int quantity, double amount, String note) {
            this.type = type;
            this.item = item;
            this.quantity = quantity;
            this.amount = amount;
            this.note = note;
            this.timestamp = Instant.now().toEpochMilli();
        }
    }

    public static final class PriceEntry {
        public String market;
        public String item;
        public int quantity;
        public double price;
        public String note;
        public long timestamp;

        public PriceEntry(String market, String item, int quantity, double price, String note) {
            this.market = market;
            this.item = item;
            this.quantity = quantity;
            this.price = price;
            this.note = note;
            this.timestamp = Instant.now().toEpochMilli();
        }
    }

    private GiveawayData() {}

    public static GiveawayData load() {
        if (Files.exists(FILE)) {
            try {
                GiveawayData loaded = GSON.fromJson(Files.readString(FILE), GiveawayData.class);
                if (loaded != null) {
                    if (loaded.entrants == null) loaded.entrants = new ArrayList<>();
                    if (loaded.ledger == null) loaded.ledger = new ArrayList<>();
                    if (loaded.prices == null) loaded.prices = new ArrayList<>();
                    if (loaded.listingBatch == null) loaded.listingBatch = new ArrayList<>();
                    if (loaded.title == null) loaded.title = "Giveaway";
                    if (loaded.prize == null) loaded.prize = "";
                    if (loaded.description == null) loaded.description = "";
                    if (loaded.duration == null) loaded.duration = "24 hours";
                    if (loaded.host == null) loaded.host = "";
                    if (loaded.winner == null) loaded.winner = "";
                    if (loaded.status == null) loaded.status = "Ready";
                    if (loaded.ahCommandTemplate == null) loaded.ahCommandTemplate = "";
                    if (loaded.orderCommandTemplate == null) loaded.orderCommandTemplate = "";
                    if (loaded.sellCommandTemplate == null) loaded.sellCommandTemplate = "";
                    return loaded;
                }
            } catch (Exception ignored) {
                // Keep the default profile if an older or damaged config cannot be read.
            }
        }
        GiveawayData fresh = new GiveawayData();
        fresh.save();
        return fresh;
    }

    public void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(this));
        } catch (IOException exception) {
            status = "Could not save config: " + exception.getMessage();
        }
    }

    public boolean addEntrant(String name) {
        String cleaned = name == null ? "" : name.trim();
        if (cleaned.isEmpty() || entrants.stream().anyMatch(p -> p.equalsIgnoreCase(cleaned))) return false;
        entrants.add(cleaned);
        winner = "";
        status = "Added " + cleaned;
        save();
        return true;
    }

    public String drawWinner() {
        if (entrants.isEmpty()) {
            status = "Add at least one entrant first.";
            return "";
        }
        winner = entrants.get(ThreadLocalRandom.current().nextInt(entrants.size()));
        status = "Winner selected: " + winner;
        save();
        return winner;
    }

    public void recordGiveaway(String item, int quantity, double unitValue, String note) {
        double total = Math.max(0, quantity) * Math.max(0, unitValue);
        ledger.add(new LedgerEntry("GIVEAWAY", clean(item), Math.max(0, quantity), total, clean(note)));
        status = "Giveaway expense recorded: " + money(total);
        save();
    }

    public void recordSale(String item, int quantity, double revenue, double itemCost, String note) {
        double totalRevenue = Math.max(0, revenue);
        double totalCost = Math.max(0, itemCost);
        ledger.add(new LedgerEntry("SALE", clean(item), Math.max(0, quantity), totalRevenue, clean(note)));
        ledger.add(new LedgerEntry("COST", clean(item), Math.max(0, quantity), totalCost, "Cost basis: " + clean(note)));
        status = "Sale recorded. Net: " + money(totalRevenue - totalCost);
        save();
    }

    public void addPrice(String market, String item, int quantity, double price, String note) {
        prices.add(new PriceEntry(market, clean(item), Math.max(1, quantity), Math.max(0, price), clean(note)));
        status = market + " price saved.";
        save();
    }

    public double giveawayTotal() {
        return ledger.stream().filter(e -> "GIVEAWAY".equals(e.type)).mapToDouble(e -> e.amount).sum();
    }
    public double salesRevenue() {
        return ledger.stream().filter(e -> "SALE".equals(e.type)).mapToDouble(e -> e.amount).sum();
    }
    public double salesCost() {
        return ledger.stream().filter(e -> "COST".equals(e.type)).mapToDouble(e -> e.amount).sum();
    }
    public double netProfit() { return salesRevenue() - salesCost() - giveawayTotal(); }
    public long profitableSales() {
        return ledger.stream().filter(e -> "SALE".equals(e.type)).count()
                - ledger.stream().filter(e -> "COST".equals(e.type)).count();
    }
    public long saleWins() {
        long wins = 0;
        for (int i = 0; i < ledger.size(); i++) {
            LedgerEntry e = ledger.get(i);
            if (!"SALE".equals(e.type)) continue;
            double cost = i + 1 < ledger.size() && "COST".equals(ledger.get(i + 1).type)
                    ? ledger.get(i + 1).amount : 0;
            if (e.amount > cost) wins++;
        }
        return wins;
    }
    public long saleLosses() {
        long sales = ledger.stream().filter(e -> "SALE".equals(e.type)).count();
        return Math.max(0, sales - saleWins());
    }

    public String announcement() {
        StringBuilder message = new StringBuilder();
        message.append("[GIVEAWAY] ").append(title).append(" | Prize: ").append(prize);
        if (description != null && !description.isBlank()) message.append(" | ").append(description);
        if (host != null && !host.isBlank()) message.append(" | Hosted by ").append(host);
        message.append(" | Entrants: ").append(entrants.size());
        return message.toString();
    }

    public static String money(double value) {
        return String.format(Locale.US, "$%,.2f", value);
    }
    private static String clean(String value) { return value == null ? "" : value.trim(); }
}
