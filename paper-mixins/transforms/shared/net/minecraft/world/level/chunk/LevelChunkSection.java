package io.papermc.paper.transforms.net.minecraft.world.level.chunk;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LevelChunkSection implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("LevelChunkSection/modifiers [1/8]", """
        public class LevelChunkSection implements ca.spottedleaf.moonrise.patches.block_counting.BlockCountingChunkSection { // Paper - block counting
        """);
        source.replace("LevelChunkSection/nonEmptyBlockCount", "    short nonEmptyBlockCount; // Paper - package private\n");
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
        source.replace("LevelChunkSection/<init>(PalettedContainer<BlockState>, PalettedContainerRO<Holder<Biome>>)/states", """
            public LevelChunkSection(final PalettedContainer<BlockState> states, final PalettedContainer<Holder<Biome>> biomes) { // CraftBukkit - read/write
        """);
        source.insert("before LevelChunkSection/<init>(PalettedContainerFactory)", "    @Deprecated @io.papermc.paper.annotation.DoNotUse // Paper - Anti-Xray\n");
        source.replace("LevelChunkSection/<init>(PalettedContainerFactory)/call createForBlockStates", """
                // Paper start - Anti-Xray - Add parameters
                this(containerFactory, null, null, 0);
            }
            public LevelChunkSection(final PalettedContainerFactory containerFactory, final net.minecraft.world.level.Level level, final net.minecraft.world.level.ChunkPos chunkPos, final int chunkSectionY) {
                this.states = containerFactory.createForBlockStates(level, chunkPos, chunkSectionY);
                // Paper end - Anti-Xray - Add parameters
        """);
        source.replace("LevelChunkSection/getFluidState(int, int, int)/call get", """
                return this.states.get(sectionX, sectionY, sectionZ).getFluidState(); // Paper - Perf: Optimise LevelChunk#getFluidState; diff on change - we expect this to be effectively just get(x, y, z).getFluidState(). If this changes we need to check other patches that use BlockBehaviour#getFluidState.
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
        source.insert("before LevelChunkSection/setBlockState(int, int, int, BlockState, boolean)/return", """
                this.updateBlockCallback(sectionX, sectionY, sectionZ, state, previous); // Paper - block counting

        """);
        source.replace("before LevelChunkSection/recalcBlockCounts()/BlockCounter", "after LevelChunkSection/recalcBlockCounts()/BlockCounter/accept(BlockState, int)/access tickingBlockCount", """
                // Paper start - block counting
                // reset, then recalculate
                this.nonEmptyBlockCount = (short)0;
                this.fluidCount = (short)0;
                this.tickingBlockCount = (short)0;
                this.tickingFluidCount = (short)0;
                this.specialCollidingBlocks = (short)0;
                this.tickingBlocks.clear();

                if (this.maybeHas((final BlockState state) -> !state.isAir())) {
                    final PalettedContainer.Data<BlockState> data = this.states.data;
                    final Palette<BlockState> palette = data.palette();
                    final int paletteSize = palette.getSize();
                    final net.minecraft.util.BitStorage storage = data.storage();

                    final java.util.List<ca.spottedleaf.moonrise.patches.block_counting.BlockCountingEntry> counts;
                    if (paletteSize == 1) {
                        counts = new java.util.ArrayList<>(1);
                        counts.add(new ca.spottedleaf.moonrise.patches.block_counting.BlockCountingEntry(FULL_LIST.size(), palette.valueFor(0), FULL_LIST));
                    } else {
                        counts = ((ca.spottedleaf.moonrise.patches.block_counting.BlockCountingBitStorage)storage).moonrise$countBlocks(palette);
                    }

                    for (int i = 0, len = counts.size(); i < len; ++i) {
                        final ca.spottedleaf.moonrise.patches.block_counting.BlockCountingEntry blockCountingEntry = counts.get(i);
                        final int paletteCount = blockCountingEntry.count;
                        final BlockState state = blockCountingEntry.state;

                        if (state.isAir()) {
                            continue;
                        }

                        if (ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.isSpecialCollidingBlock(state)) {
                            this.specialCollidingBlocks += (short)paletteCount;
                        }
                        this.nonEmptyBlockCount += (short)paletteCount;
                        if (state.isRandomlyTicking()) {
                            final it.unimi.dsi.fastutil.shorts.ShortArrayList coordinates = blockCountingEntry.coords;
                            this.tickingBlockCount += (short) paletteCount;
                            final short[] raw = coordinates.elements();
                            final int rawLen = raw.length;

                            final ca.spottedleaf.moonrise.common.list.ShortList tickingBlocks = this.tickingBlocks;

                            tickingBlocks.setMinCapacity(Math.min((rawLen + tickingBlocks.size()) * 3 / 2, 16 * 16 * 16));

                            java.util.Objects.checkFromToIndex(0, paletteCount, raw.length);
                            for (int k = 0; k < paletteCount; ++k) {
                                tickingBlocks.add(raw[k]);
        """);
        if (source.version().equals("26.3")) {
            source.insert("after LevelChunkSection/recalcBlockCounts()/BlockCounter/accept(BlockState, int)/if [2/4]", "                }\n");
            source.replace("before LevelChunkSection/recalcBlockCounts()/BlockCounter/accept(BlockState, int)/call getFluidState", "after LevelChunkSection/recalcBlockCounts()/BlockCounter/accept(BlockState, int)/if [4/4]", """
                            final FluidState fluid = state.getFluidState();

                            if (!fluid.isEmpty()) {
                                this.fluidCount += (short)paletteCount;
                                if (fluid.isRandomlyTicking()) {
                                    this.tickingFluidCount += (short)paletteCount;
            """);
        } else {
            source.insert("after LevelChunkSection/recalcBlockCounts()/BlockCounter/accept(BlockState, int)/if [2/4]", """
                            }

                            final FluidState fluid = state.getFluidState();
            """);
            source.replace("before LevelChunkSection/recalcBlockCounts()/BlockCounter/accept(BlockState, int)/call getFluidState", "after LevelChunkSection/recalcBlockCounts()/BlockCounter/accept(BlockState, int)/if [4/4]", """
                            if (!fluid.isEmpty()) {
                                this.fluidCount += (short)paletteCount;
                                if (fluid.isRandomlyTicking()) {
                                    this.tickingFluidCount += (short)paletteCount;
            """);
        }
        source.replace("after LevelChunkSection/recalcBlockCounts()/BlockCounter", "after LevelChunkSection/recalcBlockCounts()/access tickingFluidCount", """
                // Paper end - block counting
        """);
        if (source.version().equals("26.3")) {
            source.insert("tail LevelChunkSection/read(FriendlyByteBuf)", """
                    // Paper start - block counting
                    this.isClient = true;
                    // force has special colliding blocks to be true
                    this.specialCollidingBlocks = this.nonEmptyBlockCount != (short)0 && this.maybeHas(ca.spottedleaf.moonrise.patches.collisions.CollisionUtil::isSpecialCollidingBlock) ? CLIENT_FORCED_SPECIAL_COLLIDING_BLOCKS : (short)0;
                    // Paper end - block counting
            """);
        } else {
            source.insert("after LevelChunkSection/readBiomes(FriendlyByteBuf)/assignment", """
                    // Paper start - block counting
                    this.isClient = true;
                    // force has special colliding blocks to be true
                    this.specialCollidingBlocks = this.nonEmptyBlockCount != (short)0 && this.maybeHas(ca.spottedleaf.moonrise.patches.collisions.CollisionUtil::isSpecialCollidingBlock) ? CLIENT_FORCED_SPECIAL_COLLIDING_BLOCKS : (short)0;
                    // Paper end - block counting
            """);
        }
        source.insert("before LevelChunkSection/write(FriendlyByteBuf)", "    @Deprecated @io.papermc.paper.annotation.DoNotUse // Paper - Anti-Xray\n");
        source.insert("before LevelChunkSection/write(FriendlyByteBuf)/access nonEmptyBlockCount", """
                // Paper start - Anti-Xray - Add parameters
                this.write(buffer, null, 0);
            }
            public void write(final FriendlyByteBuf buffer, final io.papermc.paper.antixray.ChunkPacketInfo<BlockState> chunkPacketInfo, final int chunkSectionIndex) {
                // Paper end - Anti-Xray - Add parameters
        """);
        source.replace("before LevelChunkSection/write(FriendlyByteBuf)/access states", "after LevelChunkSection/write(FriendlyByteBuf)/access biomes", """
                this.states.write(buffer, chunkPacketInfo, chunkSectionIndex); // Paper - Anti-Xray
                this.biomes.write(buffer, null, chunkSectionIndex); // Paper - Anti-Xray
        """);
        if (source.version().equals("26.3")) {
            source.replace("before LevelChunkSection/fillBiomesFromNoise(BiomeResolver, int, int, int)", "after LevelChunkSection/fillBiomesFromNoise(BiomeResolver, int, int, int)/size", """
                // CraftBukkit start
                public void setNoiseBiome(int quartX, int quartY, int quartZ, Holder<Biome> biome) {
                    this.biomes.set(quartX, quartY, quartZ, biome);
                }
                // CraftBukkit end
            """);
            source.replace("before LevelChunkSection/fillBiomesFromNoise(BiomeResolver, int, int, int)/x", "after LevelChunkSection/fillBiomesFromNoise(BiomeResolver, int, int, int)/call getNoiseBiome", """
                public void fillBiomesFromNoise(final BiomeResolver biomeResolver, final int quartMinX, final int quartMinY, final int quartMinZ) {
                    // Paper start - optimise chunk generation
                    // Seed the palette with the biome at (0, 0, 0) and fill every other position once, so that
                    // every palette entry is present in the generated section. This also keeps uniform sections
                    // in a single-value palette instead of retaining an unused default biome.
                    // Sampling order must match Vanilla, as the RTree caches the last result (MC-241546).
                    final Holder<Biome> first = biomeResolver.getNoiseBiome(quartMinX, quartMinY, quartMinZ);
                    final PalettedContainer<Holder<Biome>> newBiomes = new PalettedContainer<>(first, this.biomes.strategy, null); // Paper - Anti-Xray

                    for (int x = 0; x < 4; ++x) {
                        for (int y = 0; y < 4; ++y) {
                            // Skip (0, 0, 0): the initial value already fills it, so do not sample it again.
                            final int startZ = x == 0 && y == 0 ? 1 : 0;
                            for (int z = startZ; z < 4; ++z) {
                                // Avoid reading the old value.
                                newBiomes.set(
                                    (y << 4) | (z << 2) | x,
                                    biomeResolver.getNoiseBiome(quartMinX + x, quartMinY + y, quartMinZ + z)
                                );
            """);
            source.insert("after LevelChunkSection/fillBiomesFromNoise(BiomeResolver, int, int, int)/assignment", "        // Paper end - optimise chunk generation\n");
        } else {
            source.insert("before LevelChunkSection/fillBiome(BiomeResolver, int, int, int)", """
                // CraftBukkit start
                public void setBiome(final int x, final int y, final int z, final Holder<Biome> biome) {
                    this.biomes.set(x, y, z, biome);
                }
                // CraftBukkit end

            """);
        }
    }
}
