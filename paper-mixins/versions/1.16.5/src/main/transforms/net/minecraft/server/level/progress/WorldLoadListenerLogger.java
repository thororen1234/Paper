package io.papermc.paper.transforms.net.minecraft.server.level.progress;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldLoadListenerLogger implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("WorldLoadListenerLogger/b", """
            private int b; // Paper - remove final
        """);
        source.replace("head WorldLoadListenerLogger/<init>(int)", "after WorldLoadListenerLogger/<init>(int)/j", """
                // Paper start - Allow changing radius later for configurable spawn patch
                this.setChunkRadius(i); // Move to method
            }

            @Override
            public void setChunkRadius(int radius) {
                // Paper - copied from above
                int j = radius * 2 + 1;
        """);
        source.insert("after WorldLoadListenerLogger/<init>(int)", """
            // Paper end
        """);
    }
}
