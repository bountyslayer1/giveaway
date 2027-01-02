package dev.bountyslayer.giveaway;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class DashboardScreen extends Screen {
    public DashboardScreen() { super(Component.literal("Giveaway Tools")); }

    @Override
    protected void init() {
        int w = Math.min(460, width - 32);
        int x = (width - w) / 2;
        int y = Math.max(12, (height - 280) / 2);
        addRenderableWidget(Button.builder(Component.literal("Giveaway Starter"),
                b -> Minecraft.getInstance().setScreenAndShow(new GiveawayStarterScreen()))
                .bounds(x + 24, y + 66, w - 48, 28).build());
        addRenderableWidget(Button.builder(Component.literal("Profit & Giveaway Tracker"),
                b -> Minecraft.getInstance().setScreenAndShow(new TrackerScreen()))
                .bounds(x + 24, y + 104, w - 48, 28).build());
        addRenderableWidget(Button.builder(Component.literal("Auction House & Quick Sell"),
                b -> Minecraft.getInstance().setScreenAndShow(new MarketScreen()))
                .bounds(x + 24, y + 142, w - 48, 28).build());
        addRenderableWidget(Button.builder(Component.literal("Close"), b -> onClose())
                .bounds(x + 24, y + 194, w - 48, 22).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, 0x55040A16);
        int w = Math.min(460, width - 32);
        int x = (width - w) / 2;
        int y = Math.max(12, (height - 280) / 2);
        int bottom = Math.min(height - 8, y + 238);
        g.fill(x + 5, y + 6, x + w + 5, bottom + 5, 0x88040A13);
        g.fill(x, y, x + w, bottom, 0x9920334D);
        g.fill(x + 5, y + 5, x + w - 5, y + 40, 0xCC477DB5);
        g.text(font, "GIVEAWAY TOOLS", x + 16, y + 17, 0xFFFFFFFF, true);
        g.text(font, "Create a giveaway, track your money, or prepare listings.",
                x + 24, y + 49, 0xFFE0EAF5, false);
        super.extractRenderState(g, mouseX, mouseY, delta);
    }
}
