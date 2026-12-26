package io.papermc.paper.transforms.net.minecraft.network.chat.contents;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NbtContents implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after NbtContents/resolve(CommandSourceStack, Entity, int)/access orElse", "after NbtContents/resolve(CommandSourceStack, Entity, int)/access DEFAULT_NO_STYLE_SEPARATOR", """
                            ComponentUtils.updateSeparatorForEntity(source, this.separator, sender, depth), ComponentUtils.DEFAULT_NO_STYLE_SEPARATOR // Paper - validate separator
        """);
        source.replace("after NbtContents/resolve(CommandSourceStack, Entity, int)/block [6/11]", "after NbtContents/resolve(CommandSourceStack, Entity, int)/call updateForEntity [3/3]", """
                        return ComponentUtils.updateSeparatorForEntity(source, this.separator, sender, depth) // Paper - validate separator
        """);
    }
}
