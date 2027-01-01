package dev.bountyslayer.stepworld;

import com.mojang.brigadier.CommandDispatcher;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;

public final class StepWorld implements ModInitializer {
    private static final String MOD_ID = "stepworld";
    private static StepWorldStorage storage;
    private static boolean active;

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                registerCommands(dispatcher, registryAccess));

        ServerTickEvents.END_SERVER_TICK.register(StepWorld::tick);
    }

    private static void registerCommands(
            CommandDispatcher<CommandSourceStack> dispatcher,
            CommandBuildContext registryAccess
    ) {
        dispatcher.register(Commands.literal("stepworld")
                .then(Commands.literal("start").executes(context -> {
                    MinecraftServer server = context.getSource().getServer();
                    ServerPlayer player = context.getSource().getPlayerOrException();

                    if (server.isDedicatedServer()) {
                        context.getSource().sendFailure(Component.literal(
                                "Step World only works in singleplayer."));
                        return 0;
                    }
                    if (player.level().dimension() != Level.OVERWORLD) {
                        context.getSource().sendFailure(Component.literal(
                                "Run /stepworld start in the Overworld."));
                        return 0;
                    }

                    try {
                        storage = new StepWorldStorage(server.getWorldPath(LevelResource.ROOT)
                                .resolve("stepworld"));
                        active = true;
                        storage.saveActive(true);
                        context.getSource().sendSuccess(() -> Component.literal(
                                "Step World started. The Overworld will disappear around you."), false);
                        return 1;
                    } catch (Exception exception) {
                        context.getSource().sendFailure(Component.literal(
                                "Could not initialize Step World storage: " + exception.getMessage()));
                        return 0;
                    }
                })));
    }

    private static void tick(MinecraftServer server) {
        if (server.isDedicatedServer()) return;

        if (storage == null) {
            try {
                storage = new StepWorldStorage(server.getWorldPath(LevelResource.ROOT)
                        .resolve("stepworld"));
                active = storage.loadActive();
            } catch (Exception exception) {
                server.getLogger().error("[Step World] Could not load saved progress", exception);
                return;
            }
        }
        if (!active) return;

        ServerPlayer player = server.getPlayerList().getPlayers().stream().findFirst().orElse(null);
        if (player == null || player.level().dimension() != Level.OVERWORLD) return;

        try {
            var world = server.overworld();
            int centerX = player.blockPosition().getX() >> 4;
            int centerZ = player.blockPosition().getZ() >> 4;
            storage.processOneNearbyChunk(world, centerX, centerZ);

            // Restore the column underfoot and a short distance ahead, before the player
            // reaches the edge. Creative flight deliberately does not trigger restoration.
            if (!(player.isCreative() && player.getAbilities().flying)) {
                int x = player.blockPosition().getX();
                int z = player.blockPosition().getZ();
                storage.restoreColumn(world, x, z, player);

                var velocity = player.getDeltaMovement();
                double speed = Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z);
                if (speed > 0.025) {
                    int aheadX = (int) Math.floor(player.getX() + velocity.x / speed * 1.25);
                    int aheadZ = (int) Math.floor(player.getZ() + velocity.z / speed * 1.25);
                    if (aheadX != x || aheadZ != z) {
                        storage.restoreColumn(world, aheadX, aheadZ, player);
                    }
                }
            }
        } catch (Exception exception) {
            server.getLogger().error("[Step World] Tick failed; saved column data has been retained", exception);
        }
    }
}
