package dev.bountyslayer.giveaway;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class GiveawayScreen extends Screen {
    private final GiveawayData data = GiveawayData.load();
    private EditBox titleBox;
    private EditBox prizeBox;
    private EditBox descriptionBox;
    private EditBox hostBox;
    private EditBox entrantBox;

    public GiveawayScreen() {
        super(Component.literal("Giveaway Manager"));
    }

    @Override
    protected void init() {
        int panelWidth = Math.min(430, this.width - 24);
        int left = (this.width - panelWidth) / 2;
        int colWidth = (panelWidth - 34) / 2;
        int right = left + colWidth + 24;
        int top = Math.max(34, (this.height - 310) / 2);

        titleBox = field(left + 12, top + 38, colWidth, "Giveaway title", data.title);
        prizeBox = field(right, top + 38, colWidth, "Prize / item", data.prize);
        descriptionBox = field(left + 12, top + 92, colWidth, "Description", data.description);
        hostBox = field(right, top + 92, colWidth, "Host name", data.host);
        entrantBox = field(left + 12, top + 164, panelWidth - 24, "Minecraft username", "");

        addRenderableWidget(Button.builder(Component.literal("Save details"), b -> saveDetails())
                .bounds(left + 12, top + 128, colWidth, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Copy announcement"), b -> {
            saveDetails();
            Minecraft.getInstance().keyboardHandler.setClipboard(data.announcement());
            data.status = "Announcement copied to clipboard.";
        }).bounds(right, top + 128, colWidth, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Add entrant"), b -> addEntrant())
                .bounds(left + 12, top + 188, colWidth, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Draw winner"), b -> {
            data.drawWinner();
            data.save();
        }).bounds(right, top + 188, colWidth, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Clear entrants"), b -> {
            data.entrants.clear();
            data.winner = "";
            data.status = "Entrant list cleared.";
            data.save();
        }).bounds(left + 12, top + 216, colWidth, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Close"), b -> onClose())
                .bounds(right, top + 216, colWidth, 20).build());
    }

    private EditBox field(int x, int y, int width, String hint, String value) {
        EditBox box = new EditBox(this.font, x, y, width, 20, Component.literal(hint));
        box.setMaxLength(120);
        box.setHint(Component.literal(hint));
        box.setValue(value == null ? "" : value);
        addRenderableWidget(box);
        return box;
    }

    private void saveDetails() {
        data.title = titleBox.getValue().trim();
        data.prize = prizeBox.getValue().trim();
        data.description = descriptionBox.getValue().trim();
        data.host = hostBox.getValue().trim();
        data.status = "Giveaway details saved.";
        data.save();
    }

    private void addEntrant() {
        if (data.addEntrant(entrantBox.getValue())) entrantBox.setValue("");
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        graphics.fill(0, 0, this.width, this.height, 0xB9000000);

        int panelWidth = Math.min(430, this.width - 24);
        int left = (this.width - panelWidth) / 2;
        int top = Math.max(34, (this.height - 310) / 2);

        // Layered panels create a raised, voxel-like 3D menu appearance.
        graphics.fill(left + 5, top + 6, left + panelWidth + 5, top + 282, 0xFF080D18);
        graphics.fill(left, top, left + panelWidth, top + 276, 0xFF18243A);
        graphics.fill(left + 3, top + 3, left + panelWidth - 3, top + 273, 0xFF263B5C);
        graphics.fill(left + 7, top + 7, left + panelWidth - 7, top + 269, 0xFF111B2B);
        graphics.fill(left + 7, top + 7, left + panelWidth - 7, top + 34, 0xFF355B89);

        graphics.text(this.font, "GIVEAWAY MANAGER", left + 16, top + 16, 0xFFFFFFFF, true);
        graphics.text(this.font, "DETAILS", left + 12, top + 27, 0xFFBBD8FF, true);
        graphics.text(this.font, "TITLE", left + 12, top + 29, 0xFFE6F0FF, true);
        graphics.text(this.font, "PRIZE", left + (panelWidth / 2) + 8, top + 29, 0xFFE6F0FF, true);
        graphics.text(this.font, "DESCRIPTION", left + 12, top + 83, 0xFFE6F0FF, true);
        graphics.text(this.font, "HOST", left + (panelWidth / 2) + 8, top + 83, 0xFFE6F0FF, true);
        graphics.text(this.font, "ENTRANTS  (" + data.entrants.size() + ")", left + 12, top + 151, 0xFFE6F0FF, true);

        String winnerLine = data.winner == null || data.winner.isBlank()
                ? "Winner: not drawn yet" : "WINNER: " + data.winner;
        graphics.text(this.font, winnerLine, left + 12, top + 248, 0xFFFFD76A, true);
        graphics.text(this.font, data.status, left + 12, top + 261, 0xFFB8C9DE, true);

        super.extractRenderState(graphics, mouseX, mouseY, delta);
    }

    @Override
    public void onClose() {
        if (titleBox != null) saveDetails();
        super.onClose();
    }
}
