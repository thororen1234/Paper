package io.papermc.paper.transforms.net.minecraft.world.level.lighting;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LevelLightEngine implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.21.3 {
        source.replace("before LevelLightEngine", "after LevelLightEngine/use LightEventListener", """
        public class LevelLightEngine implements LightEventListener, ca.spottedleaf.moonrise.patches.starlight.light.StarLightLightingProvider { // Paper - rewrite chunk system
        """);
        //?} else {
        /*source.replace("before LevelLightEngine", "head LevelLightEngine", """
        public class LevelLightEngine implements LightEventListener, ca.spottedleaf.moonrise.patches.starlight.light.StarLightLightingProvider {
        """);
        *///?}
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
        source.replace(
            //? if >= 1.21.3 {
            "before LevelLightEngine/<init>(LightChunkGetter, boolean, boolean)/use hasBlockLight", "tail LevelLightEngine/<init>(LightChunkGetter, boolean, boolean)",
            //?} else {
            /*"after LevelLightEngine/<init>(LightChunkGetter, boolean, boolean)/call getLevel", "tail LevelLightEngine/<init>(LightChunkGetter, boolean, boolean)",
            *///?}
            """
                // Paper start - rewrite chunk system
                if (chunkProvider.getLevel() instanceof net.minecraft.world.level.Level) {
                    this.lightEngine = new ca.spottedleaf.moonrise.patches.starlight.light.StarLightInterface(chunkProvider, hasSkyLight, hasBlockLight, (LevelLightEngine)(Object)this);
                } else {
                    this.lightEngine = new ca.spottedleaf.moonrise.patches.starlight.light.StarLightInterface(null, hasSkyLight, hasBlockLight, (LevelLightEngine)(Object)this);
                }
                // Paper end - rewrite chunk system
        """);
        //? if >= 1.21.3 {
        source.replace("before LevelLightEngine/<init>()/access blockEngine", "tail LevelLightEngine/<init>()", """
                // Paper start - rewrite chunk system
                this.lightEngine = new ca.spottedleaf.moonrise.patches.starlight.light.StarLightInterface(null, false, false, (LevelLightEngine)(Object)this);
                // Paper end - rewrite chunk system
        """);
        //?}
        source.replace("after LevelLightEngine/checkBlock(BlockPos)/pos", "tail LevelLightEngine/checkBlock(BlockPos)", """
                this.lightEngine.blockChange(pos.immutable()); // Paper - rewrite chunk system
        """);
        source.replace("head LevelLightEngine/hasLightWork()/block", "tail LevelLightEngine/hasLightWork()", """
                return this.lightEngine.hasUpdates(); // Paper - rewrite chunk system
        """);
        source.replace("before LevelLightEngine/runLightUpdates()/i", "tail LevelLightEngine/runLightUpdates()", """
                final boolean hadUpdates = this.hasLightWork();
                this.lightEngine.propagateChanges();
                return hadUpdates ? 1 : 0; // Paper - rewrite chunk system
        """);
        source.replace("after LevelLightEngine/updateSectionStatus(SectionPos, boolean)/pos", "tail LevelLightEngine/updateSectionStatus(SectionPos, boolean)", """
                this.lightEngine.sectionChange(pos, notReady); // Paper - rewrite chunk system
        """);
        source.replace("after LevelLightEngine/setLightEnabled(ChunkPos, boolean)/pos", "tail LevelLightEngine/setLightEnabled(ChunkPos, boolean)", """
                // Paper - rewrite chunk system
        """);
        source.replace("after LevelLightEngine/propagateLightSources(ChunkPos)/chunkPos", "tail LevelLightEngine/propagateLightSources(ChunkPos)", """
                // Paper - rewrite chunk system
        """);
        source.replace("head LevelLightEngine/getLayerListener(LightLayer)", "tail LevelLightEngine/getLayerListener(LightLayer)", """
                return lightType == LightLayer.BLOCK ? this.lightEngine.getBlockReader() : this.lightEngine.getSkyReader(); // Paper - rewrite chunk system
        """);
        source.replace("head LevelLightEngine/getDebugData(LightLayer, SectionPos)", "tail LevelLightEngine/getDebugData(LightLayer, SectionPos)", """
                return "n/a"; // Paper - rewrite chunk system
        """);
        source.replace("head LevelLightEngine/getDebugSectionType(LightLayer, SectionPos)", "tail LevelLightEngine/getDebugSectionType(LightLayer, SectionPos)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head LevelLightEngine/queueSectionData(LightLayer, SectionPos, DataLayer)", "tail LevelLightEngine/queueSectionData(LightLayer, SectionPos, DataLayer)", """
                // Paper - rewrite chunk system
        """);
        source.replace("head LevelLightEngine/retainData(ChunkPos, boolean)", "tail LevelLightEngine/retainData(ChunkPos, boolean)", """
                // Paper - rewrite chunk system
        """);
        source.replace("head LevelLightEngine/getRawBrightness(BlockPos, int)", "tail LevelLightEngine/getRawBrightness(BlockPos, int)", """
                return this.lightEngine.getRawBrightness(pos, ambientDarkness); // Paper - rewrite chunk system
        """);
        source.replace(
            //? if >= 1.21.3 {
            "head LevelLightEngine/lightOnInColumn(long)", "tail LevelLightEngine/lightOnInColumn(long)",
            //?} else {
            /*"head LevelLightEngine/lightOnInSection(SectionPos)", "tail LevelLightEngine/lightOnInSection(SectionPos)",
            *///?}
            """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system // Paper - not implemented on server
        """);
    }
}
