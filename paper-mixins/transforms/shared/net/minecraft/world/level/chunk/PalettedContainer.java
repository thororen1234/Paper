package io.papermc.paper.transforms.net.minecraft.world.level.chunk;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PalettedContainer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before PalettedContainer/data", "after PalettedContainer/string_literal", """
            public volatile PalettedContainer.Data<T> data; // Paper - optimise collisions - public
            public final Strategy<T> strategy; // Paper - optimise chunk generation - public
            private final T @Nullable [] presetValues; // Paper - Anti-Xray - Add preset values
            //private final ThreadingDetector threadingDetector = new ThreadingDetector("PalettedContainer"); // Paper - unused
        """);
        source.replace("PalettedContainer/acquire()/call checkAndLock", """
                // this.threadingDetector.checkAndLock(); // Paper - disable this - use proper synchronization
        """);
        source.replace("PalettedContainer/release()/call checkAndUnlock", """
                // this.threadingDetector.checkAndUnlock(); // Paper - disable this - use proper synchronization
        """);
        source.insert("before PalettedContainer/codecRW(Codec<T>, Strategy<T>, T)", "    @Deprecated @io.papermc.paper.annotation.DoNotUse // Paper - Anti-Xray\n");
        source.replace("PalettedContainer/codecRW(Codec<T>, Strategy<T>, T)/unpacker", """
                // Paper start - Anti-Xray - Add preset values
                return codecRW(elementCodec, strategy, defaultValue, null);
            }
            public static <T> Codec<PalettedContainer<T>> codecRW(final Codec<T> elementCodec, final Strategy<T> strategy, final T defaultValue,
                                                                  final T @Nullable [] presetValues) {
                // Paper end - Anti-Xray - Add preset values
                PalettedContainerRO.Unpacker<T, PalettedContainer<T>> unpacker = (strategy1, packedData) -> unpack(strategy1, packedData, defaultValue, presetValues); // Paper - Anti-Xray
        """);
        source.replace("PalettedContainer/codecRO(Codec<T>, Strategy<T>, T)/call map", """
                PalettedContainerRO.Unpacker<T, PalettedContainerRO<T>> unpacker = (s, data) -> unpack(s, data, defaultValue, null).map(e -> (PalettedContainerRO<T>)e); // Paper - Anti-Xray - Add preset values
        """);
        source.replace("PalettedContainer/<init>(Strategy<T>, Configuration, BitStorage, Palette<T>)/storage", """
            // Paper start - optimise palette reads
            private static <T> T readPalette(final PalettedContainer.Data<T> data, final int paletteIdx) {
                final Palette<T> palette = data.palette;
                if (palette instanceof ca.spottedleaf.moonrise.patches.fast_palette.FastHashMapPalette<T> hashMapPalette) {
                    return hashMapPalette.valueFor(paletteIdx);
                }
                return palette.valueFor(paletteIdx);
            }
            // Paper end - optimise palette reads

            // Paper start - Anti-Xray - Add preset values
            private PalettedContainer(final Strategy<T> strategy, final Configuration dataConfiguration, final BitStorage storage, final Palette<T> palette,
                                      final List<T> values, final T defaultValue, final T @Nullable [] presetValues) {
                this.presetValues = presetValues;
                // Paper end - Anti-Xray - Add preset values
        """);
        source.insert("after PalettedContainer/<init>(Strategy<T>, Configuration, BitStorage, Palette<T>)/new PalettedContainer.Data<>", """
                // Paper start - Anti-Xray
                if (presetValues != null
                    && (dataConfiguration instanceof Configuration.Simple simpleFactory && simpleFactory.factory() == Strategy.SINGLE_VALUE_PALETTE_FACTORY
                    ? this.data.palette.valueFor(0) != defaultValue
                    : !(dataConfiguration instanceof Configuration.Global))) {
                    // In 1.18 Mojang unfortunately removed code that already handled possible resize operations on read from disk for us
                    // We readd this here but in a smarter way than it was before
                    int maxSize = 1 << dataConfiguration.bitsInMemory();

                    for (int i = 0; i < presetValues.length; i++) {
                        if (this.data.palette.getSize() >= maxSize) {
                            java.util.Set<T> allValues = new java.util.HashSet<>(values);
                            int duplicates = values.size() - allValues.size();
                            allValues.addAll(Arrays.asList(presetValues));
                            int newBits = net.minecraft.util.Mth.ceillog2(allValues.size() + duplicates);

                            if (newBits > dataConfiguration.bitsInMemory()) {
                                this.onResize(newBits, null);
                            } else {
                                for (int j = i; j < presetValues.length; j++) {
                                    this.data.palette.idFor(presetValues[j], this);
                                }
                            }

                            break;
                        }

                        this.data.palette.idFor(presetValues[i], this);
                    }
                }
                // Paper end - Anti-Xray
        """);
        source.replace("PalettedContainer/<init>(PalettedContainer<T>)/source", """
            private PalettedContainer(final PalettedContainer<T> source, final T @Nullable [] presetValues) { // Paper - Anti-Xray - Add preset values
                this.presetValues = presetValues; // Paper - Anti-Xray - Add preset values
        """);
        source.insert("before PalettedContainer/<init>(T, Strategy<T>)", "    @Deprecated @io.papermc.paper.annotation.DoNotUse // Paper - Anti-Xray\n");
        if (source.version().equals("26.3")) {
            source.insert("before PalettedContainer/<init>(T, Strategy<T>)/use strategy", """
                    // Paper start - Anti-Xray - Add preset values
                    this(initialValue, strategy, null);
                }
                public PalettedContainer(final T initialValue, final Strategy<T> strategy, final T @Nullable [] presetValues) {
                    this.presetValues = presetValues;
                    // Paper end - Anti-Xray
            """);
        } else {
            source.replace("PalettedContainer/<init>(T, Strategy<T>)/call this", """
                    // Paper start - Anti-Xray - Add preset values
                    this(initialValue, strategy, null);
                }
                public PalettedContainer(final T initialValue, final Strategy<T> strategy, final T @Nullable [] presetValues) {
                    this(initialValue, strategy, 0, presetValues);
                    // Paper end - Anti-Xray - Add preset values
            """);
            source.insert("before PalettedContainer/<init>(T, Strategy<T>, int)", "    @Deprecated @io.papermc.paper.annotation.DoNotUse // Paper - Anti-Xray\n");
            source.insert("before PalettedContainer/<init>(T, Strategy<T>, int)/use strategy", """
                    // Paper start - Anti-Xray - Add preset values
                    this(initialValue, strategy, dataBits, null);
                }
                public PalettedContainer(final T initialValue, final Strategy<T> strategy, final int dataBits, final T @Nullable [] presetValues) {
                    this.presetValues = presetValues;
                    // Paper end - Anti-Xray - Add preset values
            """);
            source.insert("before PalettedContainer/<init>(Strategy<T>, int)/use strategy", """
                    this.presetValues = null; // Paper - Anti-Xray - Add preset values
            """);
        }
        source.insert("before PalettedContainer/onResize(int, T)", """
            // Paper start - Anti-Xray
            private void addPresetValues() {
                if (this.presetValues != null && !(this.data.configuration() instanceof Configuration.Global)) {
                    for (T presetValue : this.presetValues) {
                        this.data.palette.idFor(presetValue, this);
                    }
                }
            }
            // Paper end - Anti-Xray

        """);
        source.replace("PalettedContainer/onResize(int, T)/bits", """
            public synchronized int onResize(int bits, final T lastAddedValue) { // Paper - synchronize // Paper start - Anti-Xray - remove final
        """);
        source.insert("before PalettedContainer/onResize(int, T)/call createOrReuseData", """
                // Paper start - Anti-Xray - Add preset values
                if (this.presetValues != null && lastAddedValue != null && oldData.configuration() instanceof Configuration.Simple simpleFactory && simpleFactory.factory() == Strategy.SINGLE_VALUE_PALETTE_FACTORY) {
                    int duplicates = 0;
                    List<T> presetValues = Arrays.asList(this.presetValues);
                    duplicates += presetValues.contains(lastAddedValue) ? 1 : 0;
                    duplicates += presetValues.contains(oldData.palette.valueFor(0)) ? 1 : 0;
                    final int size = 1 << this.strategy.getConfigurationForBitCount(bits).bitsInMemory();
                    bits = net.minecraft.util.Mth.ceillog2(size + presetValues.size() - duplicates);
                }
                // Paper end - Anti-Xray
        """);
        source.replace("PalettedContainer/onResize(int, T)/call idFor", """
                // Paper start - Anti-Xray
                this.addPresetValues();
                return lastAddedValue == null ? -1 : newData.palette.idFor(lastAddedValue, PaletteResize.noResizeExpected());
                // Paper end - Anti-Xray
        """);
        source.insert("after PalettedContainer/onResize(int, T)", "    // Paper end - Anti-Xray\n");
        source.replace("PalettedContainer/getAndSet(int, int, int, T)/x", """
            public synchronized T getAndSet(final int x, final int y, final int z, final T value) { // Paper - synchronize
        """);
        source.replace("before PalettedContainer/getAndSet(int, T)/call idFor", "after PalettedContainer/getAndSet(int, T)/call valueFor", """
                // Paper start - optimise palette reads
                final int paletteIdx = this.data.palette.idFor(value, this);
                final PalettedContainer.Data<T> data = this.data;
                final int prev = data.storage.getAndSet(index, paletteIdx);
                return readPalette(data, prev);
                // Paper end - optimise palette reads
        """);
        source.replace("PalettedContainer/set(int, int, int, T)/x", """
            public synchronized void set(final int x, final int y, final int z, final T value) { // Paper - synchronize
        """);
        source.replace("PalettedContainer/set(int, T)/index", "    public void set(final int index, final T value) { // Paper - optimise chunk generation - public\n");
        source.replace("before PalettedContainer/get(int)", "after PalettedContainer/get(int)/call get", """
            public T get(final int index) { // Paper - public
                // Paper start - optimise palette reads
                final PalettedContainer.Data<T> data = this.data;
                return readPalette(data, data.storage.get(index));
                // Paper end - optimise palette reads
        """);
        source.replace("PalettedContainer/read(FriendlyByteBuf)/buffer", "    public synchronized void read(final FriendlyByteBuf buffer) { // Paper - synchronize\n");
        source.insert("after PalettedContainer/read(FriendlyByteBuf)/assignment", """
                    this.addPresetValues(); // Paper - Anti-Xray - Add preset values (inefficient, but this isn't used by the server)
        """);
        source.replace("PalettedContainer/write(FriendlyByteBuf)/buffer", """
            @Deprecated @io.papermc.paper.annotation.DoNotUse // Paper - Anti-Xray
            public synchronized void write(final FriendlyByteBuf buffer) { // Paper - synchronize
                // Paper start - Anti-Xray - add parameters
                this.write(buffer, null, 0);
            }
            @Override
            public synchronized void write(final FriendlyByteBuf buffer, final io.papermc.paper.antixray.@Nullable ChunkPacketInfo<T> chunkPacketInfo,
                                           final int chunkSectionIndex) { // Paper - synchronize
                // Paper end - Anti-Xray - add parameters
        """);
        source.replace("PalettedContainer/write(FriendlyByteBuf)/call write", """
                    // Paper start - Anti-Xray
                    this.data.write(buffer, this.strategy.globalMap(), chunkPacketInfo, chunkSectionIndex);
                    if (chunkPacketInfo != null) {
                        chunkPacketInfo.setPresetValues(chunkSectionIndex, this.presetValues);
                    }
                    // Paper end - Anti-Xray
        """);
        source.replace("PalettedContainer/unpack(Strategy<T>, PalettedContainerRO.PackedData<T>)/strategy", """
            public static <T> DataResult<PalettedContainer<T>> unpack(final Strategy<T> strategy, final PalettedContainerRO.PackedData<T> discData, final T defaultValue, final T @Nullable [] presetValues) { // Paper - Anti-Xray
        """);
        if (source.version().equals("26.3")) {
            source.replace("PalettedContainer/unpack(Strategy<T>, PalettedContainerRO.PackedData<T>)/call success", """
                    return DataResult.success(new PalettedContainer<>(strategy, storedConfiguration, storage, palette, paletteEntries, defaultValue, presetValues)); // Paper - Anti-Xray - Add preset values
                }

                // Paper start - optimise PalettedContainer packing
                private static final ThreadLocal<ca.spottedleaf.moonrise.patches.bitstorage.PaletteReadoutCache> READOUT_CACHE = ThreadLocal.withInitial(() -> {
                    return new ca.spottedleaf.moonrise.patches.bitstorage.PaletteReadoutCache();
                });
                private static final boolean DEBUG_PACKING = false;
                private static <T> void validate(List<T> palette, long[] data, int bits,
                                                 BitStorage againstStorage, Palette<T> againstPalette) {
                    BitStorage storage = data == null ? new ZeroBitStorage(againstStorage.getSize()) :
                        new SimpleBitStorage(bits, againstStorage.getSize(), data);

                    for (int i = 0; i < storage.getSize(); ++i) {
                        T expect = againstPalette.valueFor(againstStorage.get(i));
                        T got = palette.get(storage.get(i));

                        if (expect != got) {
                            throw new IllegalStateException();
                        }
                    }
            """);
            source.insert("after PalettedContainer/unpack(Strategy<T>, PalettedContainerRO.PackedData<T>)", "    // Paper end - optimise PalettedContainer packing\n");
        } else {
            source.replace("PalettedContainer/unpack(Strategy<T>, PalettedContainerRO.PackedData<T>)/call success", """
                    return DataResult.success(new PalettedContainer<>(strategy, storedConfiguration, storage, palette, paletteEntries, defaultValue, presetValues)); // Paper - Anti-Xray - Add preset values
            """);
            source.insert("before PalettedContainer/pack(Strategy<T>)", """
                // Paper start - optimise PalettedContainer packing
                private static final ThreadLocal<ca.spottedleaf.moonrise.patches.bitstorage.PaletteReadoutCache> READOUT_CACHE = ThreadLocal.withInitial(() -> {
                    return new ca.spottedleaf.moonrise.patches.bitstorage.PaletteReadoutCache();
                });
                private static final boolean DEBUG_PACKING = false;
                private static <T> void validate(List<T> palette, long[] data, int bits,
                                                 BitStorage againstStorage, Palette<T> againstPalette) {
                    BitStorage storage = data == null ? new ZeroBitStorage(againstStorage.getSize()) :
                        new SimpleBitStorage(bits, againstStorage.getSize(), data);

                    for (int i = 0; i < storage.getSize(); ++i) {
                        T expect = againstPalette.valueFor(againstStorage.get(i));
                        T got = palette.get(storage.get(i));

                        if (expect != got) {
                            throw new IllegalStateException();
                        }
                    }
                }
                // Paper end - optimise PalettedContainer packing

            """);
        }
        source.replace("PalettedContainer/pack(Strategy<T>)/strategy", """
            public synchronized PalettedContainerRO.PackedData<T> pack(final Strategy<T> strategy) { // Paper - synchronize
                // Paper start - optimise PalettedContainer packing
        """);
        source.replace("before PalettedContainer/pack(Strategy<T>)/currentStorage", "after PalettedContainer/pack(Strategy<T>)/call of", """
                    final PalettedContainer.Data<T> data = this.data;

                    final BitStorage storage = data.storage();
                    final Palette<T> palette = data.palette();

                    final ca.spottedleaf.moonrise.patches.bitstorage.PaletteReadoutCache readoutCache = READOUT_CACHE.get();

                    final boolean zero = !readoutCache.readout(storage, palette);

                    final int newPaletteSize = zero ? 1 : readoutCache.newPaletteCount;
                    final List<T> newPalette = new java.util.ArrayList<>(newPaletteSize);
                    final long[] dataArray;
                    final Configuration configuration = strategy.getConfigurationForPaletteSize(newPaletteSize);
                    final int bitsToUse = configuration.bitsInStorage();
                    if (zero) {
                        newPalette.add(palette.valueFor(0));
                        if (bitsToUse == 0) {
                            dataArray = null;
                        } else {
                            dataArray = new SimpleBitStorage(bitsToUse, storage.getSize()).getRaw();
                        }
        """);
        source.replace("PalettedContainer/pack(Strategy<T>)/call empty", """
                        if (bitsToUse != 0 && newPaletteSize == palette.getSize() && bitsToUse == storage.getBits()) {
                            // palette and bits are identical, so we can just use the old data

                            final List<T> oldPalette = new java.util.ArrayList<>(newPaletteSize);
                            for (int i = 0; i < newPaletteSize; ++i) {
                                oldPalette.add(palette.valueFor(i));
                            }

                            // avoid holding references to palette entries
                            Arrays.fill(readoutCache.newPalette, 0, newPaletteSize, null);

                            // we need to use the copy cache here, as some bad mods may write to the container off-thread which
                            // may leave the palette desynced

                            final long[] cpy = Arrays.copyOf(readoutCache.copyCache, storage.getRaw().length);

                            if (DEBUG_PACKING) {
                                validate(oldPalette, cpy, bitsToUse, storage, palette);
                            }

                            return new PalettedContainerRO.PackedData<>(oldPalette, Optional.of(Arrays.stream(cpy)), bitsToUse);
                        } else {
                            final Object[] newPaletteRaw = readoutCache.newPalette;
                            java.util.Objects.checkFromToIndex(0, readoutCache.newPaletteCount, newPaletteRaw.length);
                            for (int i = 0, len = readoutCache.newPaletteCount; i < len; ++i) {
                                final T entry = (T)newPaletteRaw[i];
                                // avoid holding references to palette entries
                                newPaletteRaw[i] = null;
                                newPalette.add(entry);
                            }

                            if (bitsToUse == 0) {
                                dataArray = null;
                            } else {
                                dataArray = readoutCache.repack(bitsToUse, storage.getSize()).getRaw();
                            }
                        }
        """);
        source.replace("PalettedContainer/pack(Strategy<T>)/call getEntries", """
                    if (DEBUG_PACKING) {
                        validate(newPalette, dataArray, bitsToUse, storage, palette);
                    }

                    // why does this trash use streams...?
                    return new PalettedContainerRO.PackedData<>(newPalette, dataArray == null ? Optional.empty() : Optional.of(Arrays.stream(dataArray)), bitsToUse);
        """);
        source.insert("after PalettedContainer/pack(Strategy<T>)/try", "        // Paper end - optimise PalettedContainer packing\n");
        source.replace("PalettedContainer/copy()/new PalettedContainer<>", """
                return new PalettedContainer<>(this, this.presetValues); // Paper - Anti-Xray - Add preset values
        """);
        source.replace("PalettedContainer/recreate()/call valueFor", """
                return new PalettedContainer<>(this.data.palette.valueFor(0), this.strategy, this.presetValues); // Paper - Anti-Xray - Add preset values
        """);
        if (source.version().equals("26.4.1")) {
            source.replace("PalettedContainer/recreate(T, int)/new PalettedContainer<>", """
                    return new PalettedContainer<>(initialValue, this.strategy, dataBits, this.presetValues); // Paper - Anti-Xray - Add preset values
            """);
        }
        source.replace("PalettedContainer/Data/storage", """
            public record Data<T>(Configuration configuration, BitStorage storage, Palette<T> palette) { // Paper - public
        """);
        source.replace("PalettedContainer/Data/write(FriendlyByteBuf, IdMap<T>)/buffer", """
                public void write(final FriendlyByteBuf buffer, final IdMap<T> globalMap, final io.papermc.paper.antixray.@Nullable ChunkPacketInfo<T> chunkPacketInfo, final int chunkSectionIndex) { // Paper - Anti-Xray - Add chunk packet info
        """);
        source.insert("before PalettedContainer/Data/write(FriendlyByteBuf, IdMap<T>)/call getRaw", """
                    // Paper start - Anti-Xray - Add chunk packet info
                    if (chunkPacketInfo != null) {
                        chunkPacketInfo.setBits(chunkSectionIndex, this.configuration.bitsInMemory());
                        chunkPacketInfo.setPalette(chunkSectionIndex, this.palette);
                        chunkPacketInfo.setIndex(chunkSectionIndex, buffer.writerIndex());
                    }
                    // Paper end - Anti-Xray - Add chunk packet info
        """);
    }
}
