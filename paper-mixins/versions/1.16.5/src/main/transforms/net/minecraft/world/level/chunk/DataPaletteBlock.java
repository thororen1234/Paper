package io.papermc.paper.transforms.net.minecraft.world.level.chunk;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DataPaletteBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use it", """
        import com.destroystokyo.paper.antixray.ChunkPacketInfo; // Paper - Anti-Xray - Add chunk packet info
        """);
        source.replace("DataPaletteBlock/b", """
            private final DataPalette<T> b; private final DataPalette<T> getDataPaletteGlobal() { return this.b; } // Paper - OBFHELPER
        """);
        source.replace("after DataPaletteBlock/g", "before DataPaletteBlock/j", """
            private final T[] predefinedObjects; // Paper - Anti-Xray - Add predefined objects
            protected DataBits a; public final DataBits getDataBits() { return this.a; } // Paper - OBFHELPER
            private DataPalette<T> h; private DataPalette<T> getDataPalette() { return this.h; } // Paper - OBFHELPER
            private int i; private int getBitsPerObject() { return this.i; } // Paper - OBFHELPER
        """);
        source.replace("before DataPaletteBlock/a()", "head DataPaletteBlock/a()", """
            public void a() { /* // Paper start - disable this - use proper synchronization
        """);
        source.replace("after DataPaletteBlock/a()/call lock", "tail DataPaletteBlock/a()", """
                } */ // Paper end
        """);
        source.replace("head DataPaletteBlock/b()", "tail DataPaletteBlock/b()", """
                //this.j.unlock(); // Paper - disable this
        """);
        source.replace("before DataPaletteBlock/<init>(DataPalette<T>, RegistryBlockID<T>, Function<NBTTagCompound, T>, Function<T, NBTTagCompound>, T)", "head DataPaletteBlock/<init>(DataPalette<T>, RegistryBlockID<T>, Function<NBTTagCompound, T>, Function<T, NBTTagCompound>, T)", """
            // Paper start - Anti-Xray - Add predefined objects
            @Deprecated public DataPaletteBlock(DataPalette<T> datapalette, RegistryBlockID<T> registryblockid, Function<NBTTagCompound, T> function, Function<T, NBTTagCompound> function1, T t0) { this(datapalette, registryblockid, function, function1, t0, null, true); } // Notice for updates: Please make sure this constructor isn't used anywhere
            public DataPaletteBlock(DataPalette<T> datapalette, RegistryBlockID<T> registryblockid, Function<NBTTagCompound, T> function, Function<T, NBTTagCompound> function1, T t0, T[] predefinedObjects, boolean initialize) {
                // Paper end
        """);
        source.replace("before DataPaletteBlock/<init>(DataPalette<T>, RegistryBlockID<T>, Function<NBTTagCompound, T>, Function<T, NBTTagCompound>, T)/call b", "tail DataPaletteBlock/<init>(DataPalette<T>, RegistryBlockID<T>, Function<NBTTagCompound, T>, Function<T, NBTTagCompound>, T)", """
                // Paper start - Anti-Xray - Add predefined objects
                this.predefinedObjects = predefinedObjects;

                if (initialize) {
                    if (predefinedObjects == null) {
                        // Default
                        this.initialize(4);
                    } else {
                        // MathHelper.d() is trailingBits(roundCeilPow2(n)), alternatively; (int)ceil(log2(n)); however it's trash, use numberOfLeadingZeros instead
                        // Count the bits of the maximum array index to initialize a data palette with enough space from the beginning
                        // The length of the array is used because air is also added to the data palette from the beginning
                        // Start with at least 4
                        int maxIndex = predefinedObjects.length >> 4;
                        int bitCount = (32 - Integer.numberOfLeadingZeros(Math.max(16, maxIndex) - 1));

                        // Initialize with at least 15 free indixes
                        this.initialize((1 << bitCount) - predefinedObjects.length < 16 ? bitCount + 1 : bitCount);
                        this.addPredefinedObjects();
                    }
                }
                // Paper end
        """);
        source.insert("after DataPaletteBlock/<init>(DataPalette<T>, RegistryBlockID<T>, Function<NBTTagCompound, T>, Function<T, NBTTagCompound>, T)", """

            // Paper start - Anti-Xray - Add predefined objects
            private void addPredefinedObjects() {
                if (this.predefinedObjects != null && this.getDataPalette() != this.getDataPaletteGlobal()) {
                    for (int i = 0; i < this.predefinedObjects.length; i++) {
                        this.getDataPalette().getOrCreateIdFor(this.predefinedObjects[i]);
                    }
                }
            }
            // Paper end
        """);
        source.insert("before DataPaletteBlock/b(int)", """
            private void initialize(int bitsPerObject) { this.b(bitsPerObject); } // Paper - OBFHELPER
        """);
        source.replace("head DataPaletteBlock/onResize(int, T)", "after DataPaletteBlock/onResize(int, T)/i", """
            public synchronized int onResize(int i, T t0) { // Paper - synchronize
        """);
        source.insert("before DataPaletteBlock/onResize(int, T)/for_loop", """
                this.addPredefinedObjects(); // Paper - Anti-Xray - Add predefined objects
        """);
        source.replace("head DataPaletteBlock/setBlock(int, int, int, T)", "after DataPaletteBlock/setBlock(int, int, int, T)/t1", """
                //this.a(); // Paper - remove to reduce ops - synchronize handled below
                return this.a(b(i, j, k), t0); // Paper
        """);
        source.replace("before DataPaletteBlock/setBlock(int, int, int, T)/access b", "tail DataPaletteBlock/setBlock(int, int, int, T)", """
                //this.b(); // Paper
                //return t1; // PAper
        """);
        source.replace("before DataPaletteBlock/a(int, T)", "head DataPaletteBlock/a(int, T)", """
            protected synchronized T a(int i, T t0) { // Paper - synchronize - writes
        """);
        source.replace("head DataPaletteBlock/a(int, int, int)", "tail DataPaletteBlock/a(int, int, int)", """
                return this.a(j << 8 | k << 4 | i); // Paper - inline
        """);
        source.replace("before DataPaletteBlock/b(PacketDataSerializer)", "head DataPaletteBlock/b(PacketDataSerializer)", """
            // Paper start - Anti-Xray - Add chunk packet info
            @Deprecated public void writeDataPaletteBlock(PacketDataSerializer packetDataSerializer) { this.b(packetDataSerializer); } // OBFHELPER // Notice for updates: Please make sure this method isn't used anywhere
            @Deprecated public void b(PacketDataSerializer packetdataserializer) { this.writeDataPaletteBlock(packetdataserializer, null, 0); } // Notice for updates: Please make sure this method isn't used anywhere
            public void writeDataPaletteBlock(PacketDataSerializer packetDataSerializer, ChunkPacketInfo<T> chunkPacketInfo, int chunkSectionIndex) { this.b(packetDataSerializer, chunkPacketInfo, chunkSectionIndex); } // OBFHELPER
            public synchronized void b(PacketDataSerializer packetdataserializer, ChunkPacketInfo<T> chunkPacketInfo, int chunkSectionIndex) { // Paper - synchronize
                // Paper end
        """);
        source.insert("after DataPaletteBlock/b(PacketDataSerializer)/access h", """
                // Paper start - Anti-Xray - Add chunk packet info
                if (chunkPacketInfo != null) {
                    chunkPacketInfo.setBitsPerObject(chunkSectionIndex, this.getBitsPerObject());
                    chunkPacketInfo.setDataPalette(chunkSectionIndex, this.getDataPalette());
                    chunkPacketInfo.setDataBitsIndex(chunkSectionIndex, packetdataserializer.writerIndex() + PacketDataSerializer.countBytes(this.getDataBits().getDataBits().length));
                    chunkPacketInfo.setPredefinedObjects(chunkSectionIndex, this.predefinedObjects);
                }
                // Paper end
        """);
        source.replace("before DataPaletteBlock/a(NBTTagList, long[])", "head DataPaletteBlock/a(NBTTagList, long[])", """
            public synchronized void a(NBTTagList nbttaglist, long[] along) { // Paper - synchronize
        """);
        source.replace("DataPaletteBlock/a(NBTTagList, long[])/i", """
                // Paper - Anti-Xray - TODO: Should this.predefinedObjects.length just be added here (faster) or should the contents be compared to calculate the size (less RAM)?
                int i = Math.max(4, MathHelper.e(nbttaglist.size() + (this.predefinedObjects == null ? 0 : this.predefinedObjects.length))); // Paper - Anti-Xray - Calculate the size with predefined objects
        """);
        source.replace("DataPaletteBlock/a(NBTTagList, long[])/not_equal_to", """
                if (true || i != this.i) { // Paper - Anti-Xray - Not initialized yet
        """);
        source.insert("before DataPaletteBlock/a(NBTTagList, long[])/j", """
                this.addPredefinedObjects(); // Paper - Anti-Xray - Add predefined objects
        """);
        source.replace("before DataPaletteBlock/a(NBTTagCompound, String, String)", "head DataPaletteBlock/a(NBTTagCompound, String, String)", """
            public synchronized void a(NBTTagCompound nbttagcompound, String s, String s1) { // Paper - synchronize
        """);
        source.insert("before DataPaletteBlock/a/modifiers", """
            // Paper start
            public void forEachLocation(DataPaletteBlock.a<T> datapaletteblock_a) {
                this.getDataBits().forEach((int location, int data) -> {
                    datapaletteblock_a.accept(this.getDataPalette().getObject(data), location);
                });
            }
            // Paper end

        """);
    }
}
