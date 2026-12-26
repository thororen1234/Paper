package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class IChunkLoader implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before IChunkLoader/a(GeneratorAccess, int, int, Consumer<Chunk>)", """
            void getPersistentStructureLegacy(DimensionManager dimensionmanager, @Nullable PersistentCollection persistentcollection); // Paper
            void loadEntities(NBTTagCompound nbttagcompound, Chunk chunk); // Paper - Async Chunks
            Object[] loadChunk(GeneratorAccess generatoraccess, int i, int j, Consumer<Chunk> consumer) throws IOException; // Paper - Async Chunks
        """);
        source.insert("tail IChunkLoader/b()", """
            void saveChunk(World world, IChunkAccess ichunkaccess, boolean unloaded) throws IOException, ExceptionWorldConflict; // Spigot

        """);
    }
}
