package io.papermc.paper.transforms.net.minecraft.world.level.chunk;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkConverter implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after ChunkConverter/LOGGER", "before ChunkConverter/c", """
            public static final ChunkConverter a = new ChunkConverter(); public static ChunkConverter getEmptyConverter() { return a; } // Paper - obfhelper
        """);
        source.replace("before ChunkConverter/Type/anonymous/a(GeneratorAccess)/array_type", "before ChunkConverter/Type/anonymous/a(GeneratorAccess)/k", """
                                        EnumDirection[] aenumdirection = f; // Paper - decomp fix
        """);
    }
}
