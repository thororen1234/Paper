package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DataPaletteBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Entry", """
        import com.destroystokyo.paper.antixray.ChunkPacketInfo; // Paper - Anti-Xray
        """);
        source.replace("DataPaletteBlock/b", """
            private final DataPalette<T> b; private final DataPalette<T> getDataPaletteGlobal() { return this.b; } // Paper - OBFHELPER
        """);
        source.replace("after DataPaletteBlock/g", "after DataPaletteBlock/j", """
            private final T[] predefinedObjects; // Paper - Anti-Xray - Add predefined objects
            protected DataBits a; protected DataBits getDataBits() { return this.a; } // Paper - OBFHELPER
            private DataPalette<T> h; private DataPalette<T> getDataPalette() { return this.h; } // Paper - OBFHELPER
            private int i; private int getBitsPerObject() { return this.i; } // Paper - OBFHELPER
            private final com.destroystokyo.paper.util.ReentrantLockWithGetOwner j = new com.destroystokyo.paper.util.ReentrantLockWithGetOwner(); private com.destroystokyo.paper.util.ReentrantLockWithGetOwner getLock() { return this.j; } // Paper - change type to ReentrantLockWithGetOwner // Paper - OBFHELPER
        """);
        source.replace("head DataPaletteBlock/a()", "before DataPaletteBlock/a()/s", """
                // Paper start - log other thread
                Thread owningThread;
                if (this.j.isLocked() && (owningThread = this.getLock().getOwner()) != null && owningThread != Thread.currentThread()) {
                    // Paper end
        """);
        source.replace("after DataPaletteBlock/a()/s", "after DataPaletteBlock/a()/crashreport", """
                    CrashReport crashreport = new CrashReport("Writing into PalettedContainer from multiple threads (other thread: name: " + owningThread.getName() + ", class: " + owningThread.getClass().toString() + ")", new IllegalStateException()); // Paper - log other thread
        """);
        source.insert("head DataPaletteBlock/<init>(DataPalette<T>, RegistryBlockID<T>, Function<NBTTagCompound, T>, Function<T, NBTTagCompound>, T)", """
                // Paper start - Anti-Xray - Support default constructor
                this(datapalette, registryblockid, function, function1, t0, null, true);
            }

            public DataPaletteBlock(DataPalette<T> datapalette, RegistryBlockID<T> registryblockid, Function<NBTTagCompound, T> function, Function<T, NBTTagCompound> function1, T t0, T[] predefinedObjects, boolean initialize) {
                // Paper end - Anti-Xray - Add predefined objects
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
        source.insert("before DataPaletteBlock/onResize(int, T)/for_loop", """
                this.addPredefinedObjects(); // Paper - Anti-Xray - Add predefined objects
        """);
        source.insert("before DataPaletteBlock/b(PacketDataSerializer)", """
            public void writeDataPaletteBlock(PacketDataSerializer packetDataSerializer) { this.b(packetDataSerializer); } // Paper - OBFHELPER
        """);
        source.insert("head DataPaletteBlock/b(PacketDataSerializer)", """
                // Paper start - add parameters
                this.writeDataPaletteBlock(packetdataserializer, null, 0);
            }
            public void writeDataPaletteBlock(PacketDataSerializer packetdataserializer, ChunkPacketInfo<T> chunkPacketInfo, int chunkSectionIndex) {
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
        source.replace("DataPaletteBlock/a(NBTTagList, long[])/i", """
                // Paper - Anti-Xray - TODO: Should this.predefinedObjects.length just be added here (faster) or should the contents be compared to calculate the size (less RAM)?
                int i = Math.max(4, MathHelper.d(nbttaglist.size() + (this.predefinedObjects == null ? 0 : this.predefinedObjects.length))); // Paper - Anti-Xray - Calculate the size with predefined objects
        """);
        source.replace("DataPaletteBlock/a(NBTTagList, long[])/not_equal_to", """
                if (true || i != this.i) { // Paper - Anti-Xray - Not initialized yet
        """);
        source.insert("before DataPaletteBlock/a(NBTTagList, long[])/j", """
                this.addPredefinedObjects(); // Paper - Anti-Xray - Add predefined objects
        """);
    }
}
