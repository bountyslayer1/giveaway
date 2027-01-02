package dev.bountyslayer.giveaway;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class TrackerScreen extends Screen {
    private final GiveawayData data = GiveawayData.load();
    private EditBox itemBox, quantityBox, valueBox, costBox, noteBox;

    public TrackerScreen() { super(Component.literal("Giveaway Profit Tracker")); }

    @Override
    protected void init() {
        int w = Math.min(500, this.width - 24);
        int x = (this.width - w) / 2;
        int y = Math.max(12, (this.height - 330) / 2);
        int half = (w - 36) / 2;
        itemBox = field(x + 12, y + 48, w - 24, "Item name", "");
        quantityBox = field(x + 12, y + 88, half, "Quantity", "1");
        valueBox = field(x + 24 + half, y + 88, half, "Sale revenue / giveaway unit value", "0");
        costBox = field(x + 12, y + 128, half, "Sale item cost (total)", "0");
        noteBox = field(x + 24 + half, y + 128, half, "Note (optional)", "");
        addRenderableWidget(Button.builder(Component.literal("Record giveaway expense"), b -> {
            data.recordGiveaway(itemBox.getValue(), integer(quantityBox.getValue()),
                    number(valueBox.getValue(), 0), noteBox.getValue());
        }).bounds(x + 12, y + 164, half, 22).build());
        addRenderableWidget(Button.builder(Component.literal("Record sale"), b -> {
            data.recordSale(itemBox.getValue(), number(quantityBox.getValue(), 1),
                    number(valueBox.getValue(), 0), number(costBox.getValue(), 0), noteBox.getValue());
        }).bounds(x + 24 + half, y + 164, half, 22).build());
        addRenderableWidget(Button.builder(Component.literal("Back to Giveaway Manager"),
                b -> Minecraft.getInstance().setScreenAndShow(new GiveawayScreen()))
                .bounds(x + 12, y + 285, w - 24, 22).build());
    }

    private EditBox field(int x, int y, int width, String hint, String value) {
        EditBox box = new EditBox(this.font, x, y, width, 20, Component.literal(hint));
        box.setMaxLength(120);
        box.setHint(Component.literal(hint));
        box.setValue(value);
        addRenderableWidget(box);
        return box;
    }

    private static int integer(String text) {
        try { return Math.max(1, Integer.parseInt(text.trim())); }
        catch (Exception ignored) { return 1; }
    }
    private static double number(String text, double fallback) {
        try { return Math.max(0, Double.parseDouble(text.trim())); }
        catch (Exception ignored) { return fallback; }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, 0xC8000000);
        int w = Math.min(500, width - 24), x = (width - w) / 2;
        int y = Math.max(12, (height - 330) / 2);
        g.fill(x + 5, y + 6, x + w + 5, y + 320, 0xFF080D18);
        g.fill(x, y, x + w, y + 314, 0xFF1C2D46);
        g.fill(x + 5, y + 5, x + w - 5, y + 309, 0xFF101A2A);
        g.fill(x + 5, y + 5, x + w - 5, y + 34, 0xFF355B89);
        g.text(font, "PROFIT & GIVEAWAY TRACKER", x + 16, y + 16, 0xFFFFFFFF, true);
        g.text(font, "Giveaway value: " + GiveawayData.money(data.giveawayTotal()), x + 16, y + 202, 0xFFFFC77D, true);
        g.text(font, "Sales revenue: " + GiveawayData.money(data.salesRevenue()), x + 16, y + 220, 0xFF8CE6B0, true);
        g.text(font, "Item costs: " + GiveawayData.money(data.salesCost()), x + 16, y + 238, 0xFFE9B3A8, true);
        g.text(font, "NET: " + GiveawayData.money(data.netProfit()), x + 16, y + 256, 0xFFFFD76A, true);
        g.text(font, "Sale wins: " + data.saleWins() + "    Sale losses: " + data.saleLosses(), x + 16, y + 274, 0xFFB8C9DE, true);
        g.text(font, "Local records only — enter confirmed amounts yourself.", x + 16, y + 298, 0xFF91A7C2, false);
        super.extractRenderState(g, mouseX, mouseY, delta);
    }
}
