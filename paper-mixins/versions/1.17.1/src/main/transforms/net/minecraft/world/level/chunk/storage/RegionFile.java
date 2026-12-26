package io.papermc.paper.transforms.net.minecraft.world.level.chunk.storage;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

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
        source.insert("after access ChunkPos", """
        import net.minecraft.world.level.chunk.ChunkStatus;
        """);
        source.insert("after RegionFile/usedSectors", """
            public final java.util.concurrent.locks.ReentrantLock fileLock = new java.util.concurrent.locks.ReentrantLock(true); // Paper
            public final File regionFile; // Paper

            // Paper start - try to recover from RegionFile header corruption
            private static long roundToSectors(long bytes) {
                long sectors = bytes >>> 12; // 4096 = 2^12
                long remainingBytes = bytes & 4095;
                long sign = -remainingBytes; // sign is 1 if nonzero
                return sectors + (sign >>> 63);
            }

            private static final CompoundTag OVERSIZED_COMPOUND = new CompoundTag();

            private CompoundTag attemptRead(long sector, int chunkDataLength, long fileLength) throws IOException {
                try {
                    if (chunkDataLength < 0) {
                        return null;
                    }

                    long offset = sector * 4096L + 4L; // offset for chunk data

                    if ((offset + chunkDataLength) > fileLength) {
                        return null;
                    }

                    ByteBuffer chunkData = ByteBuffer.allocate(chunkDataLength);
                    if (chunkDataLength != this.file.read(chunkData, offset)) {
                        return null;
                    }

                    ((java.nio.Buffer)chunkData).flip();

                    byte compressionType = chunkData.get();
                    if (compressionType < 0) { // compressionType & 128 != 0
                        // oversized chunk
                        return OVERSIZED_COMPOUND;
                    }

                    RegionFileVersion compression = RegionFileVersion.fromId(compressionType);
                    if (compression == null) {
                        return null;
                    }

                    InputStream input = compression.wrap(new ByteArrayInputStream(chunkData.array(), chunkData.position(), chunkDataLength - chunkData.position()));

                    return NbtIo.read((java.io.DataInput)new DataInputStream(new BufferedInputStream(input)));
                } catch (Exception ex) {
                    return null;
                }
            }

            private int getLength(long sector) throws IOException {
                ByteBuffer length = ByteBuffer.allocate(4);
                if (4 != this.file.read(length, sector * 4096L)) {
                    return -1;
                }

                return length.getInt(0);
            }

            private void backupRegionFile() {
                File backup = new File(this.regionFile.getParent(), this.regionFile.getName() + "." + new java.util.Random().nextLong() + ".backup");
                this.backupRegionFile(backup);
            }

            private void backupRegionFile(File to) {
                try {
                    this.file.force(true);
                    LOGGER.warn("Backing up regionfile \\"" + this.regionFile.getAbsolutePath() + "\\" to " + to.getAbsolutePath());
                    java.nio.file.Files.copy(this.regionFile.toPath(), to.toPath());
                    LOGGER.warn("Backed up the regionfile to " + to.getAbsolutePath());
                } catch (IOException ex) {
                    LOGGER.error("Failed to backup to " + to.getAbsolutePath(), ex);
                }
            }

            private static boolean inSameRegionfile(ChunkPos first, ChunkPos second) {
                return (first.x & ~31) == (second.x & ~31) && (first.z & ~31) == (second.z & ~31);
            }

            // note: only call for CHUNK regionfiles
            boolean recalculateHeader() throws IOException {
                if (!this.canRecalcHeader) {
                    return false;
                }
                ChunkPos ourLowerLeftPosition = RegionFileStorage.getRegionFileCoordinates(this.regionFile);
                if (ourLowerLeftPosition == null) {
                    LOGGER.fatal("Unable to get chunk location of regionfile " + this.regionFile.getAbsolutePath() + ", cannot recover header");
                    return false;
                }
                synchronized (this) {
                    LOGGER.warn("Corrupt regionfile header detected! Attempting to re-calculate header offsets for regionfile " + this.regionFile.getAbsolutePath(), new Throwable());

                    // try to backup file so maybe it could be sent to us for further investigation

                    this.backupRegionFile();
                    CompoundTag[] compounds = new CompoundTag[32 * 32]; // only in the regionfile (i.e exclude mojang/aikar oversized data)
                    int[] rawLengths = new int[32 * 32]; // length of chunk data including 4 byte length field, bytes
                    int[] sectorOffsets = new int[32 * 32]; // in sectors
                    boolean[] hasAikarOversized = new boolean[32 * 32];

                    long fileLength = this.file.size();
                    long totalSectors = roundToSectors(fileLength);

                    // search the regionfile from start to finish for the most up-to-date chunk data

                    for (long i = 2, maxSector = Math.min((long)(Integer.MAX_VALUE >>> 8), totalSectors); i < maxSector; ++i) { // first two sectors are header, skip
                        int chunkDataLength = this.getLength(i);
                        CompoundTag compound = this.attemptRead(i, chunkDataLength, fileLength);
                        if (compound == null || compound == OVERSIZED_COMPOUND) {
                            continue;
                        }

                        ChunkPos chunkPos = ChunkSerializer.getChunkCoordinate(compound);
                        if (!inSameRegionfile(ourLowerLeftPosition, chunkPos)) {
                            LOGGER.error("Ignoring absolute chunk " + chunkPos + " in regionfile as it is not contained in the bounds of the regionfile '" + this.regionFile.getAbsolutePath() + "'. It should be in regionfile (" + (chunkPos.x >> 5) + "," + (chunkPos.z >> 5) + ")");
                            continue;
                        }
                        int location = (chunkPos.x & 31) | ((chunkPos.z & 31) << 5);

                        CompoundTag otherCompound = compounds[location];

                        if (otherCompound != null && ChunkSerializer.getLastWorldSaveTime(otherCompound) > ChunkSerializer.getLastWorldSaveTime(compound)) {
                            continue; // don't overwrite newer data.
                        }

                        // aikar oversized?
                        File aikarOversizedFile = this.getOversizedFile(chunkPos.x, chunkPos.z);
                        boolean isAikarOversized = false;
                        if (aikarOversizedFile.exists()) {
                            try {
                                CompoundTag aikarOversizedCompound = this.getOversizedData(chunkPos.x, chunkPos.z);
                                if (ChunkSerializer.getLastWorldSaveTime(compound) == ChunkSerializer.getLastWorldSaveTime(aikarOversizedCompound)) {
                                    // best we got for an id. hope it's good enough
                                    isAikarOversized = true;
                                }
                            } catch (Exception ex) {
                                LOGGER.error("Failed to read aikar oversized data for absolute chunk (" + chunkPos.x + "," + chunkPos.z + ") in regionfile " + this.regionFile.getAbsolutePath() + ", oversized data for this chunk will be lost", ex);
                                // fall through, if we can't read aikar oversized we can't risk corrupting chunk data
                            }
                        }

                        hasAikarOversized[location] = isAikarOversized;
                        compounds[location] = compound;
                        rawLengths[location] = chunkDataLength + 4;
                        sectorOffsets[location] = (int)i;

                        int chunkSectorLength = (int)roundToSectors(rawLengths[location]);
                        i += chunkSectorLength;
                        --i; // gets incremented next iteration
                    }

                    // forge style oversized data is already handled by the local search, and aikar data we just hope
                    // we get it right as aikar data has no identifiers we could use to try and find its corresponding
                    // local data compound

                    java.nio.file.Path containingFolder = this.externalFileDir;
                    File[] regionFiles = containingFolder.toFile().listFiles();
                    boolean[] oversized = new boolean[32 * 32];
                    RegionFileVersion[] oversizedCompressionTypes = new RegionFileVersion[32 * 32];

                    if (regionFiles != null) {
                        int lowerXBound = ourLowerLeftPosition.x; // inclusive
                        int lowerZBound = ourLowerLeftPosition.z; // inclusive
                        int upperXBound = lowerXBound + 32 - 1; // inclusive
                        int upperZBound = lowerZBound + 32 - 1; // inclusive

                        // read mojang oversized data
                        for (File regionFile : regionFiles) {
                            ChunkPos oversizedCoords = getOversizedChunkPair(regionFile);
                            if (oversizedCoords == null) {
                                continue;
                            }

                            if ((oversizedCoords.x < lowerXBound || oversizedCoords.x > upperXBound) || (oversizedCoords.z < lowerZBound || oversizedCoords.z > upperZBound)) {
                                continue; // not in our regionfile
                            }

                            // ensure oversized data is valid & is newer than data in the regionfile

                            int location = (oversizedCoords.x & 31) | ((oversizedCoords.z & 31) << 5);

                            byte[] chunkData;
                            try {
                                chunkData = Files.readAllBytes(regionFile.toPath());
                            } catch (Exception ex) {
                                LOGGER.error("Failed to read oversized chunk data in file " + regionFile.getAbsolutePath() + ", data will be lost", ex);
                                continue;
                            }

                            CompoundTag compound = null;

                            // We do not know the compression type, as it's stored in the regionfile. So we need to try all of them
                            RegionFileVersion compression = null;
                            for (RegionFileVersion compressionType : RegionFileVersion.VERSIONS.values()) {
                                try {
                                    DataInputStream in = new DataInputStream(new BufferedInputStream(compressionType.wrap(new ByteArrayInputStream(chunkData)))); // typical java
                                    compound = NbtIo.read((java.io.DataInput)in);
                                    compression = compressionType;
                                    break; // reaches here iff readNBT does not throw
                                } catch (Exception ex) {
                                    continue;
                                }
                            }

                            if (compound == null) {
                                LOGGER.error("Failed to read oversized chunk data in file " + regionFile.getAbsolutePath() + ", it's corrupt. Its data will be lost");
                                continue;
                            }

                            if (!ChunkSerializer.getChunkCoordinate(compound).equals(oversizedCoords)) {
                                LOGGER.error("Can't use oversized chunk stored in " + regionFile.getAbsolutePath() + ", got absolute chunkpos: " + ChunkSerializer.getChunkCoordinate(compound) + ", expected " + oversizedCoords);
                                continue;
                            }

                            if (compounds[location] == null || ChunkSerializer.getLastWorldSaveTime(compound) > ChunkSerializer.getLastWorldSaveTime(compounds[location])) {
                                oversized[location] = true;
                                oversizedCompressionTypes[location] = compression;
                            }
                        }
                    }

                    // now we need to calculate a new offset header

                    int[] calculatedOffsets = new int[32 * 32];
                    RegionBitmap newSectorAllocations = new RegionBitmap();
                    newSectorAllocations.force(0, 2); // make space for header

                    // allocate sectors for normal chunks

                    for (int chunkX = 0; chunkX < 32; ++chunkX) {
                        for (int chunkZ = 0; chunkZ < 32; ++chunkZ) {
                            int location = chunkX | (chunkZ << 5);

                            if (oversized[location]) {
                                continue;
                            }

                            int rawLength = rawLengths[location]; // bytes
                            int sectorOffset = sectorOffsets[location]; // sectors
                            int sectorLength = (int)roundToSectors(rawLength);

                            if (newSectorAllocations.tryAllocate(sectorOffset, sectorLength)) {
                                calculatedOffsets[location] = sectorOffset << 8 | (sectorLength > 255 ? 255 : sectorLength); // support forge style oversized
                            } else {
                                LOGGER.error("Failed to allocate space for local chunk (overlapping data??) at (" + chunkX + "," + chunkZ + ") in regionfile " + this.regionFile.getAbsolutePath() + ", chunk will be regenerated");
                            }
                        }
                    }

                    // allocate sectors for oversized chunks

                    for (int chunkX = 0; chunkX < 32; ++chunkX) {
                        for (int chunkZ = 0; chunkZ < 32; ++chunkZ) {
                            int location = chunkX | (chunkZ << 5);

                            if (!oversized[location]) {
                                continue;
                            }

                            int sectorOffset = newSectorAllocations.allocate(1);
                            int sectorLength = 1;

                            try {
                                this.file.write(this.createExternalStub(oversizedCompressionTypes[location]), sectorOffset * 4096);
                                // only allocate in the new offsets if the write succeeds
                                calculatedOffsets[location] = sectorOffset << 8 | (sectorLength > 255 ? 255 : sectorLength); // support forge style oversized
                            } catch (IOException ex) {
                                newSectorAllocations.free(sectorOffset, sectorLength);
                                LOGGER.error("Failed to write new oversized chunk data holder, local chunk at (" + chunkX + "," + chunkZ + ") in regionfile " + this.regionFile.getAbsolutePath() + " will be regenerated");
                            }
                        }
                    }

                    // rewrite aikar oversized data

                    this.oversizedCount = 0;
                    for (int chunkX = 0; chunkX < 32; ++chunkX) {
                        for (int chunkZ = 0; chunkZ < 32; ++chunkZ) {
                            int location = chunkX | (chunkZ << 5);
                            int isAikarOversized = hasAikarOversized[location] ? 1 : 0;

                            this.oversizedCount += isAikarOversized;
                            this.oversized[location] = (byte)isAikarOversized;
                        }
                    }

                    if (this.oversizedCount > 0) {
                        try {
                            this.writeOversizedMeta();
                        } catch (Exception ex) {
                            LOGGER.error("Failed to write aikar oversized chunk meta, all aikar style oversized chunk data will be lost for regionfile " + this.regionFile.getAbsolutePath(), ex);
                            this.getOversizedMetaFile().delete();
                        }
                    } else {
                        this.getOversizedMetaFile().delete();
                    }

                    this.usedSectors.copyFrom(newSectorAllocations);

                    // before we overwrite the old sectors, print a summary of the chunks that got changed.

                    LOGGER.info("Starting summary of changes for regionfile " + this.regionFile.getAbsolutePath());

                    for (int chunkX = 0; chunkX < 32; ++chunkX) {
                        for (int chunkZ = 0; chunkZ < 32; ++chunkZ) {
                            int location = chunkX | (chunkZ << 5);

                            int oldOffset = this.offsets.get(location);
                            int newOffset = calculatedOffsets[location];

                            if (oldOffset == newOffset) {
                                continue;
                            }

                            this.offsets.put(location, newOffset); // overwrite incorrect offset

                            if (oldOffset == 0) {
                                // found lost data
                                LOGGER.info("Found missing data for local chunk (" + chunkX + "," + chunkZ + ") in regionfile " + this.regionFile.getAbsolutePath());
                            } else if (newOffset == 0) {
                                LOGGER.warn("Data for local chunk (" + chunkX + "," + chunkZ + ") could not be recovered in regionfile " + this.regionFile.getAbsolutePath() + ", it will be regenerated");
                            } else {
                                LOGGER.info("Local chunk (" + chunkX + "," + chunkZ + ") changed to point to newer data or correct chunk in regionfile " + this.regionFile.getAbsolutePath());
                            }
                        }
                    }

                    LOGGER.info("End of change summary for regionfile " + this.regionFile.getAbsolutePath());

                    // simply destroy the timestamp header, it's not used

                    for (int i = 0; i < 32 * 32; ++i) {
                        this.timestamps.put(i, calculatedOffsets[i] != 0 ? (int)System.currentTimeMillis() : 0); // write a valid timestamp for valid chunks, I do not want to find out whatever dumb program actually checks this
                    }

                    // write new header
                    try {
                        this.flush();
                        this.file.force(true); // try to ensure it goes through...
                        LOGGER.info("Successfully wrote new header to disk for regionfile " + this.regionFile.getAbsolutePath());
                    } catch (IOException ex) {
                        LOGGER.fatal("Failed to write new header to disk for regionfile " + this.regionFile.getAbsolutePath(), ex);
                    }
                }

                return true;
            }

            final boolean canRecalcHeader; // final forces compile fail on new constructor
            // Paper end

            // Paper start - Cache chunk status
            private final ChunkStatus[] statuses = new ChunkStatus[32 * 32];

            private boolean closed;

            // invoked on write/read
            public void setStatus(int x, int z, ChunkStatus status) {
                if (this.closed) {
                    // We've used an invalid region file.
                    throw new IllegalStateException("RegionFile is closed");
                }
                this.statuses[getChunkLocation(x, z)] = status;
            }

            public ChunkStatus getStatusIfCached(int x, int z) {
                if (this.closed) {
                    // We've used an invalid region file.
                    throw new IllegalStateException("RegionFile is closed");
                }
                final int location = getChunkLocation(x, z);
                return this.statuses[location];
            }
            // Paper end
        """);
        source.insert("after RegionFile/<init>(File, File, boolean)", """
            // Paper start - add can recalc flag
            public RegionFile(File file, File directory, boolean dsync, boolean canRecalcHeader) throws IOException {
                this(file.toPath(), directory.toPath(), RegionFileVersion.VERSION_DEFLATE, dsync, canRecalcHeader);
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
                this.regionFile = file.toFile(); // Paper
                initOversizedState(); // Paper
        """);
        source.replace("RegionFile/<init>(Path, Path, RegionFileVersion, boolean)/j", """
                        final long j = Files.size(file); final long regionFileSize = j; // Paper - recalculate header on header corruption
        """);
        source.insert("before RegionFile/<init>(Path, Path, RegionFileVersion, boolean)/k", """
                        boolean needsHeaderRecalc = false; // Paper - recalculate header on header corruption
                        boolean hasBackedUp = false; // Paper - recalculate header on header corruption
        """);
        source.replace("after RegionFile/<init>(Path, Path, RegionFileVersion, boolean)/k", "after RegionFile/<init>(Path, Path, RegionFileVersion, boolean)/l", """
                            final int l = this.offsets.get(k); final int headerLocation = l; // Paper - we expect this to be the header location
        """);
        source.replace("before RegionFile/<init>(Path, Path, RegionFileVersion, boolean)/i1", "after RegionFile/<init>(Path, Path, RegionFileVersion, boolean)/j1", """
                                final int i1 = RegionFile.getSectorNumber(l); final int offset = i1; // Paper - we expect this to be offset in file in sectors
                                int j1 = RegionFile.getNumSectors(l); final int sectorLength; // Paper - diff on change, we expect this to be sector length of region - watch out for reassignments
        """);
        source.replace("after RegionFile/<init>(Path, Path, RegionFileVersion, boolean)/if [6/7]", "before RegionFile/<init>(Path, Path, RegionFileVersion, boolean)/if [7/9]", """
                                // Spigot end
                                sectorLength = j1; // Paper - diff on change, we expect this to be sector length of region

        """);
        source.replace("after RegionFile/<init>(Path, Path, RegionFileVersion, boolean)/call warn [2/4]", "before RegionFile/<init>(Path, Path, RegionFileVersion, boolean)/if [8/9]", """
                                    //this.offsets.put(k, 0); // Paper - we catch this, but need it in the header for the summary change
        """);
        source.replace("after RegionFile/<init>(Path, Path, RegionFileVersion, boolean)/call warn [3/4]", "before RegionFile/<init>(Path, Path, RegionFileVersion, boolean)/greater_than", """
                                    //this.offsets.put(k, 0); // Paper - we catch this, but need it in the header for the summary change
        """);
        source.replace("after RegionFile/<init>(Path, Path, RegionFileVersion, boolean)/call warn [4/4]", "tail RegionFile/<init>(Path, Path, RegionFileVersion, boolean)/block [13/14]", """
                                    //this.offsets.put(k, 0); // Paper - we catch this, but need it in the header for the summary change
        """);
        source.replace("head RegionFile/<init>(Path, Path, RegionFileVersion, boolean)/block [14/14]", "tail RegionFile/<init>(Path, Path, RegionFileVersion, boolean)/block [14/14]", """
                                    //this.usedSectors.force(i1, j1); // Paper - move this down so we can check if it fails to allocate
        """);
        source.insert("after RegionFile/<init>(Path, Path, RegionFileVersion, boolean)/if [7/7]", """
                                // Paper start - recalculate header on header corruption
                                if (offset < 2 || sectorLength <= 0 || ((long)offset * 4096L) > regionFileSize) {
                                    if (canRecalcHeader) {
                                        LOGGER.error("Detected invalid header for regionfile " + this.regionFile.getAbsolutePath() + "! Recalculating header...");
                                        needsHeaderRecalc = true;
                                        break;
                                    } else {
                                        // location = chunkX | (chunkZ << 5);
                                        LOGGER.fatal("Detected invalid header for regionfile " + this.regionFile.getAbsolutePath() +
                                                "! Cannot recalculate, removing local chunk (" + (headerLocation & 31) + "," + (headerLocation >>> 5) + ") from header");
                                        if (!hasBackedUp) {
                                            hasBackedUp = true;
                                            this.backupRegionFile();
                                        }
                                        this.timestamps.put(headerLocation, 0); // be consistent, delete the timestamp too
                                        this.offsets.put(headerLocation, 0); // delete the entry from header
                                        continue;
                                    }
                                }
                                boolean failedToAllocate = !this.usedSectors.tryAllocate(offset, sectorLength);
                                if (failedToAllocate) {
                                    LOGGER.error("Overlapping allocation by local chunk (" + (headerLocation & 31) + "," + (headerLocation >>> 5) + ") in regionfile " + this.regionFile.getAbsolutePath());
                                }
                                if (failedToAllocate & !canRecalcHeader) {
                                    // location = chunkX | (chunkZ << 5);
                                    LOGGER.fatal("Detected invalid header for regionfile " + this.regionFile.getAbsolutePath() +
                                            "! Cannot recalculate, removing local chunk (" + (headerLocation & 31) + "," + (headerLocation >>> 5) + ") from header");
                                    if (!hasBackedUp) {
                                        hasBackedUp = true;
                                        this.backupRegionFile();
                                    }
                                    this.timestamps.put(headerLocation, 0); // be consistent, delete the timestamp too
                                    this.offsets.put(headerLocation, 0); // delete the entry from header
                                    continue;
                                }
                                needsHeaderRecalc |= failedToAllocate;
                                // Paper end - recalculate header on header corruption
        """);
        source.insert("after RegionFile/<init>(Path, Path, RegionFileVersion, boolean)/for_loop", """
                        // Paper start - recalculate header on header corruption
                        // we move the recalc here so comparison to old header is correct when logging to console
                        if (needsHeaderRecalc) { // true if header gave us overlapping allocations or had other issues
                            LOGGER.error("Recalculating regionfile " + this.regionFile.getAbsolutePath() + ", header gave erroneous offsets & locations");
                            this.recalculateHeader();
                        }
                        // Paper end
        """);
        source.replace("head RegionFile/getExternalChunkPath(ChunkPos)", "after RegionFile/getExternalChunkPath(ChunkPos)/s", """
                String s = "c." + chunkPos.x + "." + chunkPos.z + ".mcc"; // Paper - diff on change
        """);
        source.insert("after RegionFile/getExternalChunkPath(ChunkPos)", """

            // Paper start
            private static ChunkPos getOversizedChunkPair(File file) {
                String fileName = file.getName();

                if (!fileName.startsWith("c.") || !fileName.endsWith(".mcc")) {
                    return null;
                }

                String[] split = fileName.split("\\\\.");

                if (split.length != 4) {
                    return null;
                }

                try {
                    int x = Integer.parseInt(split[1]);
                    int z = Integer.parseInt(split[2]);

                    return new ChunkPos(x, z);
                } catch (NumberFormatException ex) {
                    return null;
                }
            }
            // Paper end
        """);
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
        source.insert("before RegionFile/getChunkDataInputStream(ChunkPos)/return [5/7]", """
                                // Paper start - recalculate header on regionfile corruption
                                if (this.canRecalcHeader && this.recalculateHeader()) {
                                    return this.getChunkDataInputStream(pos);
                                }
                                // Paper end - recalculate header on regionfile corruption
        """);
        source.insert("before RegionFile/getChunkDataInputStream(ChunkPos)/return [6/7]", """
                                // Paper start - recalculate header on regionfile corruption
                                if (this.canRecalcHeader && this.recalculateHeader()) {
                                    return this.getChunkDataInputStream(pos);
                                }
                                // Paper end - recalculate header on regionfile corruption
        """);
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
                return new File(this.regionFile.getParentFile(), this.regionFile.getName().replaceAll("\\\\.mca$", "") + ".oversized.nbt");
            }

            private File getOversizedFile(int x, int z) {
                return new File(this.regionFile.getParentFile(), this.regionFile.getName().replaceAll("\\\\.mca$", "") + "_oversized_" + x + "_" + z + ".nbt");
            }

            synchronized CompoundTag getOversizedData(int x, int z) throws IOException {
                File file = getOversizedFile(x, z);
                try (DataInputStream out = new DataInputStream(new BufferedInputStream(new InflaterInputStream(new java.io.FileInputStream(file))))) {
                    return NbtIo.read((java.io.DataInput) out);
                }

            }
            // Paper end
        """);
    }
}
