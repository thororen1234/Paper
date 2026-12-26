package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RegionFile implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before use com", """
        import com.destroystokyo.paper.exception.ServerInternalException;
        """);
        source.insert("before RegionFile/a", """
            // Spigot start
            // Minecraft is limited to 256 sections per chunk. So 1MB. This can easily be overriden.
            // So we extend this to use the REAL size when the count is maxed by seeking to that section and reading the length.
            private static final boolean ENABLE_EXTENDED_SAVE = Boolean.parseBoolean(System.getProperty("net.minecraft.server.RegionFile.enableExtendedSave", "true"));
            // Spigot end
        """);
        source.replace("after RegionFile/a", "after RegionFile/f", """
            private final File b;private File getFile() { return b; } // Paper - OBFHELPER
            private RandomAccessFile c;private RandomAccessFile getDataFile() { return c; } // Paper - OBFHELPER
            private final int[] d = new int[1024];private int[] offsets = d; // Paper - OBFHELPER
            private final int[] e = new int[1024];private int[] timestamps = e; // Paper - OBFHELPER
            private List<Boolean> f; private List<Boolean> getFreeSectors() { return this.f; } // Paper - OBFHELPER
        """);
        source.replace("after RegionFile/<init>(File)/string_literal", "head RegionFile/<init>(File)/block [4/12]", """
                    if (this.c.length() < 8192L) { // Paper - headers should be 8192
        """);
        source.insert("after RegionFile/<init>(File)/k", """
                    // Paper Start
                    java.nio.ByteBuffer header = java.nio.ByteBuffer.allocate(8192);
                    while (header.hasRemaining())  {
                        if (this.c.getChannel().read(header) == -1) throw new java.io.EOFException();
                    }
                    header.clear();
                    java.nio.IntBuffer headerAsInts = header.asIntBuffer();
                    initOversizedState();
                    // Paper End
        """);
        source.replace("head RegionFile/<init>(File)/block [8/12]", "before RegionFile/<init>(File)/access d", """
                        k = headerAsInts.get(); // Paper
        """);
        source.replace("before RegionFile/<init>(File)/call size", "after RegionFile/<init>(File)/l", """
                        // Spigot start
                        int length = k & 255;
                        if (length == 255) {
                            if ((k >> 8) <= this.f.size()) {
                                 // We're maxed out, so we need to read the proper length from the section
                                this.c.seek((k >> 8) * 4096);
                                length = (this.c.readInt() + 4) / 4096 + 1;
                                this.c.seek(j * 4 + 4); // Go back to where we were
                            }
                        }
                        if (k > 0 && (k >> 8) > 1 && (k >> 8) + (length) <= this.f.size()) { // Paper >= 1 as 0/1 are the headers, and negative isnt valid
                            for (int l = 0; l < (length); ++l) {
                                // Spigot end
        """);
        source.insert("after RegionFile/<init>(File)/if [4/4]", """
                        // Spigot start
                        else if (k != 0) { // Paper
                            org.bukkit.Bukkit.getLogger().log(java.util.logging.Level.SEVERE, "Invalid chunk: ({0}, {1}) Offset: {2} Length: {3} runs off end file. {4}", new Object[]{j % 32, (int) (j / 32), k >> 8, length, file}); // Paper
                            deleteChunk(j); // Paper
                        }
                        // Spigot end
        """);
        source.replace("head RegionFile/<init>(File)/block [11/12]", "after RegionFile/<init>(File)/access e", """
                        k = headerAsInts.get(); // Paper
                        if (offsets[j] != 0) this.timestamps[j] = k; // Paper - don't set timestamp if it got 0'd above due to corruption
        """);
        source.insert("after RegionFile/<init>(File)/call printStackTrace", """
                    ServerInternalException.reportInternalException(ioexception); // Paper
        """);
        source.replace("head RegionFile/a(int, int)", "after RegionFile/a(int, int)/i", """
            public synchronized DataInputStream getReadStream(int i, int j) { return a(i, j); } @Nullable public synchronized DataInputStream a(int i, int j) { // Paper - OBFHELPER
        """);
        source.insert("after RegionFile/a(int, int)/i1", """
                            // Spigot start
                            if (i1 == 255) {
                                this.c.seek(l * 4096);
                                i1 = (this.c.readInt() + 4) / 4096 + 1;
                            }
                            // Spigot end
        """);
        source.insert("head RegionFile/a(int, int)/block [9/15]", """
                                    org.bukkit.Bukkit.getLogger().log(java.util.logging.Level.SEVERE, "Invalid chunk: ({0}, {1}) Offset: {2} Invalid Size: {3}>{4} {5}", new Object[]{i, j, l, j1, i1 * 4096, this.b}); // Spigot
        """);
        source.insert("after RegionFile/a(int, int)/less_than_equal", """
                                    org.bukkit.Bukkit.getLogger().log(java.util.logging.Level.SEVERE, "Invalid chunk: ({0}, {1}) Offset: {2} Invalid Size: {3} {4}", new Object[]{i, j, l, j1, this.b}); // Spigot
        """);
        source.replace("head RegionFile/c(int, int)", "tail RegionFile/c(int, int)", """
            public DataOutputStream getWriteStream(int i, int j) { return c(i, j); } @Nullable public DataOutputStream c(int i, int j) { // Paper - OBFHELPER
                return this.e(i, j) ? null : new DataOutputStream(new RegionFile.ChunkBuffer(i, j)); // Paper - remove middleware, move deflate to .close() for dynamic levels
        """);
        source.replace("after RegionFile/a(int, int, byte[], int)/l", "after RegionFile/a(int, int, byte[], int)/j1", """
                    int i1 = l >> 8; final int oldSectorOffset = i1; // Paper - store variable for later
                    int j1 = l & 255; final int oldSectorCount; // Paper - store variable for later
                    // Spigot start
                    if (j1 == 255) {
                        this.c.seek(i1 * 4096);
                        j1 = (this.c.readInt() + 4) / 4096 + 1;
                    }
                    // Spigot end
                    oldSectorCount = j1; // Paper - store variable for later (watch out for re-assignments of j1)
        """);
        source.replace("RegionFile/a(int, int, byte[], int)/return", """
                        // Spigot start
                        if (!USE_SPIGOT_OVERSIZED_METHOD && !RegionFileCache.isOverzealous()) throw new ChunkTooLargeException(i, j, k1); // Paper - throw error instead
                        org.bukkit.Bukkit.getLogger().log(java.util.logging.Level.WARNING,"Large Chunk Detected: ({0}, {1}) Size: {2} {3}", new Object[]{i, j, k1, this.b});
                        if (!ENABLE_EXTENDED_SAVE) return;
                        // Spigot end
        """);
        source.replace("RegionFile/a(int, int, byte[], int)/equal_to", """
                    if (false && i1 != 0 && j1 == k1) { // Paper - We never want to overrite old data
        """);
        source.replace("RegionFile/a(int, int, byte[], int)/block [6/18]", """
                        // Paper - We do not free old sectors until we are done writing the new chunk data
        """);
        source.replace("RegionFile/a(int, int, byte[], int)/or [1/2]", """
                            //this.a(i, j, l1 << 8 | (k1 > 255 ? 255 : k1)); // Spigot // Paper - We only write to header after we've written chunk data
        """);
        source.replace("before RegionFile/a(int, int, byte[], int)/call a [3/5]", "tail RegionFile/a(int, int, byte[], int)/block [14/18]", """
                            this.writeChunk(i, j,i1 << 8 | (k1 > 255 ? 255 : k1), i1, abyte, k); // Paper - Ensure we do not corrupt region files
        """);
        source.replace("after RegionFile/a(int, int, byte[], int)/multiply", "after RegionFile/a(int, int, byte[], int)/or [2/2]", """
                            this.writeChunk(i, j, i1 << 8 | (k1 > 255 ? 255 : k1), i1, abyte, k); // Paper - Ensure we do not corrupt region files
        """);
        source.insert("after RegionFile/a(int, int, byte[], int)/if [8/8]", """

                        // Paper start - Now that we've written the new chunk we can free the old data
                        for (int off = 0; off < oldSectorCount; ++off) {
                            this.getFreeSectors().set(oldSectorOffset + off, true);
                        }
                        // Paper end
        """);
        source.replace("RegionFile/a(int, int, byte[], int)/call b", """
                    // Paper - move this into writeChunkData
        """);
        source.replace("after RegionFile/a(int, int, byte[], int)/ioexception", "after RegionFile/a(int, int, byte[], int)/call printStackTrace", """
                    com.destroystokyo.paper.util.SneakyThrow.sneaky(ioexception); // Paper - we want the upper try/catch to retry this
        """);
        source.insert("before RegionFile/a(int, byte[], int)", """
            private void writeChunkData(final int sectorOffset, final byte[] data, final int dataLength) throws IOException { this.a(sectorOffset, data, dataLength); } // Paper - OBFHELPER
        """);
        source.replace("before RegionFile/a(int, byte[], int)/plus", "before RegionFile/a(int, byte[], int)/call write", """
                this.writeIntAndByte(j + 1, (byte)2); // Paper - Avoid 4 io write calls
        """);
        source.insert("before RegionFile/a(int, int, int)", """
            private void updateChunkHeader(final int x, final int z, final int offset) throws IOException { this.a(x, z, offset); } // Paper - OBFHELPER
        """);
        source.replace("head RegionFile/a(int, int, int)", "after RegionFile/a(int, int, int)/assignment", """
                // Paper - move this to after the write
        """);
        source.replace("after RegionFile/a(int, int, int)/call seek", "tail RegionFile/a(int, int, int)", """
                this.writeInt(k); // Paper - Avoid 3 io write calls
                this.d[i + j * 32] = k; // Paper - move this to after the write
        """);
        source.insert("before RegionFile/b(int, int, int)", """
            private void updateChunkTime(final int x, final int z, final int time) throws IOException { this.b(x, z, time); } // Paper - OBFHELPER
        """);
        source.replace("head RegionFile/b(int, int, int)", "after RegionFile/b(int, int, int)/assignment", """
                // Paper - move this to after the write
        """);
        source.replace("after RegionFile/b(int, int, int)/call seek", "tail RegionFile/b(int, int, int)", """
                this.writeInt(k); // Paper - Avoid 3 io write calls
                this.e[i + j * 32] = k; // Paper - move this to after the write
        """);
        source.insert("after RegionFile/close()", """

            // Paper start
            private static final boolean FLUSH_ON_SAVE = Boolean.getBoolean("paper.flush-on-save");
            private void syncRegionFile() throws IOException {
                if (!FLUSH_ON_SAVE) {
                    return;
                }
                this.getDataFile().getFD().sync(); // rethrow exception as we want to avoid corrupting a regionfile
            }

            private final java.nio.ByteBuffer scratchBuffer = java.nio.ByteBuffer.allocate(8);

            private void writeInt(final int value) throws IOException {
                synchronized (scratchBuffer) {
                    this.scratchBuffer.putInt(0, value);
                    this.getDataFile().write(this.scratchBuffer.array(), 0, 4);
                }
            }

            // writes v1 then v2
            private void writeIntAndByte(final int v1, final byte v2) throws IOException {
                synchronized (scratchBuffer) {
                    this.scratchBuffer.putInt(0, v1);
                    this.scratchBuffer.put(4, v2);
                    this.getDataFile().write(this.scratchBuffer.array(), 0, 5);
                }
            }

            private void writeChunk(final int x, final int z, final int chunkHeaderData,
                                    final int chunkOffset, final byte[] chunkData, final int chunkDataLength) throws IOException {
                this.writeChunkData(chunkOffset, chunkData, chunkDataLength);
                this.syncRegionFile(); // Sync is required to ensure the previous data is written successfully
                this.updateChunkTime(x, z, (int) (SystemUtils.getTimeMillis() / 1000L));
                this.updateChunkHeader(x, z, chunkHeaderData);
                this.syncRegionFile(); // Ensure header changes go through
            }

            public synchronized void deleteChunk(int j1) {
                backup();
                int k = offsets[j1];
                int x = j1 & 1024;
                int z = j1 >> 2;
                int offset = (k >> 8);
                int len = (k & 255);
                String debug = "idx:" + + j1 + " - " + x + "," + z + " - offset: " + offset + " - len: " + len;
                try {
                    timestamps[j1] = 0;
                    offsets[j1] = 0;
                    RandomAccessFile file = getDataFile();
                    file.seek(j1 * 4);
                    file.writeInt(0);
                    // clear the timestamp
                    file.seek(4096 + j1 * 4);
                    file.writeInt(0);
                    org.bukkit.Bukkit.getLogger().log(java.util.logging.Level.SEVERE, "Deleted corrupt chunk (" + debug + ") " + getFile().getAbsolutePath(), e);
                } catch (IOException e) {

                    org.bukkit.Bukkit.getLogger().log(java.util.logging.Level.SEVERE, "Error deleting corrupt chunk (" + debug + ") " + getFile().getAbsolutePath(), e);
                }
            }
            private boolean backedUp = false;
            private synchronized void backup() {
                if (backedUp) {
                    return;
                }
                backedUp = true;
                File file = this.getFile();
                java.text.DateFormat formatter = new java.text.SimpleDateFormat("yyyy-MM-dd");
                java.util.Date today = new java.util.Date();
                File corrupt = new File(file.getParentFile(), file.getName() + "." + formatter.format(today) + ".corrupt");
                if (corrupt.exists()) {
                    return;
                }
                org.apache.logging.log4j.Logger logger = org.apache.logging.log4j.LogManager.getLogger();
                logger.error("Region file " + file.getAbsolutePath() + " was corrupt. Backing up to " + corrupt.getAbsolutePath() + " and repairing");
                try {
                    java.nio.file.Files.copy(file.toPath(), corrupt.toPath());

                } catch (IOException e) {
                    logger.error("Error backing up corrupt file" + file.getAbsolutePath(), e);
                }
            }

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
                return new File(getFile().getParentFile(), getFile().getName().replaceAll("\\\\.mca$", "") + ".oversized.nbt");
            }

            private File getOversizedFile(int x, int z) {
                return new File(this.getFile().getParentFile(), this.getFile().getName().replaceAll("\\\\.mca$", "") + "_oversized_" + x + "_" + z + ".nbt");
            }

            void writeOversizedData(int x, int z, NBTTagCompound oversizedData) throws IOException {
                File file = getOversizedFile(x, z);
                try (DataOutputStream out = new DataOutputStream(new BufferedOutputStream(new DeflaterOutputStream(new java.io.FileOutputStream(file), new java.util.zip.Deflater(java.util.zip.Deflater.BEST_COMPRESSION), 32 * 1024), 32 * 1024))) {
                    NBTCompressedStreamTools.writeNBT(oversizedData, out);
                }
                this.setOversized(x, z, true);

            }

            synchronized NBTTagCompound getOversizedData(int x, int z) throws IOException {
                File file = getOversizedFile(x, z);
                try (DataInputStream out = new DataInputStream(new BufferedInputStream(new InflaterInputStream(new java.io.FileInputStream(file))))) {
                    return NBTCompressedStreamTools.readNBT(out);
                }

            }

            private static final boolean USE_SPIGOT_OVERSIZED_METHOD = Boolean.getBoolean("Paper.useSpigotExtendedSaveMethod"); // Paper
            static {
                if (USE_SPIGOT_OVERSIZED_METHOD) {
                    org.bukkit.Bukkit.getLogger().log(java.util.logging.Level.SEVERE, "====================================");
                    org.bukkit.Bukkit.getLogger().log(java.util.logging.Level.SEVERE, "Using Spigot Oversized Chunk save method. Warning this will result in extremely fragmented chunks, as well as making the entire region file unable to be to used in any other software but Forge or Spigot (not usable in Vanilla or CraftBukkit). Paper's method is highly recommended.");
                    org.bukkit.Bukkit.getLogger().log(java.util.logging.Level.SEVERE, "====================================");
                }
            }
            public class ChunkTooLargeException extends RuntimeException {
                public ChunkTooLargeException(int x, int z, int sectors) {
                    super("Chunk " + x + "," + z + " of " + getFile().toString() + " is too large (" + sectors + "/256)");
                }
            }
            private static class DirectByteArrayOutputStream extends ByteArrayOutputStream {
                public DirectByteArrayOutputStream() {
                    super();
                }

                public DirectByteArrayOutputStream(int size) {
                    super(size);
                }

                public byte[] getBuffer() {
                    return this.buf;
                }
            }
            // Paper end
        """);
        source.replace("before RegionFile/ChunkBuffer/close()", "tail RegionFile/ChunkBuffer/close()", """
                public void close() throws IOException {
                    // Paper start - apply dynamic compression
                    int origLength = this.count;
                    byte[] buf = this.buf;
                    DirectByteArrayOutputStream out = compressData(buf, origLength);
                    byte[] bytes = out.getBuffer();
                    int length = out.size();

                    RegionFile.this.a(this.b, this.c, bytes, length); // Paper - change to bytes/length
        """);
        source.insert("tail RegionFile", """

            private static final byte[] compressionBuffer = new byte[1024 * 64]; // 64k fits most standard chunks input size even, ideally 1 pass through zlib
            private static final java.util.zip.Deflater deflater = new java.util.zip.Deflater();
            // since file IO is single threaded, no benefit to using per-region file buffers/synchronization, we can change that later if it becomes viable.
            private static DirectByteArrayOutputStream compressData(byte[] buf, int length) throws IOException {
                synchronized (deflater) {
                    deflater.setInput(buf, 0, length);
                    deflater.finish();

                    DirectByteArrayOutputStream out = new DirectByteArrayOutputStream(length);
                    while (!deflater.finished()) {
                        out.write(compressionBuffer, 0, deflater.deflate(compressionBuffer));
                    }
                    out.close();
                    deflater.reset();
                    return out;
                }
            }
            // Paper end

        """);
    }
}
