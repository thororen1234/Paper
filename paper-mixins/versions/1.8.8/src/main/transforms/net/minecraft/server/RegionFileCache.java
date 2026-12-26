package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RegionFileCache implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use com", """
        import org.github.paperspigot.exception.ServerInternalException;

        """);
        source.replace("RegionFileCache/a", """
            public static final Map<File, RegionFile> a = Maps.newHashMap(); // Spigot - private -> public
        """);
        source.insert("before RegionFileCache/a(File, int, int)", """
            // PaperSpigot start
        """);
        source.insert("head RegionFileCache/a(File, int, int)", """
                return a(file, i, j, true);
            }
            public static synchronized RegionFile a(File file, int i, int j, boolean create) {
                // PaperSpigot end
        """);
        source.insert("before RegionFileCache/a(File, int, int)/call exists", """
                    if (!create && !file2.exists()) { return null; } // PaperSpigot
        """);
        source.insert("after RegionFileCache/a()/call printStackTrace", """
                        ServerInternalException.reportInternalException(ioexception); // Paper
        """);
    }
}
