package io.papermc.paper.transforms.net.minecraft.server.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LightEngineGraphSection implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after LightEngineGraphSection/a(long, int, boolean)/i", """
                // Paper start
                int x = (int) (i >> 42);
                int y = (int) (i << 44 >> 44);
                int z = (int) (i << 22 >> 42);
                // Paper end
        """);
        source.replace("after LightEngineGraphSection/a(long, int, boolean)/i1", "after LightEngineGraphSection/a(long, int, boolean)/j1", """
                            if (k == 0 && l == 0 && i1 == 0) continue; // Paper
                            long j1 = (((long) (x + k) & 4194303L) << 42) | (((long) (y + l) & 1048575L)) | (((long) (z + i1) & 4194303L) << 20); // Paper
        """);
        source.replace("before LightEngineGraphSection/a(long, int, boolean)/if", "before LightEngineGraphSection/a(long, int, boolean)/call b", """
                            //if (j1 != i) { // Paper - checked above
        """);
        source.replace("after LightEngineGraphSection/a(long, int, boolean)/call b", "after LightEngineGraphSection/a(long, int, boolean)/if", """
                            //} // Paper
        """);
        source.insert("before LightEngineGraphSection/a(long, long, int)/i1", """
                // Paper start
                int x = (int) (i >> 42);
                int y = (int) (i << 44 >> 44);
                int z = (int) (i << 22 >> 42);
                // Paper end
        """);
        source.replace("after LightEngineGraphSection/a(long, long, int)/k1", "after LightEngineGraphSection/a(long, long, int)/l1", """
                            long l1 = (((long) (x + i1) & 4194303L) << 42) | (((long) (y + j1) & 1048575L)) | (((long) (z + k1) & 4194303L) << 20); // Paper
        """);
    }
}
