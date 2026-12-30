package dev.bountyslayer.giveaway;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

public final class GiveawayModClient implements ClientModInitializer {
    private static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath("giveaway", "main"));
    private static KeyMapping openMenu;

    @Override
    public void onInitializeClient() {
        GiveawayData.load();
        openMenu = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.giveaway.open",
                InputConstants.Type.KEYBOARD,
                InputConstants.KEY_RSHIFT,
                CATEGORY
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenu.consumeClick()) {
                client.setScreenAndShow(new GiveawayScreen());
            }
        });

        // Key mappings are not consumed by the normal tick loop while a screen is open.
        // Listen on this screen too, so the same user-rebindable key toggles it closed.
        ScreenEvents.BEFORE_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (screen instanceof GiveawayScreen) {
                ScreenKeyboardEvents.beforeKeyPress(screen).register((currentScreen, event) -> {
                    if (openMenu.matches(event)) {
                        client.gui.setScreen(null);
                    }
                });
            }
        });
    }
}
