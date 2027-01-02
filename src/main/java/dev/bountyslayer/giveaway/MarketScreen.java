package dev.bountyslayer.giveaway;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class MarketScreen extends Screen {
    private final GiveawayData data = GiveawayData.load();
    private EditBox itemBox, quantityBox, priceBox, noteBox, ahCommandBox, sellCommandBox;

    public MarketScreen() { super(Component.literal("Auction House & Quick Sell")); }

    @Override
    protected void init() {
        int w = Math.min(560, width - 24), x = (width - w) / 2;
        int y = Math.max(10, (height - 430) / 2), half = (w - 36) / 2;

        itemBox = field(x + 12, y + 54, w - 24, "ITEM NAME (for your local price notes)", "");
        quantityBox = field(x + 12, y + 94, half, "QUANTITY", "1");
        priceBox = field(x + 24 + half, y + 94, half, "TOTAL PRICE ($)", "0");
        noteBox = field(x + 12, y + 134, w - 24, "NOTE / SELLER / ORDER REFERENCE", "");

        addRenderableWidget(Button.builder(Component.literal("Save /ah price note"), b ->
                data.addPrice("AH", itemBox.getValue(), integer(quantityBox.getValue()),
                        number(priceBox.getValue()), noteBox.getValue()))
                .bounds(x + 12, y + 168, half, 24).build());
        addRenderableWidget(Button.builder(Component.literal("Save /order price note"), b ->
                data.addPrice("ORDER", itemBox.getValue(), integer(quantityBox.getValue()),
                        number(priceBox.getValue()), noteBox.getValue()))
                .bounds(x + 24 + half, y + 168, half, 24).build());
        addRenderableWidget(Button.builder(Component.literal("Add to listing queue"), b -> {
            if (!itemBox.getValue().isBlank()) {
                data.listingBatch.add(itemBox.getValue().trim() + " x" + integer(quantityBox.getValue())
                        + " — " + GiveawayData.money(number(priceBox.getValue())));
                data.status = "Added to local listing queue.";
                data.save();
            }
        }).bounds(x + 12, y + 198, w - 24, 24).build());

        ahCommandBox = field(x + 12, y + 246, w - 24, "AH COMMAND TEMPLATE (exact server command)", data.ahCommandTemplate);
        sellCommandBox = field(x + 12, y + 300, w - 24, "SELL COMMAND TEMPLATE (exact server command)", data.sellCommandTemplate);

        addRenderableWidget(Button.builder(Component.literal("Save AH command"), b -> {
            data.ahCommandTemplate = ahCommandBox.getValue().trim();
            data.status = "AH command template saved.";
            data.save();
        }).bounds(x + 12, y + 328, half, 24).build());
        addRenderableWidget(Button.builder(Component.literal("Send AH command"), b -> send(ahCommandBox.getValue(), "AH"))
                .bounds(x + 24 + half, y + 328, half, 24).build());
        addRenderableWidget(Button.builder(Component.literal("Save /sell command"), b -> {
            data.sellCommandTemplate = sellCommandBox.getValue().trim();
            data.status = "/sell command template saved.";
            data.save();
        }).bounds(x + 12, y + 358, half, 24).build());
        addRenderableWidget(Button.builder(Component.literal("Send /sell command"), b -> send(sellCommandBox.getValue(), "/sell"))
                .bounds(x + 24 + half, y + 358, half, 24).build());
        addRenderableWidget(Button.builder(Component.literal("Back to Tools"),
                b -> Minecraft.getInstance().setScreenAndShow(new DashboardScreen()))
                .bounds(x + 12, y + 390, w - 24, 24).build());
    }

    private void send(String raw, String label) {
        String command = raw == null ? "" : raw.trim();
        if (command.startsWith("/")) command = command.substring(1);
        if (command.isBlank()) data.status = "Enter and save the exact " + label + " command first.";
        else if (Minecraft.getInstance().player == null) data.status = "Join a server before sending a command.";
        else {
            Minecraft.getInstance().player.connection.sendCommand(command);
            data.status = label + " command sent. Check the server response.";
        }
        data.save();
    }

    private EditBox field(int x, int y, int w, String hint, String value) {
        EditBox box = new EditBox(font, x, y, w, 22, Component.literal(hint));
        box.setMaxLength(180);
        box.setHint(Component.literal(hint));
        box.setValue(value == null ? "" : value);
        addRenderableWidget(box);
        return box;
    }
    private static int integer(String s) {
        try { return Math.max(1, Integer.parseInt(s.trim())); } catch (Exception ignored) { return 1; }
    }
    private static double number(String s) {
        try { return Math.max(0, Double.parseDouble(s.trim())); } catch (Exception ignored) { return 0; }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, 0x55030A16);
        int w = Math.min(560, width - 24), x = (width - w) / 2;
        int y = Math.max(10, (height - 430) / 2);
        int bottom = Math.min(height - 8, y + 424);
        g.fill(x + 5, y + 6, x + w + 5, bottom + 5, 0x88040A13);
        g.fill(x, y, x + w, bottom, 0x9920334D);
        g.fill(x + 5, y + 5, x + w - 5, y + 38, 0xCC8B5D38);
        g.text(font, "AUCTION HOUSE & QUICK SELL", x + 16, y + 17, 0xFFFFFFFF, true);
        g.text(font, "Save price notes and prepare a local multi-item listing queue.", x + 12, y + 42, 0xFFE0EAF5, false);
        g.text(font, "AH command: " + (data.ahCommandTemplate.isBlank() ? "not configured" : "configured")
                + "   |   /sell: " + (data.sellCommandTemplate.isBlank() ? "not configured" : "configured"),
                x + 12, y + 226, 0xFFFFD18B, false);
        g.text(font, "Queue items: " + data.listingBatch.size() + "   |   Saved prices: " + data.prices.size(),
                x + 12, y + 414, 0xFFB8C9DE, false);
        super.extractRenderState(g, mouseX, mouseY, delta);
    }
}
