package io.papermc.paper.transforms.net.minecraft.world.entity.ai.village.poi;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;
import io.papermc.paper.structural.shared.PoiManagerEdits;

public final class PoiManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before PoiManager", "after PoiManager/access Packed", """
        public class PoiManager extends SectionStorage<PoiSection, PoiSection.Packed> implements ca.spottedleaf.moonrise.patches.chunk_system.level.poi.ChunkSystemPoiManager { // Paper - rewrite chunk system
        """);
        PoiManagerEdits.addChunkSystemAccess(source);
        source.insert("tail PoiManager/<init>(RegionStorageInfo, Path, DataFixer, boolean, RegistryAccess, ChunkIOErrorReporter, LevelHeightAccessor)", """
                this.world = (net.minecraft.server.level.ServerLevel)levelHeightAccessor; // Paper - rewrite chunk system
        """);
        source.replace("head PoiManager/find(Predicate<Holder<PoiType>>, Predicate<BlockPos>, BlockPos, int, PoiManager.Occupancy)/block", "tail PoiManager/find(Predicate<Holder<PoiType>>, Predicate<BlockPos>, BlockPos, int, PoiManager.Occupancy)", """
                // Paper start - re-route to faster logic
                BlockPos ret = io.papermc.paper.util.PoiAccess.findAnyPoiPosition(this, typePredicate, posPredicate, pos, distance, status, false);
                return Optional.ofNullable(ret);
                // Paper end
        """);
        source.replace("head PoiManager/findClosest(Predicate<Holder<PoiType>>, BlockPos, int, PoiManager.Occupancy)", "tail PoiManager/findClosest(Predicate<Holder<PoiType>>, BlockPos, int, PoiManager.Occupancy)", """
                // Paper start - re-route to faster logic
                BlockPos closestPos = io.papermc.paper.util.PoiAccess.findClosestPoiDataPosition(this, typePredicate, null, pos, distance, distance * distance, status, false);
                return Optional.ofNullable(closestPos);
                // Paper end - re-route to faster logic
        """);
        source.replace("head PoiManager/findClosestWithType(Predicate<Holder<PoiType>>, BlockPos, int, PoiManager.Occupancy)/block", "tail PoiManager/findClosestWithType(Predicate<Holder<PoiType>>, BlockPos, int, PoiManager.Occupancy)", """
                // Paper start - re-route to faster logic
                return Optional.ofNullable(io.papermc.paper.util.PoiAccess.findClosestPoiDataTypeAndPosition(
                    this, typePredicate, null, pos, distance, distance * distance, status, false
                ));
                // Paper end - re-route to faster logic
        """);
        source.replace("head PoiManager/findClosest(Predicate<Holder<PoiType>>, Predicate<BlockPos>, BlockPos, int, PoiManager.Occupancy)/block", "tail PoiManager/findClosest(Predicate<Holder<PoiType>>, Predicate<BlockPos>, BlockPos, int, PoiManager.Occupancy)", """
                // Paper start - re-route to faster logic
                BlockPos closestPos = io.papermc.paper.util.PoiAccess.findClosestPoiDataPosition(this, typePredicate, posPredicate, pos, distance, distance * distance, status, false);
                return Optional.ofNullable(closestPos);
                // Paper end - re-route to faster logic
        """);
        source.replace("before PoiManager/take(Predicate<Holder<PoiType>>, BiPredicate<Holder<PoiType>, BlockPos>, BlockPos, int)/use pos", "after PoiManager/take(Predicate<Holder<PoiType>>, BiPredicate<Holder<PoiType>, BlockPos>, BlockPos, int)/call findFirst", """
                // Paper start - re-route to faster logic
                final @javax.annotation.Nullable PoiRecord closest = io.papermc.paper.util.PoiAccess.findClosestPoiDataRecord(
                    this, typePredicate, combinedTypePosPredicate, pos, distance, distance * distance, Occupancy.HAS_SPACE, false
                );
                return Optional.ofNullable(closest)
                    // Paper end - re-route to faster logic
        """);
        source.replace("head PoiManager/getRandom(Predicate<Holder<PoiType>>, Predicate<BlockPos>, PoiManager.Occupancy, BlockPos, int, RandomSource)/block", "tail PoiManager/getRandom(Predicate<Holder<PoiType>>, Predicate<BlockPos>, PoiManager.Occupancy, BlockPos, int, RandomSource)", """
                // Paper start - re-route to faster logic
                List<PoiRecord> list = new java.util.ArrayList<>();
                io.papermc.paper.util.PoiAccess.findAnyPoiRecords(
                    this, typePredicate, posPredicate, pos, distance, status, false, Integer.MAX_VALUE, list
                );

                // the old method shuffled the list and then tried to find the first element in it that
                // matched positionPredicate, however we moved positionPredicate into the poi search. This means we can avoid a
                // shuffle entirely, and just pick a random element from list
                if (list.isEmpty()) {
                    return Optional.empty();
                }

                return Optional.of(list.get(random.nextInt(list.size())).getPos());
                // Paper end - re-route to faster logic
        """);
        source.replace("head PoiManager/sectionsToVillage(SectionPos)", "tail PoiManager/sectionsToVillage(SectionPos)", """
                // Paper start - rewrite chunk system
                this.villageDistanceTracker.propagateUpdates();
                return convertBetweenLevels(this.villageDistanceTracker.getLevel(ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkSectionKey(sectionPos)));
                // Paper end - rewrite chunk system
        """);
        source.replace("head PoiManager/tick(BooleanSupplier)/block", "tail PoiManager/tick(BooleanSupplier)", """
                this.villageDistanceTracker.propagateUpdates(); // Paper - rewrite chunk system
        """);
        source.replace("head PoiManager/setDirty(long)", "tail PoiManager/setDirty(long)", """
            public void setDirty(long sectionPos) { // Paper - public
                // Paper start - rewrite chunk system
                final int chunkX = ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkSectionX(sectionPos);
                final int chunkZ = ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkSectionZ(sectionPos);
                final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkHolderManager manager = ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.world).moonrise$getChunkTaskScheduler().chunkHolderManager;
                final ca.spottedleaf.moonrise.patches.chunk_system.level.poi.PoiChunk chunk = manager.getPoiChunkIfLoaded(chunkX, chunkZ, false);
                if (chunk != null) {
                    chunk.setDirty(true);
                }
                this.updateDistanceTracking(sectionPos);
                // Paper end - rewrite chunk system
        """);
        source.replace("head PoiManager/onSectionLoad(long)/block", "tail PoiManager/onSectionLoad(long)", """
                this.updateDistanceTracking(sectionKey); // Paper - rewrite chunk system
        """);
        source.replace("PoiManager/ensureLoadedAndValid(LevelReader, BlockPos, int)/call add", """
                    // Paper - rewrite chunk system
        """);
    }
}
