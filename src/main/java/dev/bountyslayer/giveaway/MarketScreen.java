package dev.bountyslayer.giveaway;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class MarketScreen extends Screen {
    private final GiveawayData data = GiveawayData.load();
    private EditBox itemBox, quantityBox, priceBox, noteBox, commandBox;

    public MarketScreen() { super(Component.literal("Auction & Order Tracker")); }

    @Override
    protected void init() {
        int w = Math.min(500, width - 24), x = (width - w) / 2;
        int y = Math.max(12, (height - 370) / 2), half = (w - 36) / 2;
        itemBox = field(x + 12, y + 48, w - 24, "Item name", "");
        quantityBox = field(x + 12, y + 88, half, "Quantity", "1");
        priceBox = field(x + 24 + half, y + 88, half, "Total price", "0");
        noteBox = field(x + 12, y + 128, w - 24, "Note / seller / order reference", "");
        addRenderableWidget(Button.builder(Component.literal("Save /ah price"), b ->
                data.addPrice("AH", itemBox.getValue(), integer(quantityBox.getValue()),
                        number(priceBox.getValue()), noteBox.getValue()))
                .bounds(x + 12, y + 164, half, 22).build());
        addRenderableWidget(Button.builder(Component.literal("Save /order price"), b ->
                data.addPrice("ORDER", itemBox.getValue(), integer(quantityBox.getValue()),
                        number(priceBox.getValue()), noteBox.getValue()))
                .bounds(x + 24 + half, y + 164, half, 22).build());
        addRenderableWidget(Button.builder(Component.literal("Add item to listing batch"), b -> {
            String line = itemBox.getValue().trim() + " x" + integer(quantityBox.getValue())
                    + " — " + GiveawayData.money(number(priceBox.getValue()));
            if (!itemBox.getValue().isBlank()) data.listingBatch.add(line);
            data.status = "Added item to local listing batch.";
            data.save();
        }).bounds(x + 12, y + 194, w - 24, 22).build());
        commandBox = field(x + 12, y + 238, w - 24, "Optional server command template (do not include /)", data.sellCommandTemplate);
        addRenderableWidget(Button.builder(Component.literal("Save sell template"), b -> {
            data.sellCommandTemplate = commandBox.getValue().trim();
            data.status = "Sell template saved. Check DonutSMP syntax before using it.";
            data.save();
        }).bounds(x + 12, y + 266, half, 22).build());
        addRenderableWidget(Button.builder(Component.literal("Copy sell template"), b -> {
            Minecraft.getInstance().keyboardHandler.setClipboard(data.sellCommandTemplate);
            data.status = "Template copied. No server command was sent.";
        }).bounds(x + 24 + half, y + 266, half, 22).build());
        addRenderableWidget(Button.builder(Component.literal("Run configured /sell command"), b -> {
            String command = data.sellCommandTemplate.trim();
            if (command.startsWith("/")) command = command.substring(1);
            if (command.isBlank()) {
                data.status = "Set a sell template first.";
            } else if (Minecraft.getInstance().player == null) {
                data.status = "Join a server before running a sell command.";
            } else {
                Minecraft.getInstance().player.connection.sendCommand(command);
                data.status = "Sell command sent. Check the server result.";
            }
            data.save();
        }).bounds(x + 12, y + 296, half, 22).build());
        addRenderableWidget(Button.builder(Component.literal("Back to Giveaway Manager"),
                b -> Minecraft.getInstance().setScreenAndShow(new GiveawayScreen()))
                .bounds(x + 12, y + 326, w - 24, 22).build());
    }

    private EditBox field(int x, int y, int w, String hint, String value) {
        EditBox box = new EditBox(font, x, y, w, 20, Component.literal(hint));
        box.setMaxLength(160); box.setHint(Component.literal(hint)); box.setValue(value);
        addRenderableWidget(box); return box;
    }
    private static int integer(String s) {
        try { return Math.max(1, Integer.parseInt(s.trim())); } catch (Exception ignored) { return 1; }
    }
    private static double number(String s) {
        try { return Math.max(0, Double.parseDouble(s.trim())); } catch (Exception ignored) { return 0; }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, 0xC8000000);
        int w = Math.min(500, width - 24), x = (width - w) / 2;
        int y = Math.max(12, (height - 370) / 2);
        g.fill(x + 5, y + 6, x + w + 5, y + 372, 0xFF080D18);
        g.fill(x, y, x + w, y + 366, 0xFF1C2D46);
        g.fill(x + 5, y + 5, x + w - 5, y + 361, 0xFF101A2A);
        g.fill(x + 5, y + 5, x + w - 5, y + 34, 0xFF6A4B2B);
        g.text(font, "AUCTION HOUSE & ORDER TRACKER", x + 16, y + 16, 0xFFFFFFFF, true);
        g.text(font, "Saved market prices: " + data.prices.size(), x + 16, y + 214, 0xFFFFD18B, true);
        g.text(font, "Batch items: " + data.listingBatch.size(), x + 16, y + 226, 0xFFB8C9DE, true);
        int shown = Math.min(3, data.listingBatch.size());
        for (int i = 0; i < shown; i++) {
            g.text(font, data.listingBatch.get(data.listingBatch.size() - 1 - i),
                    x + 16, y + 286 - (shown - 1 - i) * 13, 0xFFB8C9DE, false);
        }
        g.text(font, "Templates are copied only; DonutSMP command syntax is not assumed.", x + 16, y + 350, 0xFF91A7C2, false);
        super.extractRenderState(g, mouseX, mouseY, delta);
    }
}
