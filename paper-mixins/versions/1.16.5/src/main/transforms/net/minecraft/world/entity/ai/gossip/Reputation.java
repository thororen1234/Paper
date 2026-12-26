package io.papermc.paper.transforms.net.minecraft.world.entity.ai.gossip;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Reputation implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access ObjectIterator", """
        import it.unimi.dsi.fastutil.objects.ObjectArrayList; // Paper
        """);
        source.replace("Reputation/call newHashMap", """
            private final Map<UUID, Reputation.a> a = Maps.newHashMap(); public Map<UUID, Reputation.a> getReputations() { return this.a; } // Paper - add getter for reputations
        """);
        source.insert("before Reputation/a(Random, int)", """
            // Paper start - Remove streams from reputation
            private List<Reputation.b> decompress() {
                List<Reputation.b> list = new ObjectArrayList<>();
                for (Map.Entry<UUID, Reputation.a> entry : getReputations().entrySet()) {
                    for (Reputation.b cur : entry.getValue().decompress(entry.getKey())) {
                        if (cur.a() != 0)
                            list.add(cur);
                    }
                }
                return list;
            }
            // Paper end

        """);
        source.replace("head Reputation/a(Random, int)", "after Reputation/a(Random, int)/list", """
                List<Reputation.b> list = decompress(); // Paper - Remove streams from reputation
        """);
        source.replace("head Reputation/a(DynamicOps<T>)", "after Reputation/a(DynamicOps<T>)/call c", """
                return new Dynamic(dynamicops, dynamicops.createList(this.decompress().stream().map((reputation_b) -> {
        """);
        source.replace("before Reputation/a [2/2]", "head Reputation/a", """
            public static class a { // Paper - make public
        """);
        source.replace("Reputation/a/a", """
                private final Object2IntMap<ReputationType> a; private Object2IntMap<ReputationType> getEntries() { return a; } // Paper - OBFHELPER
        """);
        source.replace("before Reputation/a/<init>()", "head Reputation/a/<init>()", """
                public a() { // Paper - make public - update CraftVillager setReputation on change
        """);
        source.replace("head Reputation/a/a(Predicate<ReputationType>)", "tail Reputation/a/a(Predicate<ReputationType>)", """
                    // Paper start - Remove streams from reputation
                    int weight = 0;
                    for (Object2IntMap.Entry<ReputationType> entry : getEntries().object2IntEntrySet()) {
                        if (predicate.test(entry.getKey())) {
                            weight += entry.getIntValue() * entry.getKey().getWeight();
                        }
                    }
                    return weight;
                }

                public List<Reputation.b> decompress(UUID uuid) {
                    List<Reputation.b> list = new ObjectArrayList<>();
                    for (Object2IntMap.Entry<ReputationType> entry : getEntries().object2IntEntrySet()) {
                        list.add(new Reputation.b(uuid, entry.getKey(), entry.getIntValue()));
                    }
                    return list;
                    // Paper - end
        """);
        source.insert("before Reputation/a/b(ReputationType)", """
                public final void removeReputationForType(ReputationType reputationType) { this.b(reputationType); } // Paper - OBFHELPER
        """);
        source.insert("tail Reputation/a", """

                // Paper start - Add villager reputation API
                private static final com.destroystokyo.paper.entity.villager.ReputationType[] REPUTATION_TYPES = com.destroystokyo.paper.entity.villager.ReputationType.values();
                public com.destroystokyo.paper.entity.villager.Reputation getPaperReputation() {
                    int[] reputation = new int[REPUTATION_TYPES.length];
                    reputation[com.destroystokyo.paper.entity.villager.ReputationType.MAJOR_NEGATIVE.ordinal()] = a.getOrDefault(ReputationType.MAJOR_NEGATIVE, 0);
                    reputation[com.destroystokyo.paper.entity.villager.ReputationType.MAJOR_POSITIVE.ordinal()] = a.getOrDefault(ReputationType.MAJOR_POSITIVE, 0);
                    reputation[com.destroystokyo.paper.entity.villager.ReputationType.MINOR_NEGATIVE.ordinal()] = a.getOrDefault(ReputationType.MINOR_NEGATIVE, 0);
                    reputation[com.destroystokyo.paper.entity.villager.ReputationType.MINOR_POSITIVE.ordinal()] = a.getOrDefault(ReputationType.MINOR_POSITIVE, 0);
                    reputation[com.destroystokyo.paper.entity.villager.ReputationType.TRADING.ordinal()] = a.getOrDefault(ReputationType.TRADING, 0);
                    return com.destroystokyo.paper.entity.villager.ReputationConstructor.construct(reputation);
                }

                public void assignFromPaperReputation(com.destroystokyo.paper.entity.villager.Reputation rep) {
                    int val;
                    if ((val = rep.getReputation(com.destroystokyo.paper.entity.villager.ReputationType.MAJOR_NEGATIVE)) != 0) this.a.put(ReputationType.MAJOR_NEGATIVE, val);
                    if ((val = rep.getReputation(com.destroystokyo.paper.entity.villager.ReputationType.MAJOR_POSITIVE)) != 0) this.a.put(ReputationType.MAJOR_POSITIVE, val);
                    if ((val = rep.getReputation(com.destroystokyo.paper.entity.villager.ReputationType.MINOR_NEGATIVE)) != 0) this.a.put(ReputationType.MINOR_NEGATIVE, val);
                    if ((val = rep.getReputation(com.destroystokyo.paper.entity.villager.ReputationType.MINOR_POSITIVE)) != 0) this.a.put(ReputationType.MINOR_POSITIVE, val);
                    if ((val = rep.getReputation(com.destroystokyo.paper.entity.villager.ReputationType.TRADING)) != 0) this.a.put(ReputationType.TRADING, val);
                }
                // Paper end
        """);
    }
}
