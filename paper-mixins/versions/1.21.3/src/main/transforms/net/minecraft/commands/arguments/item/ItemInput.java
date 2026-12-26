package io.papermc.paper.transforms.net.minecraft.commands.arguments.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemInput implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head ItemInput/getItemName()", "tail ItemInput/getItemName()", """
                return this.item.unwrapKey().<Object>map(ResourceKey::location).orElseGet(() -> "unknown[" + this.item + "]").toString(); // Paper - decompile fix
        """);
    }
}
