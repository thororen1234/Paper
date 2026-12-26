package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.structure;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PersistentStructureLegacy implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PersistentStructureLegacy", """
        // CraftBukkit start
        import net.minecraft.world.level.dimension.DimensionManager;
        // CraftBukkit end

        """);
        source.replace("before PersistentStructureLegacy/a", "head PersistentStructureLegacy/block [1/2]", """
            private static final Map<String, String> a = (Map) SystemUtils.a(Maps.newHashMap(), (hashmap) -> { // CraftBukkit - decompile error
        """);
        source.replace("after PersistentStructureLegacy/a", "head PersistentStructureLegacy/block [2/2]", """
            private static final Map<String, String> b = (Map) SystemUtils.a(Maps.newHashMap(), (hashmap) -> { // CraftBukkit - decompile error
        """);
        source.replace("before PersistentStructureLegacy/a(ResourceKey<World>, WorldPersistentData)", "after PersistentStructureLegacy/a(ResourceKey<World>, WorldPersistentData)/access OVERWORLD", """
            public static PersistentStructureLegacy a(ResourceKey<DimensionManager> resourcekey, @Nullable WorldPersistentData worldpersistentdata) { // CraftBukkit
                if (resourcekey == DimensionManager.OVERWORLD) { // CraftBukkit
        """);
        source.replace("PersistentStructureLegacy/a(ResourceKey<World>, WorldPersistentData)/access THE_NETHER", """
                    if (resourcekey == DimensionManager.THE_NETHER) { // CraftBukkit
        """);
        source.replace("PersistentStructureLegacy/a(ResourceKey<World>, WorldPersistentData)/access THE_END", """
                    } else if (resourcekey == DimensionManager.THE_END) { // CraftBukkit
        """);
    }
}
