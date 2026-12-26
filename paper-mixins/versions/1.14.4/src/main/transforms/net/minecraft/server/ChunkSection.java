package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkSection implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after ChunkSection/yPos", "after ChunkSection/nonEmptyBlockCount", """
            short nonEmptyBlockCount; // Paper - private -> package-private
        """);
        source.replace("after ChunkSection/e", "after ChunkSection/blockIds", """
            final DataPaletteBlock<IBlockData> blockIds; // Paper - package
        """);
        source.replace("head ChunkSection/<init>(int)", "tail ChunkSection/<init>(int)", """
                // Paper start - add parameters
                this(i, (IChunkAccess)null, (IWorldReader)null, true);
            }
            public ChunkSection(int i, IChunkAccess chunk, IWorldReader world, boolean initializeBlocks) {
                this(i, (short) 0, (short) 0, (short) 0, chunk, world, initializeBlocks);
                // Paper end
        """);
        source.insert("head ChunkSection/<init>(int, short, short, short)", """
                // Paper start - add parameters
                this(i, short0, short1, short2, (IChunkAccess)null, (IWorldReader)null, true);
            }
            public ChunkSection(int i, short short0, short short1, short short2, IChunkAccess chunk, IWorldReader world, boolean initializeBlocks) {
                // Paper end
        """);
        source.replace("before ChunkSection/<init>(int, short, short, short)/member_reference", "tail ChunkSection/<init>(int, short, short, short)", """
                this.blockIds = new DataPaletteBlock<>(ChunkSection.GLOBAL_PALETTE, Block.REGISTRY_ID, GameProfileSerializer::d, GameProfileSerializer::a, Blocks.AIR.getBlockData(), world instanceof GeneratorAccess ? ((GeneratorAccess) world).getMinecraftWorld().chunkPacketBlockController.getPredefinedBlockData(world, chunk, this, initializeBlocks) : null, initializeBlocks); // Paper - Anti-Xray - Add predefined block data
        """);
        source.replace("head ChunkSection/a(IBlockData)", "tail ChunkSection/a(IBlockData)", """
                return this.blockIds.a(iblockdata); // Paper - decompile fix
        """);
    }
}
