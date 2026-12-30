package dev.bountyslayer.giveaway;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class GiveawayData {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("giveaway-manager.json");

    public String title = "Weekend Giveaway";
    public String prize = "Add your prize here";
    public String description = "Enter below to join!";
    public String host = "";
    public final List<String> entrants = new ArrayList<>();
    public String winner = "";
    public String status = "Ready";

    private GiveawayData() {}

    public static GiveawayData load() {
        if (Files.exists(FILE)) {
            try {
                GiveawayData loaded = GSON.fromJson(Files.readString(FILE), GiveawayData.class);
                if (loaded != null) {
                    if (loaded.entrants == null) return new GiveawayData();
                    return loaded;
                }
            } catch (Exception ignored) {
                // Keep a clean default config if the file is damaged.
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

    public boolean removeEntrant(String name) {
        boolean removed = entrants.removeIf(p -> p.equalsIgnoreCase(name));
        if (removed) {
            winner = "";
            status = "Removed " + name;
            save();
        }
        return removed;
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

    public String announcement() {
        StringBuilder message = new StringBuilder();
        message.append("[GIVEAWAY] ").append(title).append(" | Prize: ").append(prize);
        if (description != null && !description.isBlank()) message.append(" | ").append(description);
        if (host != null && !host.isBlank()) message.append(" | Hosted by ").append(host);
        message.append(" | Entrants: ").append(entrants.size());
        return message.toString();
    }
}
