package io.papermc.paper.transforms.net.minecraft.world.level.chunk;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EmptyLevelChunk implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EmptyLevelChunk/getBlockState(BlockPos)", """
            // Paper start
            @Override public BlockState getType(int x, int y, int z) {
                return Blocks.VOID_AIR.defaultBlockState();
            }
            // Paper end
        """);
        source.replace("head EmptyLevelChunk/EmptyChunkBiomeContainer/<init>(Level)", "tail EmptyLevelChunk/EmptyChunkBiomeContainer/<init>(Level)", """
                    super(net.minecraft.server.MinecraftServer.getServer().registryAccess().registryOrThrow(Registry.BIOME_REGISTRY), world, EMPTY_BIOMES); // Paper - Anti-Xray - The world isnt ready yet, use server singleton for registry
        """);
    }
}
