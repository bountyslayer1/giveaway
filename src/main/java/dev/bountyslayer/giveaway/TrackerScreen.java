package dev.bountyslayer.giveaway;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class TrackerScreen extends Screen {
    private final GiveawayData data = GiveawayData.load();
    private final List<AbstractWidget> scrollWidgets = new ArrayList<>();
    private EditBox itemBox, quantityBox, valueBox, costBox, noteBox;
    private int scrollOffset;

    public TrackerScreen() { super(Component.literal("Giveaway Profit Tracker")); }

    @Override
    protected void init() {
        scrollWidgets.clear();
        int w = Math.min(500, this.width - 24);
        int x = (this.width - w) / 2;
        int y = Math.max(12, (this.height - 330) / 2);
        int half = (w - 36) / 2;
        itemBox = field(x + 12, y + 48, w - 24, "Item name", "");
        quantityBox = field(x + 12, y + 88, half, "QUANTITY (number of items)", "1");
        valueBox = field(x + 24 + half, y + 88, half, "SALE TOTAL / VALUE PER PRIZE ITEM ($)", "0");
        costBox = field(x + 12, y + 128, half, "TOTAL COST OF ITEMS SOLD ($)", "0");
        noteBox = field(x + 24 + half, y + 128, half, "NOTE (optional)", "");
        addScrollWidget(Button.builder(Component.literal("Record giveaway expense"), b -> {
            data.recordGiveaway(itemBox.getValue(), integer(quantityBox.getValue()),
                    number(valueBox.getValue(), 0), noteBox.getValue());
        }).bounds(x + 12, y + 164 - scrollOffset, half, 22).build());
        addScrollWidget(Button.builder(Component.literal("Record sale"), b -> {
            data.recordSale(itemBox.getValue(), integer(quantityBox.getValue()),
                    number(valueBox.getValue(), 0), number(costBox.getValue(), 0), noteBox.getValue());
        }).bounds(x + 24 + half, y + 164 - scrollOffset, half, 22).build());
        addScrollWidget(Button.builder(Component.literal("Back to Tools"),
                b -> Minecraft.getInstance().setScreenAndShow(new DashboardScreen()))
                .bounds(x + 12, y + 330 - scrollOffset, w - 24, 22).build());
    }

    private void addScrollWidget(AbstractWidget widget) {
        scrollWidgets.add(widget);
        addRenderableWidget(widget);
    }

    private EditBox field(int x, int y, int width, String hint, String value) {
        EditBox box = new EditBox(this.font, x, y - scrollOffset, width, 20, Component.literal(hint));
        box.setMaxLength(120);
        box.setHint(Component.literal(hint));
        box.setValue(value);
        addScrollWidget(box);
        return box;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        int maxScroll = 250;
        int next = Math.max(0, Math.min(maxScroll, scrollOffset - (int)Math.signum(verticalAmount) * 28));
        if (next != scrollOffset) {
            int movement = scrollOffset - next;
            scrollOffset = next;
            for (AbstractWidget widget : scrollWidgets) widget.setY(widget.getY() + movement);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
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
        g.fill(0, 0, width, height, 0x55040A16);
        int w = Math.min(500, width - 24), x = (width - w) / 2;
        int y = Math.max(12, (height - 330) / 2);
        g.fill(x + 5, y + 6, x + w + 5, Math.min(height, y + 320), 0xB9080D18);
        g.fill(x, y, x + w, Math.min(height, y + 314), 0xAA1C2D46);
        g.fill(x + 5, y + 5, x + w - 5, Math.min(height, y + 309), 0x88101A2A);
        g.fill(x + 5, y + 5, x + w - 5, y + 34, 0xCC477DB5);
        g.text(font, "PROFIT & GIVEAWAY TRACKER", x + 16, y + 16, 0xFFFFFFFF, true);
        g.text(font, "HOW TO USE: fill item + quantity + amounts, then choose a record button.", x + 16, y + 184 - scrollOffset, 0xFFE0EAF5, false);\n        g.text(font, "Giveaway: amount is value per item. Sale: revenue and total cost are both totals.", x + 16, y + 198 - scrollOffset, 0xFFB8C9DE, false);\n        g.text(font, "Giveaway value: " + GiveawayData.money(data.giveawayTotal()), x + 16, y + 220 - scrollOffset, 0xFFFFC77D, true);
        g.text(font, "Sales revenue: " + GiveawayData.money(data.salesRevenue()), x + 16, y + 238 - scrollOffset, 0xFF8CE6B0, true);
        g.text(font, "Item costs: " + GiveawayData.money(data.salesCost()), x + 16, y + 256 - scrollOffset, 0xFFE9B3A8, true);
        g.text(font, "NET: " + GiveawayData.money(data.netProfit()), x + 16, y + 274 - scrollOffset, 0xFFFFD76A, true);
        g.text(font, "Sale wins: " + data.saleWins() + "    Sale losses: " + data.saleLosses(), x + 16, y + 292 - scrollOffset, 0xFFB8C9DE, true);
        g.text(font, "Local records only — enter confirmed amounts yourself.", x + 16, y + 310 - scrollOffset, 0xFF91A7C2, false);
        int trackTop = y + 42, trackBottom = Math.max(trackTop + 24, height - 12);
        g.fill(x + w - 8, trackTop, x + w - 5, trackBottom, 0x665D7898);
        int thumbHeight = Math.max(24, (trackBottom - trackTop) * (trackBottom - trackTop) / (trackBottom - trackTop + 250));
        int thumbTop = trackTop + (trackBottom - trackTop - thumbHeight) * scrollOffset / 250;
        g.fill(x + w - 9, thumbTop, x + w - 4, thumbTop + thumbHeight, 0xFF8CB7E4);
        super.extractRenderState(g, mouseX, mouseY, delta);
    }
}
