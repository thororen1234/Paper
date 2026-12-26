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
            //private final ThreadingDetector threadingDetector = new ThreadingDetector("PalettedContainer"); // Paper - unused
        """);
        source.replace("head PalettedContainer/acquire()", "tail PalettedContainer/acquire()", """
                // this.threadingDetector.checkAndLock(); // Paper - disable this - use proper synchronization
        """);
        source.replace("head PalettedContainer/release()", "tail PalettedContainer/release()", """
                // this.threadingDetector.checkAndUnlock(); // Paper - disable this - use proper synchronization
        """);
        source.insert("before PalettedContainer/codecRW(IdMap<T>, Codec<T>, PalettedContainer.Strategy, T)", """
            // Paper start - Anti-Xray - Add preset values
            @Deprecated @io.papermc.paper.annotation.DoNotUse
        """);
        source.replace("head PalettedContainer/codecRW(IdMap<T>, Codec<T>, PalettedContainer.Strategy, T)", "after PalettedContainer/codecRW(IdMap<T>, Codec<T>, PalettedContainer.Strategy, T)/unpacker", """
                return PalettedContainer.codecRW(registry, codec, strategy, value, null);
            }
            public static <T> Codec<PalettedContainer<T>> codecRW(IdMap<T> registry, Codec<T> codec, PalettedContainer.Strategy strategy, T value, T @org.jetbrains.annotations.Nullable [] presetValues) {
                PalettedContainerRO.Unpacker<T, PalettedContainer<T>> unpacker = (idListx, paletteProviderx, serialized) -> {
                    return unpack(idListx, paletteProviderx, serialized, value, presetValues);
                };
                // Paper end
        """);
        source.replace("head PalettedContainer/codecRO(IdMap<T>, Codec<T>, PalettedContainer.Strategy, T)", "after PalettedContainer/codecRO(IdMap<T>, Codec<T>, PalettedContainer.Strategy, T)/registry1", """
                PalettedContainerRO.Unpacker<T, PalettedContainerRO<T>> unpacker = (registry1, strategy1, packedData) -> unpack(registry1, strategy1, packedData, value, null) // Paper - Anti-Xray - Add preset values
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
            @Deprecated @io.papermc.paper.annotation.DoNotUse
            public PalettedContainer(IdMap<T> registry, PalettedContainer.Strategy strategy, PalettedContainer.Configuration<T> configuration, BitStorage storage, List<T> values) {
                this(registry, strategy, configuration, storage, values, null, null);
            }
        """);
        source.replace("head PalettedContainer/<init>(IdMap<T>, PalettedContainer.Strategy, PalettedContainer.Configuration<T>, BitStorage, List<T>)", "after PalettedContainer/<init>(IdMap<T>, PalettedContainer.Strategy, PalettedContainer.Configuration<T>, BitStorage, List<T>)/use T", """
                IdMap<T> registry, PalettedContainer.Strategy strategy, PalettedContainer.Configuration<T> configuration, BitStorage storage, List<T> values, T defaultValue, T @org.jetbrains.annotations.Nullable [] presetValues
        """);
        source.insert("head PalettedContainer/<init>(IdMap<T>, PalettedContainer.Strategy, PalettedContainer.Configuration<T>, BitStorage, List<T>)/block", """
                this.presetValues = presetValues;
        """);
        source.insert("tail PalettedContainer/<init>(IdMap<T>, PalettedContainer.Strategy, PalettedContainer.Configuration<T>, BitStorage, List<T>)", """
                if (presetValues != null && (configuration.factory() == PalettedContainer.Strategy.SINGLE_VALUE_PALETTE_FACTORY ? this.data.palette.valueFor(0) != defaultValue : configuration.factory() != PalettedContainer.Strategy.GLOBAL_PALETTE_FACTORY)) {
                    // In 1.18 Mojang unfortunately removed code that already handled possible resize operations on read from disk for us
                    // We readd this here but in a smarter way than it was before
                    int maxSize = 1 << configuration.bits();

                    for (T presetValue : presetValues) {
                        if (this.data.palette.getSize() >= maxSize) {
                            java.util.Set<T> allValues = new java.util.HashSet<>(values);
                            allValues.addAll(Arrays.asList(presetValues));
                            int newBits = Mth.ceillog2(allValues.size());

                            if (newBits > configuration.bits()) {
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
            private PalettedContainer(IdMap<T> registry, PalettedContainer.Strategy strategy, PalettedContainer.Data<T> data, T @org.jetbrains.annotations.Nullable [] presetValues) {
                this.presetValues = presetValues;
                // Paper end - Anti-Xray
        """);
        source.insert("tail PalettedContainer/<init>(IdMap<T>, PalettedContainer.Strategy, PalettedContainer.Data<T>)", """
                this.updateData(this.data); // Paper - optimise palette reads
        """);
        source.replace("before PalettedContainer/<init>(PalettedContainer<T>)", "after PalettedContainer/<init>(PalettedContainer<T>)/other", """
            private PalettedContainer(PalettedContainer<T> other, T @org.jetbrains.annotations.Nullable [] presetValues) { // Paper - Anti-Xray - Add preset values
                this.presetValues = presetValues; // Paper - Anti-Xray - Add preset values
        """);
        source.insert("before PalettedContainer/<init>(IdMap<T>, T, PalettedContainer.Strategy)", """
            // Paper start - Anti-Xray - Add preset values
            @Deprecated @io.papermc.paper.annotation.DoNotUse
        """);
        source.insert("head PalettedContainer/<init>(IdMap<T>, T, PalettedContainer.Strategy)", """
                this(registry, palette, strategy, null);
            }
            public PalettedContainer(IdMap<T> registry, T palette, PalettedContainer.Strategy strategy, T @org.jetbrains.annotations.Nullable [] presetValues) {
                this.presetValues = presetValues;
                // Paper end - Anti-Xray
        """);
        source.insert("tail PalettedContainer/<init>(IdMap<T>, T, PalettedContainer.Strategy)", """
                this.updateData(this.data); // Paper - optimise palette reads
        """);
        source.replace("head PalettedContainer/onResize(int, T)", "after PalettedContainer/onResize(int, T)/bits", """
            public synchronized int onResize(int bits, T objectAdded) { // Paper - synchronize
        """);
        source.insert("before PalettedContainer/onResize(int, T)/data1", """
                // Paper start - Anti-Xray - Add preset values
                if (this.presetValues != null && objectAdded != null && data.configuration().factory() == PalettedContainer.Strategy.SINGLE_VALUE_PALETTE_FACTORY) {
                    int duplicates = 0;
                    List<T> presetValues = Arrays.asList(this.presetValues);
                    duplicates += presetValues.contains(objectAdded) ? 1 : 0;
                    duplicates += presetValues.contains(data.palette.valueFor(0)) ? 1 : 0;
                    bits = Mth.ceillog2((1 << this.strategy.calculateBitsForSerialization(this.registry, 1 << bits)) + presetValues.size() - duplicates);
                }
                // Paper end - Anti-Xray
        """);
        source.replace("before PalettedContainer/onResize(int, T)/return", "tail PalettedContainer/onResize(int, T)", """
                // Paper start - Anti-Xray
                this.addPresetValues();
                this.updateData(this.data); // Paper - optimise palette reads
                return objectAdded == null ? -1 : data1.palette.idFor(objectAdded);
            }
            private void addPresetValues() {
                if (this.presetValues != null && this.data.configuration().factory() != PalettedContainer.Strategy.GLOBAL_PALETTE_FACTORY) {
                    for (T presetValue : this.presetValues) {
                        this.data.palette.idFor(presetValue);
                    }
                }
        """);
        source.insert("after PalettedContainer/onResize(int, T)", """
            // Paper end - Anti-Xray
        """);
        source.replace("before PalettedContainer/getAndSet(int, int, int, T)", "after PalettedContainer/getAndSet(int, int, int, T)/x", """
            public synchronized T getAndSet(int x, int y, int z, T state) { // Paper - synchronize
        """);
        source.replace("head PalettedContainer/getAndSet(int, T)", "tail PalettedContainer/getAndSet(int, T)", """
                // Paper start - optimise palette reads
                final int paletteIdx = this.data.palette.idFor(state);
                final PalettedContainer.Data<T> data = this.data;
                final int prev = data.storage.getAndSet(index, paletteIdx);
                return this.readPalette(data, prev);
                // Paper end - optimise palette reads
        """);
        source.replace("before PalettedContainer/set(int, int, int, T)", "after PalettedContainer/set(int, int, int, T)/x", """
            public synchronized void set(int x, int y, int z, T state) { // Paper - synchronize
        """);
        source.replace("before PalettedContainer/get(int)", "tail PalettedContainer/get(int)", """
            public T get(int index) { // Paper - public
                // Paper start - optimise palette reads
                final PalettedContainer.Data<T> data = this.data;
                return this.readPalette(data, data.storage.get(index));
                // Paper end - optimise palette reads
        """);
        source.replace("before PalettedContainer/read(FriendlyByteBuf)", "after PalettedContainer/read(FriendlyByteBuf)/buffer", """
            public synchronized void read(FriendlyByteBuf buffer) { // Paper - synchronize
        """);
        source.insert("after PalettedContainer/read(FriendlyByteBuf)/assignment", """
                    this.addPresetValues(); // Paper - Anti-Xray - Add preset values (inefficient, but this isn't used by the server)
                    this.updateData(this.data); // Paper - optimise palette reads
        """);
        source.insert("before PalettedContainer/write(FriendlyByteBuf)", """
            // Paper start - Anti-Xray; Add chunk packet info
        """);
        source.insert("head PalettedContainer/write(FriendlyByteBuf)", """
            @Deprecated @io.papermc.paper.annotation.DoNotUse
        """);
        source.insert("before PalettedContainer/write(FriendlyByteBuf)/call acquire", """
                this.write(buffer, null, 0);
            }
            @Override
            public synchronized void write(FriendlyByteBuf buffer, @Nullable io.papermc.paper.antixray.ChunkPacketInfo<T> chunkPacketInfo, int chunkSectionIndex) { // Paper - Synchronize
        """);
        source.replace("PalettedContainer/write(FriendlyByteBuf)/call write", """
                    this.data.write(buffer, chunkPacketInfo, chunkSectionIndex);
                    if (chunkPacketInfo != null) {
                        chunkPacketInfo.setPresetValues(chunkSectionIndex, this.presetValues);
                    }
                    // Paper end - Anti-Xray
        """);
        source.replace("head PalettedContainer/unpack(IdMap<T>, PalettedContainer.Strategy, PalettedContainerRO.PackedData<T>)", "after PalettedContainer/unpack(IdMap<T>, PalettedContainer.Strategy, PalettedContainerRO.PackedData<T>)/registry", """
                IdMap<T> registry, PalettedContainer.Strategy strategy, PalettedContainerRO.PackedData<T> packedData, T defaultValue, T @org.jetbrains.annotations.Nullable [] presetValues // Paper - Anti-Xray - Add preset values
        """);
        source.replace("before PalettedContainer/unpack(IdMap<T>, PalettedContainer.Strategy, PalettedContainerRO.PackedData<T>)/call success", "tail PalettedContainer/unpack(IdMap<T>, PalettedContainer.Strategy, PalettedContainerRO.PackedData<T>)", """
                return DataResult.success(new PalettedContainer<>(registry, strategy, configuration, bitStorage, list, defaultValue, presetValues)); // Paper - Anti-Xray - Add preset values
        """);
        source.replace("head PalettedContainer/pack(IdMap<T>, PalettedContainer.Strategy)", "after PalettedContainer/pack(IdMap<T>, PalettedContainer.Strategy)/registry", """
            public synchronized PalettedContainerRO.PackedData<T> pack(IdMap<T> registry, PalettedContainer.Strategy strategy) { // Paper - synchronize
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
        source.replace("before PalettedContainer/Data/write(FriendlyByteBuf)", "after PalettedContainer/Data/write(FriendlyByteBuf)/buffer", """
                // Paper start - Anti-Xray - Add chunk packet info
                public void write(FriendlyByteBuf buffer, @Nullable io.papermc.paper.antixray.ChunkPacketInfo<T> chunkPacketInfo, int chunkSectionIndex) {
        """);
        source.insert("before PalettedContainer/Data/write(FriendlyByteBuf)/call getRaw", """
                    if (chunkPacketInfo != null) {
                        chunkPacketInfo.setBits(chunkSectionIndex, this.configuration.bits());
                        chunkPacketInfo.setPalette(chunkSectionIndex, this.palette);
                        chunkPacketInfo.setIndex(chunkSectionIndex, buffer.writerIndex() + VarInt.getByteSize(this.storage.getRaw().length));
                    }
                    // Paper end
        """);
    }
}
