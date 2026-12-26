package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DataPaletteBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access Arrays", """
        import com.destroystokyo.paper.antixray.ChunkPacketInfo; // Paper - Anti-Xray
        """);
        source.replace("access locks", """
        import java.util.concurrent.locks.ReentrantReadWriteLock;
        """);
        source.replace("DataPaletteBlock/b", """
            private final DataPalette<T> b; private final DataPalette<T> getDataPaletteGlobal() { return this.b; } // Paper - OBFHELPER
        """);
        source.replace("after DataPaletteBlock/g", "after DataPaletteBlock/j", """
            private final T[] predefinedObjects; // Paper - Anti-Xray - Add predefined objects
            protected DataBits a; protected DataBits getDataBits() { return this.a; } // Paper - OBFHELPER
            private DataPalette<T> h; private DataPalette<T> getDataPalette() { return this.h; } // Paper - OBFHELPER
            private int i; private int getBitsPerObject() { return this.i; } // Paper - OBFHELPER
            // Paper start - use read write locks only during generation, disable once back on main thread
            private static final NoopLock NOOP_LOCK = new NoopLock();
            private java.util.concurrent.locks.Lock readLock = NOOP_LOCK;
            private java.util.concurrent.locks.Lock writeLock = NOOP_LOCK;
        """);
        source.replace("before DataPaletteBlock/b()", "after DataPaletteBlock/b()/crashreportsystemdetails", """
            private static class NoopLock extends ReentrantReadWriteLock.WriteLock {
                private NoopLock() {
                    super(new ReentrantReadWriteLock());
                }
        """);
        source.replace("before DataPaletteBlock/b()/use s", "after DataPaletteBlock/b()/call lock", """
                @Override
                public final void lock() {
                }

                @Override
                public final void unlock() {

        """);
        source.replace("before DataPaletteBlock/c()", "tail DataPaletteBlock/c()", """
            synchronized void enableLocks() {
                ReentrantReadWriteLock lock = new ReentrantReadWriteLock();
                readLock = lock.readLock();
                writeLock = lock.writeLock();
            }
            synchronized void disableLocks() {
                readLock = NOOP_LOCK;
                writeLock = NOOP_LOCK;
        """);
        source.insert("before DataPaletteBlock/<init>(DataPalette<T>, RegistryBlockID<T>, Function<NBTTagCompound, T>, Function<T, NBTTagCompound>, T)", """
            private void b() {
                writeLock.lock();
            }
            private void c() {
                writeLock.unlock();
            }
            // Paper end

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
                        // TODO: MathHelper.d(int i) can be used here instead (see DataPaletteBlock#a(NBTTagCompound nbttagcompound, String s, String s1)) but I don't understand the implementation
                        // Count the bits of the maximum array index to initialize a data palette with enough space from the beginning
                        // The length of the array is used because air is also added to the data palette from the beginning
                        // Start with at least 4
                        int maxIndex = predefinedObjects.length >> 4;
                        int bitCount = 4;

                        while (maxIndex != 0) {
                            maxIndex >>= 1;
                            bitCount++;
                        }

                        // Initialize with at least 15 free indixes
                        this.initialize((1 << bitCount) - predefinedObjects.length < 16 ? bitCount + 1 : bitCount);
                        this.addPredefinedObjects();
                    }
                }
                // Paper end
        """);
        source.insert("before DataPaletteBlock/b(int)", """
            private void initialize(int bitsPerObject) { this.b(bitsPerObject); } // Paper - OBFHELPER
        """);
        source.insert("before DataPaletteBlock/onResize(int, T)", """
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
        source.insert("before DataPaletteBlock/onResize(int, T)/for_loop", """
                this.addPredefinedObjects(); // Paper - Anti-Xray - Add predefined objects
        """);
        source.replace("head DataPaletteBlock/a(int)", "tail DataPaletteBlock/a(int)", """
                try { // Paper start - read lock
                    readLock.lock();
                    T object = this.h.a(this.a.a(i)); // Paper - decompile fix
                    return (T)(object == null ? this.g : object);
                } finally {
                    readLock.unlock();
                } // Paper end
        """);
        source.insert("before DataPaletteBlock/b(PacketDataSerializer)", """
            // Paper start - Anti-Xray - Support default methods
            public void writeDataPaletteBlock(PacketDataSerializer packetDataSerializer) { this.b(packetDataSerializer); }
        """);
        source.insert("head DataPaletteBlock/b(PacketDataSerializer)", """
                this.b(packetdataserializer, null, 0);
            }
            // Paper end

            public void writeDataPaletteBlock(PacketDataSerializer packetDataSerializer, ChunkPacketInfo<T> chunkPacketInfo, int chunkSectionIndex) { this.b(packetDataSerializer, chunkPacketInfo, chunkSectionIndex); } // Paper - OBFHELPER // Paper - Anti-Xray - Add chunk packet info
            public void b(PacketDataSerializer packetdataserializer, ChunkPacketInfo<T> chunkPacketInfo, int chunkSectionIndex) { // Paper - Anti-Xray - Add chunk packet info
        """);
        source.insert("before DataPaletteBlock/b(PacketDataSerializer)/call a", """

                // Paper start - Anti-Xray - Add chunk packet info
                if (chunkPacketInfo != null) {
                    chunkPacketInfo.setBitsPerObject(chunkSectionIndex, this.getBitsPerObject());
                    chunkPacketInfo.setDataPalette(chunkSectionIndex, this.getDataPalette());
                    chunkPacketInfo.setDataBitsIndex(chunkSectionIndex, packetdataserializer.writerIndex() + PacketDataSerializer.countBytes(this.getDataBits().getDataBits().length));
                    chunkPacketInfo.setPredefinedObjects(chunkSectionIndex, this.predefinedObjects);
                }
                // Paper end

        """);
        source.replace("DataPaletteBlock/a(NBTTagCompound, String, String)/i", """
                // Paper - Anti-Xray - TODO: Should this.predefinedObjects.length just be added here (faster) or should the contents be compared to calculate the size (less RAM)?
                int i = Math.max(4, MathHelper.d(nbttaglist.size() + (this.predefinedObjects == null ? 0 : this.predefinedObjects.length))); // Paper - Anti-Xray - Calculate the size with predefined objects
        """);
        source.replace("DataPaletteBlock/a(NBTTagCompound, String, String)/not_equal_to", """
                if (true || i != this.i) { // Paper - Anti-Xray - Not initialized yet
        """);
        source.insert("before DataPaletteBlock/a(NBTTagCompound, String, String)/along", """
                this.addPredefinedObjects(); // Paper - Anti-Xray - Add predefined objects
        """);
    }
}
