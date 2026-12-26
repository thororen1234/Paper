package io.papermc.paper.transforms.com.mojang.serialization;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Dynamic implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before Dynamic/value", """
            private static final boolean DEBUG_MISSING_KEYS = Boolean.getBoolean("Paper.debugDynamicMissingKeys"); // Paper
        """);
        source.replace("Dynamic/get(String)/plus",
        //? if >= 1.19.4 {
            """
                        return DataResult.error(() -> DEBUG_MISSING_KEYS ? "key missing: " + key + " in " + this.value : "key missing: " + key); // Paper
        """);
        //?} else {
        /*    """
                        return DataResult.error(DEBUG_MISSING_KEYS ? "key missing: " + key + " in " + this.value : "key missing: " + key); // Paper
        """);
        *///?}
    }
}
