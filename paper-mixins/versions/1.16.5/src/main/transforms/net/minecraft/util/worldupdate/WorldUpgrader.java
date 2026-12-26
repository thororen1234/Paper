package io.papermc.paper.transforms.net.minecraft.util.worldupdate;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldUpgrader implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before WorldUpgrader", """
        // CraftBukkit start
        import net.minecraft.world.level.dimension.DimensionManager;
        // CraftBukkit end

        """);
        source.replace("after WorldUpgrader/b", "after WorldUpgrader/c", """
            private final ImmutableSet<ResourceKey<DimensionManager>> c; // CraftBukkit
        """);
        source.replace("after WorldUpgrader/m", "after WorldUpgrader/n", """
            private final Object2FloatMap<ResourceKey<DimensionManager>> n = Object2FloatMaps.synchronize(new Object2FloatOpenCustomHashMap(SystemUtils.k())); // CraftBukkit
        """);
        source.replace("after WorldUpgrader/o", "after WorldUpgrader/p", """
            private static final Pattern p = Pattern.compile("^r\\\\.(-?[0-9]+)\\\\.(-?[0-9]+)\\\\.mca$"); public static final Pattern getRegionfileRegex() { return p; } // Paper - OBFHELPER
        """);
        source.replace("before WorldUpgrader/<init>(Convertable.ConversionSession, DataFixer, ImmutableSet<ResourceKey<World>>, boolean)", "head WorldUpgrader/<init>(Convertable.ConversionSession, DataFixer, ImmutableSet<ResourceKey<World>>, boolean)", """
            public WorldUpgrader(Convertable.ConversionSession convertable_conversionsession, DataFixer datafixer, ImmutableSet<ResourceKey<DimensionManager>> immutableset, boolean flag) { // CraftBukkit
        """);
        source.replace("WorldUpgrader/i()/builder", """
                Builder<ResourceKey<DimensionManager>, ListIterator<ChunkCoordIntPair>> builder = ImmutableMap.builder(); // CraftBukkit
        """);
        source.replace("after WorldUpgrader/i()/call size", "after WorldUpgrader/i()/resourcekey", """
                    ResourceKey<DimensionManager> resourcekey = (ResourceKey) unmodifiableiterator.next(); // CraftBukkit
        """);
        source.replace("after WorldUpgrader/i()/f", "after WorldUpgrader/i()/builder1", """
                    ImmutableMap<ResourceKey<DimensionManager>, ListIterator<ChunkCoordIntPair>> immutablemap = builder.build(); // CraftBukkit
                    Builder<ResourceKey<DimensionManager>, IChunkLoader> builder1 = ImmutableMap.builder(); // CraftBukkit
        """);
        source.replace("before WorldUpgrader/i()/resourcekey1", "after WorldUpgrader/i()/file", """
                        ResourceKey<DimensionManager> resourcekey1 = (ResourceKey) unmodifiableiterator1.next(); // CraftBukkit
                        File file = this.e.a(null); // CraftBukkit
        """);
        source.replace("before WorldUpgrader/i()/immutablemap1", "before WorldUpgrader/i()/i", """
                    ImmutableMap<ResourceKey<DimensionManager>, IChunkLoader> immutablemap1 = builder1.build(); // CraftBukkit
        """);
        source.replace("WorldUpgrader/i()/resourcekey2", """
                            ResourceKey<DimensionManager> resourcekey2 = (ResourceKey) unmodifiableiterator2.next(); // CraftBukkit
        """);
        source.replace("after WorldUpgrader/i()/return", "after WorldUpgrader/i()/nbttagcompound1", """
                                        }, nbttagcompound, chunkcoordintpair, null); // CraftBukkit
        """);
        source.replace("before WorldUpgrader/b(ResourceKey<World>)", "after WorldUpgrader/b(ResourceKey<World>)/file", """
            private List<ChunkCoordIntPair> b(ResourceKey<DimensionManager> resourcekey) { // CraftBukkit
                File file = this.e.a(null); // CraftBukkit
        """);
    }
}
