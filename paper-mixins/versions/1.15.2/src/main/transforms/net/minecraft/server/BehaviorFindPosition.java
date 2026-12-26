package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BehaviorFindPosition implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before BehaviorFindPosition/a(WorldServer, EntityCreature, long)/call getTime", "before BehaviorFindPosition/a(WorldServer, EntityCreature, long)/call B", """
                this.d = worldserver.getTime() + (long) java.util.concurrent.ThreadLocalRandom.current().nextInt(20); // Paper
        """);
        source.insert("after BehaviorFindPosition/a(WorldServer, EntityCreature, long)/call B", """

                // Paper start - replace implementation completely
                BlockPosition blockposition2 = new BlockPosition(entitycreature);
                int dist = 48;
                int requiredDist = dist * dist;
                int cdist = Math.floorDiv(dist, 16);
                Predicate<VillagePlaceType> predicate = this.a.c();
                int maxPoiAttempts = 4;
                int poiAttempts = 0;
                OUT:
                for (ChunkCoordIntPair chunkcoordintpair : MCUtil.getSpiralOutChunks(blockposition2, cdist)) {
                    for (int i1 = 0; i1 < 16; i1++) {
                        java.util.Optional<VillagePlaceSection> section = villageplace.getSection(SectionPosition.a(chunkcoordintpair, i1).v());
                        if (section == null || !section.isPresent()) continue;
                        for (java.util.Map.Entry<VillagePlaceType, java.util.Set<VillagePlaceRecord>> e : section.get().getRecords().entrySet()) {
                            if (!predicate.test(e.getKey())) continue;
                            for (VillagePlaceRecord record : e.getValue()) {
                                if (!record.hasVacancy()) continue;

                                BlockPosition pos = record.getPosition();
                                long key = pos.asLong();
                                if (this.e.containsKey(key)) {
                                    continue;
                                }
                                double poiDist = pos.distanceSquared(blockposition2);
                                if (poiDist <= (double) requiredDist) {
                                    this.e.put(key, (long) (this.d + Math.sqrt(poiDist) * 4)); // use dist instead of 40 to blacklist longer if farther distance
                                    ++poiAttempts;
                                    PathEntity pathentity = entitycreature.getNavigation().a(com.google.common.collect.ImmutableSet.of(pos), 8, false, this.a.d());

                                    if (pathentity != null && pathentity.h()) {
                                        record.decreaseVacancy();
                                        GlobalPos globalPos = GlobalPos.create(worldserver.getWorldProvider().getDimensionManager(), pos);
                                        entitycreature.getBehaviorController().setMemory(this.b, globalPos);
                                        break OUT;
                                    }
                                    if (poiAttempts >= maxPoiAttempts) {
                                        break OUT;
                                    }
                                }
                            }
                        }
                    }
                }
                // Clean up - vanilla does this only when it runs out, but that would push it to try farther POI's...
                this.e.long2LongEntrySet().removeIf((entry) -> entry.getLongValue() < this.d);
                /*
        """);
        source.replace("BehaviorFindPosition/a(WorldServer, EntityCreature, long)/call create", """
                        entitycreature.getBehaviorController().setMemory(this.b, GlobalPos.create(worldserver.getWorldProvider().getDimensionManager(), blockposition));
        """);
        source.replace("after BehaviorFindPosition/a(WorldServer, EntityCreature, long)/if [2/2]", "tail BehaviorFindPosition/a(WorldServer, EntityCreature, long)", """
                */ // Paper end
        """);
    }
}
