package io.papermc.paper.transforms.net.minecraft.core;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class HolderGetter implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after HolderGetter/Provider/withFallback(HolderGetter.Provider)", """

                default HolderLookup.@org.jspecify.annotations.Nullable Provider lookupForValueCopyViaBuilders() { return null; } // Paper - add method to get the value for pre-filling builders in the reg mod API
        """);
    }
}
