package io.papermc.paper.transforms.com.mojang.authlib.yggdrasil;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class YggdrasilGameProfileRepository implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after YggdrasilGameProfileRepository/findProfilesByNames(String[], ProfileLookupCallback)/page", """
                boolean hasRequested = false; // Paper - Don't sleep after profile lookups if not needed
        """);
        source.insert("after YggdrasilGameProfileRepository/findProfilesByNames(String[], ProfileLookupCallback)/block [6/15]", """
                            // Paper start - Don't sleep after profile lookups if not needed
                            if (!hasRequested) {
                                hasRequested = true;
                                continue;
                            }
                            // Paper end - Don't sleep after profile lookups if not needed
        """);
    }
}
