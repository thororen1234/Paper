package io.papermc.paper.transforms.net.minecraft.world.entity.ai.behavior;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ShufflingList implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ShufflingList/random", """
            private final boolean isUnsafe; // Paper - Fix Concurrency issue in ShufflingList during worldgen
        """);
        source.insert("head ShufflingList/<init>()", """
                // Paper start - Fix Concurrency issue in ShufflingList during worldgen
                this(true);
            }
            public ShufflingList(boolean isUnsafe) {
                this.isUnsafe = isUnsafe;
                // Paper end - Fix Concurrency issue in ShufflingList during worldgen
        """);
        source.insert("head ShufflingList/<init>(List<ShufflingList.WeightedEntry<U>>)",
        //? if >= 1.21.4 {
            """
                // Paper start - Fix Concurrency issue in ShufflingList during worldgen
                this(entries, true);
            }
            private ShufflingList(List<ShufflingList.WeightedEntry<U>> entries, boolean isUnsafe) {
                this.isUnsafe = isUnsafe;
                // Paper end - Fix Concurrency issue in ShufflingList during worldgen
        """);
        //?} else {
        /*    """
                // Paper start - Fix Concurrency issue in ShufflingList during worldgen
                this(list, true);
            }
            private ShufflingList(List<ShufflingList.WeightedEntry<U>> list, boolean isUnsafe) {
                this.isUnsafe = isUnsafe;
                // Paper end - Fix Concurrency issue in ShufflingList during worldgen
        """);
        *///?}
        source.replace("head ShufflingList/shuffle()", "tail ShufflingList/shuffle()", """
                // Paper start - Fix Concurrency issue in ShufflingList during worldgen
                List<ShufflingList.WeightedEntry<U>> list = this.isUnsafe ? Lists.newArrayList(this.entries) : this.entries;
                list.forEach(entry -> entry.setRandom(this.random.nextFloat()));
                list.sort(Comparator.comparingDouble(ShufflingList.WeightedEntry::getRandWeight));
                return this.isUnsafe ? new ShufflingList<>(list, this.isUnsafe) : this;
                // Paper end - Fix Concurrency issue in ShufflingList during worldgen
        """);
    }
}
