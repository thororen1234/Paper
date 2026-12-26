package io.papermc.paper.transforms.net.minecraft.core.component;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DataComponents implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("DataComponents/builder [30/56]", """
                "charged_projectiles", builder -> builder.persistent(ChargedProjectiles.CODEC).networkSynchronized(io.papermc.paper.util.DataSanitizationUtil.CHARGED_PROJECTILES).cacheEncoding() // Paper - sanitize charged projectiles
        """);
        source.replace("DataComponents/builder [31/56]", """
                "bundle_contents", builder -> builder.persistent(BundleContents.CODEC).networkSynchronized(io.papermc.paper.util.DataSanitizationUtil.BUNDLE_CONTENTS).cacheEncoding() // Paper - sanitize bundle contents
        """);
        source.replace("DataComponents/builder [52/56]", """
                "container", builder -> builder.persistent(ItemContainerContents.CODEC).networkSynchronized(io.papermc.paper.util.DataSanitizationUtil.CONTAINER).cacheEncoding() // Paper - sanitize container contents
        """);
    }
}
