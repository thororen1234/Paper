package io.papermc.paper.transforms.net.minecraft.world.entity.ai.behavior;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ShufflingList implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head ShufflingList", "after ShufflingList/entries", """
            public final List<ShufflingList.WeightedEntry<U>> entries; // Paper - public
        """);
        source.insert("after ShufflingList/random", """
            private final boolean isUnsafe; // Paper
        """);
        source.insert("head ShufflingList/<init>()", """
                // Paper start
                this(true);
            }
            public ShufflingList(boolean isUnsafe) {
                this.isUnsafe = isUnsafe;
                // Paper end
        """);
        source.insert("head ShufflingList/<init>(List<ShufflingList.WeightedEntry<U>>)", """
                // Paper start
                this(list, true);
            }
            private ShufflingList(List<ShufflingList.WeightedEntry<U>> list, boolean isUnsafe) {
                this.isUnsafe = isUnsafe;
                // Paper end
        """);
        source.replace("head ShufflingList/shuffle()", "tail ShufflingList/shuffle()", """
                // Paper start - make concurrent safe, work off a clone of the list
                List<ShufflingList.WeightedEntry<U>> list = this.isUnsafe ? Lists.newArrayList(this.entries) : this.entries;
                list.forEach(entry -> entry.setRandom(this.random.nextFloat()));
                list.sort(Comparator.comparingDouble(ShufflingList.WeightedEntry::getRandWeight));
                return this.isUnsafe ? new ShufflingList<>(list, this.isUnsafe) : this;
                // Paper end
        """);
    }
}
