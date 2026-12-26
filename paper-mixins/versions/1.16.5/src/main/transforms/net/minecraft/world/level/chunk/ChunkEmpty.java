package io.papermc.paper.transforms.net.minecraft.world.level.chunk;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkEmpty implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access data", """
        import net.minecraft.server.MinecraftServer;
        """);
        source.replace("before ChunkEmpty/b", "head ChunkEmpty/block", """
            private static final BiomeBase[] b = SystemUtils.a((new BiomeBase[BiomeStorage.a]), (abiomebase) -> { // Paper - decompile error
        """);
        source.replace("head ChunkEmpty/<init>(World, ChunkCoordIntPair)", "tail ChunkEmpty/<init>(World, ChunkCoordIntPair)", """
                super(world, chunkcoordintpair, new BiomeStorage(MinecraftServer.getServer().getCustomRegistry().b(IRegistry.ay), ChunkEmpty.b)); // Paper - world isnt ready yet for anti xray use here, use server singleton for registry
        """);
        source.insert("before ChunkEmpty/getType(BlockPosition)", """
            // Paper start
            @Override public IBlockData getType(int x, int y, int z) {
                return Blocks.VOID_AIR.getBlockData();
            }
            // Paper end
        """);
    }
}
