package io.papermc.paper.transforms.net.minecraft.world.level.lighting;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LevelLightEngine implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("LevelLightEngine/use LightEventListener", """
        public class LevelLightEngine implements LightEventListener, ca.spottedleaf.moonrise.patches.starlight.light.StarLightLightingProvider { // Paper - rewrite chunk system
        """);
        source.replace("before LevelLightEngine/blockEngine", "after LevelLightEngine/skyEngine", """
            // Paper start - rewrite chunk system
            protected final ca.spottedleaf.moonrise.patches.starlight.light.StarLightInterface lightEngine;

            @Override
            public final ca.spottedleaf.moonrise.patches.starlight.light.StarLightInterface starlight$getLightEngine() {
                return this.lightEngine;
            }

            @Override
            public void starlight$clientUpdateLight(final LightLayer lightType, final SectionPos pos,
                                                    final DataLayer nibble, final boolean trustEdges) {
                throw new IllegalStateException("This hook is for the CLIENT ONLY"); // Paper - not implemented on server
            }

            @Override
            public void starlight$clientRemoveLightData(final ChunkPos chunkPos) {
                throw new IllegalStateException("This hook is for the CLIENT ONLY"); // Paper - not implemented on server
            }

            @Override
            public void starlight$clientChunkLoad(final ChunkPos pos, final net.minecraft.world.level.chunk.LevelChunk chunk) {
                throw new IllegalStateException("This hook is for the CLIENT ONLY"); // Paper - not implemented on server
            }
            // Paper end - rewrite chunk system
        """);
        source.replace("before LevelLightEngine/<init>(LightChunkGetter, boolean, boolean)/new BlockLightEngine", "after LevelLightEngine/<init>(LightChunkGetter, boolean, boolean)/new SkyLightEngine", """
                // Paper start - rewrite chunk system
                if (chunkSource.getLevel() instanceof net.minecraft.world.level.Level) {
                    this.lightEngine = new ca.spottedleaf.moonrise.patches.starlight.light.StarLightInterface(chunkSource, hasSkyLight, hasBlockLight, (LevelLightEngine)(Object)this);
                } else {
                    this.lightEngine = new ca.spottedleaf.moonrise.patches.starlight.light.StarLightInterface(null, hasSkyLight, hasBlockLight, (LevelLightEngine)(Object)this);
                }
                // Paper end - rewrite chunk system
        """);
        source.replace("before LevelLightEngine/<init>()/access blockEngine", "after LevelLightEngine/<init>()/access skyEngine", """
                // Paper start - rewrite chunk system
                this.lightEngine = new ca.spottedleaf.moonrise.patches.starlight.light.StarLightInterface(null, false, false, (LevelLightEngine)(Object)this);
                // Paper end - rewrite chunk system
        """);
        source.replace("after LevelLightEngine/checkBlock(BlockPos)/pos", "tail LevelLightEngine/checkBlock(BlockPos)", """
                this.lightEngine.blockChange(pos.immutable()); // Paper - rewrite chunk system
        """);
        source.replace("LevelLightEngine/hasLightWork()/call hasLightWork", "        return this.lightEngine.hasUpdates(); // Paper - rewrite chunk system\n");
        source.replace("before LevelLightEngine/runLightUpdates()/count", "after LevelLightEngine/runLightUpdates()/return", """
                // Paper start - rewrite chunk system
                final boolean hadUpdates = this.hasLightWork();
                this.lightEngine.propagateChanges();
                return hadUpdates ? 1 : 0;
                // Paper end - rewrite chunk system
        """);
        source.replace("after LevelLightEngine/updateSectionStatus(SectionPos, boolean)/pos", "tail LevelLightEngine/updateSectionStatus(SectionPos, boolean)", """
                this.lightEngine.sectionChange(pos, sectionEmpty); // Paper - rewrite chunk system
        """);
        source.replace("after LevelLightEngine/setLightEnabled(ChunkPos, boolean)/pos", "tail LevelLightEngine/setLightEnabled(ChunkPos, boolean)", """
                // Paper - rewrite chunk system
        """);
        source.replace("after LevelLightEngine/propagateLightSources(ChunkPos)/pos", "tail LevelLightEngine/propagateLightSources(ChunkPos)", """
                // Paper - rewrite chunk system
        """);
        source.replace("LevelLightEngine/getLayerListener(LightLayer)/if", """
                return layer == LightLayer.BLOCK ? this.lightEngine.getBlockReader() : this.lightEngine.getSkyReader(); // Paper - rewrite chunk system
        """);
        source.replace("before LevelLightEngine/getDebugData(LightLayer, SectionPos)/equal_to", "after LevelLightEngine/getDebugData(LightLayer, SectionPos)/string_literal", """
                return "n/a"; // Paper - rewrite chunk system
        """);
        source.replace("before LevelLightEngine/getDebugSectionType(LightLayer, SectionPos)/equal_to", "after LevelLightEngine/getDebugSectionType(LightLayer, SectionPos)/access EMPTY", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("LevelLightEngine/queueSectionData(LightLayer, SectionPos, DataLayer)/if [1/3]", "        // Paper - rewrite chunk system\n");
        source.replace("after LevelLightEngine/retainData(ChunkPos, boolean)/pos", "tail LevelLightEngine/retainData(ChunkPos, boolean)", """
                // Paper - rewrite chunk system
        """);
        source.replace("before LevelLightEngine/getRawBrightness(BlockPos, int)/minus", "after LevelLightEngine/getRawBrightness(BlockPos, int)/call max", """
                return this.lightEngine.getRawBrightness(pos, skyDampen); // Paper - rewrite chunk system
        """);
        source.replace("LevelLightEngine/lightOnInColumn(long)/return", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system // Paper - not implemented on server
        """);
    }
}
