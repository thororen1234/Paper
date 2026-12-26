package io.papermc.paper.transforms.net.minecraft.world.level.chunk.storage;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RegionFile implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("RegionFile/use AutoCloseable", """
        public class RegionFile implements AutoCloseable, ca.spottedleaf.moonrise.patches.chunk_system.storage.ChunkSystemRegionFile { // Paper - rewrite chunk system
        """);
        source.insert("before RegionFile/SECTOR_BYTES", """
            public static final int MAX_CHUNK_SIZE = 500 * 1024 * 1024; // Paper - don't write garbage data to disk if writing serialization fails
        """);
        source.insert("before RegionFile/<init>(RegionStorageInfo, Path, Path, boolean)", """
            // Paper start - rewrite chunk system
            // the header can only store sector counts up to this value, larger chunks must be stored externally
            private static final int MAX_INTERNAL_SECTORS = 255;

            private static final net.minecraft.nbt.CompoundTag EXTERNAL_STUB_COMPOUND = new net.minecraft.nbt.CompoundTag();

            private final java.util.concurrent.atomic.AtomicInteger recalculateCount = new java.util.concurrent.atomic.AtomicInteger();

            private static long roundToSectors(final long bytes) {
                return (bytes + 4095L) >>> 12;
            }

            private boolean canRecalcHeader() {
                // only chunk data has an embedded position and timestamp we can use to locate data
                return ca.spottedleaf.moonrise.patches.chunk_system.storage.RegionFileRecovery.isChunkStorage(this.info) && ca.spottedleaf.moonrise.patches.chunk_system.storage.RegionFileRecovery.getRegionFileCoordinates(this.path) != null;
            }

            private int readFully(final ByteBuffer buffer, long position) throws IOException {
                int total = 0;
                while (buffer.hasRemaining()) {
                    final int read = this.file.read(buffer, position);
                    if (read < 0) {
                        break;
                    }
                    total += read;
                    position += read;
                }
                return total;
            }

            private int readLength(final long sector) throws IOException {
                final ByteBuffer length = ByteBuffer.allocate(4);
                if (4 != this.readFully(length, sector * 4096L)) {
                    return -1;
                }

                return length.getInt(0);
            }

            // returns null if the data is not valid, or EXTERNAL_STUB_COMPOUND if the data is a stub for an external chunk
            private net.minecraft.nbt.@Nullable CompoundTag attemptRead(final long sector, final int chunkDataLength, final long fileLength) {
                try {
                    if (chunkDataLength <= 0) {
                        return null;
                    }

                    final long offset = sector * 4096L + 4L; // skip length field

                    if ((offset + chunkDataLength) > fileLength) {
                        return null;
                    }

                    final ByteBuffer chunkData = ByteBuffer.allocate(chunkDataLength);
                    if (chunkDataLength != this.readFully(chunkData, offset)) {
                        return null;
                    }

                    chunkData.flip();

                    final byte compressionType = chunkData.get();
                    if (isExternalStreamChunk(compressionType)) {
                        return EXTERNAL_STUB_COMPOUND;
                    }

                    final RegionFileVersion compression = RegionFileVersion.fromId(compressionType);
                    if (compression == null) {
                        return null;
                    }

                    try (final DataInputStream input = new DataInputStream(compression.wrap(createStream(chunkData, chunkData.remaining())))) {
                        return ca.spottedleaf.moonrise.patches.nbt_rw.FastNBTParser.nbtIoRead(input);
                    }
                } catch (final Exception ex) {
                    return null;
                }
            }

            // moves internal chunk data which is too large to be referenced by the header to its external file,
            // returns the compression type of the data or null if the move failed
            private @Nullable RegionFileVersion moveToExternalFile(final ChunkPos pos, final int sectorOffset, final int rawLength) {
                final Path externalFile = this.getExternalChunkPath(pos);
                try {
                    // skip length field
                    final ByteBuffer chunkData = ByteBuffer.allocate(rawLength - 4);
                    if (chunkData.remaining() != this.readFully(chunkData, sectorOffset * 4096L + 4L)) {
                        throw new IOException("Unexpected end of file");
                    }
                    chunkData.flip();

                    final RegionFileVersion compression = RegionFileVersion.fromId(chunkData.get());

                    final Path tmp = Files.createTempFile(this.externalFileDir, "tmp", null);
                    try {
                        try (final FileChannel out = FileChannel.open(tmp, StandardOpenOption.WRITE)) {
                            while (chunkData.hasRemaining()) {
                                out.write(chunkData);
                            }
                            out.force(true);
                        }
                        Files.move(tmp, externalFile, StandardCopyOption.REPLACE_EXISTING);
                    } finally {
                        Files.deleteIfExists(tmp);
                    }

                    return compression;
                } catch (final IOException ex) {
                    LOGGER.error("Failed to move oversized chunk data for local chunk ({},{}) in regionfile {} to external file {}", pos.x() & 31, pos.z() & 31, this.path.toAbsolutePath(), externalFile.toAbsolutePath(), ex);
                    return null;
                }
            }

            private synchronized void backupRegionFile() {
                final Path backup = this.path.resolveSibling(this.path.getFileName() + "." + Long.toUnsignedString(java.util.concurrent.ThreadLocalRandom.current().nextLong()) + ".backup");
                try {
                    this.file.force(true);
                    LOGGER.warn("Backing up regionfile \\"{}\\" to {}", this.path.toAbsolutePath(), backup.toAbsolutePath());
                    Files.copy(this.path, backup, StandardCopyOption.COPY_ATTRIBUTES);
                    LOGGER.warn("Backed up the regionfile to {}", backup.toAbsolutePath());
                } catch (final IOException ex) {
                    LOGGER.error("Failed to backup to {}", backup.toAbsolutePath(), ex);
                }
            }

            private void setUsedSectors(final java.util.BitSet allocated) {
                this.usedSectors.free(0, Integer.MAX_VALUE);
                for (int start = allocated.nextSetBit(0); start >= 0;) {
                    final int end = allocated.nextClearBit(start);
                    this.usedSectors.force(start, end - start);
                    start = allocated.nextSetBit(end);
                }
            }

            @Override
            public final int moonrise$getRecalculateCount() {
                return this.recalculateCount.get();
            }

            @Override
            public final @Nullable Boolean moonrise$tryRecalcHeader(final int expectedRecalcCount) throws IOException {
                if (!this.canRecalcHeader()) {
                    return Boolean.FALSE;
                }

                synchronized (this) {
                    if (this.recalculateCount.get() != expectedRecalcCount) {
                        return null;
                    }

                    return Boolean.valueOf(this.moonrise$recalculateHeader());
                }
            }

            /*
             * Instead of trying to relocate the chunk, which seems to never
             * be the correct choice, so we end up duplicating or swapping chunks,
             * we instead drop the current regionfile header and recalculate -
             * hoping that at least then we don't swap chunks, and maybe recover
             * them all.
             */
            @Override
            public final boolean moonrise$recalculateHeader() throws IOException {
                if (!this.canRecalcHeader()) {
                    return false;
                }

                final ChunkPos regionPos = ca.spottedleaf.moonrise.patches.chunk_system.storage.RegionFileRecovery.getRegionFileCoordinates(this.path);

                synchronized (this) {
                    this.recalculateCount.getAndIncrement();

                    LOGGER.warn("Corrupt regionfile header detected! Attempting to re-calculate header offsets for regionfile {}", this.path.toAbsolutePath(), new Throwable());

                    // try to backup file so maybe it could be sent to us for further investigation
                    this.backupRegionFile();

                    final boolean[] hasInternal = new boolean[32 * 32];
                    final long[] saveTimes = new long[32 * 32];
                    final int[] rawLengths = new int[32 * 32]; // length of chunk data including 4 byte length field, bytes
                    final int[] sectorOffsets = new int[32 * 32]; // in sectors

                    final long fileLength = this.file.size();
                    final long totalSectors = roundToSectors(fileLength);

                    // search the regionfile from start to finish for the most up-to-date chunk data
                    for (long i = 2, maxSector = Math.min((long)(Integer.MAX_VALUE >>> 8), totalSectors); i < maxSector; ++i) { // first two sectors are header, skip
                        final int chunkDataLength = this.readLength(i);
                        final net.minecraft.nbt.CompoundTag compound = this.attemptRead(i, chunkDataLength, fileLength);
                        if (compound == null || compound == EXTERNAL_STUB_COMPOUND) {
                            continue;
                        }

                        // the data is valid, so skip over it for the next iteration
                        final int rawLength = chunkDataLength + 4;
                        final long sector = i;
                        i += roundToSectors(rawLength) - 1L;

                        final ChunkPos chunkPos = ca.spottedleaf.moonrise.patches.chunk_system.storage.RegionFileRecovery.getChunkCoordinate(compound);
                        if (!ca.spottedleaf.moonrise.patches.chunk_system.storage.RegionFileRecovery.inSameRegionFile(regionPos, chunkPos)) {
                            LOGGER.error("Ignoring absolute chunk {} in regionfile as it is not contained in the bounds of the regionfile '{}'. It should be in regionfile ({},{})", chunkPos, this.path.toAbsolutePath(), chunkPos.x() >> 5, chunkPos.z() >> 5);
                            continue;
                        }

                        final int location = (chunkPos.x() & 31) | ((chunkPos.z() & 31) << 5);
                        final long saveTime = ca.spottedleaf.moonrise.patches.chunk_system.storage.RegionFileRecovery.getLastWorldSaveTime(compound);

                        if (hasInternal[location] && saveTimes[location] > saveTime) {
                            continue; // don't overwrite newer data
                        }

                        hasInternal[location] = true;
                        saveTimes[location] = saveTime;
                        rawLengths[location] = rawLength;
                        sectorOffsets[location] = (int)sector;
                    }

                    // now search external chunk data, which is newer if its save time is greater than the internal data
                    final boolean[] useExternal = new boolean[32 * 32];
                    final RegionFileVersion[] externalCompressionTypes = new RegionFileVersion[32 * 32];

                    // only check the external files that could belong to this regionfile, so that the work is bounded
                    // regardless of how many files are in the directory
                    for (int location = 0; location < 32 * 32; ++location) {
                        final ChunkPos externalPos = new ChunkPos(regionPos.x() | (location & 31), regionPos.z() | (location >>> 5));
                        final Path externalFile = this.getExternalChunkPath(externalPos);
                        if (!Files.isRegularFile(externalFile)) {
                            continue;
                        }

                        final byte[] chunkData;
                        try {
                            chunkData = Files.readAllBytes(externalFile);
                        } catch (final Exception ex) {
                            LOGGER.error("Failed to read external chunk data in file {}, data will be lost", externalFile.toAbsolutePath(), ex);
                            continue;
                        }

                        // the compression type is stored in the regionfile, so we need to try all of them
                        net.minecraft.nbt.CompoundTag compound = null;
                        RegionFileVersion compression = null;
                        for (final RegionFileVersion compressionType : RegionFileVersion.VERSIONS.values()) {
                            final net.minecraft.nbt.CompoundTag read;
                            try (final DataInputStream input = new DataInputStream(compressionType.wrap(new ByteArrayInputStream(chunkData)))) {
                                read = ca.spottedleaf.moonrise.patches.nbt_rw.FastNBTParser.nbtIoRead(input);
                            } catch (final Exception ex) {
                                continue;
                            }
                            compound = read;
                            compression = compressionType;
                            break;
                        }

                        if (compound == null) {
                            LOGGER.error("Failed to read external chunk data in file {}, it's corrupt. Its data will be lost", externalFile.toAbsolutePath());
                            continue;
                        }

                        final ChunkPos storedPos = ca.spottedleaf.moonrise.patches.chunk_system.storage.RegionFileRecovery.getChunkCoordinate(compound);
                        if (!storedPos.equals(externalPos)) {
                            LOGGER.error("Can't use external chunk stored in {}, got absolute chunkpos: {}, expected {}", externalFile.toAbsolutePath(), storedPos, externalPos);
                            continue;
                        }

                        if (!hasInternal[location] || ca.spottedleaf.moonrise.patches.chunk_system.storage.RegionFileRecovery.getLastWorldSaveTime(compound) > saveTimes[location]) {
                            useExternal[location] = true;
                            externalCompressionTypes[location] = compression;
                        }
                    }

                    // now we need to calculate a new offset header

                    final int[] calculatedOffsets = new int[32 * 32];
                    final java.util.BitSet newSectorAllocations = new java.util.BitSet();
                    newSectorAllocations.set(0, 2); // make space for header

                    // allocate sectors for internal chunks
                    for (int location = 0; location < 32 * 32; ++location) {
                        if (useExternal[location] || !hasInternal[location]) {
                            continue;
                        }

                        final int sectorOffset = sectorOffsets[location];
                        final int sectorLength = (int)roundToSectors(rawLengths[location]);

                        if (sectorLength > MAX_INTERNAL_SECTORS) {
                            // cannot be referenced by the header, so store it externally like Vanilla would
                            final ChunkPos pos = new ChunkPos(regionPos.x() | (location & 31), regionPos.z() | (location >>> 5));
                            final RegionFileVersion compression = this.moveToExternalFile(pos, sectorOffset, rawLengths[location]);
                            if (compression != null) {
                                LOGGER.warn("Moved oversized data for local chunk ({},{}) in regionfile {} to external file", location & 31, location >>> 5, this.path.toAbsolutePath());
                                useExternal[location] = true;
                                externalCompressionTypes[location] = compression;
                            } // else: chunk will be regenerated
                            continue;
                        }

                        if (ca.spottedleaf.moonrise.patches.chunk_system.storage.RegionFileRecovery.tryAllocate(newSectorAllocations, sectorOffset, sectorLength)) {
                            calculatedOffsets[location] = this.packSectorOffset(sectorOffset, sectorLength);
                        } else {
                            LOGGER.error("Failed to allocate space for local chunk (overlapping data??) at ({},{}) in regionfile {}, chunk will be regenerated", location & 31, location >>> 5, this.path.toAbsolutePath());
                        }
                    }

                    // allocate sectors for external chunk stubs
                    for (int location = 0; location < 32 * 32; ++location) {
                        if (!useExternal[location]) {
                            continue;
                        }

                        final int sectorOffset = ca.spottedleaf.moonrise.patches.chunk_system.storage.RegionFileRecovery.allocate(newSectorAllocations, 1);

                        final ByteBuffer stub = ByteBuffer.allocate(5);
                        stub.putInt(1);
                        stub.put((byte)(externalCompressionTypes[location].getId() | EXTERNAL_STREAM_FLAG));
                        stub.flip();

                        try {
                            this.file.write(stub, sectorOffset * 4096L);
                            // only allocate in the new offsets if the write succeeds
                            calculatedOffsets[location] = this.packSectorOffset(sectorOffset, 1);
                        } catch (final IOException ex) {
                            newSectorAllocations.clear(sectorOffset);
                            LOGGER.error("Failed to write new external chunk stub, local chunk at ({},{}) in regionfile {} will be regenerated", location & 31, location >>> 5, this.path.toAbsolutePath(), ex);
                        }
                    }

                    this.setUsedSectors(newSectorAllocations);

                    // print a summary of the chunks that got changed

                    LOGGER.info("Starting summary of changes for regionfile {}", this.path.toAbsolutePath());

                    for (int location = 0; location < 32 * 32; ++location) {
                        final int oldOffset = this.offsets.get(location);
                        final int newOffset = calculatedOffsets[location];

                        if (oldOffset == newOffset) {
                            continue;
                        }

                        this.offsets.put(location, newOffset); // overwrite incorrect offset

                        if (oldOffset == 0) {
                            LOGGER.info("Found missing data for local chunk ({},{}) in regionfile {}", location & 31, location >>> 5, this.path.toAbsolutePath());
                        } else if (newOffset == 0) {
                            LOGGER.warn("Data for local chunk ({},{}) could not be recovered in regionfile {}, it will be regenerated", location & 31, location >>> 5, this.path.toAbsolutePath());
                        } else {
                            LOGGER.info("Local chunk ({},{}) changed to point to newer data or correct chunk in regionfile {}", location & 31, location >>> 5, this.path.toAbsolutePath());
                        }
                    }

                    LOGGER.info("End of change summary for regionfile {}", this.path.toAbsolutePath());

                    // the timestamp header is not used, so simply write a valid timestamp for valid chunks
                    final int timestamp = getTimestamp();
                    for (int location = 0; location < 32 * 32; ++location) {
                        this.timestamps.put(location, calculatedOffsets[location] != 0 ? timestamp : 0);
                    }

                    // write new header
                    try {
                        this.writeHeader();
                        this.file.force(true);
                        LOGGER.info("Successfully wrote new header to disk for regionfile {}", this.path.toAbsolutePath());
                    } catch (final IOException ex) {
                        LOGGER.error("Failed to write new header to disk for regionfile {}", this.path.toAbsolutePath(), ex);
                    }
                }

                return true;
            }

            @Override
            public final ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO.RegionDataController.WriteData moonrise$startWrite(final net.minecraft.nbt.CompoundTag data, final ChunkPos pos) throws IOException {
                final RegionFile.ChunkBuffer buffer = ((RegionFile)(Object)this).new ChunkBuffer(pos);
                ((ca.spottedleaf.moonrise.patches.chunk_system.storage.ChunkSystemChunkBuffer)buffer).moonrise$setWriteOnClose(false);

                final DataOutputStream out = new DataOutputStream(this.version.wrap(buffer));

                return new ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO.RegionDataController.WriteData(
                    data, ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO.RegionDataController.WriteData.WriteResult.WRITE,
                    out, ((ca.spottedleaf.moonrise.patches.chunk_system.storage.ChunkSystemChunkBuffer)buffer)::moonrise$write
                );
            }
            // Paper end - rewrite chunk system

        """);
        source.insert("before RegionFile/<init>(RegionStorageInfo, Path, Path, RegionFileVersion, boolean)/i", """
                    // Paper start - rewrite chunk system
                    final boolean canRecalc = this.canRecalcHeader();
                    final java.util.BitSet allocated = new java.util.BitSet();
                    allocated.set(0, 2); // header
                    boolean needsRecalc = false;
                    boolean hasBackedUp = false;
                    // Paper end - rewrite chunk system
        """);
        source.insert("after RegionFile/<init>(RegionStorageInfo, Path, Path, RegionFileVersion, boolean)/call getNumSectors", """
                            // Spigot start
                            if (numSectors == 255) {
                                // We're maxed out, so we need to read the proper length from the section
                                ByteBuffer realLen = ByteBuffer.allocate(4);
                                this.file.read(realLen, sectorNumber * 4096L);
                                numSectors = sizeToSectors(realLen.getInt(0) + 4);
                            }
                            // Spigot end
        """);
        source.replace("RegionFile/<init>(RegionStorageInfo, Path, Path, RegionFileVersion, boolean)/call put [1/3]", """
                                //this.offsets.put(i, 0); // Paper - rewrite chunk system; keep the entry in the header for the change summary
        """);
        source.replace("RegionFile/<init>(RegionStorageInfo, Path, Path, RegionFileVersion, boolean)/call put [2/3]", """
                                //this.offsets.put(i, 0); // Paper - rewrite chunk system; keep the entry in the header for the change summary
        """);
        source.replace("RegionFile/<init>(RegionStorageInfo, Path, Path, RegionFileVersion, boolean)/call put [3/3]", """
                                //this.offsets.put(i, 0); // Paper - rewrite chunk system; keep the entry in the header for the change summary
                            } else {
                                //this.usedSectors.force(sectorNumber, numSectors); // Paper - rewrite chunk system; allocated below, so that overlapping allocations can be detected
                            }
                            // Paper start - rewrite chunk system
                            final boolean invalid = sectorNumber < 2 || numSectors <= 0 || ((long)sectorNumber * 4096L) > size; // Paper - Spigot oversized chunk compat; <= 0 rather than == 0, as the Spigot sector count is negative for a corrupt length
                            if (!invalid && ca.spottedleaf.moonrise.patches.chunk_system.storage.RegionFileRecovery.tryAllocate(allocated, sectorNumber, numSectors)) {
                                continue;
                            }

                            if (!invalid) {
                                LOGGER.error("Overlapping allocation by local chunk ({},{}) in regionfile {}", i & 31, i >>> 5, this.path.toAbsolutePath());
        """);
        source.replace("RegionFile/<init>(RegionStorageInfo, Path, Path, RegionFileVersion, boolean)/call force [2/2]", """
                                LOGGER.error("Invalid allocation by local chunk ({},{}) in regionfile {}: sector {}, length {} sectors, file size {} bytes", i & 31, i >>> 5, this.path.toAbsolutePath(), sectorNumber, numSectors, size);
                            }

                            if (canRecalc) {
                                needsRecalc = true;
                                continue;
                            }

                            LOGGER.error("Detected invalid header for regionfile {}! Cannot recalculate, removing local chunk ({},{}) from header",
                                this.path.toAbsolutePath(), i & 31, i >>> 5);
                            if (!hasBackedUp) {
                                hasBackedUp = true;
                                this.backupRegionFile();
        """);
        source.insert("after RegionFile/<init>(RegionStorageInfo, Path, Path, RegionFileVersion, boolean)/if [6/6]", """
                            this.timestamps.put(i, 0); // be consistent, delete the timestamp too
                            this.offsets.put(i, 0); // delete the entry from header
                            // Paper end - rewrite chunk system
        """);
        source.insert("after RegionFile/<init>(RegionStorageInfo, Path, Path, RegionFileVersion, boolean)/for_loop", """
                    // Paper start - rewrite chunk system
                    this.setUsedSectors(allocated);

                    if (needsRecalc) {
                        LOGGER.error("Recalculating regionfile {}, header gave erroneous offsets & locations", this.path.toAbsolutePath());
                        try {
                            this.moonrise$recalculateHeader();
                        } catch (final IOException | RuntimeException ex) {
                            try {
                                this.file.close();
                            } catch (final IOException suppressed) {
                                ex.addSuppressed(suppressed);
                            }
                            throw ex;
                        }
                    } else if (hasBackedUp) {
                        // persist removed entries, otherwise every open of the regionfile would detect and back them up again
                        try {
                            this.writeHeader();
                            this.file.force(true);
                        } catch (final IOException ex) {
                            LOGGER.error("Failed to write new header to disk for regionfile {}", this.path.toAbsolutePath(), ex);
                        }
                    }
                    // Paper end - rewrite chunk system
        """);
        source.insert("before RegionFile/getChunkDataInputStream(ChunkPos)", "    // Paper start - rewrite chunk system\n");
        source.insert("before RegionFile/getChunkDataInputStream(ChunkPos)/call getOffset", """
                return this.getChunkDataInputStream(pos, true);
            }

            private @Nullable DataInputStream recalculateAndRetry(final ChunkPos pos, final boolean allowRecalc) throws IOException {
                if (allowRecalc && this.moonrise$recalculateHeader()) {
                    return this.getChunkDataInputStream(pos, false);
                }
                return null;
            }
            // Paper end - rewrite chunk system

            private synchronized @Nullable DataInputStream getChunkDataInputStream(final ChunkPos pos, final boolean allowRecalc) throws IOException { // Paper - rewrite chunk system
        """);
        source.insert("before RegionFile/getChunkDataInputStream(ChunkPos)/sectorsLength", """
                // Spigot start
                if (numSectors == 255) {
                    ByteBuffer realLen = ByteBuffer.allocate(4);
                    this.file.read(realLen, sectorNumber * 4096L);
                    numSectors = sizeToSectors(realLen.getInt(0) + 4);
                }
                // Spigot end
        """);
        source.replace("RegionFile/getChunkDataInputStream(ChunkPos)/call read", """
                this.file.read(buffer, sectorNumber * 4096L); // Paper - rewrite chunk system; avoid overflow
        """);
        source.replace("before RegionFile/getChunkDataInputStream(ChunkPos)/call error [1/3]", "after RegionFile/getChunkDataInputStream(ChunkPos)/return [2/7]", """
                    LOGGER.error("Chunk {} in {} header is truncated: expected {} but read {}", pos, this.path.toAbsolutePath(), sectorsLength, buffer.remaining()); // Paper - rewrite chunk system
                    return this.recalculateAndRetry(pos, allowRecalc); // Paper - rewrite chunk system
        """);
        source.replace("before RegionFile/getChunkDataInputStream(ChunkPos)/call warn [1/2]", "after RegionFile/getChunkDataInputStream(ChunkPos)/return [3/7]", """
                    LOGGER.warn("Chunk {} in {} is allocated, but stream is missing", pos, this.path.toAbsolutePath()); // Paper - rewrite chunk system
                    return this.recalculateAndRetry(pos, allowRecalc); // Paper - rewrite chunk system
        """);
        source.replace("RegionFile/getChunkDataInputStream(ChunkPos)/call warn [2/2]", """
                        LOGGER.warn("Chunk {} in {} has both internal and external streams", pos, this.path.toAbsolutePath()); // Paper - rewrite chunk system
                        // Paper start - rewrite chunk system
                        if (allowRecalc && this.moonrise$recalculateHeader()) {
                            return this.getChunkDataInputStream(pos, false);
                        }
                        // Paper end - rewrite chunk system
        """);
        source.replace("RegionFile/getChunkDataInputStream(ChunkPos)/call getExternalChunkVersion", """
                    // Paper start - rewrite chunk system
                    final DataInputStream ret = this.createExternalChunkInputStream(pos, getExternalChunkVersion(versionId));
                    return ret != null ? ret : this.recalculateAndRetry(pos, allowRecalc);
                    // Paper end - rewrite chunk system
        """);
        source.replace("after RegionFile/getChunkDataInputStream(ChunkPos)/greater_than", "after RegionFile/getChunkDataInputStream(ChunkPos)/return [5/7]", """
                    LOGGER.error("Chunk {} in {} stream is truncated: expected {} but read {}", pos, this.path.toAbsolutePath(), streamLength, buffer.remaining()); // Paper - rewrite chunk system
                    return this.recalculateAndRetry(pos, allowRecalc); // Paper - rewrite chunk system
        """);
        source.replace("before RegionFile/getChunkDataInputStream(ChunkPos)/call error [3/3]", "after RegionFile/getChunkDataInputStream(ChunkPos)/return [6/7]", """
                    LOGGER.error("Declared size {} of chunk {} in {} is negative", length, pos, this.path.toAbsolutePath()); // Paper - rewrite chunk system
                    return this.recalculateAndRetry(pos, allowRecalc); // Paper - rewrite chunk system
        """);
        source.replace("RegionFile/getChunkDataInputStream(ChunkPos)/call createStream", """
                    // Paper start - rewrite chunk system
                    final DataInputStream ret = this.createChunkInputStream(pos, versionId, createStream(buffer, streamLength));
                    // do not recalculate for custom compression, as the data is likely valid but unsupported
                    return ret != null || versionId == RegionFileVersion.VERSION_CUSTOM.getId() ? ret : this.recalculateAndRetry(pos, allowRecalc);
                    // Paper end - rewrite chunk system
        """);
        source.insert("before RegionFile/createExternalChunkInputStream(ChunkPos, byte)/call getExternalChunkPath", """
                // Paper start - rewrite chunk system
                final DataInputStream is = this.createExternalChunkInputStream0(pos, versionId);
                if (is == null) {
                    return is;
                }
                return new ca.spottedleaf.moonrise.patches.chunk_system.util.stream.ExternalChunkStreamMarker(is);
            }
            private @Nullable DataInputStream createExternalChunkInputStream0(final ChunkPos pos, final byte versionId) throws IOException {
                // Paper end - rewrite chunk system
        """);
        source.replace("RegionFile/doesChunkExist(ChunkPos)/pos", """
            public synchronized boolean doesChunkExist(final ChunkPos pos) { // Paper - rewrite chunk system; avoid reading the header during recalculation
        """);
        source.replace("RegionFile/doesChunkExist(ChunkPos)/call read", """
                    this.file.read(streamHeader, sectorNumber * 4096L); // Paper - rewrite chunk system; avoid overflow
        """);
        source.insert("after RegionFile/doesChunkExist(ChunkPos)/e", """
                    com.destroystokyo.paper.exception.ServerInternalException.reportInternalException(e); // Paper - ServerExceptionEvent
        """);
        source.replace("RegionFile/clear(ChunkPos)/pos", """
            public synchronized void clear(final ChunkPos pos) throws IOException { // Paper - rewrite chunk system; synchronize header modification
        """);
        source.insert("after RegionFile/writeToExternalFile(Path, ByteBuffer)/call write", """
                    // Paper start - ServerExceptionEvent
                } catch (Throwable throwable) {
                    com.destroystokyo.paper.exception.ServerInternalException.reportInternalException(throwable);
                    throw throwable;
                    // Paper end - ServerExceptionEvent
        """);
        source.replace("RegionFile/hasChunk(ChunkPos)/pos", """
            public synchronized boolean hasChunk(final ChunkPos pos) { // Paper - rewrite chunk system; avoid reading the header during recalculation
        """);
        source.replace("RegionFile/close()/use IOException", """
            public synchronized void close() throws IOException { // Paper - rewrite chunk system; prevent closing the file during recalculation
        """);
        source.replace("RegionFile/ChunkBuffer/use ByteArrayOutputStream", """
            private class ChunkBuffer extends ByteArrayOutputStream implements ca.spottedleaf.moonrise.patches.chunk_system.storage.ChunkSystemChunkBuffer { // Paper - rewrite chunk system
        """);
        source.insert("before RegionFile/ChunkBuffer/<init>(ChunkPos)", """
                // Paper start - rewrite chunk system
                private boolean writeOnClose = true;

                @Override
                public final boolean moonrise$getWriteOnClose() {
                    return this.writeOnClose;
                }

                @Override
                public final void moonrise$setWriteOnClose(final boolean value) {
                    this.writeOnClose = value;
                }

                @Override
                public final void moonrise$write(final RegionFile regionFile) throws IOException {
                    regionFile.write(this.pos, ByteBuffer.wrap(this.buf, 0, this.count));
                }
                // Paper end - rewrite chunk system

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
                // Paper end - don't write garbage data to disk if writing serialization fails

        """);
        source.replace("RegionFile/ChunkBuffer/close()/call write", """
                    if (this.writeOnClose) { RegionFile.this.write(this.pos, result); } // Paper - rewrite chunk system
        """);
    }
}
