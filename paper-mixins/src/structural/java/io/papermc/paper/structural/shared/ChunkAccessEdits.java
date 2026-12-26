package io.papermc.paper.structural.shared;

import io.papermc.paper.structural.Source;

public final class ChunkAccessEdits {

    private ChunkAccessEdits() {
    }

    public static void cacheSectionBounds(final Source source) {
        source.insert("before ChunkAccess/<init>(ChunkPos, UpgradeData, LevelHeightAccessor, Registry<Biome>, long, LevelChunkSection[], BlendingData)", """
            // Paper start - rewrite chunk system
            private volatile ca.spottedleaf.moonrise.patches.starlight.light.SWMRNibbleArray[] blockNibbles;
            private volatile ca.spottedleaf.moonrise.patches.starlight.light.SWMRNibbleArray[] skyNibbles;
            private volatile boolean[] skyEmptinessMap;
            private volatile boolean[] blockEmptinessMap;

            @Override
            public ca.spottedleaf.moonrise.patches.starlight.light.SWMRNibbleArray[] starlight$getBlockNibbles() {
                return this.blockNibbles;
            }

            @Override
            public void starlight$setBlockNibbles(final ca.spottedleaf.moonrise.patches.starlight.light.SWMRNibbleArray[] nibbles) {
                this.blockNibbles = nibbles;
            }

            @Override
            public ca.spottedleaf.moonrise.patches.starlight.light.SWMRNibbleArray[] starlight$getSkyNibbles() {
                return this.skyNibbles;
            }

            @Override
            public void starlight$setSkyNibbles(final ca.spottedleaf.moonrise.patches.starlight.light.SWMRNibbleArray[] nibbles) {
                this.skyNibbles = nibbles;
            }

            @Override
            public boolean[] starlight$getSkyEmptinessMap() {
                return this.skyEmptinessMap;
            }

            @Override
            public void starlight$setSkyEmptinessMap(final boolean[] emptinessMap) {
                this.skyEmptinessMap = emptinessMap;
            }

            @Override
            public boolean[] starlight$getBlockEmptinessMap() {
                return this.blockEmptinessMap;
            }

            @Override
            public void starlight$setBlockEmptinessMap(final boolean[] emptinessMap) {
                this.blockEmptinessMap = emptinessMap;
            }
            // Paper end - rewrite chunk system
            // Paper start - get block chunk optimisation
            private final int minSection;
            private final int maxSection;
            // Paper end - get block chunk optimisation

        """);
    }
}
