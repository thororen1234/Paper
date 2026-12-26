package io.papermc.paper.transforms.com.mojang.authlib.yggdrasil;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class YggdrasilGameProfileRepository implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after YggdrasilGameProfileRepository/findProfilesByNames(String[], Agent, ProfileLookupCallback)/page", """
                boolean hasRequested = false; // Paper
        """);
        source.insert("after YggdrasilGameProfileRepository/findProfilesByNames(String[], Agent, ProfileLookupCallback)/block [8/16]", """
                            // Paper start
                            if (!hasRequested) {
                                hasRequested = true;
                                continue;
                            }
                            // Paper end
        """);
    }
}
