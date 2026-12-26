package io.papermc.paper.transforms.net.minecraft.server.packs;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathPackResources implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PathPackResources/getNamespaces(PackType)/if", """
                        // Paper start - Improve logging and errors
                        if (!Files.isDirectory(path2)) {
                            LOGGER.error("Invalid directory entry: {} in {}.", string, this.root, new java.nio.file.NotDirectoryException(string));
                            continue;
                        }
                        // Paper end - Improve logging and errors
        """);
    }
}
