package io.papermc.paper.transforms.net.minecraft.world.level.chunk;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PalettedContainer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("PalettedContainer/data", """
            private final T @org.jetbrains.annotations.Nullable [] presetValues; // Paper - Anti-Xray - Add preset values
            public volatile PalettedContainer.Data<T> data; // Paper - optimise collisions - public
        """);
        source.replace("PalettedContainer/string_literal", """
            // private final ThreadingDetector threadingDetector = new ThreadingDetector("PalettedContainer"); // Paper - unused
        """);
        source.replace("head PalettedContainer/acquire()", "tail PalettedContainer/acquire()", """
                // this.threadingDetector.checkAndLock(); // Paper - disable this - use proper synchronization
        """);
        source.replace("head PalettedContainer/release()", "tail PalettedContainer/release()", """
                // this.threadingDetector.checkAndUnlock(); // Paper - disable this
        """);
        source.replace("before PalettedContainer/codecRW(IdMap<T>, Codec<T>, PalettedContainer.Strategy, T)", "after PalettedContainer/codecRW(IdMap<T>, Codec<T>, PalettedContainer.Strategy, T)/unpacker", """
            // Paper start - Anti-Xray - Add preset values
            @Deprecated @io.papermc.paper.annotation.DoNotUse public static <T> Codec<PalettedContainer<T>> codecRW(IdMap<T> idList, Codec<T> entryCodec, PalettedContainer.Strategy paletteProvider, T defaultValue) { return PalettedContainer.codecRW(idList, entryCodec, paletteProvider, defaultValue, null); }
            public static <T> Codec<PalettedContainer<T>> codecRW(IdMap<T> idList, Codec<T> entryCodec, PalettedContainer.Strategy paletteProvider, T defaultValue, T @org.jetbrains.annotations.Nullable [] presetValues) {
                PalettedContainerRO.Unpacker<T, PalettedContainer<T>> unpacker = (idListx, paletteProviderx, serialized) -> {
                    return unpack(idListx, paletteProviderx, serialized, defaultValue, presetValues);
                };
                // Paper end
        """);
        source.replace("PalettedContainer/codecRO(IdMap<T>, Codec<T>, PalettedContainer.Strategy, T)/use idListx", """
                            idListx, paletteProviderx, serialized, defaultValue, null // Paper - Anti-Xray - Add preset values
        """);
        source.insert("before PalettedContainer/<init>(IdMap<T>, PalettedContainer.Strategy, PalettedContainer.Configuration<T>, BitStorage, List<T>)", """
            // Paper start - optimise palette reads
            private void updateData(final PalettedContainer.Data<T> data) {
                if (data != null) {
                    ((ca.spottedleaf.moonrise.patches.fast_palette.FastPaletteData<T>)(Object)data).moonrise$setPalette(
                        ((ca.spottedleaf.moonrise.patches.fast_palette.FastPalette<T>)data.palette).moonrise$getRawPalette((ca.spottedleaf.moonrise.patches.fast_palette.FastPaletteData<T>)(Object)data)
                    );
                }
            }

            private T readPaletteSlow(final PalettedContainer.Data<T> data, final int paletteIdx) {
                return data.palette.valueFor(paletteIdx);
            }

            private T readPalette(final PalettedContainer.Data<T> data, final int paletteIdx) {
                final T[] palette = ((ca.spottedleaf.moonrise.patches.fast_palette.FastPaletteData<T>)(Object)data).moonrise$getPalette();
                if (palette == null) {
                    return this.readPaletteSlow(data, paletteIdx);
                }

                final T ret = palette[paletteIdx];
                if (ret == null) {
                    throw new IllegalArgumentException("Palette index out of bounds");
                }
                return ret;
            }
            // Paper end - optimise palette reads

            // Paper start - Anti-Xray - Add preset values
            @Deprecated @io.papermc.paper.annotation.DoNotUse public PalettedContainer(IdMap<T> idList, PalettedContainer.Strategy paletteProvider, PalettedContainer.Configuration<T> dataProvider, BitStorage storage, List<T> paletteEntries) { this(idList, paletteProvider, dataProvider, storage, paletteEntries, null, null); }
        """);
        source.replace("PalettedContainer/<init>(IdMap<T>, PalettedContainer.Strategy, PalettedContainer.Configuration<T>, BitStorage, List<T>)/use List", """
                List<T> paletteEntries, T defaultValue, T @org.jetbrains.annotations.Nullable [] presetValues
        """);
        source.insert("head PalettedContainer/<init>(IdMap<T>, PalettedContainer.Strategy, PalettedContainer.Configuration<T>, BitStorage, List<T>)/block", """
                this.presetValues = presetValues;
        """);
        source.insert("tail PalettedContainer/<init>(IdMap<T>, PalettedContainer.Strategy, PalettedContainer.Configuration<T>, BitStorage, List<T>)", """

                if (presetValues != null && (dataProvider.factory() == PalettedContainer.Strategy.SINGLE_VALUE_PALETTE_FACTORY ? this.data.palette.valueFor(0) != defaultValue : dataProvider.factory() != PalettedContainer.Strategy.GLOBAL_PALETTE_FACTORY)) {
                    // In 1.18 Mojang unfortunately removed code that already handled possible resize operations on read from disk for us
                    // We readd this here but in a smarter way than it was before
                    int maxSize = 1 << dataProvider.bits();

                    for (T presetValue : presetValues) {
                        if (this.data.palette.getSize() >= maxSize) {
                            java.util.Set<T> allValues = new java.util.HashSet<>(paletteEntries);
                            allValues.addAll(Arrays.asList(presetValues));
                            int newBits = Mth.ceillog2(allValues.size());

                            if (newBits > dataProvider.bits()) {
                                this.onResize(newBits, null);
                            }

                            break;
                        }

                        this.data.palette.idFor(presetValue);
                    }
                }
                // Paper end
                this.updateData(this.data); // Paper - optimise palette reads
        """);
        source.replace("before PalettedContainer/<init>(IdMap<T>, PalettedContainer.Strategy, PalettedContainer.Data<T>)", "after PalettedContainer/<init>(IdMap<T>, PalettedContainer.Strategy, PalettedContainer.Data<T>)/data", """
            // Paper start - Anti-Xray - Add preset values
            private PalettedContainer(IdMap<T> idList, PalettedContainer.Strategy paletteProvider, PalettedContainer.Data<T> data, T @org.jetbrains.annotations.Nullable [] presetValues) {
                this.presetValues = presetValues;
                // Paper end
        """);
        source.insert("tail PalettedContainer/<init>(IdMap<T>, PalettedContainer.Strategy, PalettedContainer.Data<T>)", """
                this.updateData(this.data); // Paper - optimise palette reads
        """);
        source.replace("before PalettedContainer/<init>(PalettedContainer<T>)", "after PalettedContainer/<init>(PalettedContainer<T>)/use T", """
            private PalettedContainer(PalettedContainer<T> container, T @org.jetbrains.annotations.Nullable [] presetValues) { // Paper - Anti-Xray - Add preset values
                this.presetValues = presetValues; // Paper - Anti-Xray - Add preset values
        """);
        source.replace("before PalettedContainer/<init>(IdMap<T>, T, PalettedContainer.Strategy)", "after PalettedContainer/<init>(IdMap<T>, T, PalettedContainer.Strategy)/use T", """
            // Paper start - Anti-Xray - Add preset values
            @Deprecated @io.papermc.paper.annotation.DoNotUse public PalettedContainer(IdMap<T> idList, T object, PalettedContainer.Strategy paletteProvider) { this(idList, object, paletteProvider, null); }
            public PalettedContainer(IdMap<T> idList, T object, PalettedContainer.Strategy paletteProvider, T @org.jetbrains.annotations.Nullable [] presetValues) {
                this.presetValues = presetValues;
                // Paper end
        """);
        source.insert("tail PalettedContainer/<init>(IdMap<T>, T, PalettedContainer.Strategy)", """
                this.updateData(this.data); // Paper - optimise palette reads
        """);
        source.replace("head PalettedContainer/onResize(int, T)", "after PalettedContainer/onResize(int, T)/object", """
            public synchronized int onResize(int newBits, T object) { // Paper - synchronize
        """);
        source.insert("before PalettedContainer/onResize(int, T)/data2", """

                // Paper start - Anti-Xray - Add preset values
                if (this.presetValues != null && object != null && data.configuration().factory() == PalettedContainer.Strategy.SINGLE_VALUE_PALETTE_FACTORY) {
                    int duplicates = 0;
                    List<T> presetValues = Arrays.asList(this.presetValues);
                    duplicates += presetValues.contains(object) ? 1 : 0;
                    duplicates += presetValues.contains(data.palette.valueFor(0)) ? 1 : 0;
                    newBits = Mth.ceillog2((1 << this.strategy.calculateBitsForSerialization(this.registry, 1 << newBits)) + presetValues.size() - duplicates);
                }

        """);
        source.replace("before PalettedContainer/onResize(int, T)/return", "tail PalettedContainer/onResize(int, T)", """
                this.addPresetValues();
                this.updateData(this.data); // Paper - optimise palette reads
                return object == null ? -1 : data2.palette.idFor(object);
                // Paper end
        """);
        source.insert("before PalettedContainer/getAndSet(int, int, int, T)", """
            // Paper start - Anti-Xray - Add preset values
            private void addPresetValues() {
                if (this.presetValues != null && this.data.configuration().factory() != PalettedContainer.Strategy.GLOBAL_PALETTE_FACTORY) {
                    for (T presetValue : this.presetValues) {
                        this.data.palette.idFor(presetValue);
                    }
                }
            }
            // Paper end

        """);
        source.replace("before PalettedContainer/getAndSet(int, T)", "tail PalettedContainer/getAndSet(int, T)", """
            private synchronized T getAndSet(int index, T value) { // Paper - synchronize
                // Paper start - optimise palette reads
                final int paletteIdx = this.data.palette.idFor(value);
                final PalettedContainer.Data<T> data = this.data;
                final int prev = data.storage.getAndSet(index, paletteIdx);
                return this.readPalette(data, prev);
                // Paper end - optimise palette reads
        """);
        source.replace("before PalettedContainer/set(int, T)", "after PalettedContainer/set(int, T)/index", """
            private synchronized void set(int index, T value) { // Paper - synchronize
        """);
        source.replace("before PalettedContainer/get(int)", "tail PalettedContainer/get(int)", """
            public T get(int index) { // Paper - public
                // Paper start - optimise palette reads
                final PalettedContainer.Data<T> data = this.data;
                return this.readPalette(data, data.storage.get(index));
                // Paper end - optimise palette reads
        """);
        source.replace("before PalettedContainer/read(FriendlyByteBuf)", "after PalettedContainer/read(FriendlyByteBuf)/buf", """
            public synchronized void read(FriendlyByteBuf buf) { // Paper - synchronize
        """);
        source.insert("after PalettedContainer/read(FriendlyByteBuf)/assignment", """
                    this.addPresetValues(); // Paper - Anti-Xray - Add preset values (inefficient, but this isn't used by the server)
                    this.updateData(this.data); // Paper - optimise palette reads
        """);
        source.insert("before PalettedContainer/write(FriendlyByteBuf)", """
            // Paper start - Anti-Xray; Add chunk packet info
        """);
        source.replace("head PalettedContainer/write(FriendlyByteBuf)", "after PalettedContainer/write(FriendlyByteBuf)/buf", """
            @Deprecated @io.papermc.paper.annotation.DoNotUse public void write(FriendlyByteBuf buf) { this.write(buf, null, 0); }
            @Override
            public synchronized void write(FriendlyByteBuf buf, @Nullable com.destroystokyo.paper.antixray.ChunkPacketInfo<T> chunkPacketInfo, int chunkSectionIndex) { // Paper - Synchronize
        """);
        source.replace("PalettedContainer/write(FriendlyByteBuf)/use buf", """
                    this.data.write(buf, chunkPacketInfo, chunkSectionIndex);

                    if (chunkPacketInfo != null) {
                        chunkPacketInfo.setPresetValues(chunkSectionIndex, this.presetValues);
                    }
                    // Paper end
        """);
        source.replace("head PalettedContainer/unpack(IdMap<T>, PalettedContainer.Strategy, PalettedContainerRO.PackedData<T>)", "after PalettedContainer/unpack(IdMap<T>, PalettedContainer.Strategy, PalettedContainerRO.PackedData<T>)/idList", """
                IdMap<T> idList, PalettedContainer.Strategy paletteProvider, PalettedContainerRO.PackedData<T> serialized, T defaultValue, T @org.jetbrains.annotations.Nullable [] presetValues // Paper - Anti-Xray - Add preset values
        """);
        source.replace("before PalettedContainer/unpack(IdMap<T>, PalettedContainer.Strategy, PalettedContainerRO.PackedData<T>)/call success", "tail PalettedContainer/unpack(IdMap<T>, PalettedContainer.Strategy, PalettedContainerRO.PackedData<T>)", """
                return DataResult.success(new PalettedContainer<>(idList, paletteProvider, configuration, bitStorage, list, defaultValue, presetValues)); // Paper - Anti-Xray - Add preset values
        """);
        source.replace("head PalettedContainer/pack(IdMap<T>, PalettedContainer.Strategy)", "after PalettedContainer/pack(IdMap<T>, PalettedContainer.Strategy)/idList", """
            public synchronized PalettedContainerRO.PackedData<T> pack(IdMap<T> idList, PalettedContainer.Strategy paletteProvider) { // Paper - synchronize
        """);
        source.replace("head PalettedContainer/copy()/block", "tail PalettedContainer/copy()", """
                return new PalettedContainer<>(this, this.presetValues); // Paper - Anti-Xray - Add preset values
        """);
        source.replace("head PalettedContainer/recreate()/block", "tail PalettedContainer/recreate()", """
                return new PalettedContainer<>(this.registry, this.data.palette.valueFor(0), this.strategy, this.presetValues); // Paper - Anti-Xray - Add preset values
        """);
        source.replace("before PalettedContainer/Data", "after PalettedContainer/Data/use T", """
            // Paper start - optimise palette reads
            public static final class Data<T> implements ca.spottedleaf.moonrise.patches.fast_palette.FastPaletteData<T> {

                private final PalettedContainer.Configuration<T> configuration;
                private final BitStorage storage;
                private final Palette<T> palette;

                private T[] moonrise$palette;

                public Data(final PalettedContainer.Configuration<T> configuration, final BitStorage storage, final Palette<T> palette) {
                    this.configuration = configuration;
                    this.storage = storage;
                    this.palette = palette;
                }

                public PalettedContainer.Configuration<T> configuration() {
                    return this.configuration;
                }

                public BitStorage storage() {
                    return this.storage;
                }

                public Palette<T> palette() {
                    return this.palette;
                }

                @Override
                public final T[] moonrise$getPalette() {
                    return this.moonrise$palette;
                }

                @Override
                public final void moonrise$setPalette(final T[] palette) {
                    this.moonrise$palette = palette;
                }
                // Paper end - optimise palette reads

        """);
        source.replace("before PalettedContainer/Data/write(FriendlyByteBuf)", "after PalettedContainer/Data/write(FriendlyByteBuf)/buf", """
                // Paper start - Anti-Xray - Add chunk packet info
                public void write(FriendlyByteBuf buf, @Nullable com.destroystokyo.paper.antixray.ChunkPacketInfo<T> chunkPacketInfo, int chunkSectionIndex) {
        """);
        source.insert("before PalettedContainer/Data/write(FriendlyByteBuf)/call getRaw", """

                    if (chunkPacketInfo != null) {
                        chunkPacketInfo.setBits(chunkSectionIndex, this.configuration.bits());
                        chunkPacketInfo.setPalette(chunkSectionIndex, this.palette);
                        chunkPacketInfo.setIndex(chunkSectionIndex, buf.writerIndex() + VarInt.getByteSize(this.storage.getRaw().length));
                    }
                    // Paper end

        """);
    }
}
