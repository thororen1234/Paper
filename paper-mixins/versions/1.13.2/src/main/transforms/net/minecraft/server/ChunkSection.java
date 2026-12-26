package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkSection implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after ChunkSection/e", "after ChunkSection/blockIds", """
            final DataPaletteBlock<IBlockData> blockIds; // Paper - package
        """);
        source.insert("before ChunkSection/<init>(int, boolean)", """
            // Paper start - Anti-Xray - Support default constructor
        """);
        source.insert("head ChunkSection/<init>(int, boolean)", """
                this(i, flag, null, null, true);
            }
            // Paper end

            public ChunkSection(int i, boolean flag, IChunkAccess chunk, IWorldReader world, boolean initializeBlocks) { // Paper - Anti-Xray
        """);
        source.replace("ChunkSection/<init>(int, boolean)/member_reference", """
                this.blockIds = new DataPaletteBlock<>(ChunkSection.GLOBAL_PALETTE, Block.REGISTRY_ID, GameProfileSerializer::d, GameProfileSerializer::a, Blocks.AIR.getBlockData(), world instanceof GeneratorAccess ? ((GeneratorAccess) world).getMinecraftWorld().chunkPacketBlockController.getPredefinedBlockData(world, chunk, this, flag, initializeBlocks) : null, initializeBlocks); // Paper - Anti-Xray - Add predefined block data
        """);
        source.insert("tail ChunkSection/<init>(int, boolean)", """
                // Paper start - Async Chunks - Lock during world gen
                if (chunk instanceof ProtoChunk) {
                    this.blockIds.enableLocks();
                } else {
                    this.blockIds.disableLocks();
                }
        """);
        source.insert("after ChunkSection/<init>(int, boolean)", """
            void disableLocks() {
                this.blockIds.disableLocks();
            }
            // Paper end
        """);
    }
}
