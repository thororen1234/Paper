package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockState implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BlockState/hashCode()", """
            // Spigot start
            private int hashCode;
        """);
        source.replace("head BlockState/hashCode()", "tail BlockState/hashCode()", """
                int hash = hashCode;
                if (hash == 0) {
                    hash = 31 * this.a.hashCode() + this.b.hashCode();
                    hashCode = hash;
                }
                return hash;
        """);
        source.insert("tail BlockState", """
            // Spigot end
        """);
    }
}
