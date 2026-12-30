package dev.bountyslayer.giveaway;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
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
                InputConstants.KEY_RIGHT_SHIFT,
                CATEGORY
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenu.consumeClick()) {
                if (client.screen instanceof GiveawayScreen) {
                    client.screen.onClose();
                } else {
                    client.setScreenAndShow(new GiveawayScreen());
                }
            }
        });
    }
}
