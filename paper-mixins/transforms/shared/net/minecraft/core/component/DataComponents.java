package io.papermc.paper.transforms.net.minecraft.core.component;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DataComponents implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.replace("DataComponents/call persistent [49/119]", """
                    "charged_projectiles", b -> b.persistent(io.papermc.paper.util.sanitizer.OversizedItemComponentSanitizer.CHARGED_PROJECTILES).networkSynchronized(io.papermc.paper.util.sanitizer.OversizedItemComponentSanitizer.CHARGED_PROJECTILES_STREAM).cacheEncoding() // Paper - sanitize charged projectiles
            """);
            source.replace("DataComponents/call persistent [50/119]", """
                    "bundle_contents", b -> b.persistent(io.papermc.paper.util.sanitizer.OversizedItemComponentSanitizer.BUNDLE_CONTENTS).networkSynchronized(io.papermc.paper.util.sanitizer.OversizedItemComponentSanitizer.BUNDLE_CONTENTS_STREAM).cacheEncoding() // Paper - sanitize bundle contents
            """);
            source.replace("DataComponents/call persistent [75/119]", """
                    "container", b -> b.persistent(io.papermc.paper.util.sanitizer.OversizedItemComponentSanitizer.CONTAINER).networkSynchronized(io.papermc.paper.util.sanitizer.OversizedItemComponentSanitizer.CONTAINER_STREAM).cacheEncoding() // Paper - sanitize container contents
            """);
        } else {
            source.replace("DataComponents/call persistent [50/120]", """
                    "charged_projectiles", b -> b.persistent(io.papermc.paper.util.sanitizer.OversizedItemComponentSanitizer.CHARGED_PROJECTILES).networkSynchronized(io.papermc.paper.util.sanitizer.OversizedItemComponentSanitizer.CHARGED_PROJECTILES_STREAM).cacheEncoding() // Paper - sanitize charged projectiles
            """);
            source.replace("DataComponents/call persistent [51/120]", """
                    "bundle_contents", b -> b.persistent(io.papermc.paper.util.sanitizer.OversizedItemComponentSanitizer.BUNDLE_CONTENTS).networkSynchronized(io.papermc.paper.util.sanitizer.OversizedItemComponentSanitizer.BUNDLE_CONTENTS_STREAM).cacheEncoding() // Paper - sanitize bundle contents
            """);
            source.replace("DataComponents/call persistent [76/120]", """
                    "container", b -> b.persistent(io.papermc.paper.util.sanitizer.OversizedItemComponentSanitizer.CONTAINER).networkSynchronized(io.papermc.paper.util.sanitizer.OversizedItemComponentSanitizer.CONTAINER_STREAM).cacheEncoding() // Paper - sanitize container contents
            """);
        }
    }
}
