package io.papermc.paper.transforms.net.minecraft.world.level.chunk;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LevelChunkSection implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after LevelChunkSection/bottomBlockY", "after LevelChunkSection/nonEmptyBlockCount", """
            short nonEmptyBlockCount; // Paper - package-private
        """);
        source.insert("after LevelChunkSection/biomes", """
            public final com.destroystokyo.paper.util.maplist.IBlockDataList tickingList = new com.destroystokyo.paper.util.maplist.IBlockDataList(); // Paper
        """);
        source.replace("before LevelChunkSection/<init>(int, Registry<Biome>)", "head LevelChunkSection/<init>(int, Registry<Biome>)",
        //? if >= 1.19.4 {
            """
            // Paper start - Anti-Xray - Add parameters
            @Deprecated @io.papermc.paper.annotation.DoNotUse public LevelChunkSection(int chunkPos, Registry<Biome> biomeRegistry) { this(chunkPos, biomeRegistry, null, null); }
            public LevelChunkSection(int chunkPos, Registry<Biome> biomeRegistry, net.minecraft.world.level.ChunkPos pos, net.minecraft.world.level.Level level) {
                // Paper end
        """);
        //?} else {
        /*    """
            // Paper start - Anti-Xray - Add parameters
            @Deprecated public LevelChunkSection(int chunkPos, Registry<Biome> biomeRegistry) { this(chunkPos, biomeRegistry, null, null); } // Notice for updates: Please make sure this constructor isn't used anywhere
            public LevelChunkSection(int chunkPos, Registry<Biome> biomeRegistry, net.minecraft.world.level.ChunkPos pos, net.minecraft.world.level.Level level) {
                // Paper end
        """);
        *///?}
        source.replace("after LevelChunkSection/<init>(int, Registry<Biome>)/call getBottomBlockY", "tail LevelChunkSection/<init>(int, Registry<Biome>)", """
                this.states = new PalettedContainer<>(Block.BLOCK_STATE_REGISTRY, Blocks.AIR.defaultBlockState(), PalettedContainer.Strategy.SECTION_STATES, level == null || level.chunkPacketBlockController == null ? null : level.chunkPacketBlockController.getPresetBlockStates(level, pos, this.bottomBlockY())); // Paper - Anti-Xray - Add preset block states
                this.biomes = new PalettedContainer<>(biomeRegistry.asHolderIdMap(), biomeRegistry.getHolderOrThrow(Biomes.PLAINS), PalettedContainer.Strategy.SECTION_BIOMES, null); // Paper - Anti-Xray - Add preset biomes
        """);
        source.insert("after LevelChunkSection/<init>(int, Registry<Biome>)", """

            // Paper start
            protected int specialCollidingBlocks;
            // blockIndex = x | (z << 4) | (y << 8)
            private long[] knownBlockCollisionData;

            private long[] initKnownDataField() {
                return this.knownBlockCollisionData = new long[16 * 16 * 16 * 2 / Long.SIZE];
            }

            public final boolean hasSpecialCollidingBlocks() {
                return this.specialCollidingBlocks != 0;
            }

            public static long getKnownBlockInfo(final int blockIndex, final long value) {
                final int valueShift = (blockIndex & (Long.SIZE / 2 - 1));

                return (value >>> (valueShift << 1)) & 0b11L;
            }

            public final long getKnownBlockInfo(final int blockIndex) {
                if (this.knownBlockCollisionData == null) {
                    return 0L;
                }

                final int arrayIndex = (blockIndex >>> (6 - 1)); // blockIndex / (64/2)
                final int valueShift = (blockIndex & (Long.SIZE / 2 - 1));

                final long value = this.knownBlockCollisionData[arrayIndex];

                return (value >>> (valueShift << 1)) & 0b11L;
            }

            // important detail: this returns 32 values, one for localZ = localZ & (~1) and one for localZ = localZ | 1
            // the even localZ is the lower 32 bits, the odd is the upper 32 bits
            public final long getKnownBlockInfoHorizontalRaw(final int localY, final int localZ) {
                if (this.knownBlockCollisionData == null) {
                    return 0L;
                }

                final int horizontalIndex = (localZ << 4) | (localY << 8);
                return this.knownBlockCollisionData[horizontalIndex >>> (6 - 1)];
            }

            private void initBlockCollisionData() {
                this.specialCollidingBlocks = 0;
                // In 1.18 all sections will be initialised, whether or not they have blocks (fucking stupid btw)
                // This means we can't aggressively initialise the backing long[], or else memory usage will just skyrocket.
                // So only init if we contain non-empty blocks.
                if (this.nonEmptyBlockCount == 0) {
                    this.knownBlockCollisionData = null;
                    return;
                }
                this.initKnownDataField();
                for (int index = 0; index < (16 * 16 * 16); ++index) {
                    final BlockState state = this.states.get(index);
                    this.setKnownBlockInfo(index, state);
                    if (io.papermc.paper.util.CollisionUtil.isSpecialCollidingBlock(state)) {
                        ++this.specialCollidingBlocks;
                    }
                }
            }

            // only use for initBlockCollisionData
            private void setKnownBlockInfo(final int blockIndex, final BlockState blockState) {
                final int arrayIndex = (blockIndex >>> (6 - 1)); // blockIndex / (64/2)
                final int valueShift = (blockIndex & (Long.SIZE / 2 - 1)) << 1;

                long value = this.knownBlockCollisionData[arrayIndex];

                value &= ~(0b11L << valueShift);
                value |= blockState.getBlockCollisionBehavior() << valueShift;

                this.knownBlockCollisionData[arrayIndex] = value;
            }

            public void updateKnownBlockInfo(final int blockIndex, final BlockState from, final BlockState to) {
                if (io.papermc.paper.util.CollisionUtil.isSpecialCollidingBlock(from)) {
                    --this.specialCollidingBlocks;
                }
                if (io.papermc.paper.util.CollisionUtil.isSpecialCollidingBlock(to)) {
                    ++this.specialCollidingBlocks;
                }

                if (this.nonEmptyBlockCount == 0) {
                    this.knownBlockCollisionData = null;
                    return;
                }

                if (this.knownBlockCollisionData == null) {
                    this.initKnownDataField();
                }

                final int arrayIndex = (blockIndex >>> (6 - 1)); // blockIndex / (64/2)
                final int valueShift = (blockIndex & (Long.SIZE / 2 - 1)) << 1;

                long value = this.knownBlockCollisionData[arrayIndex];

                value &= ~(0b11L << valueShift);
                value |= to.getBlockCollisionBehavior() << valueShift;

                this.knownBlockCollisionData[arrayIndex] = value;
            }
            // Paper end
        """);
        source.replace("head LevelChunkSection/getFluidState(int, int, int)", "tail LevelChunkSection/getFluidState(int, int, int)", """
                return this.states.get(x, y, z).getFluidState(); // Paper - diff on change - we expect this to be effectively just getType(x, y, z).getFluid(). If this changes we need to check other patches that use IBlockData#getFluid.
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
                this.updateKnownBlockInfo(x | (z << 4) | (y << 8), iblockdata1, state); // Paper
        """);
        source.replace("head LevelChunkSection/recalcBlockCounts()", "head LevelChunkSection/recalcBlockCounts()/a",
        //? if >= 1.19.4 {
            """
                // Paper start - unfuck this
                this.tickingList.clear();
                this.nonEmptyBlockCount = 0;
                this.tickingBlockCount = 0;
                this.tickingFluidCount = 0;
                if (this.maybeHas((BlockState state) -> !state.isAir() || !state.getFluidState().isEmpty())) { // Paper - do not run forEachLocation on clearly empty sections
                this.states.forEachLocation((BlockState iblockdata, int i) -> {
                    FluidState fluid = iblockdata.getFluidState();
        """);
        //?} else {
        /*    """
                // Paper start - unfuck this
                this.tickingList.clear();
                this.nonEmptyBlockCount = 0;
                this.tickingBlockCount = 0;
                this.tickingFluidCount = 0;
                this.states.forEachLocation((BlockState iblockdata, int i) -> {
                    FluidState fluid = iblockdata.getFluidState();
        """);
        *///?}
        source.replace("before LevelChunkSection/recalcBlockCounts()/a/nonEmptyBlockCount", "after LevelChunkSection/recalcBlockCounts()/a/tickingFluidCount", """
                    if (!iblockdata.isAir()) {
                        this.nonEmptyBlockCount = (short) (this.nonEmptyBlockCount + 1);
                        if (iblockdata.isRandomlyTicking()) {
                            this.tickingBlockCount = (short)(this.tickingBlockCount + 1);
                            this.tickingList.add(i, iblockdata);
                        }
                    }
        """);
        source.replace("tail LevelChunkSection/recalcBlockCounts()/a/<init>()", "head LevelChunkSection/recalcBlockCounts()/a/<init>()", """
                    if (!fluid.isEmpty()) {
                        this.nonEmptyBlockCount = (short) (this.nonEmptyBlockCount + 1);
                        if (fluid.isRandomlyTicking()) {
                            this.tickingFluidCount = (short) (this.tickingFluidCount + 1);
                        }
                    }
        """);
        source.replace("before LevelChunkSection/recalcBlockCounts()/a/accept(BlockState, int)", "tail LevelChunkSection/recalcBlockCounts()",
        //? if >= 1.19.4 {
            """
                });
                } // Paper - do not run forEachLocation on clearly empty sections
                // Paper end
                this.initBlockCollisionData(); // Paper
        """);
        //?} else {
        /*    """
                });
                // Paper end
                this.initBlockCollisionData(); // Paper
        """);
        *///?}
        source.replace("before LevelChunkSection/write(FriendlyByteBuf)", "head LevelChunkSection/write(FriendlyByteBuf)",
        //? if >= 1.19.4 {
            """
            // Paper start - Anti-Xray - Add chunk packet info
            @Deprecated @io.papermc.paper.annotation.DoNotUse public void write(FriendlyByteBuf buf) { this.write(buf, null); }
            public void write(FriendlyByteBuf buf, com.destroystokyo.paper.antixray.ChunkPacketInfo<BlockState> chunkPacketInfo) {
        """);
        //?} else {
        /*    """
            // Paper start - Anti-Xray - Add chunk packet info
            @Deprecated public void write(FriendlyByteBuf buf) { this.write(buf, null); } // Notice for updates: Please make sure this method isn't used anywhere
            public void write(FriendlyByteBuf buf, com.destroystokyo.paper.antixray.ChunkPacketInfo<BlockState> chunkPacketInfo) {
        """);
        *///?}
        source.replace("after LevelChunkSection/write(FriendlyByteBuf)/call writeShort", "tail LevelChunkSection/write(FriendlyByteBuf)", """
                this.states.write(buf, chunkPacketInfo, this.bottomBlockY());
                this.biomes.write(buf, null, this.bottomBlockY());
                // Paper end
        """);
    }
}
