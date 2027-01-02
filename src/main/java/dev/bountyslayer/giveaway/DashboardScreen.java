package dev.bountyslayer.giveaway;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class DashboardScreen extends Screen {
    public DashboardScreen() {
        super(Component.literal("Giveaway Tools"));
    }

    @Override
    protected void init() {
        int w = Math.min(420, width - 32);
        int x = (width - w) / 2;
        int y = (height - 190) / 2;
        addRenderableWidget(Button.builder(Component.literal("Profit & Giveaway Tracker"),
                b -> MinecraftScreen.open(this, new TrackerScreen()))
                .bounds(x + 24, y + 58, w - 48, 28).build());
        addRenderableWidget(Button.builder(Component.literal("Auction House & Order Tracker"),
                b -> MinecraftScreen.open(this, new MarketScreen()))
                .bounds(x + 24, y + 96, w - 48, 28).build());
        addRenderableWidget(Button.builder(Component.literal("Close"),
                b -> onClose())
                .bounds(x + 24, y + 142, w - 48, 22).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, 0x55040A16);
        int w = Math.min(420, width - 32);
        int x = (width - w) / 2;
        int y = (height - 190) / 2;
        g.fill(x + 5, y + 6, x + w + 5, y + 196, 0xB9080D18);
        g.fill(x, y, x + w, y + 190, 0xAA1C2D46);
        g.fill(x + 5, y + 5, x + w - 5, y + 185, 0x88101A2A);
        g.fill(x + 5, y + 5, x + w - 5, y + 38, 0xCC477DB5);
        g.text(font, "GIVEAWAY TOOLS", x + 16, y + 18, 0xFFFFFFFF, true);
        g.text(font, "Choose a tool:", x + 24, y + 47, 0xFFB8C9DE, false);
        super.extractRenderState(g, mouseX, mouseY, delta);
    }

    private static final class MinecraftScreen {
        static void open(Screen current, Screen next) {
            net.minecraft.client.Minecraft.getInstance().setScreenAndShow(next);
        }
    }
}
