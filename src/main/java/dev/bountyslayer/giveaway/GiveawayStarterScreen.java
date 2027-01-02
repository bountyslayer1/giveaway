package dev.bountyslayer.giveaway;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Local giveaway setup assistant. It does not create or announce giveaways on the server. */
public final class GiveawayStarterScreen extends Screen {
    private final GiveawayData data = GiveawayData.load();
    private EditBox titleBox, prizeBox, valueBox, durationBox, descriptionBox, entrantBox;

    public GiveawayStarterScreen() {
        super(Component.literal("Giveaway Starter"));
    }

    @Override
    protected void init() {
        int w = Math.min(560, width - 28);
        int x = (width - w) / 2;
        int y = Math.max(12, (height - 390) / 2);
        int half = (w - 40) / 2;

        titleBox = field(x + 16, y + 52, w - 32, "Giveaway title", data.title);
        prizeBox = field(x + 16, y + 96, half, "Prize item / bundle", data.prize);
        valueBox = field(x + 24 + half, y + 96, half, "Estimated prize value ($)", String.valueOf(data.prizeValue));
        durationBox = field(x + 16, y + 140, half, "Duration (e.g. 24 hours)", data.duration);
        descriptionBox = field(x + 24 + half, y + 140, half, "Entry rules / description", data.description);
        entrantBox = field(x + 16, y + 206, w - 32, "Player name to add", "");

        addRenderableWidget(Button.builder(Component.literal("Save giveaway setup"), b -> saveSetup())
                .bounds(x + 16, y + 240, half, 24).build());
        addRenderableWidget(Button.builder(Component.literal("Add entrant"), b -> {
            if (data.addEntrant(entrantBox.getValue())) entrantBox.setValue("");
            data.save();
        }).bounds(x + 24 + half, y + 240, half, 24).build());
        addRenderableWidget(Button.builder(Component.literal("Draw local winner"), b -> data.drawWinner())
                .bounds(x + 16, y + 274, half, 24).build());
        addRenderableWidget(Button.builder(Component.literal("Copy announcement"), b -> {
            saveSetup();
            Minecraft.getInstance().keyboardHandler.setClipboard(data.announcement());
            data.status = "Announcement copied. Paste it where you want to announce it.";
            data.save();
        }).bounds(x + 24 + half, y + 274, half, 24).build());
        addRenderableableBack(x, y, w);
    }

    private void addRenderableableBack(int x, int y, int w) {
        addRenderableWidget(Button.builder(Component.literal("Back to Tools"),
                b -> Minecraft.getInstance().setScreenAndShow(new DashboardScreen()))
                .bounds(x + 16, y + 316, w - 32, 24).build());
    }

    private EditBox field(int x, int y, int w, String hint, String value) {
        EditBox box = new EditBox(font, x, y, w, 22, Component.literal(hint));
        box.setMaxLength(180);
        box.setHint(Component.literal(hint));
        box.setValue(value == null ? "" : value);
        addRenderableWidget(box);
        return box;
    }

    private void saveSetup() {
        data.title = titleBox.getValue().trim();
        data.prize = prizeBox.getValue().trim();
        data.prizeValue = number(valueBox.getValue());
        data.duration = durationBox.getValue().trim();
        data.description = descriptionBox.getValue().trim();
        data.status = "Giveaway setup saved locally.";
        data.save();
    }

    private static double number(String value) {
        try { return Math.max(0, Double.parseDouble(value.trim())); }
        catch (Exception ignored) { return 0; }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, 0x55030A16);
        int w = Math.min(560, width - 28);
        int x = (width - w) / 2;
        int y = Math.max(12, (height - 390) / 2);
        int bottom = Math.min(height - 8, y + 354);
        g.fill(x + 5, y + 6, x + w + 5, bottom + 5, 0x88040A13);
        g.fill(x, y, x + w, bottom, 0x9920334D);
        g.fill(x + 5, y + 5, x + w - 5, y + 38, 0xCC477DB5);
        g.text(font, "GIVEAWAY STARTER", x + 16, y + 17, 0xFFFFFFFF, true);
        g.text(font, "1. Set the prize and rules.  2. Add player names.  3. Draw a local winner.",
                x + 16, y + 42, 0xFFE0EAF5, false);
        g.text(font, "Entrants saved: " + data.entrants.size(), x + 16, y + 190, 0xFF9FE5C0, true);
        g.text(font, "Current winner: " + (data.winner.isBlank() ? "Not drawn" : data.winner),
                x + 16, y + 304, 0xFFFFD18B, true);
        g.text(font, "This prepares a giveaway locally; it does not post or verify entries on DonutSMP.",
                x + 16, Math.min(height - 20, y + 342), 0xFFB8C9DE, false);
        super.extractRenderState(g, mouseX, mouseY, delta);
    }
}
