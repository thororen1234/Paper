package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockStateBoolean implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BlockStateBoolean/hashCode()", """
            // Spigot start
            private int hashCode;
        """);
        source.replace("head BlockStateBoolean/hashCode()", "tail BlockStateBoolean/hashCode()", """
                int hash = hashCode;
                if (hash == 0) {
                    hash = 31 * super.hashCode() + this.a.hashCode();
                    hashCode = hash;
                }
                return hash;
        """);
        source.insert("tail BlockStateBoolean", """
            // Spigot end
        """);
    }
}
