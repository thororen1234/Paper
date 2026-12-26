package io.papermc.paper.transforms.net.minecraft.network.chat.contents;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NbtContents implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("NbtContents/resolve(CommandSourceStack, Entity, int)/access DEFAULT_NO_STYLE_SEPARATOR", """
                            ComponentUtils.updateSeparatorForEntity(nbtPathPattern, this.separator, entity, recursionDepth), ComponentUtils.DEFAULT_NO_STYLE_SEPARATOR // Paper - validate separator
        """);
        source.replace("head NbtContents/resolve(CommandSourceStack, Entity, int)/block [10/11]", "after NbtContents/resolve(CommandSourceStack, Entity, int)/use this [6/6]", """
                        return ComponentUtils.updateSeparatorForEntity(nbtPathPattern, this.separator, entity, recursionDepth) // Paper - validate separator
        """);
    }
}
