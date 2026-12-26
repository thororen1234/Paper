package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RegionFile implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before use com", """
        import com.destroystokyo.paper.exception.ServerInternalException;
        """);
        source.insert("before access File", """
        import java.io.EOFException;
        """);
        source.insert("before access List", """
        import java.nio.ByteBuffer;
        import java.nio.IntBuffer;
        """);
        source.insert("before RegionFile/a", """
            // Spigot start
            // Minecraft is limited to 256 sections per chunk. So 1MB. This can easily be overriden.
            // So we extend this to use the REAL size when the count is maxed by seeking to that section and reading the length.
            private static final boolean ENABLE_EXTENDED_SAVE = Boolean.parseBoolean(System.getProperty("net.minecraft.server.RegionFile.enableExtendedSave", "true"));
            // Spigot end
        """);
        source.replace("after RegionFile/a", "after RegionFile/e", """
            private final File b;private File getFile() { return b; } // Paper - OBFHELPER
            private RandomAccessFile c;private RandomAccessFile getDataFile() { return c; } // Paper - OBFHELPER
            private final int[] d = new int[1024];private int[] offsets = d; // Paper - OBFHELPER
            private final int[] e = new int[1024];private int[] timestamps = e; // Paper - OBFHELPER
        """);
        source.insert("before RegionFile/<init>(File)/string_literal", """

        """);
        source.replace("after RegionFile/<init>(File)/string_literal", "before RegionFile/<init>(File)/plus_assignment", """
                    if (this.c.length() < 8192L) { // Paper - headers should be 8192
                        this.c.write(a);
                        this.c.write(a);
        """);
        source.insert("before RegionFile/<init>(File)/block [8/12]", """
                    // Paper Start
                    ByteBuffer header = ByteBuffer.allocate(8192);
                    while (header.hasRemaining())  {
                        if (this.c.getChannel().read(header) == -1) throw new EOFException();
                    }
                    header.clear();
                    IntBuffer headerAsInts = header.asIntBuffer();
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
                            org.bukkit.Bukkit.getLogger().log(java.util.logging.Level.WARNING, "Invalid chunk: ({0}, {1}) Offset: {2} Length: {3} runs off end file. {4}", new Object[]{j % 32, (int) (j / 32), k >> 8, length, file});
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
                                    org.bukkit.Bukkit.getLogger().log(java.util.logging.Level.WARNING, "Invalid chunk: ({0}, {1}) Offset: {2} Invalid Size: {3}>{4} {5}", new Object[]{i, j, l, j1, i1 * 4096, this.b}); // Spigot
        """);
        source.insert("after RegionFile/a(int, int)/less_than_equal", """
                                    org.bukkit.Bukkit.getLogger().log(java.util.logging.Level.WARNING, "Invalid chunk: ({0}, {1}) Offset: {2} Invalid Size: {3} {4}", new Object[]{i, j, l, j1, this.b}); // Spigot
        """);
        source.replace("head RegionFile/b(int, int)", "tail RegionFile/b(int, int)", """
            public DataOutputStream getWriteStream(int i, int j) { return b(i, j); } @Nullable public DataOutputStream b(int i, int j) { // Paper - OBFHELPER
                return this.d(i, j) ? null : new DataOutputStream(new RegionFile.ChunkBuffer(i, j)); // Paper - remove middleware, move deflate to .close() for dynamic levels
        """);
        source.insert("after RegionFile/a(int, int, byte[], int)/j1", """
                    // Spigot start
                    if (j1 == 255) {
                        this.c.seek(i1 * 4096);
                        j1 = (this.c.readInt() + 4) / 4096 + 1;
                    }
                    // Spigot end
        """);
        source.replace("RegionFile/a(int, int, byte[], int)/return", """
                        // Spigot start
                        if (!USE_SPIGOT_OVERSIZED_METHOD && !RegionFileCache.isOverzealous()) throw new ChunkTooLargeException(i, j, k1); // Paper - throw error instead
                        org.bukkit.Bukkit.getLogger().log(java.util.logging.Level.WARNING,"Large Chunk Detected: ({0}, {1}) Size: {2} {3}", new Object[]{i, j, k1, this.b});
                        if (!ENABLE_EXTENDED_SAVE) return;
                        // Spigot end
        """);
        source.replace("RegionFile/a(int, int, byte[], int)/or [1/2]", """
                            this.a(i, j, l1 << 8 | (k1 > 255 ? 255 : k1)); // Spigot
        """);
        source.replace("RegionFile/a(int, int, byte[], int)/or [2/2]", """
                            this.a(i, j, i1 << 8 | (k1 > 255 ? 255 : k1)); // Spigot
        """);
        source.replace("after RegionFile/a(int, int, byte[], int)/ioexception", "after RegionFile/a(int, int, byte[], int)/call printStackTrace", """
                    org.spigotmc.SneakyThrow.sneaky(ioexception); // Paper - we want the upper try/catch to retry this
        """);
        source.insert("before RegionFile/ChunkBuffer", """
            // Paper start
            public synchronized void deleteChunk(int j1) {
                backup();
                int k = offsets[j1];
                int x = j1 & 1024;
                int z = j1 >> 2;
                int offset = (k >> 8);
                int len = (k & 255);
                org.apache.logging.log4j.Logger logger = org.apache.logging.log4j.LogManager.getLogger();
                String debug = "idx:" + + j1 + " - " + x + "," + z + " - offset: " + offset + " - len: " + len;
                try {
                    RandomAccessFile file = getDataFile();
                    file.seek(j1 * 4);
                    file.writeInt(0);
                    // clear the timestamp
                    file.seek(4096 + j1 * 4);
                    file.writeInt(0);
                    timestamps[j1] = 0;
                    offsets[j1] = 0;
                    logger.error("Deleted corrupt chunk (" + debug + ") " + getFile().getAbsolutePath(), e);
                } catch (IOException e) {

                    logger.error("Error deleting corrupt chunk (" + debug + ") " + getFile().getAbsolutePath(), e);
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
