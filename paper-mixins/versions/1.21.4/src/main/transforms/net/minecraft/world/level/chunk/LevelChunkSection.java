package io.papermc.paper.transforms.net.minecraft.world.level.chunk;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LevelChunkSection implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before LevelChunkSection", "head LevelChunkSection", """
        public class LevelChunkSection implements ca.spottedleaf.moonrise.patches.block_counting.BlockCountingChunkSection { // Paper - block counting
        """);
        source.replace("LevelChunkSection/nonEmptyBlockCount", """
            short nonEmptyBlockCount; // Paper - package private
        """);
        source.replace("LevelChunkSection/biomes", """
            private PalettedContainer<Holder<Biome>> biomes; // CraftBukkit - read/write

            // Paper start - block counting
            private static final it.unimi.dsi.fastutil.shorts.ShortArrayList FULL_LIST = new it.unimi.dsi.fastutil.shorts.ShortArrayList(16*16*16);
            static {
                for (short i = 0; i < (16*16*16); ++i) {
                    FULL_LIST.add(i);
                }
            }

            private boolean isClient;
            private static final short CLIENT_FORCED_SPECIAL_COLLIDING_BLOCKS = (short)9999;
            private short specialCollidingBlocks;
            private final ca.spottedleaf.moonrise.common.list.ShortList tickingBlocks = new ca.spottedleaf.moonrise.common.list.ShortList();

            @Override
            public final boolean moonrise$hasSpecialCollidingBlocks() {
                return this.specialCollidingBlocks != 0;
            }

            @Override
            public final ca.spottedleaf.moonrise.common.list.ShortList moonrise$getTickingBlockList() {
                return this.tickingBlocks;
            }
            // Paper end - block counting
        """);
        source.replace("before LevelChunkSection/<init>(PalettedContainer<BlockState>, PalettedContainerRO<Holder<Biome>>)", "after LevelChunkSection/<init>(PalettedContainer<BlockState>, PalettedContainerRO<Holder<Biome>>)/biomes", """
            public LevelChunkSection(PalettedContainer<BlockState> states, PalettedContainer<Holder<Biome>> biomes) { // CraftBukkit - read/write
        """);
        source.insert("before LevelChunkSection/<init>(Registry<Biome>)", """
            // Paper start - Anti-Xray - Add parameters
            @Deprecated @io.papermc.paper.annotation.DoNotUse
        """);
        source.replace("head LevelChunkSection/<init>(Registry<Biome>)", "tail LevelChunkSection/<init>(Registry<Biome>)", """
                this(biomeRegistry, null, null, 0);
            }
            public LevelChunkSection(Registry<Biome> biomeRegistry, net.minecraft.world.level.Level level, net.minecraft.world.level.ChunkPos chunkPos, int chunkSectionY) {
                // Paper end - Anti-Xray
                this.states = new PalettedContainer<>(Block.BLOCK_STATE_REGISTRY, Blocks.AIR.defaultBlockState(), PalettedContainer.Strategy.SECTION_STATES, level == null || level.chunkPacketBlockController == null ? null : level.chunkPacketBlockController.getPresetBlockStates(level, chunkPos, chunkSectionY)); // Paper - Anti-Xray - Add preset block states
                this.biomes = new PalettedContainer<>(biomeRegistry.asHolderIdMap(), biomeRegistry.getOrThrow(Biomes.PLAINS), PalettedContainer.Strategy.SECTION_BIOMES, null); // Paper - Anti-Xray - Add preset biomes
        """);
        source.replace("head LevelChunkSection/getFluidState(int, int, int)", "tail LevelChunkSection/getFluidState(int, int, int)", """
                return this.states.get(x, y, z).getFluidState(); // Paper - Perf: Optimise Chunk#getFluid; diff on change - we expect this to be effectively just getType(x, y, z).getFluid(). If this changes we need to check other patches that use IBlockData#getFluid.
        """);
        source.insert("before LevelChunkSection/setBlockState(int, int, int, BlockState, boolean)", """
            // Paper start - block counting
            private void updateBlockCallback(final int x, final int y, final int z, final BlockState newState,
                                             final BlockState oldState) {
                if (oldState == newState) {
                    return;
                }

                if (this.isClient) {
                    if (ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.isSpecialCollidingBlock(newState)) {
                        this.specialCollidingBlocks = CLIENT_FORCED_SPECIAL_COLLIDING_BLOCKS;
                    }
                    return;
                }

                final boolean isSpecialOld = ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.isSpecialCollidingBlock(oldState);
                final boolean isSpecialNew = ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.isSpecialCollidingBlock(newState);
                if (isSpecialOld != isSpecialNew) {
                    if (isSpecialOld) {
                        --this.specialCollidingBlocks;
                    } else {
                        ++this.specialCollidingBlocks;
                    }
                }

                final boolean oldTicking = oldState.isRandomlyTicking();
                final boolean newTicking = newState.isRandomlyTicking();
                if (oldTicking != newTicking) {
                    final ca.spottedleaf.moonrise.common.list.ShortList tickingBlocks = this.tickingBlocks;
                    final short position = (short)(x | (z << 4) | (y << (4+4)));

                    if (oldTicking) {
                        tickingBlocks.remove(position);
                    } else {
                        tickingBlocks.add(position);
                    }
                }
            }
            // Paper end - block counting

        """);
        source.replace("LevelChunkSection/setBlockState(int, int, int, BlockState, boolean)/use fluidState", """
                if (!!fluidState.isRandomlyTicking()) { // Paper - block counting
        """);
        source.replace("LevelChunkSection/setBlockState(int, int, int, BlockState, boolean)/use fluidState1", """
                if (!!fluidState1.isRandomlyTicking()) { // Paper - block counting
        """);
        source.insert("before LevelChunkSection/setBlockState(int, int, int, BlockState, boolean)/return", """
                this.updateBlockCallback(x, y, z, state, blockState); // Paper - block counting

        """);
        source.replace("head LevelChunkSection/recalcBlockCounts()", "after LevelChunkSection/recalcBlockCounts()/BlockCounter/accept(BlockState, int)/access tickingBlockCount", """
                // Paper start - block counting
                // reset, then recalculate
                this.nonEmptyBlockCount = (short)0;
                this.tickingBlockCount = (short)0;
                this.tickingFluidCount = (short)0;
                this.specialCollidingBlocks = (short)0;
                this.tickingBlocks.clear();

                if (this.maybeHas((final BlockState state) -> !state.isAir())) {
                    final PalettedContainer.Data<BlockState> data = this.states.data;
                    final Palette<BlockState> palette = data.palette();
                    final int paletteSize = palette.getSize();
                    final net.minecraft.util.BitStorage storage = data.storage();

                    final it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap<it.unimi.dsi.fastutil.shorts.ShortArrayList> counts;
                    if (paletteSize == 1) {
                        counts = new it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap<>(1);
                        counts.put(0, FULL_LIST);
                    } else {
                        counts = ((ca.spottedleaf.moonrise.patches.block_counting.BlockCountingBitStorage)storage).moonrise$countEntries();
                    }

                    for (final java.util.Iterator<it.unimi.dsi.fastutil.ints.Int2ObjectMap.Entry<it.unimi.dsi.fastutil.shorts.ShortArrayList>> iterator = counts.int2ObjectEntrySet().fastIterator(); iterator.hasNext();) {
                        final it.unimi.dsi.fastutil.ints.Int2ObjectMap.Entry<it.unimi.dsi.fastutil.shorts.ShortArrayList> entry = iterator.next();
                        final int paletteIdx = entry.getIntKey();
                        final it.unimi.dsi.fastutil.shorts.ShortArrayList coordinates = entry.getValue();
                        final int paletteCount = coordinates.size();

                        final BlockState state = palette.valueFor(paletteIdx);

                        if (state.isAir()) {
                            continue;
                        }

                        if (ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.isSpecialCollidingBlock(state)) {
                            this.specialCollidingBlocks += (short)paletteCount;
                        }
                        this.nonEmptyBlockCount += (short)paletteCount;
                        if (state.isRandomlyTicking()) {
                            this.tickingBlockCount += (short)paletteCount;
                            final short[] raw = coordinates.elements();
                            final int rawLen = raw.length;

                            final ca.spottedleaf.moonrise.common.list.ShortList tickingBlocks = this.tickingBlocks;

                            tickingBlocks.setMinCapacity(Math.min((rawLen + tickingBlocks.size()) * 3 / 2, 16*16*16));

                            java.util.Objects.checkFromToIndex(0, paletteCount, raw.length);
                            for (int i = 0; i < paletteCount; ++i) {
                                tickingBlocks.add(raw[i]);
        """);
        source.replace("before LevelChunkSection/recalcBlockCounts()/BlockCounter/accept(BlockState, int)/call isEmpty", "after LevelChunkSection/recalcBlockCounts()/BlockCounter/accept(BlockState, int)/access tickingFluidCount", """
                        final FluidState fluid = state.getFluidState();

                        if (!fluid.isEmpty()) {
                            //this.nonEmptyBlockCount += count; // fix vanilla bug: make non-empty block count correct
                            if (fluid.isRandomlyTicking()) {
                                this.tickingFluidCount += (short)paletteCount;
        """);
        source.replace("after LevelChunkSection/recalcBlockCounts()/BlockCounter", "tail LevelChunkSection/recalcBlockCounts()", """
                // Paper end - block counting
        """);
        source.insert("tail LevelChunkSection/read(FriendlyByteBuf)", """
                // Paper start - block counting
                this.isClient = true;
                // force has special colliding blocks to be true
                this.specialCollidingBlocks = this.nonEmptyBlockCount != (short)0 && this.maybeHas(ca.spottedleaf.moonrise.patches.collisions.CollisionUtil::isSpecialCollidingBlock) ? CLIENT_FORCED_SPECIAL_COLLIDING_BLOCKS : (short)0;
                // Paper end - block counting
        """);
        source.insert("before LevelChunkSection/write(FriendlyByteBuf)", """
            // Paper start - Anti-Xray - Add chunk packet info
            @Deprecated @io.papermc.paper.annotation.DoNotUse
        """);
        source.insert("head LevelChunkSection/write(FriendlyByteBuf)", """
                this.write(buffer, null, 0);
            }
            public void write(FriendlyByteBuf buffer, io.papermc.paper.antixray.ChunkPacketInfo<BlockState> chunkPacketInfo, int chunkSectionIndex) {
        """);
        source.replace("before LevelChunkSection/write(FriendlyByteBuf)/access states", "tail LevelChunkSection/write(FriendlyByteBuf)", """
                this.states.write(buffer, chunkPacketInfo, chunkSectionIndex);
                this.biomes.write(buffer, null, chunkSectionIndex);
                // Paper end - Anti-Xray
        """);
        source.insert("after LevelChunkSection/getNoiseBiome(int, int, int)", """
            // CraftBukkit start
            public void setBiome(int i, int j, int k, Holder<Biome> biome) {
                this.biomes.set(i, j, k, biome);
            }
            // CraftBukkit end
        """);
    }
}
