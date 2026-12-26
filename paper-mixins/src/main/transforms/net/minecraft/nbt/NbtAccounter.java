package io.papermc.paper.transforms.net.minecraft.nbt;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NbtAccounter implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before NbtAccounter/pushDepth()", """
            // Paper start - Track codec depth
            public void pushDepth(final int depth) {
                if (this.depth + depth >= this.maxDepth) {
                    throw new NbtAccounterException("Tried to read NBT tag with too high complexity, depth > " + this.maxDepth);
                } else {
                    this.depth += depth;
                }
            }
            // Paper end - Track codec depth

        """);
    }
}
