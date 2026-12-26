package io.papermc.paper.transforms.net.minecraft.world.level.chunk.storage;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;
import io.papermc.paper.structural.shared.RegionFileEdits;

public final class RegionFile implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before use javax", """
        import java.util.zip.InflaterInputStream; // Paper

        """);
        source.insert("after access Util", """
        import net.minecraft.nbt.CompoundTag;
        import net.minecraft.nbt.NbtIo;
        """);
        RegionFileEdits.addRecoveryAndLocking(source);
        source.insert("after RegionFile/<init>(Path, Path, boolean)", """
            // Paper start - add can recalc flag
            public RegionFile(Path file, Path directory, boolean dsync, boolean canRecalcHeader) throws IOException {
                this(file, directory, RegionFileVersion.VERSION_DEFLATE, dsync, canRecalcHeader);
            }
            // Paper end - add can recalc flag
        """);
        source.insert("head RegionFile/<init>(Path, Path, RegionFileVersion, boolean)", """
                // Paper start - add can recalc flag
                this(file, directory, outputChunkStreamVersion, dsync, false);
            }
            public RegionFile(Path file, Path directory, RegionFileVersion outputChunkStreamVersion, boolean dsync, boolean canRecalcHeader) throws IOException {
                this.canRecalcHeader = canRecalcHeader;
                // Paper end - add can recalc flag
        """);
        source.insert("before RegionFile/<init>(Path, Path, RegionFileVersion, boolean)/new RegionBitmap", """
                this.regionFile = file; // Paper
                initOversizedState(); // Paper
        """);
        source.replace("RegionFile/<init>(Path, Path, RegionFileVersion, boolean)/j", """
                        final long j = Files.size(file); final long regionFileSize = j; // Paper - recalculate header on header corruption
        """);
        source.replace("before RegionFile/<init>(Path, Path, RegionFileVersion, boolean)/k", "after RegionFile/<init>(Path, Path, RegionFileVersion, boolean)/l", """
                        boolean needsHeaderRecalc = false; // Paper - recalculate header on header corruption
                        boolean hasBackedUp = false; // Paper - recalculate header on header corruption
                        for (int k = 0; k < 1024; ++k) { final int headerLocation = k; // Paper - we expect this to be the header location
                            final int l = this.offsets.get(k);
        """);
        source.replace("before RegionFile/<init>(Path, Path, RegionFileVersion, boolean)/i1", "after RegionFile/<init>(Path, Path, RegionFileVersion, boolean)/j1", """
                                final int i1 = RegionFile.getSectorNumber(l); final int offset = i1; // Paper - we expect this to be offset in file in sectors
                                int j1 = RegionFile.getNumSectors(l); final int sectorLength; // Paper - diff on change, we expect this to be sector length of region - watch out for reassignments
        """);
        source.replace("after RegionFile/<init>(Path, Path, RegionFileVersion, boolean)/if [6/7]", "before RegionFile/<init>(Path, Path, RegionFileVersion, boolean)/if [7/9]", """
                                // Spigot end
                                sectorLength = j1; // Paper - diff on change, we expect this to be sector length of region

        """);
        source.replace("after RegionFile/<init>(Path, Path, RegionFileVersion, boolean)/new_array [2/3]", "before RegionFile/<init>(Path, Path, RegionFileVersion, boolean)/if [8/9]", """
                                    //this.offsets.put(k, 0); // Paper - we catch this, but need it in the header for the summary change
        """);
        source.replace("after RegionFile/<init>(Path, Path, RegionFileVersion, boolean)/call warn [3/4]", "before RegionFile/<init>(Path, Path, RegionFileVersion, boolean)/greater_than", """
                                    //this.offsets.put(k, 0); // Paper - we catch this, but need it in the header for the summary change
        """);
        source.replace("after RegionFile/<init>(Path, Path, RegionFileVersion, boolean)/new_array [3/3]", "tail RegionFile/<init>(Path, Path, RegionFileVersion, boolean)/block [13/14]", """
                                    //this.offsets.put(k, 0); // Paper - we catch this, but need it in the header for the summary change
        """);
        source.replace("head RegionFile/<init>(Path, Path, RegionFileVersion, boolean)/block [14/14]", "tail RegionFile/<init>(Path, Path, RegionFileVersion, boolean)/block [14/14]", """
                                    //this.usedSectors.force(i1, j1); // Paper - move this down so we can check if it fails to allocate
        """);
        RegionFileEdits.recoverCorruptHeader(source);
        source.insert("after RegionFile/<init>(Path, Path, RegionFileVersion, boolean)/for_loop", """
                        // Paper start - recalculate header on header corruption
                        // we move the recalc here so comparison to old header is correct when logging to console
                        if (needsHeaderRecalc) { // true if header gave us overlapping allocations or had other issues
                            LOGGER.error("Recalculating regionfile " + this.regionFile.toAbsolutePath() + ", header gave erroneous offsets & locations");
                            this.recalculateHeader();
                        }
                        // Paper end
        """);
        source.replace("head RegionFile/getExternalChunkPath(ChunkPos)", "after RegionFile/getExternalChunkPath(ChunkPos)/s", """
                String s = "c." + chunkPos.x + "." + chunkPos.z + ".mcc"; // Paper - diff on change
        """);
        RegionFileEdits.locateOversizedChunks(source);
        source.insert("before RegionFile/getChunkDataInputStream(ChunkPos)/return [2/7]", """
                        // Paper start - recalculate header on regionfile corruption
                        if (this.canRecalcHeader && this.recalculateHeader()) {
                            return this.getChunkDataInputStream(pos);
                        }
                        // Paper end - recalculate header on regionfile corruption
        """);
        source.insert("before RegionFile/getChunkDataInputStream(ChunkPos)/return [3/7]", """
                            // Paper start - recalculate header on regionfile corruption
                            if (this.canRecalcHeader && this.recalculateHeader()) {
                                return this.getChunkDataInputStream(pos);
                            }
                            // Paper end - recalculate header on regionfile corruption
        """);
        source.insert("tail RegionFile/getChunkDataInputStream(ChunkPos)/block [10/13]", """
                                    // Paper start - recalculate header on regionfile corruption
                                    if (this.canRecalcHeader && this.recalculateHeader()) {
                                        return this.getChunkDataInputStream(pos);
                                    }
                                    // Paper end - recalculate header on regionfile corruption
        """);
        source.replace("before RegionFile/getChunkDataInputStream(ChunkPos)/call getExternalChunkVersion", "before RegionFile/getChunkDataInputStream(ChunkPos)/greater_than", """
                                // Paper start - recalculate header on regionfile corruption
                                final DataInputStream ret = this.createExternalChunkInputStream(pos, RegionFile.getExternalChunkVersion(b0));
                                if (ret == null && this.canRecalcHeader && this.recalculateHeader()) {
                                    return this.getChunkDataInputStream(pos);
                                }
                                return ret;
                                // Paper end - recalculate header on regionfile corruption
        """);
        RegionFileEdits.recoverCorruptChunk(source, "before RegionFile/getChunkDataInputStream(ChunkPos)/return [5/7]");
        RegionFileEdits.recoverCorruptChunk(source, "before RegionFile/getChunkDataInputStream(ChunkPos)/return [6/7]");
        source.replace("RegionFile/getChunkDataInputStream(ChunkPos)/call createStream", """
                                // Paper start - recalculate header on regionfile corruption
                                final DataInputStream ret = this.createChunkInputStream(pos, b0, RegionFile.createStream(bytebuffer, j1));
                                if (ret == null && this.canRecalcHeader && this.recalculateHeader()) {
                                    return this.getChunkDataInputStream(pos);
                                }
                                return ret;
                                // Paper end - recalculate header on regionfile corruption
        """);
        source.replace("before RegionFile/doesChunkExist(ChunkPos)", "head RegionFile/doesChunkExist(ChunkPos)", """
            public synchronized boolean doesChunkExist(ChunkPos pos) { // Paper - synchronized
        """);
        source.insert("after RegionFile/doesChunkExist(ChunkPos)/ioexception", """
                        com.destroystokyo.paper.util.SneakyThrow.sneaky(ioexception); // Paper - we want the upper try/catch to retry this
        """);
        source.insert("head RegionFile/createExternalStub()", """
                // Paper start - add version param
                return this.createExternalStub(this.version);
            }
            private ByteBuffer createExternalStub(RegionFileVersion version) {
                // Paper end - add version param
        """);
        source.replace("RegionFile/createExternalStub()/or", """
                bytebuffer.put((byte) (version.getId() | 128)); // Paper - replace with version param
        """);
        source.insert("after RegionFile/writeToExternalFile(Path, ByteBuffer)/throwable", """
                    com.destroystokyo.paper.exception.ServerInternalException.reportInternalException(throwable); // Paper
        """);
        source.insert("before RegionFile/getOffsetIndex(ChunkPos)", """
            private static int getChunkLocation(int x, int z) { return (x & 31) + (z & 31) * 32; } // Paper - OBFHELPER - sort of, mirror of logic below
        """);
        source.insert("head RegionFile/close()", """
                // Paper start - Prevent regionfiles from being closed during use
                this.fileLock.lock();
                synchronized (this) {
                try {
                // Paper end
                this.closed = true; // Paper
        """);
        source.insert("after RegionFile/close()/try [1/2]", """
                } finally { // Paper start - Prevent regionfiles from being closed during use
                    this.fileLock.unlock();
                }
                } // Paper end
        """);
        source.insert("before RegionFile/ChunkBuffer", """
            // Paper start
            private final byte[] oversized = new byte[1024];
            private int oversizedCount = 0;

            private synchronized void initOversizedState() throws IOException {
                Path metaFile = getOversizedMetaFile();
                if (Files.exists(metaFile)) {
                    final byte[] read = java.nio.file.Files.readAllBytes(metaFile);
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
                    Path oversizedFile = getOversizedFile(x, z);
                    if (Files.exists(oversizedFile)) {
                        Files.delete(oversizedFile);
                    }
                }
                if (oversizedCount > 0) {
                    if (previous != oversized) {
                        writeOversizedMeta();
                    }
                } else if (previous) {
                    Path oversizedMetaFile = getOversizedMetaFile();
                    if (Files.exists(oversizedMetaFile)) {
                        Files.delete(oversizedMetaFile);
                    }
                }
            }

            private void writeOversizedMeta() throws IOException {
                java.nio.file.Files.write(getOversizedMetaFile(), oversized);
            }

            private Path getOversizedMetaFile() {
                return this.regionFile.getParent().resolve(this.regionFile.getFileName().toString().replaceAll("\\\\.mca$", "") + ".oversized.nbt");
            }

            private Path getOversizedFile(int x, int z) {
                return this.regionFile.getParent().resolve(this.regionFile.getFileName().toString().replaceAll("\\\\.mca$", "") + "_oversized_" + x + "_" + z + ".nbt");
            }

            synchronized CompoundTag getOversizedData(int x, int z) throws IOException {
                Path file = getOversizedFile(x, z);
                try (DataInputStream out = new DataInputStream(new java.io.BufferedInputStream(new InflaterInputStream(Files.newInputStream(file))))) {
                    return NbtIo.read((java.io.DataInput) out);
                }

            }

            public static final int MAX_CHUNK_SIZE = 500 * 1024 * 1024; // Paper - don't write garbage data to disk if writing serialization fails

            // Paper end
        """);
        source.insert("before RegionFile/ChunkBuffer/close()", """
                // Paper start - don't write garbage data to disk if writing serialization fails
                @Override
                public void write(final int b) {
                    if (this.count > MAX_CHUNK_SIZE) {
                        throw new RegionFileStorage.RegionFileSizeException("Region file too large: " + this.count);
                    }
                    super.write(b);
                }

                @Override
                public void write(final byte[] b, final int off, final int len) {
                    if (this.count + len > MAX_CHUNK_SIZE) {
                        throw new RegionFileStorage.RegionFileSizeException("Region file too large: " + (this.count + len));
                    }
                    super.write(b, off, len);
                }
                // Paper end

        """);
    }
}
