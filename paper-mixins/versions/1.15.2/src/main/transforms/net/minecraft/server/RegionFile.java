package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RegionFile implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before use javax", """
        import java.util.zip.InflaterInputStream; // Paper

        """);
        source.insert("after RegionFile/freeSectors", """
            public final File file;

            public final java.util.concurrent.locks.ReentrantLock fileLock = new java.util.concurrent.locks.ReentrantLock(true); // Paper

            // Paper start - Cache chunk status
            private final ChunkStatus[] statuses = new ChunkStatus[32 * 32];

            private boolean closed;

            // invoked on write/read
            public void setStatus(int x, int z, ChunkStatus status) {
                if (this.closed) {
                    // We've used an invalid region file.
                    throw new IllegalStateException("RegionFile is closed");
                }
                this.statuses[this.getChunkLocation(new ChunkCoordIntPair(x, z))] = status;
            }

            public ChunkStatus getStatusIfCached(int x, int z) {
                if (this.closed) {
                    // We've used an invalid region file.
                    throw new IllegalStateException("RegionFile is closed");
                }
                final int location = this.getChunkLocation(new ChunkCoordIntPair(x, z));
                return this.statuses[location];
            }
            // Paper end
        """);
        source.insert("head RegionFile/<init>(java.nio.file.Path, java.nio.file.Path, RegionFileCompression)", """
                this.file = java_nio_file_path.toFile(); // Paper
        """);
        source.insert("after RegionFile/<init>(java.nio.file.Path, java.nio.file.Path, RegionFileCompression)/call allocateDirect", """
                initOversizedState();
        """);
        source.replace("before RegionFile/<init>(java.nio.file.Path, java.nio.file.Path, RegionFileCompression)/call limit", "before RegionFile/<init>(java.nio.file.Path, java.nio.file.Path, RegionFileCompression)/access h", """
                    ((java.nio.Buffer) this.g).limit(1024);
                    ((java.nio.Buffer) this.f).position(4096);
        """);
        source.replace("after RegionFile/<init>(java.nio.file.Path, java.nio.file.Path, RegionFileCompression)/call a [1/3]", "before RegionFile/<init>(java.nio.file.Path, java.nio.file.Path, RegionFileCompression)/i", """
                    ((java.nio.Buffer) this.f).position(0);
        """);
        source.insert("after RegionFile/<init>(java.nio.file.Path, java.nio.file.Path, RegionFileCompression)/i1", """
                                // Spigot start
                                if (i1 == 255) {
                                    // We're maxed out, so we need to read the proper length from the section
                                    ByteBuffer realLen = ByteBuffer.allocate(4);
                                    this.dataFile.read(realLen, l * 4096);
                                    i1 = (realLen.getInt(0) + 4) / 4096 + 1;
                                }
                                // Spigot end
        """);
        source.insert("before RegionFile/a(ChunkCoordIntPair)", """
            @Nullable public synchronized DataInputStream getReadStream(ChunkCoordIntPair chunkCoordIntPair) throws IOException { return a(chunkCoordIntPair);} // Paper - OBFHELPER
        """);
        source.insert("after RegionFile/a(ChunkCoordIntPair)/k", """
                    // Spigot start
                    if (k == 255) {
                        ByteBuffer realLen = ByteBuffer.allocate(4);
                        this.dataFile.read(realLen, j * 4096);
                        k = (realLen.getInt(0) + 4) / 4096 + 1;
                    }
                    // Spigot end
        """);
        source.replace("after RegionFile/a(ChunkCoordIntPair)/call read", "after RegionFile/a(ChunkCoordIntPair)/call flip", """
                    ((java.nio.Buffer) bytebuffer).flip();
        """);
        source.replace("before RegionFile/b(ChunkCoordIntPair)", "head RegionFile/b(ChunkCoordIntPair)", """
            public synchronized boolean b(ChunkCoordIntPair chunkcoordintpair) { // Paper - synchronized
        """);
        source.replace("after RegionFile/b(ChunkCoordIntPair)/call read", "after RegionFile/b(ChunkCoordIntPair)/call flip", """
                        ((java.nio.Buffer) bytebuffer).flip();
        """);
        source.insert("after RegionFile/b(ChunkCoordIntPair)/ioexception", """
                        com.destroystokyo.paper.util.SneakyThrow.sneaky(ioexception); // Paper - we want the upper try/catch to retry this
        """);
        source.replace("after RegionFile/a()/or", "before RegionFile/a()/return", """
                ((java.nio.Buffer) bytebuffer).flip();
        """);
        source.replace("RegionFile/a(java.nio.file.Path, ByteBuffer)/int_literal", """
                    ((java.nio.Buffer) bytebuffer).position(5);
        """);
        source.insert("before RegionFile/a(java.nio.file.Path, ByteBuffer)/throw", """
                    com.destroystokyo.paper.exception.ServerInternalException.reportInternalException(throwable); // Paper
        """);
        source.replace("head RegionFile/b()", "after RegionFile/b()/int_literal", """
                ((java.nio.Buffer) this.f).position(0);
        """);
        source.insert("before RegionFile/g(ChunkCoordIntPair)", """
            private final int getChunkLocation(ChunkCoordIntPair chunkcoordintpair) { return this.g(chunkcoordintpair); } // Paper - OBFHELPER
        """);
        source.insert("head RegionFile/close()", """
                // Paper start - Prevent regionfiles from being closed during use
                this.fileLock.lock();
                synchronized (this) {
                try {
                // Paper end
                this.closed = true; // Paper
        """);
        source.insert("after RegionFile/close()/try [1/3]", """
                } finally { // Paper start - Prevent regionfiles from being closed during use
                    this.fileLock.unlock();
                }
                } // Paper end
        """);
        source.replace("before RegionFile/c()/call position", "before RegionFile/c()/minus", """
                    ((java.nio.Buffer) bytebuffer).position(0);
        """);
        source.insert("after RegionFile/b [2/2]", """

            private final byte[] oversized = new byte[1024];
            private int oversizedCount = 0;

            private synchronized void initOversizedState() throws IOException {
                File metaFile = getOversizedMetaFile();
                if (metaFile.exists()) {
                    final byte[] read = java.nio.file.Files.readAllBytes(metaFile.toPath());
                    System.arraycopy(read, 0, oversized, 0, oversized.length);
                    for (byte temp : oversized) {
                        oversizedCount += temp;
                    }
                }
            }

            private static int getChunkIndex(int x, int z) {
                return (x & 31) + (z & 31) * 32;
            }
            synchronized boolean isOversized(int x, int z) {
                return this.oversized[getChunkIndex(x, z)] == 1;
            }
            synchronized void setOversized(int x, int z, boolean oversized) throws IOException {
                final int offset = getChunkIndex(x, z);
                boolean previous = this.oversized[offset] == 1;
                this.oversized[offset] = (byte) (oversized ? 1 : 0);
                if (!previous && oversized) {
                    oversizedCount++;
                } else if (!oversized && previous) {
                    oversizedCount--;
                }
                if (previous && !oversized) {
                    File oversizedFile = getOversizedFile(x, z);
                    if (oversizedFile.exists()) {
                        oversizedFile.delete();
                    }
                }
                if (oversizedCount > 0) {
                    if (previous != oversized) {
                        writeOversizedMeta();
                    }
                } else if (previous) {
                    File oversizedMetaFile = getOversizedMetaFile();
                    if (oversizedMetaFile.exists()) {
                        oversizedMetaFile.delete();
                    }
                }
            }

            private void writeOversizedMeta() throws IOException {
                java.nio.file.Files.write(getOversizedMetaFile().toPath(), oversized);
            }

            private File getOversizedMetaFile() {
                return new File(this.file.getParentFile(), this.file.getName().replaceAll("\\\\.mca$", "") + ".oversized.nbt");
            }

            private File getOversizedFile(int x, int z) {
                return new File(this.file.getParentFile(), this.file.getName().replaceAll("\\\\.mca$", "") + "_oversized_" + x + "_" + z + ".nbt");
            }

            synchronized NBTTagCompound getOversizedData(int x, int z) throws IOException {
                File file = getOversizedFile(x, z);
                try (DataInputStream out = new DataInputStream(new BufferedInputStream(new InflaterInputStream(new java.io.FileInputStream(file))))) {
                    return NBTCompressedStreamTools.readNBT(out);
                }

            }
            // Paper end
        """);
    }
}
