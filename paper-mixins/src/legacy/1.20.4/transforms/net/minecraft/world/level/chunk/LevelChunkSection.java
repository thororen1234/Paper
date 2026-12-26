package io.papermc.paper.transforms.net.minecraft.world.level.chunk;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LevelChunkSection implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("LevelChunkSection/nonEmptyBlockCount", """
            short nonEmptyBlockCount; // Paper - package private
        """);
        source.insert("after LevelChunkSection/biomes", """
            public final com.destroystokyo.paper.util.maplist.IBlockDataList tickingList = new com.destroystokyo.paper.util.maplist.IBlockDataList(); // Paper
            // Paper start - optimise collisions
            private int specialCollidingBlocks;

            private void updateBlockCallback(final int x, final int y, final int z, final BlockState oldState, final BlockState newState) {
                if (io.papermc.paper.util.CollisionUtil.isSpecialCollidingBlock(newState)) {
                    ++this.specialCollidingBlocks;
                }
                if (io.papermc.paper.util.CollisionUtil.isSpecialCollidingBlock(oldState)) {
                    --this.specialCollidingBlocks;
                }
            }

            public final int getSpecialCollidingBlocks() {
                return this.specialCollidingBlocks;
            }
            // Paper end - optimise collisions
        """);
        source.replace("before LevelChunkSection/<init>(Registry<Biome>)", "tail LevelChunkSection/<init>(Registry<Biome>)", """
            // Paper start - Anti-Xray - Add parameters
            @Deprecated @io.papermc.paper.annotation.DoNotUse public LevelChunkSection(Registry<Biome> biomeRegistry) { this(biomeRegistry, null, null, 0); }
            public LevelChunkSection(Registry<Biome> biomeRegistry, net.minecraft.world.level.Level level, net.minecraft.world.level.ChunkPos chunkPos, int chunkSectionY) {
                // Paper end
                this.states = new PalettedContainer<>(Block.BLOCK_STATE_REGISTRY, Blocks.AIR.defaultBlockState(), PalettedContainer.Strategy.SECTION_STATES, level == null || level.chunkPacketBlockController == null ? null : level.chunkPacketBlockController.getPresetBlockStates(level, chunkPos, chunkSectionY)); // Paper - Anti-Xray - Add preset block states
                this.biomes = new PalettedContainer<>(biomeRegistry.asHolderIdMap(), biomeRegistry.getHolderOrThrow(Biomes.PLAINS), PalettedContainer.Strategy.SECTION_BIOMES, null); // Paper - Anti-Xray - Add preset biomes
        """);
        source.replace("head LevelChunkSection/getFluidState(int, int, int)", "tail LevelChunkSection/getFluidState(int, int, int)", """
                return this.states.get(x, y, z).getFluidState(); // Paper - Perf: Optimise Chunk#getFluid; diff on change - we expect this to be effectively just getType(x, y, z).getFluid(). If this changes we need to check other patches that use IBlockData#getFluid.
        """);
        source.replace("before LevelChunkSection/setBlockState(int, int, int, BlockState, boolean)", "after LevelChunkSection/setBlockState(int, int, int, BlockState, boolean)/iblockdata1", """
            public BlockState setBlockState(int x, int y, int z, BlockState state, boolean lock) {  // Paper - state -> new state
                BlockState iblockdata1; // Paper - iblockdata1 -> oldState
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
        source.insert("before LevelChunkSection/setBlockState(int, int, int, BlockState, boolean)/return", """
                this.updateBlockCallback(x, y, z, iblockdata1, state); // Paper - optimise collisions
        """);
        source.replace("head LevelChunkSection/recalcBlockCounts()", "head LevelChunkSection/recalcBlockCounts()/a/accept(BlockState, int)", """
                // Paper start - unfuck this
                this.tickingList.clear();
                this.nonEmptyBlockCount = 0;
                this.tickingBlockCount = 0;
                this.tickingFluidCount = 0;
                // Don't run this on clearly empty sections
                if (this.maybeHas((BlockState state) -> !state.isAir() || !state.getFluidState().isEmpty())) {
                    this.states.forEachLocation((BlockState iblockdata, int i) -> {
        """);
        source.replace("after LevelChunkSection/recalcBlockCounts()/a/accept(BlockState, int)/call isAir", "before LevelChunkSection/recalcBlockCounts()/a/accept(BlockState, int)/if [2/4]", """
                            this.nonEmptyBlockCount = (short) (this.nonEmptyBlockCount + 1);
        """);
        source.replace("LevelChunkSection/recalcBlockCounts()/a/accept(BlockState, int)/access tickingBlockCount", """
                                this.tickingBlockCount = (short)(this.tickingBlockCount + 1);
                                this.tickingList.add(i, iblockdata);
        """);
        source.replace("after LevelChunkSection/recalcBlockCounts()/a/accept(BlockState, int)/call isEmpty", "before LevelChunkSection/recalcBlockCounts()/a/accept(BlockState, int)/if [4/4]", """
                            this.nonEmptyBlockCount = (short) (this.nonEmptyBlockCount + 1);
        """);
        source.replace("LevelChunkSection/recalcBlockCounts()/a/accept(BlockState, int)/access tickingFluidCount", """
                                this.tickingFluidCount = (short) (this.tickingFluidCount + 1);
        """);
        source.replace("tail LevelChunkSection/recalcBlockCounts()/a/accept(BlockState, int)", "tail LevelChunkSection/recalcBlockCounts()/a", """
                        // Paper start - optimise collisions
                        if (io.papermc.paper.util.CollisionUtil.isSpecialCollidingBlock(iblockdata)) {
                            ++this.specialCollidingBlocks;
                        }
                        // Paper end - optimise collisions
                    });
        """);
        source.replace("after LevelChunkSection/recalcBlockCounts()/a", "tail LevelChunkSection/recalcBlockCounts()",
        //? if >= 1.20.6 {
            """
                // Paper end - unfuck this
        """);
        //?} else {
        /*    """
                // Paper end
        """);
        *///?}
        source.replace("before LevelChunkSection/write(FriendlyByteBuf)", "head LevelChunkSection/write(FriendlyByteBuf)", """
            // Paper start - Anti-Xray - Add chunk packet info
            @Deprecated @io.papermc.paper.annotation.DoNotUse public void write(FriendlyByteBuf buf) { this.write(buf, null, 0); }
            public void write(FriendlyByteBuf buf, com.destroystokyo.paper.antixray.ChunkPacketInfo<BlockState> chunkPacketInfo, int chunkSectionIndex) {
        """);
        source.replace("after LevelChunkSection/write(FriendlyByteBuf)/call writeShort", "tail LevelChunkSection/write(FriendlyByteBuf)", """
                this.states.write(buf, chunkPacketInfo, chunkSectionIndex);
                this.biomes.write(buf, null, chunkSectionIndex);
                // Paper end
        """);
    }
}
