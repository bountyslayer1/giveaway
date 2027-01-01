package dev.bountyslayer.stepworld;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.AABB;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

final class StepWorldStorage {
    private static final int MAGIC = 0x53545731; // STW1
    private final Path columns;
    private final Path chunks;
    private final Path activeFile;

    StepWorldStorage(Path root) throws IOException {
        this.columns = root.resolve("columns");
        this.chunks = root.resolve("chunks");
        this.activeFile = root.resolve("active.txt");
        Files.createDirectories(columns);
        Files.createDirectories(chunks);
    }

    boolean loadActive() {
        try {
            return Files.exists(activeFile) && Files.readString(activeFile).trim().equals("true");
        } catch (IOException exception) {
            return false;
        }
    }

    void saveActive(boolean value) throws IOException {
        writeAtomically(activeFile, temporary -> Files.writeString(temporary, Boolean.toString(value)));
    }

    void processOneNearbyChunk(Level world, int centerChunkX, int centerChunkZ) throws IOException {
        List<int[]> candidates = new ArrayList<>();
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                candidates.add(new int[]{centerChunkX + dx, centerChunkZ + dz});
            }
        }
        candidates.sort(Comparator.comparingInt(point ->
                Math.abs(point[0] - centerChunkX) + Math.abs(point[1] - centerChunkZ)));

        for (int[] candidate : candidates) {
            int chunkX = candidate[0];
            int chunkZ = candidate[1];
            if (Files.exists(chunkMarker(chunkX, chunkZ))) continue;
            processChunk(world, chunkX, chunkZ);
            Files.writeString(chunkMarker(chunkX, chunkZ), "done");
            return; // Bound the work to one chunk per server tick.
        }
    }

    private void processChunk(Level world, int chunkX, int chunkZ) throws IOException {
        int minX = chunkX << 4;
        int minZ = chunkZ << 4;

        for (int localX = 0; localX < 16; localX++) {
            for (int localZ = 0; localZ < 16; localZ++) {
                int x = minX + localX;
                int z = minZ + localZ;
                Path file = columnFile(x, z);
                if (Files.exists(file)) continue;

                // Persist the complete column before changing even its first block.
                saveColumn(world, x, z, file);

                for (int y = world.getMinY(); y < world.getMaxY(); y++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    BlockState state = world.getBlockState(pos);
                    if (state.isAir() || state.is(Blocks.BEDROCK)) continue;
                    if (world.getBlockEntity(pos) != null || state.hasBlockEntity()) continue;
                    world.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                }
            }
        }
    }

    private void saveColumn(Level world, int x, int z, Path destination) throws IOException {
        writeAtomically(destination, temporary -> {
            try (DataOutputStream output = new DataOutputStream(
                    new BufferedOutputStream(Files.newOutputStream(temporary)))) {
                output.writeInt(MAGIC);
                output.writeInt(world.getMinY());
                output.writeInt(world.getMaxY());
                int count = 0;
                for (int y = world.getMinY(); y < world.getMaxY(); y++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    BlockState state = world.getBlockState(pos);
                    if (!state.isAir() && !state.is(Blocks.BEDROCK)
                            && world.getBlockEntity(pos) == null && !state.hasBlockEntity()) {
                        count++;
                    }
                }
                output.writeInt(count);
                for (int y = world.getMinY(); y < world.getMaxY(); y++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    BlockState state = world.getBlockState(pos);
                    if (state.isAir() || state.is(Blocks.BEDROCK)
                            || world.getBlockEntity(pos) != null || state.hasBlockEntity()) continue;
                    output.writeInt(y);
                    output.writeUTF(BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString());
                    var stateProperties = state.getBlock().getStateDefinition().getProperties();
                    output.writeInt(stateProperties.size());
                    for (Property<?> property : stateProperties) {
                        output.writeUTF(property.getName());
                        output.writeUTF(propertyValueName(property, getPropertyValue(state, property)));
                    }
                }
            }
        });
    }

    void restoreColumn(Level world, int x, int z, ServerPlayer player) throws IOException {
        Path file = columnFile(x, z);
        Path restored = restoredMarker(x, z);
        if (!Files.exists(file) || Files.exists(restored)) return;

        List<SavedBlock> blocks = readColumn(file);
        blocks.sort(Comparator.comparingInt(SavedBlock::y).reversed());
        AABB playerBounds = player.getBoundingBox();
        boolean collisionDeferred = false;

        // Restore from the top down. Never replace non-air blocks (including player
        // placements), block entities, or blocks whose collision would intersect the player.
        // Collision-deferred blocks are retried after the player has moved clear.
        for (SavedBlock saved : blocks) {
            BlockPos pos = new BlockPos(x, saved.y(), z);
            if (!world.getBlockState(pos).isAir() || world.getBlockEntity(pos) != null) continue;
            BlockState state = saved.state();
            if (state.hasBlockEntity()) continue;
            AABB collision = state.getCollisionShape(world, pos).bounds().move(pos);
            if (collision.intersects(playerBounds)) {
                collisionDeferred = true;
                continue;
            }
            world.setBlock(pos, state, 3);
        }
        if (!collisionDeferred) Files.writeString(restored, "done");
    }

    private List<SavedBlock> readColumn(Path file) throws IOException {
        List<SavedBlock> blocks = new ArrayList<>();
        try (DataInputStream input = new DataInputStream(
                new BufferedInputStream(Files.newInputStream(file)))) {
            if (input.readInt() != MAGIC) throw new IOException("Invalid Step World column file: " + file);
            input.readInt(); // Original minimum Y, retained for format compatibility.
            input.readInt(); // Original maximum Y.
            int count = input.readInt();
            if (count < 0 || count > 1_000_000) throw new IOException("Invalid column block count");
            for (int i = 0; i < count; i++) {
                int y = input.readInt();
                Identifier id = Identifier.parse(input.readUTF());
                Block block = BuiltInRegistries.BLOCK.get(id).map(holder -> holder.value()).orElse(Blocks.AIR);
                BlockState state = block.defaultBlockState();
                int propertyCount = input.readInt();
                if (propertyCount < 0 || propertyCount > 128) throw new IOException("Invalid property count");
                for (int p = 0; p < propertyCount; p++) {
                    String propertyName = input.readUTF();
                    String valueName = input.readUTF();
                    Property<?> property = block.getStateDefinition().getProperty(propertyName);
                    if (property != null) state = applyProperty(state, property, valueName);
                }
                blocks.add(new SavedBlock(y, state));
            }
        }
        return blocks;
    }

    private static Comparable<?> getPropertyValue(BlockState state, Property<?> property) {
        return getPropertyValueUnchecked(state, property);
    }

    private static <T extends Comparable<T>> T getPropertyValueUnchecked(
            BlockState state, Property<T> property) {
        return state.getValue(property);
    }

    private static String propertyValueName(Property<?> property, Comparable<?> value) {
        return propertyValueNameUnchecked(property, value);
    }

    @SuppressWarnings("unchecked")
    private static <T extends Comparable<T>> String propertyValueNameUnchecked(
            Property<T> property, Comparable<?> value) {
        return property.getName((T) value);
    }

    private static BlockState applyProperty(BlockState state, Property<?> property, String value) {
        return applyPropertyUnchecked(state, property, value);
    }

    @SuppressWarnings("unchecked")
    private static <T extends Comparable<T>> BlockState applyPropertyUnchecked(
            BlockState state, Property<T> property, String value) {
        Optional<T> parsed = property.getValue(value);
        return parsed.map(v -> state.setValue(property, v)).orElse(state);
    }

    private Path columnFile(int x, int z) {
        return columns.resolve(x + "_" + z + ".dat");
    }

    private Path restoredMarker(int x, int z) {
        return columns.resolve(x + "_" + z + ".restored");
    }

    private Path chunkMarker(int x, int z) {
        return chunks.resolve(x + "_" + z + ".done");
    }

    private static void writeAtomically(Path destination, FileWriter writer) throws IOException {
        Path temporary = destination.resolveSibling(destination.getFileName() + ".tmp");
        writer.write(temporary);
        try {
            Files.move(temporary, destination, StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException exception) {
            Files.move(temporary, destination, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private record SavedBlock(int y, BlockState state) {}

    @FunctionalInterface
    private interface FileWriter {
        void write(Path temporary) throws IOException;
    }
}
