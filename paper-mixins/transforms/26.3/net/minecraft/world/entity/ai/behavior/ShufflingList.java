package io.papermc.paper.transforms.net.minecraft.world.entity.ai.behavior;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ShufflingList implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ShufflingList/call create", "    private final boolean isUnsafe; // Paper - Fix Concurrency issue in ShufflingList during worldgen\n");
        source.insert("before ShufflingList/<init>()/call newArrayList", """
                // Paper start - Fix Concurrency issue in ShufflingList during worldgen
                this(true);
            }
            public ShufflingList(boolean isUnsafe) {
                this.isUnsafe = isUnsafe;
                // Paper end - Fix Concurrency issue in ShufflingList during worldgen
        """);
        source.insert("before ShufflingList/<init>(List<ShufflingList.WeightedEntry<U>>)/call newArrayList", """
                // Paper start - Fix Concurrency issue in ShufflingList during worldgen
                this(entries, true);
            }
            private ShufflingList(List<ShufflingList.WeightedEntry<U>> entries, boolean isUnsafe) {
                this.isUnsafe = isUnsafe;
                // Paper end - Fix Concurrency issue in ShufflingList during worldgen
        """);
        source.replace("before ShufflingList/shuffle()/call forEach", "after ShufflingList/shuffle()/return", """
                // Paper start - Fix Concurrency issue in ShufflingList during worldgen
                List<ShufflingList.WeightedEntry<U>> list = this.isUnsafe ? Lists.newArrayList(this.entries) : this.entries;
                list.forEach(k -> k.setRandom(this.random.nextFloat()));
                list.sort(Comparator.comparingDouble(ShufflingList.WeightedEntry::getRandWeight));
                return this.isUnsafe ? new ShufflingList<>(list, this.isUnsafe) : this;
                // Paper end - Fix Concurrency issue in ShufflingList during worldgen
        """);
    }
}
