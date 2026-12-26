package io.papermc.paper.transforms.net.minecraft.world.level.chunk;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkSection implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use java", """
        import com.destroystokyo.paper.antixray.ChunkPacketInfo; // Paper - Anti-Xray - Add chunk packet info
        """);
        source.insert("before access Block", """
        import net.minecraft.world.level.World;
        """);
        source.replace("before ChunkSection/yPos", "before ChunkSection/e", """
            final int yPos; // Paper - private -> package-private
            short nonEmptyBlockCount; // Paper - package-private
            short tickingBlockCount; // Paper - private -> package-private
        """);
        source.replace("after ChunkSection/e", "after ChunkSection/blockIds", """
            final DataPaletteBlock<IBlockData> blockIds; // Paper - package-private
        """);
        source.replace("before ChunkSection/<init>(int)", "tail ChunkSection/<init>(int)", """
            public final com.destroystokyo.paper.util.maplist.IBlockDataList tickingList = new com.destroystokyo.paper.util.maplist.IBlockDataList(); // Paper

            // Paper start - Anti-Xray - Add parameters
            @Deprecated public ChunkSection(int i) { this(i, null, null, true); } // Notice for updates: Please make sure this constructor isn't used anywhere
            public ChunkSection(int i, IChunkAccess chunk, World world, boolean initializeBlocks) {
                this(i, (short) 0, (short) 0, (short) 0, chunk, world, initializeBlocks);
                // Paper end
        """);
        source.replace("before ChunkSection/<init>(int, short, short, short)", "head ChunkSection/<init>(int, short, short, short)", """
            // Paper start - Anti-Xray - Add parameters
            @Deprecated public ChunkSection(int i, short short0, short short1, short short2) { this(i, short0, short1, short2, null, null, true); } // Notice for updates: Please make sure this constructor isn't used anywhere
            public ChunkSection(int i, short short0, short short1, short short2, IChunkAccess chunk, World world, boolean initializeBlocks) {
                // Paper end
        """);
        source.replace("before ChunkSection/<init>(int, short, short, short)/member_reference", "tail ChunkSection/<init>(int, short, short, short)", """
                this.blockIds = new DataPaletteBlock<>(ChunkSection.GLOBAL_PALETTE, Block.REGISTRY_ID, GameProfileSerializer::c, GameProfileSerializer::a, Blocks.AIR.getBlockData(), world == null ? null : world.chunkPacketBlockController.getPredefinedBlockData(world, chunk, this, initializeBlocks), initializeBlocks); // Paper - Anti-Xray - Add predefined block data
        """);
        source.replace("before ChunkSection/getType(int, int, int)", "tail ChunkSection/getType(int, int, int)", """
            public final IBlockData getType(int i, int j, int k) { // Paper
                return this.blockIds.a(j << 8 | k << 4 | i); // Paper - inline
        """);
        source.replace("head ChunkSection/b(int, int, int)", "tail ChunkSection/b(int, int, int)", """
                return ((IBlockData) this.blockIds.a(i, j, k)).getFluid(); // Paper - diff on change - we expect this to be effectively just getType(x, y, z).getFluid(). If this changes we need to check other patches that use IBlockData#getFluid.
        """);
        source.insert("tail ChunkSection/setType(int, int, int, IBlockData, boolean)/block [5/9]", """
                        // Paper start
                        this.tickingList.remove(i, j, k);
                        // Paper end
        """);
        source.insert("tail ChunkSection/setType(int, int, int, IBlockData, boolean)/block [8/9]", """
                        // Paper start
                        this.tickingList.add(i, j, k, iblockdata);
                        // Paper end
        """);
        source.insert("before ChunkSection/a(ChunkSection)", """
            public static boolean isEmpty(@Nullable ChunkSection chunksection) { return a(chunksection) ; } // Paper - OBFHELPER
        """);
        source.insert("head ChunkSection/recalcBlockCounts()", """
                // Paper start
                this.tickingList.clear();
                // Paper end
        """);
        source.replace("ChunkSection/recalcBlockCounts()/i", """
                this.blockIds.forEachLocation((iblockdata, location) -> { // Paper
        """);
        source.replace("after ChunkSection/recalcBlockCounts()/call isAir", "before ChunkSection/recalcBlockCounts()/call isTicking", """
                        this.nonEmptyBlockCount = (short) (this.nonEmptyBlockCount + 1);
        """);
        source.replace("after ChunkSection/recalcBlockCounts()/call isTicking", "tail ChunkSection/recalcBlockCounts()/block [4/6]", """
                            this.tickingBlockCount = (short) (this.tickingBlockCount + 1);
                            // Paper start
                            this.tickingList.add(location, iblockdata);
                            // Paper end
        """);
        source.replace("after ChunkSection/recalcBlockCounts()/call isEmpty", "before ChunkSection/recalcBlockCounts()/call f", """
                        this.nonEmptyBlockCount = (short) (this.nonEmptyBlockCount + 1);
        """);
        source.replace("after ChunkSection/recalcBlockCounts()/call f", "tail ChunkSection/recalcBlockCounts()/block [6/6]", """
                            this.e = (short) (this.e + 1);
        """);
        source.replace("before ChunkSection/b(PacketDataSerializer)", "head ChunkSection/b(PacketDataSerializer)", """
            // Paper start - Anti-Xray - Add chunk packet info
            @Deprecated public final void writeChunkSection(PacketDataSerializer packetDataSerializer) { this.b(packetDataSerializer); } // OBFHELPER // Notice for updates: Please make sure this method isn't used anywhere
            @Deprecated public final void b(PacketDataSerializer packetdataserializer) { this.writeChunkSection(packetdataserializer, null); } // Notice for updates: Please make sure this method isn't used anywhere
            public final void writeChunkSection(PacketDataSerializer packetDataSerializer, ChunkPacketInfo<IBlockData> chunkPacketInfo) { this.b(packetDataSerializer, chunkPacketInfo); } // OBFHELPER
            public void b(PacketDataSerializer packetdataserializer, ChunkPacketInfo<IBlockData> chunkPacketInfo) {
                // Paper end
        """);
        source.replace("before ChunkSection/b(PacketDataSerializer)/call b", "tail ChunkSection/b(PacketDataSerializer)", """
                this.blockIds.writeDataPaletteBlock(packetdataserializer, chunkPacketInfo, this.yPos >> 4); // Paper - Anti-Xray - Add chunk packet info
        """);
    }
}
