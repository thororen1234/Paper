package io.papermc.paper.transforms.net.minecraft.world.entity.ai.gossip;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GossipContainer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before GossipContainer/selectGossipsForTransfer(RandomSource, int)", """
            // Paper start - Perf: Remove streams from hot code
            private List<GossipContainer.GossipEntry> decompress() {
                List<GossipContainer.GossipEntry> list = new it.unimi.dsi.fastutil.objects.ObjectArrayList<>();
                for (Map.Entry<UUID, GossipContainer.EntityGossips> entry : this.gossips.entrySet()) {
                    for (GossipContainer.GossipEntry cur : entry.getValue().decompress(entry.getKey())) {
                        if (cur.weightedValue() != 0) {
                            list.add(cur);
                        }
                    }
                }
                return list;
            }
            // Paper end - Perf: Remove streams from hot code

        """);
        source.replace(
            //? if >= 1.21.3 {
            "head GossipContainer/selectGossipsForTransfer(RandomSource, int)", "after GossipContainer/selectGossipsForTransfer(RandomSource, int)/list",
            //?} else {
            /*"head GossipContainer/selectGossipsForTransfer(RandomSource, int)", "before GossipContainer/selectGossipsForTransfer(RandomSource, int)/if",
            *///?}
            """
                List<GossipContainer.GossipEntry> list = this.decompress(); // Paper - Perf: Remove streams from hot code
        """);
        source.replace(
            //? if >= 1.21.3 {
            "GossipContainer/store(DynamicOps<T>)/use this",
            //?} else {
            /*"before GossipContainer/store(DynamicOps<T>)/call toList", "before GossipContainer/store(DynamicOps<T>)/error",
            *///?}
            """
                    .encodeStart(ops, this.decompress()) // Paper - Perf: Remove streams from hot code
        """);
        source.replace("head GossipContainer/EntityGossips/weightedValue(Predicate<GossipType>)", "tail GossipContainer/EntityGossips/weightedValue(Predicate<GossipType>)", """
                    // Paper start - Perf: Remove streams from hot code
                    int weight = 0;
                    for (Object2IntMap.Entry<GossipType> entry : entries.object2IntEntrySet()) {
                        if (gossipTypeFilter.test(entry.getKey())) {
                            weight += entry.getIntValue() * entry.getKey().weight;
                        }
                    }
                    return weight;
                }

                public List<GossipContainer.GossipEntry> decompress(UUID uuid) {
                    List<GossipContainer.GossipEntry> list = new it.unimi.dsi.fastutil.objects.ObjectArrayList<>();
                    for (Object2IntMap.Entry<GossipType> entry : entries.object2IntEntrySet()) {
                        list.add(new GossipContainer.GossipEntry(uuid, entry.getKey(), entry.getIntValue()));
                    }
                    return list;
                    // Paper end - Perf: Remove streams from hot code
        """);
        source.insert("tail GossipContainer/EntityGossips", """

                // Paper start - Add villager reputation API
                private static final GossipType[] TYPES = GossipType.values();
                public com.destroystokyo.paper.entity.villager.Reputation getPaperReputation() {
                    Map<com.destroystokyo.paper.entity.villager.ReputationType, Integer> map = new java.util.EnumMap<>(com.destroystokyo.paper.entity.villager.ReputationType.class);
                    for (Object2IntMap.Entry<GossipType> type : this.entries.object2IntEntrySet()) {
                        map.put(toApi(type.getKey()), type.getIntValue());
                    }

                    return new com.destroystokyo.paper.entity.villager.Reputation(map);
                }

                public void assignFromPaperReputation(com.destroystokyo.paper.entity.villager.Reputation rep) {
                    for (GossipType type : TYPES) {
                        com.destroystokyo.paper.entity.villager.ReputationType api = toApi(type);

                        if (rep.hasReputationSet(api)) {
                            int reputation = rep.getReputation(api);
                            if (reputation == 0) {
                                this.entries.removeInt(type);
                            } else {
                                this.entries.put(type, reputation);
                            }
                        }
                    }
                }

                private static com.destroystokyo.paper.entity.villager.ReputationType toApi(GossipType type) {
                    return switch (type) {
                        case MAJOR_NEGATIVE -> com.destroystokyo.paper.entity.villager.ReputationType.MAJOR_NEGATIVE;
                        case MINOR_NEGATIVE -> com.destroystokyo.paper.entity.villager.ReputationType.MINOR_NEGATIVE;
                        case MINOR_POSITIVE -> com.destroystokyo.paper.entity.villager.ReputationType.MINOR_POSITIVE;
                        case MAJOR_POSITIVE -> com.destroystokyo.paper.entity.villager.ReputationType.MAJOR_POSITIVE;
                        case TRADING -> com.destroystokyo.paper.entity.villager.ReputationType.TRADING;
                    };
                }
                // Paper end - Add villager reputation API
        """);
    }
}
