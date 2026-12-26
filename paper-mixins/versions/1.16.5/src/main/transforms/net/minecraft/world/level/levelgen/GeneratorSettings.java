package io.papermc.paper.transforms.net.minecraft.world.level.levelgen;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GeneratorSettings implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before GeneratorSettings", """
        // CraftBukkit start
        import net.minecraft.resources.RegistryReadOps;
        import net.minecraft.server.packs.resources.IResourceManager;
        // CraftBukkit end

        """);
        source.replace("before GeneratorSettings/a", "before GeneratorSettings/call b", """
            public static final Codec<GeneratorSettings> a = RecordCodecBuilder.<GeneratorSettings>create((instance) -> { // CraftBukkit - decompile error
        """);
        source.replace("before GeneratorSettings/a(RegistryMaterials<WorldDimension>, Supplier<DimensionManager>, ChunkGenerator)/call stable", "before GeneratorSettings/a(RegistryMaterials<WorldDimension>, Supplier<DimensionManager>, ChunkGenerator)/iterator", """
                registrymaterials1.a(WorldDimension.OVERWORLD, (new WorldDimension(supplier, chunkgenerator)), Lifecycle.stable()); // CraftBukkit - decompile error
        """);
        source.insert("before GeneratorSettings/d()", """
            public final RegistryMaterials<WorldDimension> dimensions() { return this.d(); } // Paper - OBFHELPER
        """);
        source.replace("GeneratorSettings/a(IRegistryCustom, Properties)/dynamic", """
                        Dynamic<JsonElement> dynamic = new Dynamic(RegistryReadOps.a(JsonOps.INSTANCE, IResourceManager.Empty.INSTANCE, (IRegistryCustom.Dimension) iregistrycustom), jsonobject); // CraftBukkit - SPIGOT-6237
        """);
    }
}
