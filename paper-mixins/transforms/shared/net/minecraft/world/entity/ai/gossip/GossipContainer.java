package io.papermc.paper.transforms.net.minecraft.world.entity.ai.gossip;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GossipContainer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("GossipContainer/call toList", """
                .xmap(GossipContainer::new, GossipContainer::decompress); // Paper - Perf: Remove streams from hot code
        """);
        source.insert("before GossipContainer/selectGossipsForTransfer(RandomSource, int)", """
            // Paper start - Perf: Remove streams from hot code
            private List<GossipContainer.GossipEntry> decompress() {
                final List<GossipContainer.GossipEntry> entries = new it.unimi.dsi.fastutil.objects.ObjectArrayList<>();
                for (final Map.Entry<UUID, GossipContainer.EntityGossips> gossips : this.gossips.entrySet()) {
                    for (final GossipContainer.GossipEntry entry : gossips.getValue().decompress(gossips.getKey())) {
                        if (entry.weightedValue() != 0) {
                            entries.add(entry);
                        }
                    }
                }
                return entries;
            }
            // Paper end - Perf: Remove streams from hot code

        """);
        source.replace("GossipContainer/selectGossipsForTransfer(RandomSource, int)/call toList", """
                List<GossipContainer.GossipEntry> entries = this.decompress(); // Paper - Perf: Remove streams from hot code
        """);
        source.replace("GossipContainer/EntityGossips/weightedValue(Predicate<GossipType>)/call sum", """
                    // Paper start - Perf: Remove streams from hot code
                    int weight = 0;
                    for (Object2IntMap.Entry<GossipType> entry : this.entries.object2IntEntrySet()) {
                        if (types.test(entry.getKey())) {
                            weight += entry.getIntValue() * entry.getKey().weight;
                        }
                    }
                    return weight;
                }

                public List<GossipContainer.GossipEntry> decompress(final UUID target) {
                    List<GossipContainer.GossipEntry> entries = new it.unimi.dsi.fastutil.objects.ObjectArrayList<>();
                    for (Object2IntMap.Entry<GossipType> entry : this.entries.object2IntEntrySet()) {
                        entries.add(new GossipContainer.GossipEntry(target, entry.getKey(), entry.getIntValue()));
                    }
                    return entries;
                    // Paper end - Perf: Remove streams from hot code
        """);
        source.insert("after GossipContainer/EntityGossips/remove(GossipType)", """

                // Paper start - Add villager reputation API
                private static final GossipType[] TYPES = GossipType.values();

                public com.destroystokyo.paper.entity.villager.Reputation asReputation() {
                    Map<com.destroystokyo.paper.entity.villager.ReputationType, Integer> map = new java.util.EnumMap<>(com.destroystokyo.paper.entity.villager.ReputationType.class);
                    for (Object2IntMap.Entry<GossipType> type : this.entries.object2IntEntrySet()) {
                        map.put(toApi(type.getKey()), type.getIntValue());
                    }

                    return new com.destroystokyo.paper.entity.villager.Reputation(map);
                }

                public void assignFromReputation(com.destroystokyo.paper.entity.villager.Reputation rep) {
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
