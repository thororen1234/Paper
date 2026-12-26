package io.papermc.paper.transforms.net.minecraft.world.entity.ai.gossip;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GossipContainer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access ObjectIterator", """
        import it.unimi.dsi.fastutil.objects.ObjectArrayList; // Paper
        """);
        source.replace("GossipContainer/gossips", """
            private final Map<UUID, GossipContainer.EntityGossips> gossips = Maps.newHashMap(); public Map<UUID, GossipContainer.EntityGossips> getReputations() { return this.gossips; } // Paper - add getter for reputations
        """);
        source.insert("before GossipContainer/selectGossipsForTransfer(Random, int)", """
            // Paper start - Remove streams from reputation
            private List<GossipContainer.GossipEntry> decompress() {
                List<GossipContainer.GossipEntry> list = new ObjectArrayList<>();
                for (Map.Entry<UUID, GossipContainer.EntityGossips> entry : getReputations().entrySet()) {
                    for (GossipContainer.GossipEntry cur : entry.getValue().decompress(entry.getKey())) {
                        if (cur.weightedValue() != 0)
                            list.add(cur);
                    }
                }
                return list;
            }
            // Paper end

        """);
        source.replace("head GossipContainer/selectGossipsForTransfer(Random, int)", "before GossipContainer/selectGossipsForTransfer(Random, int)/if", """
                List<GossipContainer.GossipEntry> list = decompress(); // Paper - Remove streams from reputation
        """);
        source.replace("before GossipContainer/store(DynamicOps<T>)", "after GossipContainer/store(DynamicOps<T>)/call store", """
            public <T> Dynamic<T> store(DynamicOps<T> dynamicops) {
                return new Dynamic(dynamicops, dynamicops.createList(this.decompress().stream().map((reputation_b) -> {
                    return reputation_b.store(dynamicops);
        """);
        source.replace("head GossipContainer/EntityGossips/weightedValue(Predicate<GossipType>)", "tail GossipContainer/EntityGossips/weightedValue(Predicate<GossipType>)", """
                    // Paper start - Remove streams from reputation
                    int weight = 0;
                    for (Object2IntMap.Entry<GossipType> entry : entries.object2IntEntrySet()) {
                        if (gossipTypeFilter.test(entry.getKey())) {
                            weight += entry.getIntValue() * entry.getKey().weight;
                        }
                    }
                    return weight;
                }

                public List<GossipContainer.GossipEntry> decompress(UUID uuid) {
                    List<GossipContainer.GossipEntry> list = new ObjectArrayList<>();
                    for (Object2IntMap.Entry<GossipType> entry : entries.object2IntEntrySet()) {
                        list.add(new GossipContainer.GossipEntry(uuid, entry.getKey(), entry.getIntValue()));
                    }
                    return list;
                    // Paper - end
        """);
        source.insert("tail GossipContainer/EntityGossips", """

                // Paper start - Add villager reputation API
                private static final com.destroystokyo.paper.entity.villager.ReputationType[] REPUTATION_TYPES = com.destroystokyo.paper.entity.villager.ReputationType.values();
                public com.destroystokyo.paper.entity.villager.Reputation getPaperReputation() {
                    int[] reputation = new int[REPUTATION_TYPES.length];
                    reputation[com.destroystokyo.paper.entity.villager.ReputationType.MAJOR_NEGATIVE.ordinal()] = entries.getOrDefault(GossipType.MAJOR_NEGATIVE, 0);
                    reputation[com.destroystokyo.paper.entity.villager.ReputationType.MAJOR_POSITIVE.ordinal()] = entries.getOrDefault(GossipType.MAJOR_POSITIVE, 0);
                    reputation[com.destroystokyo.paper.entity.villager.ReputationType.MINOR_NEGATIVE.ordinal()] = entries.getOrDefault(GossipType.MINOR_NEGATIVE, 0);
                    reputation[com.destroystokyo.paper.entity.villager.ReputationType.MINOR_POSITIVE.ordinal()] = entries.getOrDefault(GossipType.MINOR_POSITIVE, 0);
                    reputation[com.destroystokyo.paper.entity.villager.ReputationType.TRADING.ordinal()] = entries.getOrDefault(GossipType.TRADING, 0);
                    return com.destroystokyo.paper.entity.villager.ReputationConstructor.construct(reputation);
                }

                public void assignFromPaperReputation(com.destroystokyo.paper.entity.villager.Reputation rep) {
                    int val;
                    if ((val = rep.getReputation(com.destroystokyo.paper.entity.villager.ReputationType.MAJOR_NEGATIVE)) != 0) this.entries.put(GossipType.MAJOR_NEGATIVE, val);
                    if ((val = rep.getReputation(com.destroystokyo.paper.entity.villager.ReputationType.MAJOR_POSITIVE)) != 0) this.entries.put(GossipType.MAJOR_POSITIVE, val);
                    if ((val = rep.getReputation(com.destroystokyo.paper.entity.villager.ReputationType.MINOR_NEGATIVE)) != 0) this.entries.put(GossipType.MINOR_NEGATIVE, val);
                    if ((val = rep.getReputation(com.destroystokyo.paper.entity.villager.ReputationType.MINOR_POSITIVE)) != 0) this.entries.put(GossipType.MINOR_POSITIVE, val);
                    if ((val = rep.getReputation(com.destroystokyo.paper.entity.villager.ReputationType.TRADING)) != 0) this.entries.put(GossipType.TRADING, val);
                }
                // Paper end
        """);
    }
}
