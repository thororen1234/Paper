package io.papermc.paper.transforms.com.mojang.datafixers.util;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Either implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Either/Left/value", "        private final L value; private Optional<L> valueOptional; // Paper - Perf: Reduce Either Optional allocation\n");
        source.replace("Either/Left/left()/call of", """
                    return this.valueOptional == null ? this.valueOptional = Optional.of(this.value) : this.valueOptional; // Paper - Perf: Reduce Either Optional allocation
        """);
        source.replace("Either/Right/value", "        private final R value; private Optional<R> valueOptional; // Paper - Perf: Reduce Either Optional allocation\n");
        source.replace("Either/Right/right()/call of", """
                    return this.valueOptional == null ? this.valueOptional = Optional.of(this.value) : this.valueOptional; // Paper - Perf: Reduce Either Optional allocation
        """);
    }
}
