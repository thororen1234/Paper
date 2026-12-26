package io.papermc.paper.transforms.net.minecraft.world.level.chunk;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PalettedContainer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PalettedContainer/storage", """
            private final T[] presetValues; // Paper - Anti-Xray - Add preset values
        """);
        source.insert("head PalettedContainer/acquire()", """
                /* // Paper start - disable this - use proper synchronization
        """);
        source.insert("tail PalettedContainer/acquire()", """
                */ // Paper end
        """);
        source.replace("head PalettedContainer/release()", "tail PalettedContainer/release()", """
                //this.lock.release(); // Paper - disable this
        """);
        source.replace("before PalettedContainer/<init>(Palette<T>, IdMapper<T>, Function<CompoundTag, T>, Function<T, CompoundTag>, T)", "head PalettedContainer/<init>(Palette<T>, IdMapper<T>, Function<CompoundTag, T>, Function<T, CompoundTag>, T)", """
            // Paper start - Anti-Xray - Add preset values
            @Deprecated public PalettedContainer(Palette<T> fallbackPalette, IdMapper<T> idList, Function<CompoundTag, T> elementDeserializer, Function<T, CompoundTag> elementSerializer, T defaultElement) { // Notice for updates: Please make sure this constructor isn't used anywhere
                this(fallbackPalette, idList, elementDeserializer, elementSerializer, defaultElement, null, true);
            }
            public PalettedContainer(Palette<T> fallbackPalette, IdMapper<T> idList, Function<CompoundTag, T> elementDeserializer, Function<T, CompoundTag> elementSerializer, T defaultElement, T[] presetValues, boolean initialize) {
                // Paper end
        """);
        source.replace("before PalettedContainer/<init>(Palette<T>, IdMapper<T>, Function<CompoundTag, T>, Function<T, CompoundTag>, T)/int_literal", "tail PalettedContainer/<init>(Palette<T>, IdMapper<T>, Function<CompoundTag, T>, Function<T, CompoundTag>, T)", """
                // Paper start - Anti-Xray - Add preset values
                this.presetValues = presetValues;

                if (initialize) {
                    if (presetValues == null) {
                        // Default
                        this.setBits(4);
                    } else {
                        // Count the number of required bits
                        // Preset values:   presetValues.length - 1
                        // Air:                                 + 1
                        // Extra:                              + 15
                        // Air and extra correspond to the default behavior this.setBits(4)
                        this.setBits(32 - Integer.numberOfLeadingZeros(presetValues.length + 15));
                        this.addPresetValues();
                    }
                }
                // Paper end
        """);
        source.insert("after PalettedContainer/<init>(Palette<T>, IdMapper<T>, Function<CompoundTag, T>, Function<T, CompoundTag>, T)", """

            // Paper start - Anti-Xray - Add preset values
            private void addPresetValues() {
                if (this.presetValues != null && this.palette != this.globalPalette) {
                    for (T presetValue : this.presetValues) {
                        this.palette.idFor(presetValue);
                    }
                }
            }
            // Paper end
        """);
        source.insert("after PalettedContainer/onResize(int, T)/call setBits", """
                this.addPresetValues(); // Paper - Anti-Xray - Add preset values
        """);
        source.replace("before PalettedContainer/getAndSet(int, int, int, T)", "head PalettedContainer/getAndSet(int, int, int, T)", """
            public synchronized T getAndSet(int x, int y, int z, T value) { // Paper - synchronize
        """);
        source.replace("before PalettedContainer/set(int, int, int, T)", "head PalettedContainer/set(int, int, int, T)", """
            public synchronized void set(int i, int j, int k, T object) { // Paper - synchronize
        """);
        source.replace("head PalettedContainer/get(int, int, int)", "tail PalettedContainer/get(int, int, int)", """
                return this.get(y << 8 | z << 4 | x); // Paper - inline
        """);
        source.replace("before PalettedContainer/get(int)", "head PalettedContainer/get(int)", """
            public T get(int index) { // Paper - public
        """);
        source.replace("before PalettedContainer/read(FriendlyByteBuf)", "head PalettedContainer/read(FriendlyByteBuf)", """
            public synchronized void read(FriendlyByteBuf buf) { // Paper - synchronize
        """);
        source.insert("after PalettedContainer/read(FriendlyByteBuf)/call getRaw", """
                    // Paper start - Anti-Xray - Add preset values
                    // If there are many preset values this may require several resize operations
                    // This can be avoided by calculating the required bits in advance, as it is done in #read(ListTag, long[])
                    // However, this method is only used by the client, so it does not matter
                    this.addPresetValues();
                    // Paper end
        """);
        source.replace("before PalettedContainer/write(FriendlyByteBuf)", "head PalettedContainer/write(FriendlyByteBuf)", """
            // Paper start - Anti-Xray - Add chunk packet info
            @Deprecated public void write(FriendlyByteBuf buf) { write(buf, null, 0); } // Notice for updates: Please make sure this method isn't used anywhere
            public synchronized void write(FriendlyByteBuf buf, com.destroystokyo.paper.antixray.ChunkPacketInfo<T> chunkPacketInfo, int bottomBlockY) { // Paper - synchronize
                // Paper end
        """);
        source.insert("after PalettedContainer/write(FriendlyByteBuf)/call write", """

                    // Paper start - Anti-Xray - Add chunk packet info
                    if (chunkPacketInfo != null) {
                        // Bottom block to 0 based chunk section index
                        int chunkSectionIndex = (bottomBlockY >> 4) - chunkPacketInfo.getChunk().getMinSection();
                        chunkPacketInfo.setBits(chunkSectionIndex, this.bits);
                        chunkPacketInfo.setPalette(chunkSectionIndex, this.palette);
                        chunkPacketInfo.setIndex(chunkSectionIndex, buf.writerIndex() + FriendlyByteBuf.getVarIntSize(this.storage.getRaw().length));
                        chunkPacketInfo.setPresetValues(chunkSectionIndex, this.presetValues);
                    }
                    // Paper end

        """);
        source.replace("before PalettedContainer/read(ListTag, long[])", "head PalettedContainer/read(ListTag, long[])", """
            public synchronized void read(ListTag paletteNbt, long[] data) { // Paper - synchronize
        """);
        source.replace("before PalettedContainer/read(ListTag, long[])/i", "after PalettedContainer/read(ListTag, long[])/not_equal_to", """
                    // Paper - Anti-Xray - TODO: Should this.presetValues.length just be added here (faster) or should the contents be compared to calculate the size (less RAM)?
                    int i = Math.max(4, Mth.ceillog2(paletteNbt.size() + (this.presetValues == null ? 0 : this.presetValues.length))); // Paper - Anti-Xray - Calculate the size with preset values
                    if (true || i != this.bits) { // Paper - Anti-Xray - Not initialized yet
        """);
        source.insert("before PalettedContainer/read(ListTag, long[])/j", """
                    this.addPresetValues(); // Paper - Anti-Xray - Add preset values
        """);
        source.replace("before PalettedContainer/write(CompoundTag, String, String)", "head PalettedContainer/write(CompoundTag, String, String)", """
            // Paper start - allow reusing int array
            public synchronized void write(CompoundTag nbt, String paletteKey, String dataKey) { // Paper - synchronize
                this.write(nbt, paletteKey, dataKey, new int[4096]);
            }
            public synchronized void write(CompoundTag nbt, String paletteKey, String dataKey, int[] is) { // Paper - synchronize // Paper end
        """);
        source.replace("after PalettedContainer/write(CompoundTag, String, String)/i", "after PalettedContainer/write(CompoundTag, String, String)/is", """
                    //int[] is = new int[4096]; // Paper - will now be pulled from ThreadLocal
        """);
        source.insert("tail PalettedContainer", """

            // Paper start
           public void forEachLocation(PalettedContainer.CountConsumer<T> datapaletteblock_a) {
               this.storage.forEach((int location, int data) -> {
                   datapaletteblock_a.accept(this.palette.valueFor(data), location);
               });
           }
            // Paper end
        """);
    }
}
