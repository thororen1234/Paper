package io.papermc.paper.transforms.net.minecraft.world.level.chunk;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LevelChunkSection implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after LevelChunkSection/bottomBlockY", "after LevelChunkSection/nonEmptyBlockCount", """
            short nonEmptyBlockCount; // Paper - package-private
        """);
        source.replace("LevelChunkSection/states", """
            public final PalettedContainer<BlockState> states; // Paper - package-private // Paper - public
            public final com.destroystokyo.paper.util.maplist.IBlockDataList tickingList = new com.destroystokyo.paper.util.maplist.IBlockDataList(); // Paper
        """);
        source.replace("before LevelChunkSection/<init>(int)", "tail LevelChunkSection/<init>(int)", """
            // Paper start - Anti-Xray - Add parameters
            @Deprecated public LevelChunkSection(int yOffset) { this(yOffset, null, null, true); } // Notice for updates: Please make sure this constructor isn't used anywhere
            public LevelChunkSection(int yOffset, ChunkAccess chunk, net.minecraft.world.level.Level level, boolean initializeBlocks) {
                this(yOffset, (short) 0, (short) 0, (short) 0, chunk, level, initializeBlocks);
                // Paper end
        """);
        source.replace("before LevelChunkSection/<init>(int, short, short, short)", "head LevelChunkSection/<init>(int, short, short, short)", """
            // Paper start - Anti-Xray - Add parameters
            @Deprecated public LevelChunkSection(int yOffset, short nonEmptyBlockCount, short randomTickableBlockCount, short nonEmptyFluidCount) { // Notice for updates: Please make sure this constructor isn't used anywhere
                this(yOffset, nonEmptyBlockCount, randomTickableBlockCount, nonEmptyFluidCount, null, null, true);
            }
            public LevelChunkSection(int yOffset, short nonEmptyBlockCount, short randomTickableBlockCount, short nonEmptyFluidCount, ChunkAccess chunk, net.minecraft.world.level.Level level, boolean initializeBlocks) {
                // Paper end
        """);
        source.replace("before LevelChunkSection/<init>(int, short, short, short)/member_reference", "tail LevelChunkSection/<init>(int, short, short, short)", """
                this.states = new PalettedContainer<>(GLOBAL_BLOCKSTATE_PALETTE, Block.BLOCK_STATE_REGISTRY, NbtUtils::readBlockState, NbtUtils::writeBlockState, Blocks.AIR.defaultBlockState(),
                    level == null ? null : level.chunkPacketBlockController.getPresetBlockStates(level, chunk, this, initializeBlocks), initializeBlocks); // Paper - Anti-Xray - Add preset block states
        """);
        source.replace("head LevelChunkSection/getBlockState(int, int, int)", "tail LevelChunkSection/getBlockState(int, int, int)", """
                return this.states.get(y << 8 | z << 4 | x); // Paper - inline
        """);
        source.replace("head LevelChunkSection/getFluidState(int, int, int)", "tail LevelChunkSection/getFluidState(int, int, int)", """
                return this.states.get(x, y, z).getFluidState(); // Paper - diff on change - we expect this to be effectively just getType(x, y, z).getFluid(). If this changes we need to check other patches that use IBlockData#getFluid.
        """);
        source.insert("tail LevelChunkSection/setBlockState(int, int, int, BlockState, boolean)/block [5/9]", """
                        // Paper start
                        this.tickingList.remove(x, y, z);
                        // Paper end
        """);
        source.insert("tail LevelChunkSection/setBlockState(int, int, int, BlockState, boolean)/block [8/9]", """
                        // Paper start
                        this.tickingList.add(x, y, z, state);
                        // Paper end
        """);
        source.insert("head LevelChunkSection/recalcBlockCounts()", """
                // Paper start
                this.tickingList.clear();
                // Paper end
        """);
        source.replace("LevelChunkSection/recalcBlockCounts()/state", """
                this.states.forEachLocation((state, location) -> { // Paper
        """);
        source.replace("after LevelChunkSection/recalcBlockCounts()/call isAir", "before LevelChunkSection/recalcBlockCounts()/if [2/4]", """
                        this.nonEmptyBlockCount = (short)(this.nonEmptyBlockCount + 1); // Paper
        """);
        source.replace("head LevelChunkSection/recalcBlockCounts()/block [4/6]", "tail LevelChunkSection/recalcBlockCounts()/block [4/6]", """
                            // Paper start
                            this.tickingBlockCount = (short)(this.tickingBlockCount + 1);
                            this.tickingList.add(location, state);
                            // Paper end
        """);
        source.replace("after LevelChunkSection/recalcBlockCounts()/call isEmpty", "before LevelChunkSection/recalcBlockCounts()/if [4/4]", """
                        this.nonEmptyBlockCount = (short)(this.nonEmptyBlockCount + 1); // Paper
        """);
        source.replace("head LevelChunkSection/recalcBlockCounts()/block [6/6]", "tail LevelChunkSection/recalcBlockCounts()/block [6/6]", """
                            this.tickingFluidCount = (short)(this.tickingFluidCount + 1); // Paper
        """);
        source.replace("before LevelChunkSection/write(FriendlyByteBuf)", "head LevelChunkSection/write(FriendlyByteBuf)", """
            // Paper start - Anti-Xray - Add chunk packet info
            @Deprecated public void write(FriendlyByteBuf buf) { write(buf, null); } // Notice for updates: Please make sure this method isn't used anywhere
            public void write(FriendlyByteBuf buf, com.destroystokyo.paper.antixray.ChunkPacketInfo<BlockState> chunkPacketInfo) {
                // Paper end
        """);
        source.replace("before LevelChunkSection/write(FriendlyByteBuf)/call write", "tail LevelChunkSection/write(FriendlyByteBuf)", """
                this.states.write(buf, chunkPacketInfo, this.bottomBlockY); // Paper - Anti-Xray - Add chunk packet info
        """);
    }
}
