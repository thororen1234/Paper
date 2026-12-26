package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockStateInteger implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BlockStateInteger/hashCode()", """
            // Spigot start
            private int hashCode;
        """);
        source.replace("head BlockStateInteger/hashCode()", "tail BlockStateInteger/hashCode()", """
                int hash = hashCode;
                if (hash == 0) {
                    hash = 31 * super.hashCode() + this.a.hashCode();
                    hashCode = hash;
                }
                return hash;
        """);
        source.insert("after BlockStateInteger/hashCode()", """
            // Spigot end
        """);
    }
}
