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
        source.insert("after LevelChunkSection/biomes", """

            // Paper start - block counting
            private static final it.unimi.dsi.fastutil.ints.IntArrayList FULL_LIST = new it.unimi.dsi.fastutil.ints.IntArrayList(16*16*16);
            static {
                for (int i = 0; i < (16*16*16); ++i) {
                    FULL_LIST.add(i);
                }
            }

            private int specialCollidingBlocks;
            private final ca.spottedleaf.moonrise.common.list.IBlockDataList tickingBlocks = new ca.spottedleaf.moonrise.common.list.IBlockDataList();

            @Override
            public final int moonrise$getSpecialCollidingBlocks() {
                return this.specialCollidingBlocks;
            }

            @Override
            public final ca.spottedleaf.moonrise.common.list.IBlockDataList moonrise$getTickingBlockList() {
                return this.tickingBlocks;
            }
            // Paper end - block counting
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
        source.insert("before LevelChunkSection/setBlockState(int, int, int, BlockState, boolean)/return", """
                // Paper start - block counting
                if (ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.isSpecialCollidingBlock(iblockdata1)) {
                    --this.specialCollidingBlocks;
                }
                if (ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.isSpecialCollidingBlock(state)) {
                    ++this.specialCollidingBlocks;
                }

                if (iblockdata1.isRandomlyTicking()) {
                    this.tickingBlocks.remove(x, y, z);
                }
                if (state.isRandomlyTicking()) {
                    this.tickingBlocks.add(x, y, z, state);
                }
                // Paper end - block counting

        """);
        source.replace("head LevelChunkSection/recalcBlockCounts()", "head LevelChunkSection/recalcBlockCounts()/a", """
                // Paper start - block counting
                // reset, then recalculate
                this.nonEmptyBlockCount = (short)0;
                this.tickingBlockCount = (short)0;
                this.tickingFluidCount = (short)0;
                this.specialCollidingBlocks = (short)0;
                this.tickingBlocks.clear();
        """);
        source.replace("before LevelChunkSection/recalcBlockCounts()/a/nonEmptyBlockCount", "after LevelChunkSection/recalcBlockCounts()/a/tickingFluidCount", """
                if (this.maybeHas((final BlockState state) -> !state.isAir())) {
                    final PalettedContainer.Data<BlockState> data = this.states.data;
                    final Palette<BlockState> palette = data.palette();
                    final int paletteSize = palette.getSize();
                    final net.minecraft.util.BitStorage storage = data.storage();
        """);
        source.replace("tail LevelChunkSection/recalcBlockCounts()/a/<init>(LevelChunkSection)", "head LevelChunkSection/recalcBlockCounts()/a/<init>(LevelChunkSection)", """
                    final it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap<it.unimi.dsi.fastutil.ints.IntArrayList> counts;
                    if (paletteSize == 1) {
                        counts = new it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap<>(1);
                        counts.put(0, FULL_LIST);
                    } else {
                        counts = ((ca.spottedleaf.moonrise.patches.block_counting.BlockCountingBitStorage)storage).moonrise$countEntries();
                    }
        """);
        source.replace("before LevelChunkSection/recalcBlockCounts()/a/accept(BlockState, int)", "after LevelChunkSection/recalcBlockCounts()/a/accept(BlockState, int)/fluid", """
                    for (final java.util.Iterator<it.unimi.dsi.fastutil.ints.Int2ObjectMap.Entry<it.unimi.dsi.fastutil.ints.IntArrayList>> iterator = counts.int2ObjectEntrySet().fastIterator(); iterator.hasNext();) {
                        final it.unimi.dsi.fastutil.ints.Int2ObjectMap.Entry<it.unimi.dsi.fastutil.ints.IntArrayList> entry = iterator.next();
                        final int paletteIdx = entry.getIntKey();
                        final it.unimi.dsi.fastutil.ints.IntArrayList coordinates = entry.getValue();
                        final int paletteCount = coordinates.size();
        """);
        source.replace("before LevelChunkSection/recalcBlockCounts()/a/accept(BlockState, int)/call isAir", "after LevelChunkSection/recalcBlockCounts()/a/accept(BlockState, int)/access tickingBlockCount", """
                        final BlockState state = palette.valueFor(paletteIdx);

                        if (state.isAir()) {
                            continue;
                        }

                        if (ca.spottedleaf.moonrise.patches.collisions.CollisionUtil.isSpecialCollidingBlock(state)) {
                            this.specialCollidingBlocks += paletteCount;
                        }
                        this.nonEmptyBlockCount += paletteCount;
                        if (state.isRandomlyTicking()) {
                            this.tickingBlockCount += paletteCount;
                            final int[] raw = coordinates.elements();

                            java.util.Objects.checkFromToIndex(0, paletteCount, raw.length);
                            for (int i = 0; i < paletteCount; ++i) {
                                this.tickingBlocks.add(raw[i], state);
        """);
        source.insert("before LevelChunkSection/recalcBlockCounts()/a/accept(BlockState, int)/call isEmpty", """
                        final FluidState fluid = state.getFluidState();

        """);
        source.replace("after LevelChunkSection/recalcBlockCounts()/a/accept(BlockState, int)/call isEmpty", "before LevelChunkSection/recalcBlockCounts()/a/accept(BlockState, int)/if [4/4]", """
                            //this.nonEmptyBlockCount += count; // fix vanilla bug: make non empty block count correct
        """);
        source.replace("LevelChunkSection/recalcBlockCounts()/a/accept(BlockState, int)/access tickingFluidCount", """
                                this.tickingFluidCount += paletteCount;
        """);
        source.replace("after LevelChunkSection/recalcBlockCounts()/a/accept(BlockState, int)/if [3/4]", "tail LevelChunkSection/recalcBlockCounts()/a/accept(BlockState, int)", "");
        source.replace("after LevelChunkSection/recalcBlockCounts()/a", "tail LevelChunkSection/recalcBlockCounts()", """
                // Paper end - block counting
        """);
        source.insert("tail LevelChunkSection/read(FriendlyByteBuf)", """
                this.recalcBlockCounts(); // Paper - block counting
        """);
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
