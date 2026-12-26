package io.papermc.paper.transforms.net.minecraft.world.level.chunk;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PalettedContainer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.21.1 {
        source.replace("PalettedContainer/data", """
            private final T @org.jetbrains.annotations.Nullable [] presetValues; // Paper - Anti-Xray - Add preset values
            public volatile PalettedContainer.Data<T> data; // Paper - optimise collisions - public
        """);
        //?} else {
        /*source.insert("before PalettedContainer/data", """
            private final T @org.jetbrains.annotations.Nullable [] presetValues; // Paper - Anti-Xray - Add preset values
        """);
        *///?}
        source.replace("after PalettedContainer/strategy", "after PalettedContainer/string_literal", """
            // private final ThreadingDetector threadingDetector = new ThreadingDetector("PalettedContainer"); // Paper - unused
        """);
        source.replace("head PalettedContainer/acquire()", "tail PalettedContainer/acquire()", """
                // this.threadingDetector.checkAndLock(); // Paper - disable this - use proper synchronization
        """);
        source.replace("head PalettedContainer/release()", "tail PalettedContainer/release()", """
                // this.threadingDetector.checkAndUnlock(); // Paper - disable this
        """);
        source.replace("before PalettedContainer/codecRW(IdMap<T>, Codec<T>, PalettedContainer.Strategy, T)", "before PalettedContainer/codecRW(IdMap<T>, Codec<T>, PalettedContainer.Strategy, T)/return", """
            // Paper start - Anti-Xray - Add preset values
            @Deprecated @io.papermc.paper.annotation.DoNotUse public static <T> Codec<PalettedContainer<T>> codecRW(IdMap<T> idList, Codec<T> entryCodec, PalettedContainer.Strategy paletteProvider, T defaultValue) { return PalettedContainer.codecRW(idList, entryCodec, paletteProvider, defaultValue, null); }
            public static <T> Codec<PalettedContainer<T>> codecRW(IdMap<T> idList, Codec<T> entryCodec, PalettedContainer.Strategy paletteProvider, T defaultValue, T @org.jetbrains.annotations.Nullable [] presetValues) {
                PalettedContainerRO.Unpacker<T, PalettedContainer<T>> unpacker = (idListx, paletteProviderx, serialized) -> {
                    return unpack(idListx, paletteProviderx, serialized, defaultValue, presetValues);
                };
                // Paper end
        """);
        source.replace("after PalettedContainer/codecRO(IdMap<T>, Codec<T>, PalettedContainer.Strategy, T)/idListx", "after PalettedContainer/codecRO(IdMap<T>, Codec<T>, PalettedContainer.Strategy, T)/use idListx", """
                            idListx, paletteProviderx, serialized, defaultValue, null // Paper - Anti-Xray - Add preset values
        """);
        source.insert("before PalettedContainer/<init>(IdMap<T>, PalettedContainer.Strategy, PalettedContainer.Configuration<T>, BitStorage, List<T>)", """
            // Paper start - Anti-Xray - Add preset values
            @Deprecated @io.papermc.paper.annotation.DoNotUse public PalettedContainer(IdMap<T> idList, PalettedContainer.Strategy paletteProvider, PalettedContainer.Configuration<T> dataProvider, BitStorage storage, List<T> paletteEntries) { this(idList, paletteProvider, dataProvider, storage, paletteEntries, null, null); }
        """);
        source.replace("after PalettedContainer/<init>(IdMap<T>, PalettedContainer.Strategy, PalettedContainer.Configuration<T>, BitStorage, List<T>)/storage", "before PalettedContainer/<init>(IdMap<T>, PalettedContainer.Strategy, PalettedContainer.Configuration<T>, BitStorage, List<T>)/block", """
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
        """);
        source.replace("before PalettedContainer/<init>(IdMap<T>, PalettedContainer.Strategy, PalettedContainer.Data<T>)", "head PalettedContainer/<init>(IdMap<T>, PalettedContainer.Strategy, PalettedContainer.Data<T>)", """
            // Paper start - Anti-Xray - Add preset values
            private PalettedContainer(IdMap<T> idList, PalettedContainer.Strategy paletteProvider, PalettedContainer.Data<T> data, T @org.jetbrains.annotations.Nullable [] presetValues) {
                this.presetValues = presetValues;
                // Paper end
        """);
        source.replace("before PalettedContainer/<init>(IdMap<T>, T, PalettedContainer.Strategy)", "head PalettedContainer/<init>(IdMap<T>, T, PalettedContainer.Strategy)", """
            // Paper start - Anti-Xray - Add preset values
            @Deprecated @io.papermc.paper.annotation.DoNotUse public PalettedContainer(IdMap<T> idList, T object, PalettedContainer.Strategy paletteProvider) { this(idList, object, paletteProvider, null); }
            public PalettedContainer(IdMap<T> idList, T object, PalettedContainer.Strategy paletteProvider, T @org.jetbrains.annotations.Nullable [] presetValues) {
                this.presetValues = presetValues;
                // Paper end
        """);
        source.replace("head PalettedContainer/onResize(int, T)", "head PalettedContainer/onResize(int, T)/block", """
            public synchronized int onResize(int newBits, T object) { // Paper - synchronize
        """);
        source.insert("after PalettedContainer/onResize(int, T)/data", """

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
                return object == null ? -1 : data2.palette.idFor(object);
                // Paper end
        """);
        source.insert("after PalettedContainer/onResize(int, T)", """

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
        source.replace("before PalettedContainer/getAndSet(int, T)", "head PalettedContainer/getAndSet(int, T)", """
            private synchronized T getAndSet(int index, T value) { // Paper - synchronize
        """);
        source.replace("before PalettedContainer/set(int, T)", "head PalettedContainer/set(int, T)", """
            private synchronized void set(int index, T value) { // Paper - synchronize
        """);
        source.replace("before PalettedContainer/get(int)", "head PalettedContainer/get(int)", """
            public T get(int index) { // Paper - public
        """);
        source.replace("before PalettedContainer/read(FriendlyByteBuf)", "head PalettedContainer/read(FriendlyByteBuf)", """
            public synchronized void read(FriendlyByteBuf buf) { // Paper - synchronize
        """);
        source.insert("after PalettedContainer/read(FriendlyByteBuf)/assignment", """
                    this.addPresetValues(); // Paper - Anti-Xray - Add preset values (inefficient, but this isn't used by the server)
        """);
        source.insert("before PalettedContainer/write(FriendlyByteBuf)", """
            // Paper start - Anti-Xray; Add chunk packet info
        """);
        source.replace("head PalettedContainer/write(FriendlyByteBuf)", "after PalettedContainer/write(FriendlyByteBuf)/buf", """
            @Deprecated @io.papermc.paper.annotation.DoNotUse public void write(FriendlyByteBuf buf) { this.write(buf, null, 0); }
            @Override
            public synchronized void write(FriendlyByteBuf buf, @Nullable com.destroystokyo.paper.antixray.ChunkPacketInfo<T> chunkPacketInfo, int chunkSectionIndex) { // Paper - Synchronize
        """);
        source.replace("PalettedContainer/write(FriendlyByteBuf)/call write", """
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
        source.replace("head PalettedContainer/copy()", "tail PalettedContainer/copy()", """
                return new PalettedContainer<>(this.registry, this.strategy, this.data.copy(), this.presetValues); // Paper - Anti-Xray - Add preset values
        """);
        source.replace("head PalettedContainer/recreate()/block", "tail PalettedContainer/recreate()", """
                return new PalettedContainer<>(this.registry, this.data.palette.valueFor(0), this.strategy, this.presetValues); // Paper - Anti-Xray - Add preset values
        """);
        //? if < 1.21.1 {
        /*source.insert("before PalettedContainer/CountConsumer", """
            // Paper start
            public void forEachLocation(PalettedContainer.CountConsumer<T> consumer) {
                this.data.storage.forEach((int location, int data) -> {
                    consumer.accept(this.data.palette.valueFor(data), location);
                });
            }
            // Paper end

        """);
        *///?}
        source.replace("before PalettedContainer/Data/write(FriendlyByteBuf)", "head PalettedContainer/Data/write(FriendlyByteBuf)", """
                // Paper start - Anti-Xray - Add chunk packet info
                public void write(FriendlyByteBuf buf, @Nullable com.destroystokyo.paper.antixray.ChunkPacketInfo<T> chunkPacketInfo, int chunkSectionIndex) {
        """);
        source.insert("after PalettedContainer/Data/write(FriendlyByteBuf)/call write", """

                    if (chunkPacketInfo != null) {
                        chunkPacketInfo.setBits(chunkSectionIndex, this.configuration.bits());
                        chunkPacketInfo.setPalette(chunkSectionIndex, this.palette);
                        chunkPacketInfo.setIndex(chunkSectionIndex, buf.writerIndex() + VarInt.getByteSize(this.storage.getRaw().length));
                    }
                    // Paper end

        """);
    }
}
